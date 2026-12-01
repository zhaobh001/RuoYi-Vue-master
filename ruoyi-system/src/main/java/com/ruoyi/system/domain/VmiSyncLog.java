package com.ruoyi.system.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * SAP 同步日志表 wms_sap_sync_log
 *
 * @author ruoyi
 */
public class VmiSyncLog extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键 */
    private Long id;

    /** 同步批次号 */
    private String syncBatch;

    /** 来源表（ZMMT293） */
    private String sourceTable;

    /** 同步开始时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;

    /** 同步结束时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;

    /** 源表读取行数 */
    private Long sourceCount;

    /** 快照写入行数 */
    private Long insertCount;

    /** 加锁/自动解锁跳变行数 */
    private Long lockCount;

    /** 状态：RUNNING/SUCCESS/FAILED */
    private String status;

    /** 异常信息 */
    private String errorMsg;

    /** 触发方（SYSTEM 定时 / 用户） */
    private String operator;

    public Long getId()
    {
        return id;
    }

    public void setId(Long id)
    {
        this.id = id;
    }

    public String getSyncBatch()
    {
        return syncBatch;
    }

    public void setSyncBatch(String syncBatch)
    {
        this.syncBatch = syncBatch;
    }

    public String getSourceTable()
    {
        return sourceTable;
    }

    public void setSourceTable(String sourceTable)
    {
        this.sourceTable = sourceTable;
    }

    public Date getStartTime()
    {
        return startTime;
    }

    public void setStartTime(Date startTime)
    {
        this.startTime = startTime;
    }

    public Date getEndTime()
    {
        return endTime;
    }

    public void setEndTime(Date endTime)
    {
        this.endTime = endTime;
    }

    public Long getSourceCount()
    {
        return sourceCount;
    }

    public void setSourceCount(Long sourceCount)
    {
        this.sourceCount = sourceCount;
    }

    public Long getInsertCount()
    {
        return insertCount;
    }

    public void setInsertCount(Long insertCount)
    {
        this.insertCount = insertCount;
    }

    public Long getLockCount()
    {
        return lockCount;
    }

    public void setLockCount(Long lockCount)
    {
        this.lockCount = lockCount;
    }

    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    public String getErrorMsg()
    {
        return errorMsg;
    }

    public void setErrorMsg(String errorMsg)
    {
        this.errorMsg = errorMsg;
    }

    public String getOperator()
    {
        return operator;
    }

    public void setOperator(String operator)
    {
        this.operator = operator;
    }
}
