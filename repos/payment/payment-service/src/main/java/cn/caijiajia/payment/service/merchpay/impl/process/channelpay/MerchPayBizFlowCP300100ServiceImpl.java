package cn.caijiajia.payment.service.merchpay.impl.process.channelpay;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.domain.bo.common.ChannelInfoBo;
import cn.caijiajia.payment.domain.bo.common.PayRouterResultBo;
import cn.caijiajia.payment.domain.bo.common.context.MerchPayApplyContext;
import cn.caijiajia.payment.domain.bo.common.proxy.DynamicViewTrackingCommonInput;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayApplyChannelInput;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayPayInfo;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayPayeeInfo;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayTransInfo;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayUserInfo;
import cn.caijiajia.payment.service.common.bizflow.annotation.PaymentProcess;
import cn.caijiajia.payment.service.common.proxy.DynamicViewTrackingProxy;
import cn.caijiajia.payment.service.constant.BizFlowConstants;
import cn.caijiajia.payment.service.merchpay.AbstractMerchPayBizFlowService;
import cn.caijiajia.payment.service.merchpay.IMerchPayService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 渠道代付-代付申请
 */
@Slf4j
@PaymentProcess(BizFlowConstants.PROCESS_MERCH_PAY_CHANNEL_PAY_PROCESS_NODE_300100)
public class MerchPayBizFlowCP300100ServiceImpl extends AbstractMerchPayBizFlowService {

    @Autowired
    private IMerchPayService merchPayService;

    @Autowired
    private DynamicViewTrackingProxy dynamicViewTrackingProxy;

    @Override
    protected ProcessResult process(MerchPayApplyContext merchPayApplyContext) {

        MerchPayUserInfo merchPayUserInfo = merchPayApplyContext.getMerchPayUserInfo();
        MerchPayTransInfo merchPayTransInfo = merchPayApplyContext.getMerchPayTransInfo();
        ChannelInfoBo channelInfoBoFullParam = merchPayApplyContext.getChannelInfoBoFullParam();
        MerchPayPayeeInfo merchPayPayeeInfo = merchPayApplyContext.getMerchPayPayeeInfo();
        MerchPayPayInfo merchPayPayInfo = merchPayApplyContext.getMerchPayPayInfo();
        PayRouterResultBo payRouterResultBoFullParam = merchPayApplyContext.getPayRouterResultBoFullParam();

        String busMod = payRouterResultBoFullParam.getBusMod();
        if (!StringUtils.isBlank(busMod)) {
            merchPayTransInfo.setBusModFullParam(busMod);
        }
        if (!StringUtils.isBlank(merchPayTransInfo.getLoanLifeToken())) {
            // 动态视图埋点-代付执行前
            DynamicViewTrackingCommonInput dynamicViewTrackingCommonInput = DynamicViewTrackingCommonInput.builder()
                    .tranceId(merchPayTransInfo.getLoanLifeToken())
                    .uid(merchPayUserInfo.getUid())
                    .build();
            dynamicViewTrackingProxy.merchPayApply(dynamicViewTrackingCommonInput);
        }

        // 代付申请请求参数
        MerchPayApplyChannelInput merchPayApplyChannelInput = new MerchPayApplyChannelInput();
        merchPayApplyChannelInput.setMerchPayUserInfo(merchPayUserInfo);
        merchPayApplyChannelInput.setMerchPayTransInfo(merchPayTransInfo);
        merchPayApplyChannelInput.setChannelInfoBo(channelInfoBoFullParam);
        merchPayApplyChannelInput.setMerchPayPayeeInfo(merchPayPayeeInfo);
        merchPayApplyChannelInput.setMerchPayPayInfo(merchPayPayInfo);
        merchPayApplyChannelInput.setPayRouterResultBo(payRouterResultBoFullParam);

        merchPayService.applyChannel(merchPayApplyChannelInput);

        return createSuccessProcessResult();
    }


}
