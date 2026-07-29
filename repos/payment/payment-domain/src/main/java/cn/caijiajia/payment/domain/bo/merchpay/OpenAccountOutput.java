package cn.caijiajia.payment.domain.bo.merchpay;

import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.TransLogInfo;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class OpenAccountOutput {

    /**
     * 交易结果
     */
    private TransResultStatus transResultStatus;

    private ThirdPartyChannel thirdPartyChannel;

    private String thirdPartyMerchSerial;

    private String thirdPartyMerchId;

    private String thirdPartySerial;

    /**
     * TransLogInfo 转换为 MerchPayApplyChannelOutput
     *
     * @param transLogInfo
     */
    public static OpenAccountOutput buildTransLogInfo2This(TransLogInfo transLogInfo) {
        OpenAccountOutput merchPayApplyChannelOutput = new OpenAccountOutput();

        merchPayApplyChannelOutput.setTransResultStatus(transLogInfo.getResult());
        merchPayApplyChannelOutput.setThirdPartyChannel(ThirdPartyChannel.valueOf(transLogInfo.getThirdPartyChannel()));
        merchPayApplyChannelOutput.setThirdPartyMerchSerial(transLogInfo.getMerchSerial());
        merchPayApplyChannelOutput.setThirdPartyMerchId(transLogInfo.getMerchId());
        merchPayApplyChannelOutput.setThirdPartySerial(transLogInfo.getThirdPartySerial());

        return merchPayApplyChannelOutput;
    }

    /**
     * TransLogInfo 转换为 MerchPayApplyChannelOutput
     *
     * @param paymentTransInfo
     */
    public static OpenAccountOutput buildPaymentTransInfo2This(PaymentTransInfo paymentTransInfo) {
        OpenAccountOutput merchPayApplyChannelOutput = new OpenAccountOutput();

        merchPayApplyChannelOutput.setTransResultStatus(TransResultStatus.valueOf(paymentTransInfo.getResult()));
        merchPayApplyChannelOutput.setThirdPartyChannel(ThirdPartyChannel.valueOf(paymentTransInfo.getThirdPartyChannel()));
        merchPayApplyChannelOutput.setThirdPartyMerchSerial(paymentTransInfo.getThirdPartyMerchSerial());
        merchPayApplyChannelOutput.setThirdPartyMerchId(paymentTransInfo.getThirdPartyMerchId());
        merchPayApplyChannelOutput.setThirdPartySerial(paymentTransInfo.getThirdPartySerial());

        return merchPayApplyChannelOutput;
    }

}
