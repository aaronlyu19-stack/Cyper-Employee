package cn.caijiajia.repayengineapi.bizflow.process;

import cn.caijiajia.biz.sys.exec.service.PlanBizSystemTriggerService;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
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
 * PN150110 - 启动异步流程节点
 * 【小贷无担保迁移改造】新增流程节点
 * 无担保场景下的异步流程启动：
 * 1. 构建异步处理任务，指定异步流程key为REPAY_BIZFLOW_SYN_DEDUCT_V1_HANDLE
 * 2. 提交任务到线程池异步执行
 * 3. 更新还款申请状态为PROCESSING
 *
 * @author: wqw
 * @date: 2025/12/17 17:20
 */
@Slf4j
@Component(BizFlowConst.REPAY_APPLY_PROCESS_NODE_PN150110)
public class RepayApplyBizFlowPN150110ServiceImpl extends AbstractRepayBizFlowServiceImpl {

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
        return BizFlowConst.REPAY_APPLY_PROCESS_NODE_PN150110;
    }


    @Override
    protected ProcessResult process(RepayFlowContext repayContext) {
        try {
            // 构建异步流程任务，使用无担保场景的异步流程key
            RepayNewBizFlowTask repayTask = RepayNewBizFlowTask.builder()
                    .bizKey(BizFlowConst.REPAY_BIZFLOW_SYN_DEDUCT_V1_HANDLE)
                    .bizSerial(repayContext.getBizSerial())
                    .repayTaskContext(repayContext)
                    .planBizSystemTriggerService(planBizSystemTriggerService)
                    .build();
            // 提交任务到线程池异步执行
            repayApplyProcessExecutor.execute(repayTask);
        } catch (Exception e) {
            log.error(ErrorCode.COMMON_TASK_SUBMIT_ERROR.getMsg(),
                    ToStringBuilder.reflectionToString(repayApplyProcessExecutor), ToStringBuilder.reflectionToString(repayContext));
            return createPausedProcessResult(ErrorCode.COMMON_TASK_SUBMIT_ERROR.getMsg());
        }
        // 更新还款申请状态为处理中
        repayApplyService.updateStatus(repayContext.getRepayApply().getRepayApplyNo(), RepayStatus.PROCESSING,RepayStatus.PROCESSING.getCaption());
        return createSuccessProcessResult();
    }

    @Override
    protected void dealException(ProcessContext<RepayFlowContext> processContext, RepayFlowContext repayContext) {
        repayDealService.initAbortAndUnlock(repayContext.getRepayApply().getUid(),repayContext.getBizSerial(),repayContext.getMessage());
    }
}
