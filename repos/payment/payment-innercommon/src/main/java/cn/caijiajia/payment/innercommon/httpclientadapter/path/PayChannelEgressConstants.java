package cn.caijiajia.payment.innercommon.httpclientadapter.path;

/**
 * @author liMingLiang
 * @date 2019-08-14
 */
public class PayChannelEgressConstants {

    /**
     * 微信支付
     */
    public static final String WECHAT = "egress_api_mch_weixin_qq_com_443";
    /**
     * 宝付「已被取代」
     */
    public static final String BAOFOOPAY = "egress_public_baofoo_com_443";
    /**
     * 通联「已被取代」
     */
    public static final String ALLINPAY = "egress_tlt_allinpay_com_443";

    static final String BAOFOOPAY_NEW = "egress_public-new_baofoo_com_443";
    /**
     * 百度
     */
    static final String BAIDUPAY = "egress_baiduPay";
    /**
     * 京东「已被取代」
     */
    static final String JDPAY = "egress_mapi_jdpay_com_443";
    /**
     * 富友「已被取代」
     */
    static final String FUIOU_VALIDATE_CARD = "egress_mpay_fuiou_com_16128";
    static final String FUIOU_VALIDATE_CARD_DEBUG = "egress_mpay_fuiou_com_16128/mobile_pay";
    /**
     * 银联「已被取代」
     */
    static final String CHINA_VALIDATE_CARD = "egress_rz_chinapay_com_443/VASAP";
    static final String CHINA_VALIDATE_CARD_DEBUG = "egress_rz_chinapay_com_443/USWeb";
    /**
     * 招商银行银企直联
     */
    static final String CMBCPAY = "egress_222_180_162_88_6453";
    /**
     * 现在支付 - 支付宝
     */
    static final String NOWPAY = "egress_pay_ipaynow_cn_443";

    private PayChannelEgressConstants() {
    }
}
