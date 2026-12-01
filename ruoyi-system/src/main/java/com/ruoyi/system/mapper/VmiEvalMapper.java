package com.ruoyi.system.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.system.domain.VmiEvalVo;

/**
 * VMI 库存重评 Mapper
 * 只负责取数与批量更新，【不在 SQL 中判定是否有价值】：
 *   - selectVmiStockList：一次性拉出 VMI 子库（erp_storeroom 以 VMI 开头）、repqty&gt;0
 *     的库存明细（含当前 ISLOCKED），是否有价值由 Service 在内存中依据本批快照判定；
 *   - batchUpdateRepertoryLock：按主键批量更新 ISLOCKED（加锁/解锁各一条语句）。
 * 独立于既有 RepertoryMapper，不改动存量文件。
 *
 * @author ruoyi
 */
public interface VmiEvalMapper
{
    /**
     * 一次性查询全部 VMI 子库中 repqty&gt;0 的库存明细（不做价值判定）
     */
    public List<VmiEvalVo> selectVmiStockList();

    /**
     * 按库存主键批量更新 ISLOCKED（1=加锁，0=自动解锁），一条 SQL 完成
     */
    public int batchUpdateRepertoryLock(@Param("ids") List<Long> repertoryids,
                                        @Param("islocked") String islocked);
}
