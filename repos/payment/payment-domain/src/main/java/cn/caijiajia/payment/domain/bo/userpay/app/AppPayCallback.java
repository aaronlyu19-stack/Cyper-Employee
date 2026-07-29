package cn.caijiajia.payment.domain.bo.userpay.app;

import lombok.Data;

/**
 * Created by roderickWang on 3/8/17.
 */
@Data
public class AppPayCallback {

    private String bizSerial;
    private String transResult;
    private PayPassBack payPassBack;

    /**
     * 支付交易流水号
     */
    private String transSerial;

    @Data
    public static class PayPassBack {
        private String bizCode;
        private String uid;
        private String stagePlanList;
        private Integer amount;
        private String lockSerial;
        private String appPayChannel;
        /**
         * WeChat：1432244702商户号规则－WeChatPay;其它商户号规则－WeChatPay_商户号.
         */
        private String subAppPayChannel;
    }
}
