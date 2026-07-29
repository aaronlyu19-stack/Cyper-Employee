package cn.caijiajia.lendengine.base;


/**
 * @Auther: houjun
 * @Date: 2018/5/19 16:15
 * @Description:
 */
public class LEConstants {

    public static final String SECRET_KEY = "loanSecret";
    public static final String SYSTEM = "lendengine";
    public static final String SYSTEM_UPPER = "LENDENGINE";
    //输入项空取值
    public static final String INPUT_EMPTY = "EMPTY";
    public static final String GRAYED = "GRAYED";
    public static final String ELIGIBLY = "ELIGIBLY";
    public static final String DEFAULT = "DEFAULT";
    public static final String STAGE = "STAGE";
    //会查出INTEREST，INTEREST_FREE，INTEREST_OFF类型的可用的优惠券
    public static final String COUPON_GROUP_INTEREST = "INTEREST";
    public static final String LEND_HOLD_STATUS = "1";
    public static final String releaseHoldToFailDesc = "hold账置失败";

    private LEConstants() {
    }

}
