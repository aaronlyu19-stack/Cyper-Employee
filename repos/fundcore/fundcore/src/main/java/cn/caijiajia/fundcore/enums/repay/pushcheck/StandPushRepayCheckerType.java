package cn.caijiajia.fundcore.enums.repay.pushcheck;


import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum StandPushRepayCheckerType {

    INCOME_PUSH_DEAD_LINE(1, "截止推送"),

    ;
    private int sort;
    private String msg;

}
