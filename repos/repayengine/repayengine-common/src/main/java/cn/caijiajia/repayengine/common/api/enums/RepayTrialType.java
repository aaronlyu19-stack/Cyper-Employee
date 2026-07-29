package cn.caijiajia.repayengine.common.api.enums;

import lombok.Getter;

/**
 * 还款试算类型
 * @description: 还款试算类型
 * @author: wuqingwu
 * @create: 2024/09/09 10:41
 */
public enum RepayTrialType {

    BY_ORDER("按照订单试算"),
    BY_PLAN("按照分期试算"),
    BY_AMOUNT("按照金额试算");

    @Getter
    private String caption;

    RepayTrialType(String caption) {
        this.caption = caption;
    }
}
