package cn.caijiajia.loancore.common.type;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 金额拆分类型枚举
 */
@Getter
@AllArgsConstructor
public enum AmountSplitType {
    ORIG("原始"),
    SCHD("应还"),
    PAID("实还"),
    UNPAID("未还"),
    ADJUST("调整"),
    COUPON("优惠"),
    REFUND("应退款值"),
    REFUNDED("实退款值"),
    COMPENSATE_REFUNDED("补偿退款值"),
    ORI_REBATE("原始返现"),
    SCHD_REBATE("应返现"),
    REBATE("实返现"),
    ;
    private final String desc;
}
