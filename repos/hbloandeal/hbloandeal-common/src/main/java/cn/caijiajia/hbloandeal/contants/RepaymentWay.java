package cn.caijiajia.hbloandeal.contants;

import lombok.Getter;

/**
 * 还款方式
 * @author wangtingting
 * */
public enum RepaymentWay {
    /** 还款方式*/
    REPAY_ANY("随借随还"),
    ANY_REPAY("随借随还"),
    REPAY_BY_STAGE_PLAN("分期还款"),
    FREE_REPAY("灵活还款");

    @Getter
    private String caption;

    RepaymentWay(String caption) {
        this.caption = caption;
    }

    public static boolean isRepayAny(String value) {
        return REPAY_ANY.name().equals(value) || ANY_REPAY.name().equals(value);
    }

    public static boolean isFreeRepay(String value) {
        return FREE_REPAY.name().equals(value);
    }

    public static boolean isRepayAny(RepaymentWay value) {
        return REPAY_ANY.equals(value);
    }

    public static boolean isRepayByStagePlan(String value) {
        return REPAY_BY_STAGE_PLAN.name().equals(value);
    }

    public static boolean isRepayByStagePlan(RepaymentWay value) {
        return REPAY_BY_STAGE_PLAN.equals(value);
    }

}
