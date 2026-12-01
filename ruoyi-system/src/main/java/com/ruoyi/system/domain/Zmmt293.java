package com.ruoyi.system.domain;

import java.math.BigDecimal;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * SAP 侧 VMI 属性物料库存过期/无价值报表视图 ZMMT293
 * 数据位于 MySQL 从库（slt_catalog.SAPSYNC.ZMMT293），通过 SLAVE 数据源只读访问
 *
 * @author ruoyi
 */
public class Zmmt293 extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 集团标识 */
    private String mandt;

    /** 采购信息记录号 */
    private String infnr;

    /** 信息记录类别 */
    private String esokz;

    /** 采购组织 */
    private String ekorg;

    /** 工厂 */
    private String werks;

    /** 条件记录号 */
    private String knumh;

    /** 条件步骤号 */
    private String kopos;

    /** 条件有效期至 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date datbi;

    /** 条件有效期起 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date datab;

    /** 公司代码 */
    private String bukrs;

    /** 供应商编号 */
    private String lifnr;

    /** 物料编号 */
    private String matnr;

    /** 条件比率/价格 */
    private BigDecimal kbetr;

    /** 有效价格 */
    private BigDecimal effpr;

    /** 货币码 */
    private String waers;

    /** 删除标记（空=有效记录；非空=已删除） */
    private String delet;

    public String getMandt()
    {
        return mandt;
    }

    public void setMandt(String mandt)
    {
        this.mandt = mandt;
    }

    public String getInfnr()
    {
        return infnr;
    }

    public void setInfnr(String infnr)
    {
        this.infnr = infnr;
    }

    public String getEsokz()
    {
        return esokz;
    }

    public void setEsokz(String esokz)
    {
        this.esokz = esokz;
    }

    public String getEkorg()
    {
        return ekorg;
    }

    public void setEkorg(String ekorg)
    {
        this.ekorg = ekorg;
    }

    public String getWerks()
    {
        return werks;
    }

    public void setWerks(String werks)
    {
        this.werks = werks;
    }

    public String getKnumh()
    {
        return knumh;
    }

    public void setKnumh(String knumh)
    {
        this.knumh = knumh;
    }

    public String getKopos()
    {
        return kopos;
    }

    public void setKopos(String kopos)
    {
        this.kopos = kopos;
    }

    public Date getDatbi()
    {
        return datbi;
    }

    public void setDatbi(Date Datebi)
    {
        this.datbi = Datebi;
    }

    public Date getDatab()
    {
        return datab;
    }

    public void setDatab(Date datab)
    {
        this.datab = datab;
    }

    public String getBukrs()
    {
        return bukrs;
    }

    public void setBukrs(String bukrs)
    {
        this.bukrs = bukrs;
    }

    public String getLifnr()
    {
        return lifnr;
    }

    public void setLifnr(String lifnr)
    {
        this.lifnr = lifnr;
    }

    public String getMatnr()
    {
        return matnr;
    }

    public void setMatnr(String matnr)
    {
        this.matnr = matnr;
    }

    public BigDecimal getKbetr()
    {
        return kbetr;
    }

    public void setKbetr(BigDecimal kbetr)
    {
        this.kbetr = kbetr;
    }

    public BigDecimal getEffpr()
    {
        return effpr;
    }

    public void setEffpr(BigDecimal effpr)
    {
        this.effpr = effpr;
    }

    public String getWaers()
    {
        return waers;
    }

    public void setWaers(String waers)
    {
        this.waers = waers;
    }

    public String getDelet()
    {
        return delet;
    }

    public void setDelet(String delet)
    {
        this.delet = delet;
    }
}
