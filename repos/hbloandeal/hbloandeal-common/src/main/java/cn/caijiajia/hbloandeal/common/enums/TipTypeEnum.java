package cn.caijiajia.hbloandeal.common.enums;

/**
 * @author shehong
 * @date 2019/9/6
 */
public enum TipTypeEnum {
    CREATED("未申完"),
    AUDITING("审核中"),
    OVERDUE("逾期"),
    PRESS_TO_REPAY("催收"),
    FAKE("伪冒"),
    CHANGE_PHONE_NUMBER("更换手机号"),
    OTHER("多头大龄等");

    private String describe;

    TipTypeEnum(String describe) {
        this.describe = describe;
    }

    public String getDescribe() {
        return describe;
    }

    public void setDescribe(String describe) {
        this.describe = describe;
    }

}
