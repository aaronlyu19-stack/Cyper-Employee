package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizplanexec.service.BizSystemTriggerService;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repay.task.RepayNewBizFlowTask;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.builder.ToStringBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

/**
 * @description: 启动异步流程
 */

@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH161010V1)
public class RepayApplyBizFlowPH161010V1ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private ThreadPoolTaskExecutor repayApplyProcessExecutor;
    @Autowired
    private BizSystemTriggerService bizSystemTriggerService;

    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }

    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH161010V1;
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        try {
            RepayNewBizFlowTask repayTask = RepayNewBizFlowTask.builder()
                    .bizKey(BizFlowConstants.BIZFLOW_BIZ_KEY_HEAVY_V4_0_1_HANDLE)
                    .bizSerial(repayContext.getBizSerial())
                    .repayTaskContext(repayContext)
                    .bizSystemTriggerService(bizSystemTriggerService)
                    .build();
            repayApplyProcessExecutor.execute(repayTask);
        } catch (CjjServerException e) {
            log.error(ErrorCode.COMMON_TASK_SUBMIT_ERROR.getMsg(),
                    ToStringBuilder.reflectionToString(repayApplyProcessExecutor), ToStringBuilder.reflectionToString(repayContext));
            return createPausedProcessResult(ErrorCode.COMMON_TASK_SUBMIT_ERROR.getMsg());
        }
        return createSuccessProcessResult();
    }
}
