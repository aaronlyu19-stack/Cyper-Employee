package cn.caijiajia.payment.client.wrapper.paygw;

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
public class GetContractInfoGwRequest extends BasePayGwRequest {
    /**
     * 请求第三方渠道参数
     */
    private GetContractInfoGwRequest.ThirdChannelForm thirdChannelForm;

    /**
     * 和第三方渠道交互参数
     */
    @Setter
    @Getter
    public static class ThirdChannelForm {

        /**
         * 商户号信息
         */
        private MerchInfo merchInfo;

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
