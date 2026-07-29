package cn.caijiajia.repayengine.common.enums;

import lombok.Getter;

/**
 * @author limingliang
 */
public enum RepayWay {

    AUTO_DEDUCT("(系统)自动批扣"),
    MANUAL_REPAY("(用户)主动还款"),
    MANUAL_DEDUCT("人工扣款"),
    AO_OFFLINE("(数禾对公)线下还款");

    @Getter
    private String caption;

    RepayWay(String caption) {

        this.caption = caption;
    }

    public static boolean isAutoDeduct(String value) {
        return AUTO_DEDUCT.name().equals(value);
    }

    public static boolean isManualRepay(String value) {
        return MANUAL_REPAY.name().equals(value);
    }

    public static boolean isManualDeduct(String value) {
        return MANUAL_DEDUCT.name().equals(value);
    }

    public static boolean isAoOffline(String value) {
        return AO_OFFLINE.name().equals(value);
    }


    public static boolean isAutoDeduct(RepayWay value) {
        return isAutoDeduct(value.name());
    }

    public static boolean isManualRepay(RepayWay value) {
        return isManualRepay(value.name());
    }

    public static boolean isManualDeduct(RepayWay value) {
        return isManualDeduct(value.name());
    }

    public static boolean isAoOffline(RepayWay value) {
        return isAoOffline(value.name());
    }

}
