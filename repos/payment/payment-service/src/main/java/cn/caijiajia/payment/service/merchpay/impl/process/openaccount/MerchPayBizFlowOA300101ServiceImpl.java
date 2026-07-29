package cn.caijiajia.payment.service.merchpay.impl.process.openaccount;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.domain.bo.common.context.MerchPayApplyContext;
import cn.caijiajia.payment.service.common.bizflow.annotation.PaymentProcess;
import cn.caijiajia.payment.service.constant.BizFlowConstants;
import cn.caijiajia.payment.service.merchpay.AbstractMerchPayBizFlowService;
import lombok.extern.slf4j.Slf4j;

/**
 * 300101-代付开户结果查询
 */
@Slf4j
@PaymentProcess(BizFlowConstants.PROCESS_MERCH_PAY_OPEN_ACCOUNT_PROCESS_NODE_300101)
public class MerchPayBizFlowOA300101ServiceImpl extends AbstractMerchPayBizFlowService {

    @Override
    protected ProcessResult process(MerchPayApplyContext merchPayApplyContext) {
        return createSuccessProcessResult();
    }
}
