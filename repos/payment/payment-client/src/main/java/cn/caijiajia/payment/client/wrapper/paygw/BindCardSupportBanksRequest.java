package cn.caijiajia.payment.client.wrapper.paygw;

import lombok.Data;

/**
 * 绑卡支持银行列表请求
 * @version 1.0.0
 * @date 2021/11/4
 */
@Data
public class BindCardSupportBanksRequest extends BasePayGwRequest {
    /**
     * 和渠道方交互参数
     */
    private ThirdChannelForm thirdChannelForm;

    @Data
    public static class ThirdChannelForm{
        /**
         * 商户号
         */
        private String merchId;

    }

}
