package cn.caijiajia.feecalculator.common.constant;

public enum SettlementCalculationMethod {

    /**
     * 按定价按日计息
     */
    DAY,
    /**
     * 按挡板按日计息
     */
    DCB,
    /**
     * 按挡板按期计息
     */
    TER,
    /**
     * 息费全收
     */
    ALL,
    /**
     * 按策略计算
     */
    TAC,
    /**
     * 按定价计息-灵活还款
     */
    DAY_FREE,
}
