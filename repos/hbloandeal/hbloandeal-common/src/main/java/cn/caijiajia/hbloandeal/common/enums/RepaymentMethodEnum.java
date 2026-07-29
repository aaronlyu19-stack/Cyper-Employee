package cn.caijiajia.hbloandeal.common.enums;

import lombok.Getter;

/**
 * @author shehong
 * @date 2019/11/29
 */
@Getter
public enum RepaymentMethodEnum {
    /**
     * 还款方式
     */
    ANY_REPAY("随借随还"),
    REPAY_ANY("随借随还"),
    PLAN_REPAY("分期还款"),
    API_ASSET_SELF("随借随还"),
    FREE_REPAY("灵活还款");

    private String caption;

    RepaymentMethodEnum(String caption) {
        this.caption = caption;
    }

    public static boolean isRepayAny(String value) {
        return ANY_REPAY.name().equals(value) || REPAY_ANY.name().equals(value);
    }

    public static boolean isRepayFree(String value) {
        return FREE_REPAY.name().equals(value);
    }

    public static boolean isPlanRepay(String value) {
        return PLAN_REPAY.name().equals(value);
    }

}
