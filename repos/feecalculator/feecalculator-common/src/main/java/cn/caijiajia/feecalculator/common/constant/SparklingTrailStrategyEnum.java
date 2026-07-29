package cn.caijiajia.feecalculator.common.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum SparklingTrailStrategyEnum {

    SH_NORMAL("非回灌&常规算法"),
    ALL_RECHARGE("全回灌算法"),
    // 百信DCP
    PF_RECHARGE_NORMAL("本息回灌&常规算法"),
    // 南京灵活还款（入账场景）
    PF_RECHARGE("本息回灌&灵活还款算法二"),
    // 小贷、富民灵活还款
    FREE_PAY_ONE("常规&灵活还款算法一"),
    // 南京（试算场景）、小贷无担保灵活还款
    FREE_PAY_TOW("常规&灵活还款算法二"),
    ;

    private String desc;
}
