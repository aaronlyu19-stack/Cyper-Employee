package cn.caijiajia.feecalculator.common.constant;


import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum RepayTrialTypeEnum {

    STAGE_ORDER("订单"),
    BILL("账单");


    private final String desc;

}
