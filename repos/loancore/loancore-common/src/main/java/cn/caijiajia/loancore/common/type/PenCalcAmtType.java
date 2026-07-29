package cn.caijiajia.loancore.common.type;


import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 罚息计息基础
 */
@AllArgsConstructor
@Getter
public enum PenCalcAmtType {
    TERM_UNPAID_PRINCIPAL("逾期本金"),
    TERM_UNPAID_PRINCIPAL_INTEREST("逾期本金+利息"),

    ;

    private String desc;
}
