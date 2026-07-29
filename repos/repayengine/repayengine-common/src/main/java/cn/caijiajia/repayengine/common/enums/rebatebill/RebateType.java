package cn.caijiajia.repayengine.common.enums.rebatebill;

import lombok.Getter;

/**
 * 优惠券返现类型枚举
 */
public enum RebateType {

    REPAY_REBATE("还款返现"),
    LEND_REBATE("借款返现"),
    ;

    @Getter
    private String caption;

    RebateType(String caption) {
        this.caption = caption;
    }
}
