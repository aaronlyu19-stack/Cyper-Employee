package cn.caijiajia.channelcoreapi.constants.riskaccount;

/**
 * <pre>
 * 账户变更类型
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/10/1
 */
public enum AccountAdjustType {

    /**
     * 额度调整
     */
    CREDIT_LIMIT_CHANGE,

    /**
     * 定价调增
     */
    PRICING_CHANGE,

    /**
     * 调额调价
     */
    CREDIT_LIMIT_AND_PRICING_CHANGE;

    /**
     * 账户变更类型是否为额度调整
     *
     * @param adjustType 账户变更类型
     * @return Indicator
     */
    public static boolean creditLimitChangeIndicator(AccountAdjustType adjustType) {
        return CREDIT_LIMIT_CHANGE.equals(adjustType) || CREDIT_LIMIT_AND_PRICING_CHANGE.equals(adjustType);
    }

    /**
     * 账户变更类型是否为定价调增
     *
     * @param adjustType 账户变更类型
     * @return Indicator
     */
    public static boolean pricingChangeIndicator(AccountAdjustType adjustType) {
        return PRICING_CHANGE.equals(adjustType) || CREDIT_LIMIT_AND_PRICING_CHANGE.equals(adjustType);
    }

}
