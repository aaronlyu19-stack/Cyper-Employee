package cn.caijiajia.feecalculator.common.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 统一管理的返回码,本枚举类包含迁移自的ErrorResponses 常量类
 * 原有设计不能实现 code-value 的对应，后续强烈建议定义错误码时同时定义 c-v 对
 *
 * @author lujie
 * @date 2019-04-18 16:53:18
 */
@AllArgsConstructor
@Getter
public enum ErrorCode {
    ERR_DEFAULT(1001, "默认返回码"),

    ERR_CHECK_ARGUMENT(1000000,"校验失败"),
    ERR_CHECK_NOT_NULL(1000002,"非空校验失败"),
    ERR_CHECK_IS_NULL(1000003,"空校验失败"),
    ERR_IS_TRUE(1000004,"校验失败"),
    ERR_IS_FALSE(1000005,"校验失败"),
    ERR_NOT_EMPTY(1000006,"校验失败"),
    ERR_NOT_BLANK(1000007,"校验失败"),
    ERR_IS_INSTANCE_OF(1000008,"校验失败"),
    ERR_IS_ASSIGNABLE_FROM(1000009,"校验失败"),
    ERR_DOES_NO_CONTAIN(1000010,"校验失败"),
    ERR_FAIL(1000011,"校验失败"),
    ERR_ASSERT_EQUALS(1000012,"校验失败"),
    ERR_ASSERT_NOT_EQUALS(1000013,"校验失败"),
    ERR_ASSERT_SAME(1000014,"校验失败"),
    ERR_ASSERT_NOT_SAME(1000015,"校验失败"),

    ERR_NO_CALC_TYPE_CODE(2001, "未找到对应的算息方式!"),
    ERR_ANNUAL_FEE_RATE_MSG(2002, "annualFeeRate值异常"),
    ERR_NO_CALC_TYPE(2003, "不支持的算息类型type"),
    ERR_CLEARING_BOOK_STAGE_PLAN(2004, "一清/二清清分分期信息异常"),
    ERR_CLEARING_REPAYMENT_STAGE_PLAN(2005, "放款清分异常"),
    ERR_CLEARING_ORDER_MONTHLY_STAGE_PLAN(2006, "月末清分异常"),
    ERR_CLEARING_ORDER_FUND_TYPE(2007, "资产类型不正确"),
    ERR_LEND_TRIAL_ACCOUNT_CONFIG(10001,"账户配置信息异常"),
    ERR_LEND_TRIAL_SYNC_DATA(10002,"回灌数据异常"),
    ERR_STAGE_CONFIG(10022,"期数异常"),
    UND_CONF_ACCOUNTING_PROCESS_MUL_REFUND_CONFIG_ERROR(2008, "资金配置中心退款配置有误"),
    ERR_PRODUCT_FACTORY(3001, "产品工厂费率配置有误"),
    ERR_LOAN_DOWN_CONFIG(6001, "借款解析配置错误"),
    ERR_LEND_CONFIG(6002, "借款月末配置错误"),
    ERR_PARAM_INVALID(7008, "参数校验异常"),
    ERR_ANNUAL_FEE_RATE_AND_BANK(3003,"用户费率异常，请检查"),
    ERR_COMPONENT_REPAY_AMOUNT(3001, "成分还款金额大于应收金额"),
    ERR_ADJUST_PLAN_AMOUNT_NOT_MATCH(3001, "试算原始分期和最终分期剩余金额不一致"),
    NO_SUB_PRODUCT(7000, "子产品不存在"),
    NO_PRODUCT(7001, "产品不存在"),
    ERR_COUPON_CONFIG(7002, "优惠券配置异常"),
    ERR_CALL_LEND_TRIAL(8001, "调试算接口异常"),
    COMMON_BIZFLOW_NOT_FOUND(9006, "没有找到与请求匹配的的业务处理流"),
    ERR_RETURN_BIZ_FLOW_NODE(10001, "没有找到bizFlow吗"),
    ERR_RETURN_ORDERED_ITEM(10002, "产品工厂冲销顺序异常"),
    ERR_REPAYMENT_TRAIL(10003, "还款试算异常"),
    ERR_VIRTUALLY_REPAYMENT_TRAIL(11003, "虚拟还款试算异常"),
    ERR_INCOME_TRAIL(10004, "入账试算异常"),
    ERR_BANK_PLAN_TRAIL_NOT(10014, "资方回灌计划缺失异常"),
    BANK_PLAN_INCOME_AMOUNT_NOT_MATCH(10015, "回灌计划入账金额和还款金额不匹配异常"),
    BANK_PLAN_REPAY_AMOUNT_NOT_MATCH(10016, "回灌计划实还金额与实际还款金额不匹配"),

    SPARKING_DEFAULT_ERR(10010, "sparking计算公式异常"),
    SPARKING_DEDUCT_ERR(10005, "sparking扣款单异常"),
    SPARKING_DEDUCT_INCOME_AMT_ERR(10015, "sparking扣款单入账金额异常"),
    SPARKING_AMT_ERR(10006, "sparking计算AMOUNT错误"),
    SPARKING_COM_ERR(10007, "sparking计算成分不恒等"),
    SPARKING_SUB_COM_ERR(10007, "sparking计算子成分不恒等"),
    SPARKING_NEG_ERR(10008, "sparking计算金额负数"),
    SPARKING_DEMOTION_ERR(10009, "sparkling异常，降级处理"),

