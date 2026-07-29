package cn.caijiajia.payment.client.wrapper.paygw;

import lombok.Data;

/**
 * 绑卡签约结果请求
 * @version 1.0.0
 * @date 2021/11/4
 */
@Data
public class BindCardSignResultRequest extends BasePayGwRequest {
    /**
     * 和渠道方交互参数
     */
    private ThirdChannelForm thirdChannelForm;

    @Data
    public static class ThirdChannelForm{

        /**
         * 发卡号code
         */
        private String bankCode;

        /**
         * 交易流水号
         */
        private String thirdPartyMerchSerial;

        /**
         * 商户号
         */
        private String merchId;

    }
}
