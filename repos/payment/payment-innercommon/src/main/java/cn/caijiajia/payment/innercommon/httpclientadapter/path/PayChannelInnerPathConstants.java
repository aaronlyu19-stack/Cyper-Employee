package cn.caijiajia.payment.innercommon.httpclientadapter.path;

/**
 * @author liMingLiang
 * @date 2019-08-15
 */
public class PayChannelInnerPathConstants {

    /**
     * 「已被取代」
     */
    static final String PATH_BAOFOO_COMMON = "/cutpayment/api/backTransRequest";
    static final String PATH_BAOFOO_CREDIT_VALIDATE = "/livesplatform/api/backTransRequest";

    /**
     * 「已被取代」
     */
    static final String PATH_CHINA_VALIDATE = "/service/param";

    /**
     * 「已被取代」
     */
    static final String PATH_FUIOU_VALIDATE = "/checkCard/checkCard01.pay";
    static final String PATH_FUIOU_CREDIT_VALIDATE = "/checkCard/checkCardFour.pay";

    /**
     * 「已被取代」
     */
    static final String PATH_JDPAY_MERCH_PAY = "/npp10/defray_pay";
    static final String PATH_JDPAY_MERCH_PAY_QUERY = "/npp10/trade_query";
    static final String PATH_JDPAY_USER_PAY = "/npp10/agreement_pay";
    static final String PATH_JDPAY_USER_PAY_QUERY = "/npp10/trade_query";

    /**
     * 「已被取代」
     */
    public static final String PATH_ALLINPAY_USER_PAY = "/aipg/ProcessServlet";
    static final String PATH_ALLINPAY_CONTRACT_USER_PAY = "/aipg/quickpay";

    static final String PATH_NOWPAY_REFUND = "/refund/refundOrder";
    static final String PATH_NOWPAY_SYNC_REFUND = "/refund/refundQuery";

    static final String PATH_WECHATPAY_ORDER_QUERY = "/pay/orderquery";
    static final String PATH_WECHATPAY_REFUND_QUERY = "/pay/refundquery";
    // https://pay.weixin.qq.com/wiki/doc/api/jsapi.php?chapter=9_1
    static final String PATH_WECHATPAY_CREATE_ORDER = "/pay/unifiedorder";

    /**
     * 暂时未使用
     */
    static final String PATH_BAIDUPAY_FULL_CARD_PAY = "/cashdesk/service/easypayapi/paywithfullcard";

    private PayChannelInnerPathConstants() {
    }
}
