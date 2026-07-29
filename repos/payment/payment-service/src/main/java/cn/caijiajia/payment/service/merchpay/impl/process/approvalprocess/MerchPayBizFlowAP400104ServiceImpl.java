package cn.caijiajia.payment.service.merchpay.impl.process.approvalprocess;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.domain.bo.common.context.MerchPayApplyContext;
import cn.caijiajia.payment.service.common.bizflow.annotation.PaymentProcess;
import cn.caijiajia.payment.service.constant.BizFlowConstants;
import cn.caijiajia.payment.service.merchpay.AbstractMerchPayBizFlowService;
import lombok.extern.slf4j.Slf4j;

/**
 * 审批结果后置处理
 */
@Slf4j
@PaymentProcess(BizFlowConstants.PROCESS_APPROVAL_PROCESS_NODE_400104)
public class MerchPayBizFlowAP400104ServiceImpl extends AbstractMerchPayBizFlowService {

    @Override
    protected ProcessResult process(MerchPayApplyContext merchPayApplyContext) {
        return createSuccessProcessResult();
    }
}
