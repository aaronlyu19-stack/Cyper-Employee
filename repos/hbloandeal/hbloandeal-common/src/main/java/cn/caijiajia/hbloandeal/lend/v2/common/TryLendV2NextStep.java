package cn.caijiajia.hbloandeal.lend.v2.common;

import lombok.Getter;

/**
 * Created by Terry on 2019/9/27.
 */
public enum TryLendV2NextStep {
    NEXT_STEP_FURTHER_INFO_ID("补充资料"),
    NEXT_STEP_ALERT_TOOLTIP("提示框"),
    NEXT_STEP_CONFIRM_TOOLTIP("确认框"),
    NEXT_STEP_SWITCH_OLD_LOGIC("借款1.0"),
    NEXT_STEP_LEND_LOGIC("借款2.0"),
    NEXT_STEP_LEND_LOGIC_MPAAS("H5借款"),
    NEXT_STEP_CONTACT_SUPPLEMENT("补通讯录"),
    NEXT_STEP_SUPPLEMENT_LIST("贷中补件列表页"),
    NEXT_STEP_LEND_FIRST_USELESS("首借不启用自动跳转"),
    NEXT_STEP_TOAST_TOOLTIP("TOAST引导");


    @Getter
    private String caption;

    TryLendV2NextStep(String caption) {
        this.caption = caption;
    }
}
