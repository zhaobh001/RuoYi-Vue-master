package com.ruoyi.system.service.impl;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.domain.VmiSyncLog;
import com.ruoyi.system.domain.VmiValueless;
import com.ruoyi.system.domain.Zmmt293;
import com.ruoyi.system.mapper.VmiSyncLogMapper;
import com.ruoyi.system.service.IVmiService;
import com.ruoyi.system.service.IVmiSnapshotService;
import com.ruoyi.system.service.IZmmt293Service;

/**
 * WMS 限制到期 VMI 物料出库 —— ZMMT293 数据同步与 VMI 子库库存锁定状态重评 Service 实现
 * 同步成功后仅对 VMI 子库（erp_storeroom 以 VMI 开头）库存自动加锁/解锁：
 * 物料在快照中同工厂无有效 ZMMT293 记录（含不在 ZMMT293）判无价值加锁，否则有价值解锁。
 *
 * @author ruoyi
 */
@Service
public class VmiServiceImpl implements IVmiService
{
    @Autowired
    private IZmmt293Service zmmt293Service;

    @Autowired
    private IVmiSnapshotService vmiSnapshotService;

    @Autowired
    private VmiSyncLogMapper vmiSyncLogMapper;

    @Override
    public VmiSyncLog sync()
    {
        String syncBatch = "VMI" + DateUtils.dateTimeNow();
        Date now = new Date();

        VmiSyncLog log = new VmiSyncLog();
        log.setSyncBatch(syncBatch);
        log.setSourceTable("ZMMT293");
        log.setStartTime(now);
        log.setStatus("RUNNING");
        log.setOperator("SYSTEM");
        vmiSyncLogMapper.insertVmiSyncLog(log);

        try
        {
            // 1) 远程读取当日 ZMMT293（SLAVE 数据源）
            List<Zmmt293> remote = zmmt293Service.selectZmmt293List(new Zmmt293());

            // 2) 构建快照记录（逐行计算 is_valueless）
            List<VmiValueless> rows = new ArrayList<>();
            for (Zmmt293 z : remote)
            {
                VmiValueless row = new VmiValueless();
                row.setMandt(z.getMandt());
                row.setWerks(z.getWerks());
                row.setBukrs(z.getBukrs());
                row.setEkorg(z.getEkorg());
                row.setMatnr(z.getMatnr());
                row.setLifnr(z.getLifnr());
                row.setInfnr(z.getInfnr());
                row.setDeletFlag(z.getDelet());
                row.setDatbi(z.getDatbi());
                row.setDatab(z.getDatab());
                row.setKbetr(z.getKbetr());
                row.setWaers(z.getWaers());
                row.setIsValueless(isDelet(z.getDelet()) ? "1" : "0");
                row.setSyncBatch(syncBatch);
                row.setSyncTime(now);
                row.setCreateTime(now);
                row.setUpdateTime(now);
                rows.add(row);
            }

            // 3) 事务内全量覆盖快照，并对库存锁定状态做加锁/自动解锁跳变
            IVmiSnapshotService.VmiSyncResult tx =
                    vmiSnapshotService.replaceSnapshotAndLock(rows, syncBatch);

            // 4) 回写成功日志
            VmiSyncLog finish = new VmiSyncLog();
            finish.setId(log.getId());
            finish.setEndTime(new Date());
            finish.setSourceCount((long) remote.size());
            finish.setInsertCount(tx.getInsertCount());
            finish.setLockCount(tx.getLockCount());
            finish.setStatus("SUCCESS");
            vmiSyncLogMapper.updateVmiSyncLog(finish);

            return vmiSyncLogMapper.selectVmiSyncLogById(log.getId());
        }
        catch (Exception e)
        {
            VmiSyncLog fail = new VmiSyncLog();
            fail.setId(log.getId());
            fail.setEndTime(new Date());
            fail.setStatus("FAILED");
            fail.setErrorMsg(StringUtils.substring(e.getMessage() == null ? e.toString() : e.getMessage(), 0, 3000));
            vmiSyncLogMapper.updateVmiSyncLog(fail);
            throw new ServiceException("VMI 同步失败：" + e.getMessage());
        }
    }

    /** DELET 去除空白后非空即视为已删除（无价值） */
    private boolean isDelet(String delet)
    {
        return delet != null && delet.trim().length() > 0;
    }
}
