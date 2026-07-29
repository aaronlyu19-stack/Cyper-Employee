package cn.caijiajia.payment.innercommon.httpclientadapter.path;

/**
 * @author liMingLiang
 * @date 2019-08-15
 */
public class PayChannelPathUtils {

    private PayChannelPathUtils() {
    }

    public static String chinaCardValidate() {
        return LitePayGwApi.CHINAPAY_CARD_CERTIFICATION;
//
//        if (LitePayUtils.isProduction(env)) {
//            return PayChannelEgressConstants.CHINA_VALIDATE_CARD + PayChannelInnerPathConstants.PATH_CHINA_VALIDATE;
//        }
//        return PayChannelEgressConstants.CHINA_VALIDATE_CARD_DEBUG + PayChannelInnerPathConstants.PATH_CHINA_VALIDATE;
    }

    public static String fuiouDebitCardValidate() {
        return LitePayGwApi.FUIOUPAY_DEBIT_CERTIFICATION;
//        if (LitePayUtils.isProduction(env)) {
//            return PayChannelEgressConstants.FUIOU_VALIDATE_CARD + PayChannelInnerPathConstants.PATH_FUIOU_VALIDATE;
//        }
//        return PayChannelEgressConstants.FUIOU_VALIDATE_CARD_DEBUG + PayChannelInnerPathConstants.PATH_FUIOU_VALIDATE;
    }

    public static String fuiouCreditCardValidate() {
        return LitePayGwApi.FUIOUPAY_CREDIT_CERTIFICATION;
//        if (LitePayUtils.isProduction(env)) {
//            return PayChannelEgressConstants.FUIOU_VALIDATE_CARD + PayChannelInnerPathConstants.PATH_FUIOU_CREDIT_VALIDATE;
//        }
//        return PayChannelEgressConstants.FUIOU_VALIDATE_CARD_DEBUG + PayChannelInnerPathConstants.PATH_FUIOU_CREDIT_VALIDATE;
    }

    public static String baofooCommon() {
        return LitePayGwApi.BAOFOOPAY_COMMON;
//        return PayChannelEgressConstants.BAOFOOPAY_NEW + PayChannelInnerPathConstants.PATH_BAOFOO_COMMON;
    }

    public static String baofooCreditCardValidate() {
        return LitePayGwApi.BAOFOOPAY_CREDIT_CERTIFICATION;
//        return PayChannelEgressConstants.BAOFOOPAY + PayChannelInnerPathConstants.PATH_BAOFOO_CREDIT_VALIDATE;
    }

    public static String jdPayMerchPay() {
        return LitePayGwApi.JDPAY_MERCH_PAY;
//        return PayChannelEgressConstants.JDPAY + PayChannelInnerPathConstants.PATH_JDPAY_MERCH_PAY;
    }

    public static String jdPayMerchPayQuery() {
        return LitePayGwApi.JDPAY_PAY_RESULT;
//        return PayChannelEgressConstants.JDPAY + PayChannelInnerPathConstants.PATH_JDPAY_MERCH_PAY_QUERY;
    }

    public static String jdPayUserPay() {
        return LitePayGwApi.JDPAY_USER_PAY;
//        return PayChannelEgressConstants.JDPAY + PayChannelInnerPathConstants.PATH_JDPAY_USER_PAY;
    }

    public static String jdPayUserPayQuery() {
        return LitePayGwApi.JDPAY_PAY_RESULT;
//        return PayChannelEgressConstants.JDPAY + PayChannelInnerPathConstants.PATH_JDPAY_USER_PAY_QUERY;
    }

    public static String allInPayUserPay() {
        return LitePayGwApi.ALLINPAY_USER_PAY;
//        return PayChannelEgressConstants.ALLINPAY + PayChannelInnerPathConstants.PATH_ALLINPAY_USER_PAY;
    }

    public static String allInPayContractUserPay() {
        return LitePayGwApi.ALLINPAY_CONTRACT_USER_PAY;
//        return PayChannelEgressConstants.ALLINPAY + PayChannelInnerPathConstants.PATH_ALLINPAY_CONTRACT_USER_PAY;
    }

    /**
     * 作为备用
     */
    public static String nowPayRefund() {
        return PayChannelEgressConstants.NOWPAY + PayChannelInnerPathConstants.PATH_NOWPAY_REFUND;
    }

    /**
     * 作为备用
     */
    public static String nowPaySyncRefund() {
        return PayChannelEgressConstants.NOWPAY + PayChannelInnerPathConstants.PATH_NOWPAY_SYNC_REFUND;
    }

    /**
     * 作为备用
     */
    public static String nowPayRoot() {
        return PayChannelEgressConstants.NOWPAY + "/";
    }

    public static String weChatPayCreateOrder() {
        return PayChannelEgressConstants.WECHAT + PayChannelInnerPathConstants.PATH_WECHATPAY_CREATE_ORDER;
    }

    public static String weChatPayOrderQuery() {
        return PayChannelEgressConstants.WECHAT + PayChannelInnerPathConstants.PATH_WECHATPAY_ORDER_QUERY;
    }

    public static String weChatPayRefundQuery() {
        return PayChannelEgressConstants.WECHAT + PayChannelInnerPathConstants.PATH_WECHATPAY_REFUND_QUERY;
    }

    /**
     * 仅paymentJob使用
     */
    public static String cmbcPay() {
        return PayChannelEgressConstants.CMBCPAY + "/";
    }
}
