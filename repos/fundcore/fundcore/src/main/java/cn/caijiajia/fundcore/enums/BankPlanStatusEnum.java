package cn.caijiajia.fundcore.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 资方的还款计划状态
 */
@Getter
@AllArgsConstructor
public enum BankPlanStatusEnum {
    /**
     * 未还
     */
    LENDING("未还"),
    /**
     * 逾期
     */
    OVERDUE("逾期"),
    /**
     * 部分还款
     */
    PART_REPAY("部分还款"),
    /**
     * 结清
     */
    PAY_OFF("结清"),

    /**
     * 放款中
     */
    UNKNOWN("放款中")


    ;

    private String desc;
}
