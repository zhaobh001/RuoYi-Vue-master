package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.Zmmt293;

/**
 * SAP ZMMT293 无价值物料报表视图 Mapper（MySQL SLAVE 数据源，只读）
 *
 * @author ruoyi
 */
public interface Zmmt293Mapper
{
    /**
     * 全量查询 ZMMT293 视图，可按业务范围过滤
     */
    public List<Zmmt293> selectZmmt293List(Zmmt293 filter);
}
