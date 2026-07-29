package cn.caijiajia.fundcore.enums.standincomenotify;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 *  @desc  ：入账 分期场景类型
 *  @auth  ：majc
 *  @date  ：2023/9/18
 **/
@Getter
@AllArgsConstructor
public enum StandIncomeDataBuilderType {

    OVER_DUE_IN(10, "逾期多期宽限期内"),
    OVER_DUE_EARLY_SETTLE(11, "逾期包含结清"),
    OVER_DUE_NORMAL_REPAY(12, "逾期非逾期"),
    SETTLE(20, "结清"),
    ADVANCE_MULTI(30, "提前还多期"),
    NORMAL(99, "正常还款"),

    ;

    private int sort;

    private String msg;

}
