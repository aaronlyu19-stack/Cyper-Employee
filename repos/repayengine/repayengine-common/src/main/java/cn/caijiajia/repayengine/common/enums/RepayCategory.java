package cn.caijiajia.repayengine.common.enums;

import lombok.Getter;

/**
 * @desc：TODO
 * @date：2019-08-19 19:02
 * @author：lujie
 */
public enum RepayCategory {

    STAGE("分期制"),
    BILL("账期制"),
    ORDER("订单制");

    @Getter
    private String caption;

    RepayCategory(String caption) {
        this.caption = caption;
    }


    public static boolean isStage(String value) {
        return STAGE.name().equals(value);
    }

    public static boolean isBill(String value) {
        return BILL.name().equals(value);
    }

    public static boolean isOrder(String value) {
        return ORDER.name().equals(value);
    }

    public static boolean isStage(RepayCategory value) {
        return isStage(value.name());
    }

    public static boolean isBill(RepayCategory value) {
        return isBill(value.name());
    }

    public static boolean isOrder(RepayCategory value) {
        return isOrder(value.name());
    }

}
