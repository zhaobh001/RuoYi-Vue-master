package com.ruoyi.system.service.impl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.system.domain.VmiEvalVo;
import com.ruoyi.system.domain.VmiStockLock;
import com.ruoyi.system.domain.VmiValueless;
import com.ruoyi.system.mapper.VmiEvalMapper;
import com.ruoyi.system.mapper.VmiStockLockMapper;
import com.ruoyi.system.mapper.VmiValuelessMapper;
import com.ruoyi.system.service.IVmiSnapshotService;

/**
 * VMI 同步事务性写入组件实现
 *
 * 在【同一事务】内完成两件事：
 *   1. 用本次从 SAP ZMMT293 读到的最新数据，全量覆盖本地快照表 wms_vmi_valueless；
 *   2. 仅针对 VMI 子库（repertory.erp_storeroom 以 VMI 开头、repqty&gt;0）的库存做
 *      锁定状态重评并写自动流水。
 *
 * 性能策略（生产数据量大）：
 *   - 是否有价值【不在 SQL 中判定】：先把本批快照在内存中归并出“有价值”集合，
 *     再一次性拉出 VMI 子库库存，在内存中逐条比对、分出待加锁/待解锁；
 *   - 快照、流水均用「序列一次性取号 + INSERT ALL」批量写入（分块 1000）；
 *   - 库存锁定位按主键 IN 批量更新，加锁/解锁最多各一条 SQL。
 *
 * 判定规则（内存中）：库存按「工厂 + 物料 + 供应商」与本批快照比对——供应商编码取
 *   erp_storeroom “-” 前 V 编码（V176-8183->V176）关联 PARTNER.data1 得到的 PARNO，
 *   对应 ZMMT293.LIFNR。存在一条同三要素且有效（delet_flag 为空）的记录 -> 有价值(0)，
 *   当前锁定的自动解锁；否则（仅删除记录、供应商不匹配，或根本不在 ZMMT293）-> 无价值(1)，
 *   当前未锁定的加锁。状态已一致的库存不动；非 V 开头子库、零库存由取数 SQL 直接排除。
 *
 * @author ruoyi
 */
@Service
public class VmiSnapshotServiceImpl implements IVmiSnapshotService
{
    /** IN 列表上限为 1000，库存批量更新按此分块 */
    private static final int IN_BATCH = 1000;

    /** INSERT ALL 单语句绑定变量较多，批量插入按 500 分块更稳妥 */
    private static final int INSERT_BATCH = 500;

    @Autowired
    private VmiValuelessMapper vmiValuelessMapper;

    @Autowired
    private VmiEvalMapper vmiEvalMapper;

    @Autowired
    private VmiStockLockMapper vmiStockLockMapper;

    /**
     * 全量覆盖快照，并在内存中重评 VMI 子库库存锁定状态。
     *
     * 整个方法一个事务（rollbackFor = Exception.class）：任何异常整体回滚，
     * 不会出现“快照删了但锁没更新”或“库存锁了但流水没写”的中间状态。
     *
     * @param rows      本次 ZMMT293 快照记录（上层已逐行算好 is_valueless）
     * @param syncBatch 本次同步批次号，用于标识这批数据、回填流水
     * @return 快照写入行数 + 加锁/解锁跳变行数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public VmiSyncResult replaceSnapshotAndLock(List<VmiValueless> rows, String syncBatch)
    {
        Date now = new Date();

        // ==================== 1) 全量覆盖快照表（批量） ====================
        // 先清空，再用「序列一次性取号 + INSERT ALL 分块」批量写入，避免逐行 insert。
        vmiValuelessMapper.deleteAll();
        long insertCount = batchInsertValueless(rows, now);

        // ==================== 2) 内存中计算“有价值”集合 ====================
        // validKeys：同 工厂+物料+供应商，只要存在一条 delet_flag 为空的有效记录，即视为“有价值”。
        // origin：每个 工厂|物料|供应商 留一条原始记录，供流水回填 mandt/bukrs/ekorg。
        Set<String> validKeys = new HashSet<>();
        Map<String, VmiValueless> origin = new HashMap<>();
        for (VmiValueless row : rows)
        {
            String key = key(row.getWerks(), row.getMatnr(), row.getLifnr());
            origin.putIfAbsent(key, row);
            if (!isDelet(row.getDeletFlag()))
            {
                validKeys.add(key);
            }
        }

        // ==================== 3) 一次性拉出 VMI 子库库存，内存判定跳变 ====================
        List<VmiEvalVo> stockList = vmiEvalMapper.selectVmiStockList();
        List<Long> toLockIds = new ArrayList<>();
        List<VmiEvalVo> toLockStocks = new ArrayList<>();
        List<Long> toUnlockIds = new ArrayList<>();
        List<VmiEvalVo> toUnlockStocks = new ArrayList<>();
        for (VmiEvalVo stock : stockList)
        {
            String current = stock.getIslocked() == null ? "0" : stock.getIslocked();
            // 供应商三要素比对：lifnr 来自 erp_storeroom 的 V 编码经 PARTNER.data1->PARNO
            boolean valuable = validKeys.contains(key(stock.getWerks(), stock.getMatnr(), stock.getLifnr()));
            String target = valuable ? "0" : "1";
            if (target.equals(current))
            {
                // 状态已一致，不动
                continue;
            }
            if ("1".equals(target))
            {
                toLockIds.add(stock.getRepertoryid());
                toLockStocks.add(stock);
            }
            else
            {
                toUnlockIds.add(stock.getRepertoryid());
                toUnlockStocks.add(stock);
            }
        }

        // ==================== 4) 批量更新库存锁定位（加锁/解锁各至多一条/块 SQL） ====================
        for (List<Long> chunk : partition(toLockIds, IN_BATCH))
        {
            vmiEvalMapper.batchUpdateRepertoryLock(chunk, "1");
        }
        for (List<Long> chunk : partition(toUnlockIds, IN_BATCH))
        {
            vmiEvalMapper.batchUpdateRepertoryLock(chunk, "0");
        }

        // ==================== 5) 批量写自动流水（LOCKED / UNLOCKED） ====================
        List<VmiStockLock> locks = buildLocks(toLockStocks, "LOCKED", origin, syncBatch, now);
        List<VmiStockLock> unlocks = buildLocks(toUnlockStocks, "UNLOCKED", origin, syncBatch, now);
        List<VmiStockLock> allLocks = new ArrayList<>(locks.size() + unlocks.size());
        allLocks.addAll(locks);
        allLocks.addAll(unlocks);
        batchInsertStockLocks(allLocks);
        long lockCount = allLocks.size();

        // 两个计数最终由 VmiServiceImpl.sync() 写入同步日志表 wms_sap_sync_log，便于运维核对
        VmiSyncResult result = new VmiSyncResult();
        result.setInsertCount(insertCount);
        result.setLockCount(lockCount);
        return result;
    }

    /** 批量写入快照：序列一次性取号 + INSERT ALL 分块 */
    private long batchInsertValueless(List<VmiValueless> rows, Date now)
    {
        if (rows == null || rows.isEmpty())
        {
            return 0;
        }
        assignValuelessIds(rows);
        for (List<VmiValueless> chunk : partition(rows, INSERT_BATCH))
        {
            vmiValuelessMapper.insertAll(chunk);
        }
        // 计数仅用于日志，直接以入参行数为准（不依赖 INSERT ALL 的返回行数）
        return rows.size();
    }

