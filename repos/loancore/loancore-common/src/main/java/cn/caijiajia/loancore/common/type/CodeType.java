package cn.caijiajia.loancore.common.type;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/8/26 9:19 PM
 */
public enum CodeType {
    AMOUNT("金额"),
    STATUS("状态"),
    ;

    private String desc;

    CodeType(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }
}
