package com.ruoyi.system.domain;

import java.math.BigDecimal;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 无价值物料同步表 wms_vmi_valueless
 * 承载从 SAP ZMMT293 同步落地后的价值判定原始数据
 *
 * @author ruoyi
 */
public class VmiValueless extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键 */
    private Long id;

    /** 集团标识 */
    private String mandt;

    /** 工厂 */
    private String werks;

    /** 公司代码 */
    private String bukrs;

    /** 采购组织 */
    private String ekorg;

    /** 物料编号 */
    private String matnr;

    /** 供应商编号 */
    private String lifnr;

    /** 采购信息记录号 */
    private String infnr;

    /** 删除标记（空=有效，非空=已删除） */
    private String deletFlag;

    /** 条件有效期至 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date datbi;

    /** 条件有效期起 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date datab;

    /** 条件比率/价格 */
    private BigDecimal kbetr;

    /** 货币码 */
    private String waers;

    /** 是否无价值（1=无价值->加锁；0=有价值->可出库，已锁定的自动解锁） */
    private String isValueless;

    /** 同步批次号 */
    private String syncBatch;

    /** 同步时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date syncTime;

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

    public String getMatnr()
    {
        return matnr;
    }

    public void setMatnr(String matnr)
    {
        this.matnr = matnr;
    }

    public String getLifnr()
    {
        return lifnr;
    }

    public void setLifnr(String lifnr)
    {
        this.lifnr = lifnr;
    }

    public String getInfnr()
    {
        return infnr;
    }

    public void setInfnr(String infnr)
    {
        this.infnr = infnr;
    }

    public String getDeletFlag()
    {
        return deletFlag;
    }

    public void setDeletFlag(String deletFlag)
    {
        this.deletFlag = deletFlag;
    }

    public Date getDatbi()
    {
        return datbi;
    }

    public void setDatbi(Date datbi)
    {
        this.datbi = datbi;
    }

    public Date getDatab()
    {
        return datab;
    }

    public void setDatab(Date datab)
    {
        this.datab = datab;
    }

    public BigDecimal getKbetr()
    {
        return kbetr;
    }

    public void setKbetr(BigDecimal kbetr)
    {
        this.kbetr = kbetr;
    }

    public String getWaers()
    {
        return waers;
    }

    public void setWaers(String waers)
    {
        this.waers = waers;
    }

    public String getIsValueless()
    {
        return isValueless;
    }

    public void setIsValueless(String isValueless)
    {
        this.isValueless = isValueless;
    }

    public String getSyncBatch()
    {
        return syncBatch;
    }

    public void setSyncBatch(String syncBatch)
    {
        this.syncBatch = syncBatch;
    }

    public Date getSyncTime()
    {
        return syncTime;
    }

    public void setSyncTime(Date syncTime)
    {
        this.syncTime = syncTime;
    }
}
