package com.ruoyi.system.domain;

import java.math.BigDecimal;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * VMI 库存锁定/解锁流水表 wms_vmi_stock_lock
 * append-only 记录同步后每次自动锁定 / 自动解锁；不提供人工解锁入口。
 * 实时锁定状态以 REPERTORY.ISLOCKED 为准。
 *
 * @author ruoyi
 */
public class VmiStockLock extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键 */
    private Long id;

    /** 集团标识 */
    private String mandt;

    /** 工厂 */
    private String werks;

    /** 物料编号 */
    private String matnr;

    /** 公司代码 */
    private String bukrs;

    /** 采购组织 */
    private String ekorg;

    /** 关联本地库存明细 ID（REPERTORY.REPERTORYID） */
    private Long stockId;

    /** 操作时库存数量快照 */
    private BigDecimal quantity;

    /** 操作类型：LOCKED=加锁；UNLOCKED=自动解锁（恢复有价值） */
    private String lockStatus;

    /** 操作原因：AUTO_VALUELESS=同步自动判定 */
    private String lockReason;

    /** 操作时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date lockTime;

    /** 触发操作的同步批次号 */
    private String lockBatch;

    public Long getId()
    {
        return id;
    }

    public void setId(Long id)
    {
        this.id = id;
    }

    public String getMandt()
    {
        return mandt;
    }

    public void setMandt(String mandt)
    {
        this.mandt = mandt;
    }

    public String getWerks()
    {
        return werks;
    }

    public void setWerks(String werks)
    {
        this.werks = werks;
    }

    public String getMatnr()
    {
        return matnr;
    }

    public void setMatnr(String matnr)
    {
        this.matnr = matnr;
    }

    public String getBukrs()
    {
        return bukrs;
    }

    public void setBukrs(String bukrs)
    {
        this.bukrs = bukrs;
    }

    public String getEkorg()
    {
        return ekorg;
    }

    public void setEkorg(String ekorg)
    {
        this.ekorg = ekorg;
    }

    public Long getStockId()
    {
        return stockId;
    }

    public void setStockId(Long stockId)
    {
        this.stockId = stockId;
    }

    public BigDecimal getQuantity()
    {
        return quantity;
    }

    public void setQuantity(BigDecimal quantity)
    {
        this.quantity = quantity;
    }

    public String getLockStatus()
    {
        return lockStatus;
    }

    public void setLockStatus(String lockStatus)
    {
        this.lockStatus = lockStatus;
    }

    public String getLockReason()
    {
        return lockReason;
    }

    public void setLockReason(String lockReason)
    {
        this.lockReason = lockReason;
    }

    public Date getLockTime()
    {
        return lockTime;
    }

    public void setLockTime(Date lockTime)
    {
        this.lockTime = lockTime;
    }

    public String getLockBatch()
    {
        return lockBatch;
    }

    public void setLockBatch(String lockBatch)
    {
        this.lockBatch = lockBatch;
    }
}
