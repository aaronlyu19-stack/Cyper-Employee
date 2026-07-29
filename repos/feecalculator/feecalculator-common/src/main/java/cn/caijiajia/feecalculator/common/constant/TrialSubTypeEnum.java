package cn.caijiajia.feecalculator.common.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum TrialSubTypeEnum {

    ORDER("订单维度试算"),
    PLAN("分期维度试算");

    private String desc;
}
