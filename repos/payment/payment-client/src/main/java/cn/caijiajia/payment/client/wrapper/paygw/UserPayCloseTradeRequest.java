package cn.caijiajia.payment.client.wrapper.paygw;

import cn.caijiajia.payment.common.constant.BizTypeEnumV2;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import lombok.Getter;
import lombok.Setter;

/**
 * 代扣关单请求
 *
 * @date 2021-09-30 11:06
 */
@Setter
@Getter
public class UserPayCloseTradeRequest extends BasePayGwRequest {

    /**
     * 和渠道方交互参数
     */
    private ThirdChannelForm thirdChannelForm;

    @Getter
    @Setter
    public static class ThirdChannelForm {

        /**
         * payment 生成，申请时传给外部的交易流水号
         */
        private String originMerchSerial;

        /**
         * 商户号
         */
        private String merchId;

        /**
         * 使用渠道：支付宝
         */
        private String thirdPartyAppId;

    }

    /**
     * 构建关单请求参数
     *
     * @param thirdPartyChannel
     * @param thirdChannelForm
     */
    public static UserPayCloseTradeRequest buildCloseTradeReuqest(ThirdPartyChannel thirdPartyChannel, UserPayCloseTradeRequest.ThirdChannelForm thirdChannelForm) {
        UserPayCloseTradeRequest userPayCloseTradeRequest = new UserPayCloseTradeRequest();

        userPayCloseTradeRequest.setBizTypeEnumV2(BizTypeEnumV2.CLOSE_WITHHOLD_TRADE);
        userPayCloseTradeRequest.setThirdPartyChannel(thirdPartyChannel);
        userPayCloseTradeRequest.setThirdChannelForm(thirdChannelForm);

        return userPayCloseTradeRequest;
    }
}
