package cn.caijiajia.payment.client.wrapper.paygw;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 提现申请
 */
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class WithdrawApplyPayGwRequest extends BasePayGwRequest {
    /**
     * 请求第三方渠道参数
     */
    private WithdrawApplyPayGwRequest.ThirdChannelForm thirdChannelForm;

    /**
     * 和第三方渠道交互参数
     */
    @Setter
    @Getter
    public static class ThirdChannelForm {

        /**
         * 代付交易信息
         */
        private PayTransInfo payTransInfo;

        /**
         * 商户号信息
         */
        private MerchInfo merchInfo;

        /**
         * 收款方信息
         */
        private PayPayeeInfo payPayeeInfo;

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

        //======================以下苏商新增==============
        /**
         * 渠道账户号
         */
        private String channelAccountNo;

        /**
         * 渠道会员号
         */
        private String channelMemberNo;
    }

    /**
     * 代付交易信息
     */
    @Setter
    @Getter
    public static class PayTransInfo {

        private Long amount;

        /**
         * 代付交易流水号
         */
        private String thirdPartyMerchSerial;
    }

    /**
     * 收款人信息
     */
    @Setter
    @Getter
    public static class PayPayeeInfo {

        /**
         * 收款人卡号
         */
        private String payeeCardNo;

        //======================以下苏商新增==============
        /**
         * 收款卡号账户名称
         */
        private String payeeCardName;

        /**
         * 开户行名称
         */
        private String payeeBankName;

        /**
         * 开户行行号
         */
        private String bankBranchCode;
    }
}
