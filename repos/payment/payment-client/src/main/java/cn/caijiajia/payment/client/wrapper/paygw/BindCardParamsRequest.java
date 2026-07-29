package cn.caijiajia.payment.client.wrapper.paygw;

import lombok.Data;

/**
 * 获取绑卡交易申请参数请求
 * @version 1.0.0
 * @date 2021/11/4
 */
@Data
public class BindCardParamsRequest extends BasePayGwRequest {
    /**
     * 和渠道方交互参数
     */
    private ThirdChannelForm thirdChannelForm;

    @Data
    public static class ThirdChannelForm{

        /**
         * 用户姓名
         */
        private String userName;

        /**
         * 证件类型
         */
        private String certificateType;

        /**
         * 证件号码
         */
        private String certificateNo;

        /**
         * 手机号
         */
        private String mobile;

        /**
         * 发卡号code
         */
        private String bankCode;

        /**
         * 卡类型
         */
        private String cardType;

        /**
         * 签约成功，渠道方回调地址
         */
        private String returnUrl;

        /**
         * 签约成功，页面从银行调回的地址
         */
        private String pageUrl;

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
