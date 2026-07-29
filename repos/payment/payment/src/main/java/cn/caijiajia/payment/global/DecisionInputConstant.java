package cn.caijiajia.payment.global;

/**
 * 输入项常量
 *
 * @author GengZhuozhuo
 * @date 2020-07-15
 */
public class DecisionInputConstant {

    /**
     * 输入项-还款申请状态
     */
//    public static final String FACT_REPAY_APPLY_STATUS = "repayApplyStatus";

    /**
     * 输入项-还款结果, SUCCESS, FAILED, UNKNOWN
     */
    public static final String FACT_REPAY_RESULT = "repayResult";

    /**
     * 输入项-还款渠道, YES、NO
     */
    public static final String FACT_NEXT_REPAY_CHANNEL = "nextRepayChannel";

    /**
     * payment_repay_apply_v2 还款状态
     */
    public static final String FACT_REPAY_STATUS = "repayStatus";

    /**
     * payment_repay_apply_v2 可用渠道数量
     */
    public static final String FACT_REPAY_CHANNEL_SIZE = "repayChannelSize";

}
