package cn.caijiajia.repayengine.common.enums;

import lombok.Getter;

/**
 * @author limingliang
 */

public enum DeductBillType {
    /**
     * 仅包含担保费的扣款单-原含义是包含担保费的扣款单，后续建议废弃或者仅指保费单
     */
    @Deprecated
    WARRANTY_FEE("担保费"),
    /**
     * 仅包含本金和利息的扣款单
     */
    PRINCIPAL_INTEREST("本息"),
    /**
     * 本息+提前手续费
     */
    PRINCIPAL_INTEREST_EARLY("本息加提前手续费"),
    /**
     * 仅包含罚息和滞纳金的扣款单
     */
    @Deprecated
    LATE_FEE_AND_INTEREST("罚息滞纳金"),

    /**
     * 系统调账类扣款单，不发生真实扣款入账
     */
    SYSTEM_DEBTS("系统调账类"),

    /**
     * 默认类型扣款单-通用扣款单,入账时按照顺序入账
     */
    NORMAL("正常");

    @Getter
    private String caption;

    DeductBillType(String caption) {
        this.caption = caption;
    }
}
