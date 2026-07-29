package cn.caijiajia.payment.common.constant;

/**
 * UserPayForm中 extend 扩展字段对应key
 *
 * @author GengZhuozhuo
 * @date 2021-07-05
 */
public class UserPayFormExtendParamKeys {

    /**
     * 使用场景：翼支付代扣（代扣会当作代扣授权码传给翼支付），由 repayengine 透传过来
     */
    public static final String USER_PAY_AUTH_CODE = "authCode";
}
