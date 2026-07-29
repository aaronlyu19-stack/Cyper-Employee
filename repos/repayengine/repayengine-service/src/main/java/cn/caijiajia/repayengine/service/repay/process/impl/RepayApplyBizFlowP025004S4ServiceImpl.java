package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.client.api.BizFlowClient;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizplanexec.service.BizSystemTriggerService;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.constants.Constant;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.repay.task.RepayApplyBizTask;
import cn.caijiajia.repayengine.service.repay.task.RepayNewBizFlowTask;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.builder.ToStringBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

/**
 * 重资产还款异步拉起
 */
@Builder
@Getter
@Setter
@Slf4j
public class RepayApplyBizFlowP025004S4ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private ThreadPoolTaskExecutor repayApplyProcessExecutor;
    @Autowired
    private BizSystemTriggerService bizSystemTriggerService;
    @Autowired
    private ConfigFunctions configFunctions;

    @Override
    public void init() {
        this.currentPid =
                BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P025004S4;
    }

    @Override
    public void destroy() {

    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        //新流程
        RepayNewBizFlowTask repayTask =
                RepayNewBizFlowTask.builder()
                        .bizKey(configFunctions.getBizFlowBizkey(BizFlowConstants.BIZFLOW_HEAVY_V3_0_1_HANDLE))
                        .bizSerial(repayContext.getBizSerial())
                        .repayTaskContext(repayContext)
                        .bizSystemTriggerService(bizSystemTriggerService)
                        .build();
        try {
            repayApplyProcessExecutor.execute(repayTask);
        } catch (CjjServerException e) {
            log.error(ErrorCode.COMMON_TASK_SUBMIT_ERROR.getMsg(),
                    ToStringBuilder.reflectionToString(repayApplyProcessExecutor), ToStringBuilder.reflectionToString(repayContext));
            return createPausedProcessResult(ErrorCode.COMMON_TASK_SUBMIT_ERROR.getMsg());
        }
        return createSuccessProcessResult();
    }
}
