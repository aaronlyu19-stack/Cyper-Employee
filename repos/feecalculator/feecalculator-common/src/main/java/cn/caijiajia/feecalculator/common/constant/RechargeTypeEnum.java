package cn.caijiajia.feecalculator.common.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum RechargeTypeEnum {

    NORMAL("常规"),
    ALL_RECHARGE("全回灌"),
    PF_RECHARGE("本息回灌"),
    ;

    private String desc;
}
