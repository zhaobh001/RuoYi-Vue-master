package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.Zmmt293;

/**
 * SAP ZMMT293 远程视图只读 Service（SLAVE 数据源）
 *
 * @author ruoyi
 */
public interface IZmmt293Service
{
    /**
     * 全量读取当日 ZMMT293，可按业务范围过滤
     */
    public List<Zmmt293> selectZmmt293List(Zmmt293 filter);
}