    BIZFLOW_COUPON_DEDUCT_RESP_ERR(20001,"validBillBizFlowResp:优惠券试算结果不一致!"),
    BIZFLOW_DEDUCT_RESP_ERR(20002,"validBizFlowResp:试算结果验证不一致!"),
    BIZFLOW_DEDUCT_RESP_SIZE_ERR(200021,"validBizFlowResp:试算结果个数验证不一致!"),
    BIZFLOW_DEDUCT_DETAIL_ERR(20003,"validDeductDetail:试算明细验证不一致!"),
    BIZFLOW_DEDUCT_ORDER_ERR(20004,"validDeductOrder:试算结果订单明细验证不一致!"),
    BIZFLOW_DEDUCT_ORDER_EARLY_SETTLE_ERR(200041,"validDeductOrder:试算结果订单明细提前结清总金额验证不一致!"),
    BIZFLOW_DEDUCT_PLAN_ERR(20005,"validDeductOrder:试算结果分期明细验证不一致!"),
    BIZFLOW_DEDUCT_PLAN_COMP_ERR(20006,"validDeductOrder:试算结果分期成分明细验证不一致!"),
    BIZFLOW_DEDUCT_PLAN_COMP_DEDACT_ERR(200061,"validDeductOrder:试算结果分期成分缺失异常!"),
    BIZFLOW_DEDUCT_PLAN_SETTLE_ERR(20007,"validDeductOrder:试算结果分期明细提前结清手续费验证不一致!"),
    BIZFLOW_DEDUCT_DETAIL_COUPON_AMT_ERR(20008,"validDeductDetail:试算明细优惠金额验证不一致!"),
    BIZFLOW_DEDUCT_DETAIL_TYPE_ERR(20009,"validDeductDetail:试算明细扣款单类型验证不一致!"),
    BIZFLOW_DEDUCT_DETAIL_ORDER_COUNT_ERR(20010,"validDeductDetail:试算明细扣款订单数验证不一致!"),

    BIZFLOW_ORDER_RESP_ERR(20011,"validOrderResult:订单结果验证不一致!"),
    BIZFLOW_ORDER_RESP_SIZE_ERR(200111,"validOrderResult:订单结果个数验证不一致!"),
    BIZFLOW_ORDER_RESP_EP_SIZE_ERR(200111,"validOrderResult:还享花多订单结果个数验证不一致!"),
    BIZFLOW_ORDER_PLAN_ERR(20012,"validOrderResult:订单结果分期明细验证不一致!!"),
    BIZFLOW_ORDER_PLAN_COMP_ERR(20013,"validOrderResult:订单结果分期成分明细验证不一致!"),
    BIZFLOW_ORDER_PLAN_SETTLE_ERR(20014,"validOrderResult:订单结果分期明细提前结清手续费验证不一致!"),
    BIZFLOW_ORDER_SETTLE_TYPE_ERR(20015,"validOrderResult:订单结果结清类型验证不一致!"),
    BIZFLOW_ORDER_COUPON_AMT_ERR(20016,"validOrderResult:订单结果优惠金额验证不一致!"),
    BIZFLOW_ORDER_PLAN_PRINCAL_ERR(20017,"validOrderResult:获取已入账订单验证不一致异常!"),
    BIZFLOW_ORDER_REAL_TOT_AMT_ERR(20018,"validOrderResult:订单结果实还金额验证不一致!"),

    BIZFLOW_ORDER_CONTAIN_BILL(20100,"账单制订单通过分期制入口还款，暂不校验"),

    BIZFLOW_ORDER_COUP_SETTLE_ERR(20018,"优惠券提前结清场景，公式已变更，不校验"),

    BIZFLOW_DEDUCT_SUM_ORDER_ERR(200021,"validSumDeductOrder:试算结果订单明细汇总验证不一致!"),
    BIZFLOW_DEDUCT_SUM_PLAN_ERR(20022,"validSumDeductOrder:试算结果分期明细汇总验证不一致!"),
    BIZFLOW_DEDUCT_SUM_PLAN_COMP_ERR(20023,"validSumDeductOrder:试算结果分期成分明细汇总验证不一致!"),

    BIZFLOW_ORDER_SUM_REPAY_AMOUNT_ERR(20031,"validSumOrderResult:订单结果分期汇总金额验证不一致!!"),
    BIZFLOW_ORDER_SUM_PLAN_COMP_ERR(20032,"validSumOrderResult:订单结果分期汇总AMOUNT成分明细验证不一致!"),

    BIZFLOW_DEDUCT_SUM_REPAY_AMOUNR_ERR(20033,"validOrderResult:扣款单总入账金额验证不一致!"),
    BIZFLOW_ORDER_SUM_REPAY_AMOUNR_ERR(20034,"validOrderResult:订单结果总入账金额验证不一致!"),
    BIZFLOW_ORDER_AND_PLAN_PRIN_DIFF_ERR(20035,"分期本金与订单借款本金不一致!"),


    ERR_REPAY_STMT_NOT_EXIST(1000001,"还款账期不存在"),
    ERR_REPAY_NOT_TERM(1000002,"无待还分期"),
    ERR_REPAY_STMT_NOT_INPUT_TERM(1000003,"还款账期无指定订单、分期"),
    ERR_REPAY_RECHARGE_MULTI_SCENE(1000004,"全回灌资方不支持多还款场景打包还款"),
    ERR_REPAY_REPAY_PLAN_MULTI_SCENE(1000005,"同一分期不支持多还款模式同时还款"),

    ERR_CONFIG_AMC_AND_SUB_WARRANTY(1000006,"配置异常，AMC模式和双保费模式无法同时支持"),
    ;

    private int code;
    private String value;
}
