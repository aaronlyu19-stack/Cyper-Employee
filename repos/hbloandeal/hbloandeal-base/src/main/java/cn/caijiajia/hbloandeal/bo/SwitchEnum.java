package cn.caijiajia.hbloandeal.bo;

import lombok.Getter;

public enum SwitchEnum {

    LEND_APPLY_CONFIRM("lendApplyConfirm", "on"),

    /**
     * 随借随还业务开关
     */
    REPAY_ANY("repayAny", "on");

    @Getter
    private String funcName;
    @Getter
    private String val;

    SwitchEnum(String funcName, String val) {
        this.funcName = funcName;
        this.val = val;
    }
}
