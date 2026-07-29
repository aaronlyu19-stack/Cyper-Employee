package cn.caijiajia.hbloandeal.lend.v3;

/**
 * 借款试算子场景
 *
 * @author: 黄昊
 * @date: 2025/7/31 2:34 PM
 */
public enum LendSchemeSubSceneEnum {

    BIND_CARD_SUCCESS_AUTO("bind_card_success_auto", "试算绑卡成功后返回自动试算"),
    SUBMIT_INTERCEPT("submit_intercept", "提交拦截弹窗试算");

    private String code;
    private String desc;

    LendSchemeSubSceneEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public String getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }
}
