package cn.caijiajia.feecalculator.common.constant;

import lombok.AllArgsConstructor;

@AllArgsConstructor
public enum AdjustDimensionEnum {

    TRANSVERSE("横向(成分优先)"),
    LONGITUDINAL("纵向(分期优先)"),
    ;

    private final String desc;

}