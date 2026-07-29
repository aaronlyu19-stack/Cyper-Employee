package cn.caijiajia.payment.client.wrapper.paygw;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 代付查询账户余额
 */
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class MerchPayQueryAccountBalanceGwRequest extends BasePayGwRequest {
    /**
     * 请求第三方渠道参数
     */
    private MerchPayQueryAccountBalanceGwRequest.ThirdChannelForm thirdChannelForm;

    /**
     * 和第三方渠道交互参数
     */
    @Setter
    @Getter
    public static class ThirdChannelForm {

        /**
         * 付款人信息
         */
        private PayPayInfo payPayInfo;

        /**
         * 商户号信息
         */
        private MerchInfo merchInfo;

    }

    /**
     * 付款人信息
     */
    @Setter
    @Getter
    public static class PayPayInfo {

        /**
         * 付款账号
         */
        private String payAccountNo;

        /**
         * 付款银行编码
         */
        private String payBankNoCode;

    }

    /**
     * 商户信息
     */
    @Setter
    @Getter
    public static class MerchInfo {

        /**
         * 商户号
         */
        private String merchId;

        /**
         * 商户个性化配置信息
         */
        private String merchIdInfoJson;

        /**
         * 扩展信息
         */
        private String extend;

    }

}
