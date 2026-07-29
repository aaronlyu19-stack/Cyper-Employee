package cn.caijiajia.hbloandeal.contants;

import lombok.Getter;
/**
 * 借款第一步动作
 * @author wangtingting
 * */
public enum TryLendNextStep {
    /** 借款第一步动作*/
    NEXT_STEP_FURTHER_INFO_H5("H5补资料"),
    NEXT_STEP_FURTHER_INFO_ID("补充资料"),
    NEXT_STEP_ALERT_TOOLTIP("提示框"),
    NEXT_STEP_CONFIRM_TOOLTIP("确认框"),
    NEXT_STEP_TOASTINFO_TOOLTIP("toast框"),
    NEXT_STEP_SWITCH_OLD_LOGIC("老逻辑"),
    NEXT_STEP_LEND_LOGIC("借款逻辑"),
    NEXT_STEP_CONTACT_SUPPLEMENT("补通讯录"),
    NEXT_STEP_SUPPLEMENT_LIST("贷中补件列表页"),
    ;
    @Getter
    private String caption;

    TryLendNextStep(String caption) {
        this.caption = caption;
    }

    public static boolean isAlertToolTip(String value) {
        return NEXT_STEP_ALERT_TOOLTIP.name().equals(value);
    }

    public static boolean isAlertToolTip(TryLendNextStep value) {
        return NEXT_STEP_ALERT_TOOLTIP.equals(value);
    }

    public static boolean isConfirmTooTip(String value) {
        return NEXT_STEP_CONFIRM_TOOLTIP.name().equals(value);
    }

    public static boolean isConfirmTooTip(TryLendNextStep value) {
        return NEXT_STEP_CONFIRM_TOOLTIP.equals(value);
    }
}
