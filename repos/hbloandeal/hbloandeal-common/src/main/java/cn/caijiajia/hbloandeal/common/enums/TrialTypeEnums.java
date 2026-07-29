package cn.caijiajia.hbloandeal.common.enums;

/**
 * 试算类型枚举
 *
 * @author: 黄昊
 * @date: 2025/9/19 11:22 AM
 */
public enum TrialTypeEnums {

    NORMAL("正常试算"),
    EQUITY("权益试算");

    /**
     * 描述
     */
    private final String desc;

    private TrialTypeEnums(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }
}
