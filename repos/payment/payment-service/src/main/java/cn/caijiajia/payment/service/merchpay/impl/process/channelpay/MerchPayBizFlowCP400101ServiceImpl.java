package cn.caijiajia.payment.service.merchpay.impl.process.channelpay;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.common.enums.MerchPayRealChannelStepEnum;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.ChannelInfoBo;
import cn.caijiajia.payment.domain.bo.common.PayRouterResultBo;
import cn.caijiajia.payment.domain.bo.common.context.MerchPayApplyContext;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayRateLimitInput;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayTransInfo;
import cn.caijiajia.payment.service.common.bizflow.annotation.PaymentProcess;
import cn.caijiajia.payment.service.constant.BizFlowConstants;
import cn.caijiajia.payment.service.merchpay.AbstractMerchPayBizFlowService;
import cn.caijiajia.payment.service.merchpay.IMerchPayService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 渠道代付-渠道限流
 */
@Slf4j
@PaymentProcess(BizFlowConstants.PROCESS_MERCH_PAY_CHANNEL_PAY_PROCESS_NODE_400101)
public class MerchPayBizFlowCP400101ServiceImpl extends AbstractMerchPayBizFlowService {

    @Autowired
    private IMerchPayService merchPayService;

    @Override
    protected ProcessResult process(MerchPayApplyContext merchPayApplyContext) {

        MerchPayTransInfo merchPayTransInfo = merchPayApplyContext.getMerchPayTransInfo();
        ChannelInfoBo channelInfoBoFullParam = merchPayApplyContext.getChannelInfoBoFullParam();
        PayRouterResultBo payRouterResultBoFullParam = merchPayApplyContext.getPayRouterResultBoFullParam();
        ThirdPartyChannel thirdPartyChannelFullParam = channelInfoBoFullParam.getThirdPartyChannelFullParam();
        MerchPayRateLimitInput merchPayRateLimitInput = MerchPayRateLimitInput.builder()
                .bizCode(merchPayTransInfo.getBizCode())
                .merchPayRealChannelStepEnum(MerchPayRealChannelStepEnum.APPLY)
                .thirdPartyChannel(thirdPartyChannelFullParam)
                .merchPayWay(payRouterResultBoFullParam.getMerchPayWay())
                .build();

        boolean rateLimit = merchPayService.rateLimitChannelInvoke(merchPayRateLimitInput);

        if (rateLimit) {
            // 限流
            return createPausedProcessResult("限流");
        }
        return createSuccessProcessResult();
    }
}
