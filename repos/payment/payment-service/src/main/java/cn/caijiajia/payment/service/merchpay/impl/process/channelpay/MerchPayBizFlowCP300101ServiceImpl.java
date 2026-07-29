package cn.caijiajia.payment.service.merchpay.impl.process.channelpay;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.domain.bo.common.ChannelInfoBo;
import cn.caijiajia.payment.domain.bo.common.context.MerchPayApplyContext;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayResultQueryInput;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayResultQueryOutput;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayTransInfo;
import cn.caijiajia.payment.service.common.bizflow.annotation.PaymentProcess;
import cn.caijiajia.payment.service.constant.BizFlowConstants;
import cn.caijiajia.payment.service.merchpay.AbstractMerchPayBizFlowService;
import cn.caijiajia.payment.service.merchpay.IMerchPayService;
import cn.caijiajia.payment.util.PayUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 渠道代付-代付结果查询
 */
@Slf4j
@PaymentProcess(BizFlowConstants.PROCESS_MERCH_PAY_CHANNEL_PAY_PROCESS_NODE_300101)
public class MerchPayBizFlowCP300101ServiceImpl extends AbstractMerchPayBizFlowService {

    @Autowired
    private IMerchPayService merchPayService;

    @Override
    protected ProcessResult process(MerchPayApplyContext merchPayApplyContext) {

        MerchPayResultQueryInput merchPayResultQueryInput = buildResultQueryReq(merchPayApplyContext);
        MerchPayResultQueryOutput merchPayResultQueryOutput = merchPayService.resultQuery(merchPayResultQueryInput);

        TransResultStatus transResultStatusEnum = merchPayResultQueryOutput.getTransResultStatusEnum();
        if (!PayUtils.isFinalStatus(transResultStatusEnum)) {
            return createPausedProcessResult("结果待查询");
        }

        return createSuccessProcessResult();
    }

    private MerchPayResultQueryInput buildResultQueryReq(MerchPayApplyContext merchPayApplyContext) {

        MerchPayResultQueryInput merchPayResultQueryInput = new MerchPayResultQueryInput();
        MerchPayTransInfo merchPayTransInfo = merchPayApplyContext.getMerchPayTransInfo();
        merchPayResultQueryInput.setBizSerial(merchPayTransInfo.getBizSerial());
        merchPayResultQueryInput.setMerchPayWayEnum(merchPayTransInfo.getMerchPayWayEnumFullParam());
        ChannelInfoBo channelInfoBoFullParam = merchPayApplyContext.getChannelInfoBoFullParam();
        merchPayResultQueryInput.setThirdPartyChannel(channelInfoBoFullParam.getThirdPartyChannelFullParam());
        merchPayResultQueryInput.setPayToolEnum(merchPayTransInfo.getPayToolEnum());
        merchPayResultQueryInput.setUserPayMerchSerial(merchPayTransInfo.getUserPayMerchSerial());
        merchPayResultQueryInput.setEntityTypeEnum(merchPayTransInfo.getEntityTypeEnum());

        return merchPayResultQueryInput;
    }
}
