package cn.caijiajia.feecalculator.common.constant;


import com.google.common.collect.Lists;

import java.util.List;

/**
 * @author zhangxin
 * @date 2020-09-08 11:14
 */
public enum  EarlySettleFeeRuleEnum {

    EARLY_SETTLE_BY_DAY("按日计息"),
    EARLY_SETTLE_BY_HIGHEST_IRR("按IRR挡板"),
    EARLY_SETTLE_BY_FULL("全收"),
    EARLY_SETTLE_BY_APR("按APR挡板"),
    EARLY_SETTLE_BY_TAC("按策略"),
    EARLY_SETTLE_BY_FREE_PAY("按定价计息-灵活还款");

    private String desc;

    EarlySettleFeeRuleEnum(String desc) {
        this.desc = desc;
    }

    /**
     * 提前结清按日计息算法
     */
    public static final List<EarlySettleFeeRuleEnum> EARLY_SETTLE_FEE_RULE_ENUMS = Lists.newArrayList(EARLY_SETTLE_BY_DAY, EARLY_SETTLE_BY_HIGHEST_IRR, EARLY_SETTLE_BY_TAC);

}
