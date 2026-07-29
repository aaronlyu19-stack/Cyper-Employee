package cn.caijiajia.feecalculator.common.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum RepayAlgorithmEnum {

    NORMAL("常规算法"),
    FREE_PAY_ONE("灵活还款算法一"),
    FREE_PAY_TOW("灵活还款算法二");

    private String desc;
}
