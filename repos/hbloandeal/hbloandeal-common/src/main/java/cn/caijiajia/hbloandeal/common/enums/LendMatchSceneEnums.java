package cn.caijiajia.hbloandeal.common.enums;

/**
 * 调用lendMatch接口场景枚举
 *
 * @author: 黄昊
 * @date: 2025/3/3 10:38 AM
 */
public enum LendMatchSceneEnums {

    CMS("CMS"),
    LIGHT_ACCOUNT_OPEN_MSG("轻资产账户开户消息"),

    LEND("借款");

    /**
     * 场景描述
     */
    private String desc;

    LendMatchSceneEnums(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }
}
