package cn.caijiajia.payment.common.constant;

/**
 * 代收需要透传到支付机构参数 key
 */
public class UserPayPassThroughKeys {

    /**
     * 使用场景：翼支付代扣（代扣会当作代扣授权码传给翼支付），由 repayengine 透传过来
     */
    public static final String USER_PAY_AUTH_CODE = "authCode";
}
