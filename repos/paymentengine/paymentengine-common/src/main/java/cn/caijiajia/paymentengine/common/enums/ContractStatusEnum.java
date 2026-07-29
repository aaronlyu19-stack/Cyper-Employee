package cn.caijiajia.paymentengine.common.enums;

import lombok.Getter;

/**
 * 协议生成状态
 * @description: 协议生成状态
 * @author: wuqingwu
 * @create: 2024/07/03 10:22
 */
public enum ContractStatusEnum {
    INIT("初始状态"),
    PRE_REAL_NAME("待实名"),
    REAL_NAME_FAIL("实名未通过"),
    PROCESSING("生成中"),
    SUCCESS("成功"),
    FAIL("失败");
    @Getter
    private String caption;

    ContractStatusEnum(String caption) {
        this.caption = caption;
    }

    public boolean isProcessing() {
        return PROCESSING.equals(this);
    }

    public boolean isPreRealName() {
        return PRE_REAL_NAME.equals(this);
    }
}
