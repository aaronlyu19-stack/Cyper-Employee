package cn.caijiajia.payment.service.common.egress.constants;

import org.apache.http.util.Args;

/**
 * @author liMingLiang
 * @date 2019/10/28
 */
public class WeChatEgressPath {

    private WeChatEgressPath() {
    }

    private static String wechat(String merchantId) {
        Args.notBlank(merchantId, "merchantId 不能为空");

        return EgressAliasConstants.WECHAT_MERCH + merchantId;
    }

    public static String refund(String merchantId) {
        return wechat(merchantId) + "/secapi/pay/refund";
    }

    public static String transfer(String merchantId) {
        return wechat(merchantId) + "/mmpaymkttransfers/promotion/transfers";
    }

    public static String transferResult(String merchantId) {
        return wechat(merchantId) + "/mmpaymkttransfers/gettransferinfo";
    }

}
