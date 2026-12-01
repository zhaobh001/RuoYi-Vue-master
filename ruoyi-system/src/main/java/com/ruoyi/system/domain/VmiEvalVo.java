package com.ruoyi.system.domain;

import java.math.BigDecimal;

/**
 * VMI 待重评库存 Vo
 * 仅承载从库存侧一次性查出的 VMI 子库库存（werks/matnr/库存主键/数量/当前锁定），
 * 是否有价值、是否需要跳变均由 Service 在内存中依据本批快照计算，SQL 不做判定。
 *
 * @author ruoyi
 */
public class VmiEvalVo
{
    /** 工厂（storeroom.belongfactory） */
    private String werks;

    /** 物料编号（pm_material.matcode） */
    private String matnr;

    /** 本地库存明细主键（REPERTORY.REPERTORYID） */
    private Long repertoryid;

    /** 库存数量 */
    private BigDecimal repqty;

    /** 当前锁定位（REPERTORY.ISLOCKED） */
    private String islocked;

    /**
     * 供应商编码（PARTNER.PARNO）：取 erp_storeroom “-” 前的 V 编码（如 V176-8183 -> V176），
     * 关联 PARTNER.data1 得到 PARNO，用于与 ZMMT293.LIFNR 比对
     */
    private String lifnr;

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

    public Long getRepertoryid()
    {
        return repertoryid;
    }

    public void setRepertoryid(Long repertoryid)
    {
        this.repertoryid = repertoryid;
    }

    public BigDecimal getRepqty()
    {
        return repqty;
    }

    public void setRepqty(BigDecimal repqty)
    {
        this.repqty = repqty;
    }

    public String getIslocked()
    {
        return islocked;
    }

    public void setIslocked(String islocked)
    {
        this.islocked = islocked;
    }

    public String getLifnr()
    {
        return lifnr;
    }

    public void setLifnr(String lifnr)
    {
        this.lifnr = lifnr;
    }
}
