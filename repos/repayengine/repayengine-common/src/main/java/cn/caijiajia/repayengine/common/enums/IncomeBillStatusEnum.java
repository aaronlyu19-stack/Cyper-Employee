package cn.caijiajia.repayengine.common.enums;

import lombok.Getter;

/**
 * @description: 入账单状态
 * @author: wuqingwu
 * @create: 2024/04/09 19:43
 */
public enum IncomeBillStatusEnum {
    INIT("待入账"),
    INCOMING("入账中,待查询结果"),
    INCOME_SUCCESS("入账成功"),
    INCOME_FAILED("入账失败"),
    ABORTED("已作废");

    @Getter
    private String caption;

    IncomeBillStatusEnum(String caption) {
        this.caption = caption;
    }

    public boolean isIncoming() {
        return INCOMING.equals(this);
    }

    public boolean isFinished() {
        return ABORTED.equals(this) || INCOME_SUCCESS.equals(this) || INCOME_FAILED.equals(this);
    }
}
