package cn.caijiajia.feecalculator.common.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum TrialTypeEnum {

    BY_AMOUNT("根据传入的还款金额计算"),
    BY_ORDER("根据分期计划试算"),
    BY_BILL("根据账期试算");

    private String desc;
}
