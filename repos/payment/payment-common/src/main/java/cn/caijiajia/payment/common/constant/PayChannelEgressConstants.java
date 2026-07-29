package cn.caijiajia.payment.common.constant;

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

    private PayChannelEgressConstants() {
    }
}
