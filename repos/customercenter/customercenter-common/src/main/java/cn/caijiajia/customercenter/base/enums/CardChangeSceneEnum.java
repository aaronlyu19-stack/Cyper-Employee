package cn.caijiajia.customercenter.base.enums;

/**
 * 卡变更操作场景枚举
 *
 * @author 黄昊
 * @date 2024/5/1 2:13 PM
 */
public enum CardChangeSceneEnum {

    PDPA_DELETE("个保法敏感信息删除"),
    ACCOUNT_CLOSE_DELETE("客户注销信息删除"),
    CARD_REAL_NAME("卡信息实名"),
    TEST_BEACON_DELETE("测试平台白名单删除");

    private String desc;

    CardChangeSceneEnum(String desc){
        this.desc=desc;
    }

    public String getDesc() {
        return desc;
    }
}
