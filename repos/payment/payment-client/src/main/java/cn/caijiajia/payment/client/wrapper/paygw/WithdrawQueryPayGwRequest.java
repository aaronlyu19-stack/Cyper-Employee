package cn.caijiajia.payment.client.wrapper.paygw;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 提现结果查询
 */
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class WithdrawQueryPayGwRequest extends BasePayGwRequest {
    /**
     * 请求第三方渠道参数
     */
    private WithdrawQueryPayGwRequest.ThirdChannelForm thirdChannelForm;

    /**
     * 和第三方渠道交互参数
     */
    @Setter
    @Getter
    public static class ThirdChannelForm {

        /**
         * 申请流水号
         */
        private String thirdPartyMerchSerial;


        /**
         * 商户号信息
         */
        private MerchInfo merchInfo;

        /**
         * 原始请求流水号
         */
        private String origMerchSerial;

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

    }
}
