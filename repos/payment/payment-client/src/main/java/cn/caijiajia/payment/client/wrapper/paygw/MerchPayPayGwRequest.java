package cn.caijiajia.payment.client.wrapper.paygw;

import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 代付申请
 *
 * @date 2021-10-31 15:14
 */
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class MerchPayPayGwRequest extends BasePayGwRequest {
    /**
     * 请求第三方渠道参数
     */
    private MerchPayPayGwRequest.ThirdChannelForm thirdChannelForm;

    /**
     * 和第三方渠道交互参数
     */
    @Setter
    @Getter
    public static class ThirdChannelForm {

        /**
         * 金额:分
         */
        private long amount;

        /**
         * 交易流水号
         */
        private String thirdPartyMerchSerial;

        /**
         * 支付渠道
         */
        private ThirdPartyChannel thirdPartyChannel;

        /**
         * 商户号
         */
        private String thirdPartyMerchId;

        /**
         * 代付交易结果回调地址
         */
        private String notifyUrl;

        /**
         * 代付交易结果回调方式
         */
        private String notifyMethod;

        /**
         * 收款方账户信息------------------------------------------------begin
         */
        /**
         * 收款方账户名
         */
        private String payeeBankUserName;

        /**
         * 收款方账号
         */
        private String payeeBankNo;

        /**
         * 收款方账号银行名称 - 渠道方银行code
         * todo 不同的渠道要求不一样，需要转换为渠道要求的银行名称
         */
        private String payeeBankName;

        /**
         * 收款方账号银行code - 渠道方银行code
         * todo 不同的渠道要求不一样，需要转换为渠道要求的银行名称
         */
        private String payeeBankCode;

        /**
         * 收款银行名称 - 数禾体系银行名称
         */
        private String bankName;

        /**
         * 收款账户银行备注，该备注会上送至对应收款行展示
         */
        private String payeeBankRemark;
        /**
         * 收款方账户信息------------------------------------------------end
         */


        /**
         * 付款方账户信息------------------------------------------------begin
         */
        /**
         * 付款银行账号
         */
        private String payorBankNo;

        /**
         * 代扣银行编码
         */
        private String payorBankNoCode;
        /**
         * 付款方账户信息------------------------------------------------end
         */
    }
}
