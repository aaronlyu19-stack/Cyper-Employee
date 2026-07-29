package cn.caijiajia.accountingoperation.service.loancore;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ContractQueryRangeEnum {

    /**
     * 合同明细
     */
    CONTRACT("C"),

    /**
     * 借据明细
     */
    LOAN("L"),

    /**
     * 期供明细
     */
    TERM("T"),

    /**
     * 余额成分明细
     */
    BNP("B"),

    /**
     * 借据数量
     */
    LOAN_COUNT("LC"),
    ;

    private final String range;
}