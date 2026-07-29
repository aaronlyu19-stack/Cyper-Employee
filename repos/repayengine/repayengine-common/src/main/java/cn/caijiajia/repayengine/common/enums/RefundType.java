package cn.caijiajia.repayengine.common.enums;

import lombok.Getter;

public enum RefundType {
    REPAY_REFUND("还款返现");

    @Getter
    private String caption;

    RefundType(String caption) {
        this.caption = caption;
    }
}
