package cn.caijiajia.payment.service.merchpay.impl.process;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.domain.bo.common.ApprovalProcessInfoBo;
import cn.caijiajia.payment.domain.bo.common.PayRouterResultBo;
import cn.caijiajia.payment.domain.bo.common.TransResultBo;
import cn.caijiajia.payment.domain.bo.common.context.MerchPayApplyContext;
import cn.caijiajia.payment.domain.bo.common.context.MerchPayContext;
import cn.caijiajia.payment.service.common.bizflow.annotation.PaymentProcess;
import cn.caijiajia.payment.service.constant.BizFlowConstants;
import cn.caijiajia.payment.service.constant.BizFlowFactConstants;
import cn.caijiajia.payment.service.merchpay.AbstractMerchPayBizFlowService;
import cn.caijiajia.trade.common.bpm.constant.TaskStatusEnum;
import lombok.extern.slf4j.Slf4j;

/**
 * 审批流结果处理
 */
@Slf4j
@PaymentProcess(BizFlowConstants.PROCESS_MERCH_PAY_PROCESS_NODE_400107)
public class MerchPayBizFlow400107ServiceImpl extends AbstractMerchPayBizFlowService {

    @Override
    protected ProcessResult process(MerchPayApplyContext merchPayApplyContext) {
        ApprovalProcessInfoBo approvalProcessInfoBoFullParam = merchPayApplyContext.getApprovalProcessInfoBoFullParam();
        TaskStatusEnum taskStatusEnum = approvalProcessInfoBoFullParam.getTaskStatusEnum();

        if (!ApprovalProcessInfoBo.isFinalStatus(taskStatusEnum.name())) {
            return createPausedProcessResult("审批结果异常");
        }
        return createSuccessProcessResult();
    }

    @Override
    protected void refreshFacts(MerchPayApplyContext merchPayApplyContext, ProcessContext<MerchPayContext> processContext) {
        ApprovalProcessInfoBo approvalProcessInfoBoFullParam = merchPayApplyContext.getApprovalProcessInfoBoFullParam();
        TaskStatusEnum taskStatusEnum = approvalProcessInfoBoFullParam.getTaskStatusEnum();
        if (TaskStatusEnum.STATUS_APPROVED.equals(taskStatusEnum)) {
            // 审批通过
            processContext.addFact(BizFlowFactConstants.APPROVAL_PROCESS_RESULT_CONDITION, BizFlowFactConstants.APPROVAL_PROCESS_RESULT_APPROVED);
        } else if (TaskStatusEnum.STATUS_REJECTED.equals(taskStatusEnum)) {
            // 审批拒绝
            processContext.addFact(BizFlowFactConstants.APPROVAL_PROCESS_RESULT_CONDITION, BizFlowFactConstants.APPROVAL_PROCESS_RESULT_REJECTED);

            // 审批拒绝，构建交易结果
            TransResultBo transResultBo = buildApprovalProcessRejectResult(merchPayApplyContext);
            merchPayApplyContext.setTransResultBoFullParam(transResultBo);
        }
    }

    /**
     * 审批拒绝结果
     *
     * @param merchPayApplyContext
     * @return
     */
    private TransResultBo buildApprovalProcessRejectResult(MerchPayApplyContext merchPayApplyContext) {
        ApprovalProcessInfoBo approvalProcessInfoBoFullParam = merchPayApplyContext.getApprovalProcessInfoBoFullParam();
        TransResultBo transResultBo = new TransResultBo();
        transResultBo.setTransResultStatus(TransResultStatus.FAILED);
        transResultBo.setMessage("审批拒绝，单号：" + approvalProcessInfoBoFullParam.getOrderNo());

        PayRouterResultBo payRouterResultBoFullParam = merchPayApplyContext.getPayRouterResultBoFullParam();
        transResultBo.setLastThirdPartyChannel(payRouterResultBoFullParam.getAvailableChannelList().get(0));
        transResultBo.setLastRealChannel(payRouterResultBoFullParam.getAvailableChannelList().get(0));
        return transResultBo;
    }
}
