package cn.caijiajia.repayengineapi.bizflow.process;

import cn.caijiajia.biz.sys.exec.service.PlanBizSystemTriggerService;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.repayengine.common.api.constant.BizFlowConst;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengineapi.bizflow.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengineapi.bizflow.context.RepayFlowContext;
import cn.caijiajia.repayengineapi.service.repay.RepayDealService;
import cn.caijiajia.repayengineapi.service.repo.RepayApplyService;
import cn.caijiajia.repayengineapi.service.task.RepayNewBizFlowTask;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.builder.ToStringBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

/**
 * @description: 启动异步流程
 * @author: wuqingwu
 * @create: 2024/09/14 17:58
 */
@Slf4j
@Component(BizFlowConst.REPAY_APPLY_PROCESS_NODE_PN150010)
public class RepayApplyBizFlowPN150010ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private RepayDealService repayDealService;
    @Autowired
    private PlanBizSystemTriggerService planBizSystemTriggerService;
    @Autowired
    private ThreadPoolTaskExecutor repayApplyProcessExecutor;
    @Autowired
    private RepayApplyService repayApplyService;

    @Override
    public String getName() {
        return BizFlowConst.REPAY_APPLY_PROCESS_NODE_PN150010;
    }


    @Override
    protected ProcessResult process(RepayFlowContext repayContext) {
        try {
            RepayNewBizFlowTask repayTask = RepayNewBizFlowTask.builder()
                    .bizKey(BizFlowConst.REPAY_SUBMIT_BIZFLOW_KEY_V1_HANDLE)
                    .bizSerial(repayContext.getBizSerial())
                    .repayTaskContext(repayContext)
                    .planBizSystemTriggerService(planBizSystemTriggerService)
                    .build();
            repayApplyProcessExecutor.execute(repayTask);
        } catch (CjjServerException e) {
            log.error(ErrorCode.COMMON_TASK_SUBMIT_ERROR.getMsg(),
                    ToStringBuilder.reflectionToString(repayApplyProcessExecutor), ToStringBuilder.reflectionToString(repayContext));
            return createPausedProcessResult(ErrorCode.COMMON_TASK_SUBMIT_ERROR.getMsg());
        }
        repayApplyService.updateStatus(repayContext.getRepayApply().getRepayApplyNo(), RepayStatus.PROCESSING,RepayStatus.PROCESSING.getCaption());
        return createSuccessProcessResult();
    }

    @Override
    protected void dealException(ProcessContext<RepayFlowContext> processContext, RepayFlowContext repayContext) {
        repayDealService.initAbortAndUnlock(repayContext.getRepayApply().getUid(),repayContext.getBizSerial(),repayContext.getMessage());
    }
}
