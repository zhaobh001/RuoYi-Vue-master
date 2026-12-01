package com.ruoyi.system.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.common.annotation.DataSource;
import com.ruoyi.common.enums.DataSourceType;
import com.ruoyi.system.domain.Zmmt293;
import com.ruoyi.system.mapper.Zmmt293Mapper;
import com.ruoyi.system.service.IZmmt293Service;

/**
 * SAP ZMMT293 远程视图只读 Service 实现
 *
 * @author ruoyi
 */
@Service
public class Zmmt293ServiceImpl implements IZmmt293Service
{
    @Autowired
    private Zmmt293Mapper zmmt293Mapper;

    /**
     * 全量读取当日 ZMMT293（MySQL SLAVE 从库，默认库 dl_wms）
     */
    @DataSource(value = DataSourceType.SLAVE)
    @Override
    public List<Zmmt293> selectZmmt293List(Zmmt293 filter)
    {
        return zmmt293Mapper.selectZmmt293List(filter);
    }
}
