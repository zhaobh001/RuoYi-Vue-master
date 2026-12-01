package com.ruoyi.quartz.task;

import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.web.controller.system.WmsVmiController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

/**
 * WMS 限制到期 VMI 物料出库 —— ZMMT293 同步定时任务
 *
 * 在「系统监控 → 定时任务」中新增任务，调用目标字符串：
 *     wmsVmiTask.ryNoParams()
 *
 * 同步成功后仅针对 VMI 子库库存（repertory.erp_storeroom 以 VMI 开头、repqty&gt;0）
 * 自动重评锁定状态：无有效 ZMMT293 记录（含不在 ZMMT293）->加锁，恢复有价值->自动解锁。
 *
 * @author ruoyi
 */
@Component("wmsVmiTask")
public class wmsVmiTask
{
    @Autowired
    private ApplicationContext applicationContext;

    public void ryMultipleParams(String s, Boolean b, Long l, Double d, Integer i)
    {
        System.out.println(StringUtils.format("执行多参方法： 字符串类型{}，布尔类型{}，长整型{}，浮点型{}，整形{}", s, b, l, d, i));
    }

    public void ryParams(String params)
    {
        System.out.println("执行有参方法：" + params);
    }

    public void ryNoParams()
    {
        WmsVmiController bean1 = applicationContext.getBean(WmsVmiController.class);
        bean1.vmiSync();
    }
}
