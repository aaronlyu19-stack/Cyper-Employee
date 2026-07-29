package cn.caijiajia.feecalculator.service.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum LogMonitorKeyEnum {

    LOAN_TRIAL_COUPON("loan_trial_coupon_not_allow", "放款优惠券使用异常"),

    LEND_TRIAL_EXCEPTION("lend_trial_exception", "借款试算失败"),

    LOAN_TRIAL_BANK_WITHOUT_ASSETID("loan_trial_bank_not_asset_id","试算请求有bank无assetId"),//

    LOAN_TRIAL_BANK_WITHOUT_CONFIG("loan_trial_bank_without_config","资金配置中心无对应配置"),///

    REPAY_TRIAL_BANK_TRIAL_AMOUNT_ERROR("repay_trial_bank_trial_amount_error","资方试算金额小于剩余本金"),

    INCOME_TRIAL_DEDUCT_AMOUNT_MUCH("income_trial_deduct_amount_much","扣款金额大于入账所需金额"),

    BANK_INCOME_AMOUNT_NOT_MATCH("bank_income_amount_not_match","回灌试算入账金额和分期变动金额不匹配"),

    LEND_TRIAL_OVER_UPPER_LIMIT("lend_trial_over_upper_limit","借款分期反算年化超36%"),

    LEND_TRIAL_FUND_RATE_DIFF("lend_trial_fund_rate_diff","借款入账资方回灌计划真实费率监控"),

    LEND_TRIAL_FUND_REPAY_DAY_DIFF("lend_trial_fund_repay_day_diff","借款入账资方回灌计划到日期和日期不一致"),

    LEND_TRIAL_ORDER_RATE_DIFF("lend_trial_order_rate_diff","借款订单实际年化与订单年化差值监控"),

    LEND_TRIAL_NEGATIVE_VALUE("lend_trial_negative_value","计划计算结果为负"),//

    LEND_TRIAL_REPAYMENT_DATE_ERROR("lend_trial_repayment_date_error","应还款日异常"),//

    LEND_TRIAL_PLAN_PRINCIPAL_ERROR("lend_trial_plan_principal_error","分期本金不等于订单本金"),//

    LEND_TRIAL_RECHARGE_DATA_ERROR("lend_trial_recharge_data_error","放款入账场景数据异常"),//

    LEND_TRIAL_DOCKING_ERROR("lend_trial_docking_error","资方试算异常"),

    LEND_TRIAL_DATA_BALANCE_ERROR("lend_trial_data_balance_error","试算结果成分自平衡异常"),//

    LEND_TRIAL_SPARKLING_TIME_CONSUME("lend_trial_sparkling_time_consume","借款sparkling执行耗时监控"),

    LEND_TRIAL_AMC_AND_WITHOUT_WARRANTY_FEE("lend_trial_amc_and_without_warranty_fee","借款有资产咨询费时资方无担保费"),//

    LEND_WARRANTY_RATE_CONFIG_ERROR("lend_warranty_rate_config_error","保费切线配置异常" ),//

    REPAY_TRIAL_SPARKLING_TIME_CONSUME("repay_trial_sparkling_time_consume","还款sparkling执行耗时监控"),

    REPAY_TRIAL_BIZFLOW_TIME_CONSUME("repay_trial_bizflow_time_consume","还款bizflow节点耗时监控"),

    REPAY_TRIAL_DEDUCT_NOT_INCOME("repay_trial_deduct_not_income","还款试算扣款单未入账监控"),

    REPAY_TRIAL_DEDUCT_INCOME_VALUE_ERROR("repay_trial_deduct_income_value_error","还款试算扣款单入账明细账为负"),

    REPAY_INCOME_AND_DEDUCT_AMOUNT_NOT_MATCH("repay_income_and_deduct_amount_not_match","还款试算入账金额和扣款金额不匹配"),

    BANK_PLAN_INCOME_AMOUNT_NOT_MATCH("bank_plan_income_amount_not_match","回灌计划入账金额和还款金额不匹配"),

    REPAY_PLAN_NO_CONTINUOUS("repay_plan_no_continuous", "还款分期不连续"),//

    BANK_PLAN_REPAY_AMOUNT_NOT_MATCH("bank_plan_repay_amount_not_match","回灌计划实还金额与实际还款金额不匹配"),

    REPAY_TRIAL_CALC_MODEL_ERROR("repay_trial_calc_model_error","还款模式计算异常"),

    STRATEGY_ERROR_LOG("strategy_error_log","策略执行异常日志"),

    REPAY_INCOME_DEDUCT_BILL_DROP("repay_income_deduct_bill_drop","入账场景未传扣款明细"),
    REPAY_INCOME_ONLY_BY_AMOUNT("repay_income_only_by_amount","入账场景只支持BY_AMOUNT模式"),
    REPAY_DEDUCT_AMT_ERR("repay_deduct_amt_err","入账场景还款扣款金额异常"),

    REPAY_SETTLE_FEE_DATE_DIFF("settle_fee_date_diff","结息日期计算不一致"),

    REPAY_RECHARGE_INCOME_BANK_PLANS_DROP("repay_income_bank_plans_drop","回灌资方入账场景未传资方明细"),

    REPAY_SETTLE_JUDGE_TYPE_CHANGE("repay_settle_judge_type_change","结清判断规则不一致" ),

    REPAY_EARLY_SETTLE_JUDGE_ERR("repay_early_settle_judge_err","提前结清场景判断不一致" ),

    REPAY_FUND_PRINCIPAL_AND_FEE_NO_UNIQUE_ERR("repay_fund_principal_and_fee_no_unique_err","提前结清场景判断不一致" ),

    REPAY_ALL_RECHARGE_MULTI_SCENE("repay_all_recharge_multi_scene","全回灌资方不支持多还款场景打包还款" ),
    REPAY_ALL_RECHARGE_FUND_DEDUCT_MULTI_SCENE("repay_all_recharge_fund_deduct_multi_scene","全回灌资方批扣回灌场景发生多还款场景打包还款" ),

    REPAY_TRIAL_RECHARGE_TYPE_NO_UNIQUE_ERROR("repay_trial_recharge_type_no_unique", "同还款场景下，单订单多分期回灌类型不一致"),//


    ;

    // key必须【小写】
    private String key;

    private String desc;
}
