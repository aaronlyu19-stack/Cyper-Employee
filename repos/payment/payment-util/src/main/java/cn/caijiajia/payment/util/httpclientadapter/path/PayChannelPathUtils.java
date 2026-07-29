package cn.caijiajia.payment.util.httpclientadapter.path;

import cn.caijiajia.payment.common.constant.PayChannelEgressConstants;

/**
 * @author liMingLiang
 * @date 2019-08-15
 */
public class PayChannelPathUtils {

    private static final String PATH_WECHATPAY_ORDER_QUERY = "/pay/orderquery";

    // https://pay.weixin.qq.com/wiki/doc/api/jsapi.php?chapter=9_1
    private static final String PATH_WECHATPAY_CREATE_ORDER = "/pay/unifiedorder";

    private PayChannelPathUtils() {
    }

    public static String fuiouDebitCardValidate() {
        return LitePayGwApi.FUIOUPAY_DEBIT_CERTIFICATION;
    }

    public static String fuiouCreditCardValidate() {
        return LitePayGwApi.FUIOUPAY_CREDIT_CERTIFICATION;
    }

    public static String jdPayMerchPay() {
        return LitePayGwApi.JDPAY_MERCH_PAY;
    }

    public static String jdPayMerchPayQuery() {
        return LitePayGwApi.JDPAY_PAY_RESULT;
    }

    public static String jdPayUserPay() {
        return LitePayGwApi.JDPAY_USER_PAY;
    }

    public static String jdPayUserPayQuery() {
        return LitePayGwApi.JDPAY_PAY_RESULT;
    }

    public static String weChatPayCreateOrder() {
        return PayChannelEgressConstants.WECHAT + PATH_WECHATPAY_CREATE_ORDER;
    }

    public static String weChatPayOrderQuery() {
        return PayChannelEgressConstants.WECHAT + PATH_WECHATPAY_ORDER_QUERY;
    }

}
