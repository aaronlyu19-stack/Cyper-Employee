package cn.caijiajia.repayengine.service.repay.task;

import cn.caijiajia.bizplanexec.bo.SystemPlanExecBo;
import cn.caijiajia.bizplanexec.service.BizSystemTriggerService;
import cn.caijiajia.repayengine.domain.context.RepayContext;
import com.google.common.collect.Maps;
import lombok.Builder;

/**
 * @description:  bizflow 1.5新版本启动任务
 * @author: wuqingwu
 * @create: 2023/04/23 18:18
 */
@Builder
public class RepayNewBizFlowTask implements Runnable{
    /**
     * 流程key
     */
    private String bizKey;
    /**
     * 流程流水号
     */
    private String bizSerial;
    /**
     * 参数对象
     */
    private RepayContext repayTaskContext;
    /**
     * 启动bean
     */
    private BizSystemTriggerService bizSystemTriggerService;

    @Override
    public void run() {
        bizSystemTriggerService.dealSystemPlanV2(SystemPlanExecBo.builder().bizKey(bizKey).bizSerial(bizSerial).facts(Maps.newHashMap()).build(),() -> {
            return repayTaskContext;
        });
    }
}
