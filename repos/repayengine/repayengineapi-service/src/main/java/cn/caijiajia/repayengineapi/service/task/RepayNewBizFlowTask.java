package cn.caijiajia.repayengineapi.service.task;

import cn.caijiajia.biz.sys.exec.service.PlanBizSystemTriggerService;
import cn.caijiajia.bizplanexec.bo.SystemPlanExecBo;
import cn.caijiajia.repayengineapi.bizflow.context.RepayFlowContext;
import com.google.common.collect.Maps;
import lombok.Builder;

/**
 * bizflow异步启动
 * @description: bizflow异步启动
 * @author: wuqingwu
 * @create: 2024/10/15 17:34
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
    private RepayFlowContext repayTaskContext;
    /**
     * 启动bean
     */
    private PlanBizSystemTriggerService planBizSystemTriggerService;

    /**
     * 任务处理
     */
    @Override
    public void run() {
        planBizSystemTriggerService.dealSystemPlanV2(SystemPlanExecBo.builder().bizKey(bizKey).bizSerial(bizSerial).facts(Maps.newHashMap()).build(),() -> {
            return repayTaskContext;
        });
    }
}
