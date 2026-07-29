package cn.caijiajia.hbloandeal.contants;

/**
 * 还款订单类型枚举
 *
 * @author Claude
 * @date 2025/11/07
 */
public enum RepayOrderTypeEnum {
    /**
     * 正常订单
     */
    NORMAL("正常订单"),

    /**
     * AMC订单
     */
    AMC("AMC订单"),

    /**
     * 全部订单
     */
    ALL("全部订单");

    private String desc;

    RepayOrderTypeEnum(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }
}
