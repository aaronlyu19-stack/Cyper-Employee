package cn.caijiajia.payment.service.common.egress.constants;

import org.apache.http.util.Args;

/**
 * @author liMingLiang
 * @date 2019/10/28
 */
public class KuaiQianEgressPath {

    private KuaiQianEgressPath() {
    }

    private static String kuaiqian(String merchantId) {
        Args.notBlank(merchantId, "merchantId 不能为空");

        return EgressAliasConstants.KUAIQIAN_MERCH + merchantId;
    }

    public static String userPay(String merchantId) {
        return kuaiqian(merchantId) + "/cnp/purchase";
    }

    public static String userPayResult(String merchantId) {
        return kuaiqian(merchantId) + "/cnp/query_txn";
    }

    public static String contractUserPay(String merchantId) {
        return kuaiqian(merchantId) + "/cnp/purchase";
    }

    public static String contractUserPayResult(String merchantId) {
        return kuaiqian(merchantId) + "/cnp/query_txn";
    }

    public static String contractSign(String merchantId) {
        return kuaiqian(merchantId) + "/cnp/ind_auth";
    }

    public static String contractverify(String merchantId) {
        return kuaiqian(merchantId) + "/cnp/ind_auth_verify";
    }

}