    /** 为快照记录一次性分配主键（序列 nextval 已去同步，按返回顺序对应） */
    private void assignValuelessIds(List<VmiValueless> rows)
    {
        List<Long> ids = vmiValuelessMapper.selectNextIds(rows.size());
        for (int i = 0; i < rows.size(); i++)
        {
            rows.get(i).setId(ids.get(i));
        }
    }

    /** 组装跳变库存对应的自动流水；因“不在 ZMMT293”加锁时 origin 反查为 null，组织维度留空 */
    private List<VmiStockLock> buildLocks(List<VmiEvalVo> stocks, String lockStatus,
                                          Map<String, VmiValueless> origin,
                                          String syncBatch, Date now)
    {
        List<VmiStockLock> list = new ArrayList<>(stocks.size());
        for (VmiEvalVo stock : stocks)
        {
            VmiStockLock lock = new VmiStockLock();
            VmiValueless src = origin.get(key(stock.getWerks(), stock.getMatnr(), stock.getLifnr()));
            if (src != null)
            {
                lock.setMandt(src.getMandt());
                lock.setBukrs(src.getBukrs());
                lock.setEkorg(src.getEkorg());
            }
            lock.setWerks(stock.getWerks());
            lock.setMatnr(stock.getMatnr());
            lock.setStockId(stock.getRepertoryid());
            lock.setQuantity(stock.getRepqty());
            // LOCKED=因无价值加锁；UNLOCKED=恢复有价值自动解锁
            lock.setLockStatus(lockStatus);
            // AUTO_VALUELESS 表示由同步自动判定（本功能不提供人工解锁入口）
            lock.setLockReason("AUTO_VALUELESS");
            lock.setLockTime(now);
            lock.setLockBatch(syncBatch);
            lock.setCreateTime(now);
            list.add(lock);
        }
        return list;
    }

    /** 批量写入流水：序列一次性取号 + INSERT ALL 分块 */
    private void batchInsertStockLocks(List<VmiStockLock> list)
    {
        if (list == null || list.isEmpty())
        {
            return;
        }
        List<Long> ids = vmiStockLockMapper.selectNextIds(list.size());
        for (int i = 0; i < list.size(); i++)
        {
            list.get(i).setId(ids.get(i));
        }
        for (List<VmiStockLock> chunk : partition(list, INSERT_BATCH))
        {
            vmiStockLockMapper.insertAll(chunk);
        }
    }

    /** 工厂|物料|供应商 复合键 */
    private String key(String werks, String matnr, String lifnr)
    {
        return (werks == null ? "" : werks.trim()) + "|"
                + (matnr == null ? "" : matnr.trim()) + "|"
                + (lifnr == null ? "" : lifnr.trim());
    }

    /** DELET 去除空白后非空即视为已删除（无效记录） */
    private boolean isDelet(String delet)
    {
        return delet != null && delet.trim().length() > 0;
    }

    /** 按 size 把 list 切成多块（Oracle IN 列表 / 单条 SQL 表达式上限 1000） */
    private <T> List<List<T>> partition(List<T> list, int size)
    {
        if (list == null || list.isEmpty())
        {
            return Collections.emptyList();
        }
        List<List<T>> chunks = new ArrayList<>((list.size() + size - 1) / size);
        for (int i = 0; i < list.size(); i += size)
        {
            chunks.add(new ArrayList<>(list.subList(i, Math.min(i + size, list.size()))));
        }
        return chunks;
    }
}
