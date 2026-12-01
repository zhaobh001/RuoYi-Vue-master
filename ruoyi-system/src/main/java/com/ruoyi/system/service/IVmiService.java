package com.ruoyi.system.service;

import com.ruoyi.system.domain.VmiSyncLog;

/**
 * WMS 限制到期 VMI 物料出库 —— ZMMT293 同步与 VMI 子库库存锁定重评 Service
 * 同步 ZMMT293 落地后，仅对 VMI 子库库存自动加锁/解锁（无人工解锁入口）；
 * 物料不在 ZMMT293（或无有效记录）即判无价值并锁定。
 *
 * @author ruoyi
 */
public interface IVmiService
{
    /**
     * 执行一次 SAP ZMMT293 全量同步与 VMI 子库库存锁定状态重评
     * （远程读取 → 本地快照全量覆盖 → 无有效记录/不在 ZMMT293 加锁，恢复有价值自动解锁）
     *
     * @return 同步日志（含批次、计数、状态）
     */
    public VmiSyncLog sync();
}
