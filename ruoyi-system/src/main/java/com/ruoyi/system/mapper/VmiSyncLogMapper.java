package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.VmiSyncLog;

/**
 * SAP 同步日志表 Mapper
 *
 * @author ruoyi
 */
public interface VmiSyncLogMapper
{
    /** 按主键查询 */
    public VmiSyncLog selectVmiSyncLogById(Long id);

    /** 条件查询 */
    public List<VmiSyncLog> selectVmiSyncLogList(VmiSyncLog filter);

    /** 新增 */
    public int insertVmiSyncLog(VmiSyncLog record);

    /** 按主键更新 */
    public int updateVmiSyncLog(VmiSyncLog record);
}
