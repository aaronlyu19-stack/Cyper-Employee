package cn.caijiajia.payment.service.merchpay.impl.process.channelrouter;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.domain.bo.common.context.MerchPayApplyContext;
import cn.caijiajia.payment.service.common.bizflow.annotation.PaymentProcess;
import cn.caijiajia.payment.service.constant.BizFlowConstants;
import cn.caijiajia.payment.service.merchpay.AbstractMerchPayBizFlowService;
import lombok.extern.slf4j.Slf4j;

/**
 * 渠道路由-渠道筛选规则
 */
@Slf4j
@PaymentProcess(BizFlowConstants.PROCESS_MERCH_PAY_CHANNEL_ROUTER_PROCESS_NODE_400104)
public class MerchPayBizFlowCR400104ServiceImpl extends AbstractMerchPayBizFlowService {

    @Override
    protected ProcessResult process(MerchPayApplyContext merchPayApplyContext) {
        return createSuccessProcessResult();
    }
}
