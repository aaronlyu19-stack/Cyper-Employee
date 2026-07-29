package cn.caijiajia.fundcore.enums.repay;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 还款交易类型
 * @author zengxiaojie
 */
@Getter
@AllArgsConstructor
public enum  RepaymentTypeEnum {

    /**
     * 灵活还款
     */
    ANY_REPAY,

    /**
     * 到期全额还款
     */
    DUE_REPAY,

    /**
     * 到期部分还款
     */
    DUE_PART_REPAY,

    /**
     * 逾期还款
     */
    OVERDUE_REPAY,

    /**
     * 逾期部分还款
     */
    OVERDUE_PART_REPAY,

    /**
     * 提前结清
     */
    EARLY_SETTLE

}
