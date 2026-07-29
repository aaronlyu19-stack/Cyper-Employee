package cn.caijiajia.payment.client.wrapper.paygw;

import cn.caijiajia.payment.common.constant.PayToolEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

/**
 * 代付申请
 *
 * @date 2021-10-31 15:14
 */
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class MerchPayQueryPayGwRequest extends BasePayGwRequest {
    /**
     * 请求第三方渠道参数
     */
    private MerchPayQueryPayGwRequest.ThirdChannelForm thirdChannelForm;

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
         * 商户号
         */
        private String thirdPartyMerchId;

        /**
         * 交易创建时间
         */
        private Date createdAt;

        /**
         * 渠道个性化配置信息
         */
        private JSONObject individualizationParamJson;

        /**
         * 商户号信息
         */
        private MerchInfo merchInfo;

        /**
         * 支付工具
         */
        private PayToolEnum payToolEnum;

        /**
         * 正向交易流水号，退款场景会使用
         */
        private String userPayMerchSerial;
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
