package cn.caijiajia.payment.domain.bo.merchpay;

import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.TransLogInfo;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class MerchPayApplyChannelOutput {

    /**
     * 交易结果
     */
    private TransResultStatus transResultStatus;

    private ThirdPartyChannel thirdPartyChannel;

    private String thirdPartyMerchSerial;

    private String thirdPartyMerchId;

    private String thirdPartySerial;

    private Integer thirdPartyCode;

    private String thirdPartyMessage;

    /**
     * TransLogInfo 转换为 MerchPayApplyChannelOutput
     *
     * @param transLogInfo
     */
    public static MerchPayApplyChannelOutput buildTransLogInfo2This(TransLogInfo transLogInfo) {
        MerchPayApplyChannelOutput merchPayApplyChannelOutput = new MerchPayApplyChannelOutput();

        merchPayApplyChannelOutput.setTransResultStatus(transLogInfo.getResult());
        merchPayApplyChannelOutput.setThirdPartyChannel(ThirdPartyChannel.valueOf(transLogInfo.getThirdPartyChannel()));
        merchPayApplyChannelOutput.setThirdPartyMerchSerial(transLogInfo.getMerchSerial());
        merchPayApplyChannelOutput.setThirdPartyMerchId(transLogInfo.getMerchId());
        merchPayApplyChannelOutput.setThirdPartySerial(transLogInfo.getThirdPartySerial());
        merchPayApplyChannelOutput.setThirdPartyCode(transLogInfo.getCode());
        merchPayApplyChannelOutput.setThirdPartyMessage(transLogInfo.getMessage());

        return merchPayApplyChannelOutput;
    }

}
