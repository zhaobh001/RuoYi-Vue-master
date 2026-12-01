package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.VmiValueless;

/**
 * VMI 同步事务性写入组件
 * 将「清空旧快照 → 写入本批次快照 → VMI 子库库存锁定状态重评」放在同一事务内。
 * 仅处理 VMI 子库（repertory.erp_storeroom 以 VMI 开头）：物料在快照中同工厂无有效
 * ZMMT293 记录（含不在 ZMMT293）判无价值并加锁 ISLOCKED=1；存在有效记录判有价值，
 * 当前锁定的自动解锁 ISLOCKED=0。非 VMI 子库一律不处理。不提供人工解锁入口。
 *
 * @author ruoyi
 */
public interface IVmiSnapshotService
{
    /**
     * 全量覆盖本地快照，并按判定结果对本地库存做加锁/自动解锁跳变
     *
     * @param rows      本批次快照记录（已含无价值判定与批次号）
     * @param syncBatch 同步批次号
     * @return 处理结果（快照写入行数、加锁/解锁跳变行数）
     */
    public VmiSyncResult replaceSnapshotAndLock(List<VmiValueless> rows, String syncBatch);

    /** 同步事务处理结果 */
    class VmiSyncResult
    {
        /** 快照写入行数 */
        private long insertCount;

        /** 本批次加锁/解锁跳变行数 */
        private long lockCount;

        public long getInsertCount()
        {
            return insertCount;
        }

        public void setInsertCount(long insertCount)
        {
            this.insertCount = insertCount;
        }

        public long getLockCount()
        {
            return lockCount;
        }

        public void setLockCount(long lockCount)
        {
            this.lockCount = lockCount;
        }
    }
}
