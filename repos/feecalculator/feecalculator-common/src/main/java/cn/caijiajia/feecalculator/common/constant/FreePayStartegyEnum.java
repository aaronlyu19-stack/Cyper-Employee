package cn.caijiajia.feecalculator.common.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum FreePayStartegyEnum {

    FREE_PAY_ONE("灵活还款策略一"),
    FREE_PAY_TOW("灵活还款策略二");

    private String desc;
}
