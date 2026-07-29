package cn.caijiajia.hbloandeal.common.enums;

/**
 * @author shehong
 * @date 2019/11/25
 */
public enum LendTipType {
    INPUT_LESS_THAN_MIN("小于最小金额"),
    INPUT_MORE_THAN_MAX("大于最大金额"),
    INPUT_UNIT_ERROR("输入粒度有误"),
    NOT_INPUT("未输入金额"),
    CORRECT_INPUT("正确范围内"),
    NOT_INPUT_INT("未输入金额"),
    CORRECT_INPUT_INT("正确范围内");

    private String describe;

    LendTipType(String describe) {
        this.describe = describe;
    }
}
