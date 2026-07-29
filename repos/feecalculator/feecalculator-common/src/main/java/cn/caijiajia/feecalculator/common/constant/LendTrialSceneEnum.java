package cn.caijiajia.feecalculator.common.constant;

import lombok.AllArgsConstructor;

@AllArgsConstructor
public enum LendTrialSceneEnum {

    LEND_TRIAL("试算场景"),

    LEND_INCOME("放款入账场景"),

    PRE_LOAN("预借款场景"),

    /**
     * 券试算默认等额本息有保费，资金成本外部传入
     */
    COUPON_TRIAL("券页面试算场景"),

    ;

    private String desc;


}
