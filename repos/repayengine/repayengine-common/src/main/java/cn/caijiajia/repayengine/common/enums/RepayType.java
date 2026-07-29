package cn.caijiajia.repayengine.common.enums;

import lombok.Getter;

/**
 * @author limingliang
 * @author lujie
 * @see cn.caijiajia.repayengine.common.enums.RepayCategory
 */
//@Deprecated
public enum RepayType {

    BY_STAGE_PLAN("分期制"), BY_AMOUNT("账期制");

    @Getter
    private String caption;

    RepayType(String caption) {
        this.caption = caption;
    }

    public static boolean isByStagePlan(String value) {
        return BY_STAGE_PLAN.name().equals(value);
    }

    public static boolean isByStagePlan(RepayType value) {
        return BY_STAGE_PLAN.equals(value);
    }

    public static boolean isByAmount(String value) {
        return BY_AMOUNT.name().equals(value);
    }

    public static boolean isByAmount(RepayType value) {
        return BY_AMOUNT.equals(value);
    }

    public boolean isByStagePlan() {
        return BY_STAGE_PLAN.equals(this);
    }

    public boolean isByAmount() {
        return BY_AMOUNT.equals(this);
    }
}
