package com.ruoyi.web.controller.system;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.system.domain.VmiSyncLog;
import com.ruoyi.system.service.IVmiService;

/**
 * WMS 限制到期 VMI 物料出库 —— ZMMT293 同步入口
 * 供定时任务 wmsVmiTask.ryNoParams() 通过 ApplicationContext 调用，
 * 同时也可作为手动触发的 HTTP 接口：/system/vmi/vmiSync
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/system/vmi")
public class WmsVmiController
{
    @Autowired
    private IVmiService vmiService;

    /**
     * 执行一次 SAP ZMMT293 全量同步与 VMI 子库库存锁定状态重评
     */
    @RequestMapping("/vmiSync")
    public AjaxResult vmiSync()
    {
        /*VmiSyncLog log = vmiService.sync();
        return AjaxResult.success("VMI同步完成", log);*/
        return null;
    }
}
