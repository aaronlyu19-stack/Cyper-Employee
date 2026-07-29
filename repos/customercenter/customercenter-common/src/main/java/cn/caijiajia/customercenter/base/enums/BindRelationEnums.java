package cn.caijiajia.customercenter.base.enums;

/**
 * 绑定关系枚举
 *
 * @author 黄昊
 * @date 2024/8/12 2:11 PM
 */
public enum BindRelationEnums {

    BIND_CHANNEL("绑定渠道"),

    BIND_BUSINESS("绑定业务类型"),

    BIND_ASSET("绑定资方");

    private String desc;

    BindRelationEnums(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }

}
