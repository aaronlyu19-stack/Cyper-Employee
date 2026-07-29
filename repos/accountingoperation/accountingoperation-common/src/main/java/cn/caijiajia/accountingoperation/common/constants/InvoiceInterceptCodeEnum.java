package cn.caijiajia.accountingoperation.common.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 开票拦截编码枚举
 */
@Getter
@AllArgsConstructor
public enum InvoiceInterceptCodeEnum {

    ORDER_NOT_FOUND("ORDER_NOT_FOUND", "未查询到对应订单记录（如轻资产订单）"),
    QUERY_RECORD_NOT_FOUND("QUERY_RECORD_NOT_FOUND", "查询记录不存在"),
    REPAY_AMT_ZERO("REPAY_AMT_ZERO", "订单当前无有效还款金额"),
    PAID_AMOUNT_ZERO("PAID_AMOUNT_ZERO", "订单当前无有效还款金额"),
    SPECIAL_RULE_REFUND_NOT_READY("SPECIAL_RULE_REFUND_NOT_READY", "订单命中特殊业务规则，未完成对应算费接口调用及重试流程"),
    PENDING_REFUND_EXISTS("PENDING_REFUND_EXISTS", "订单存在应退但尚未完成退款的还款返现金额"),
    REFUND_AMOUNT_BELOW_MIN("REFUND_AMOUNT_BELOW_MIN", "退款金额低于最低退款限额"),
    REFUND_MANUAL_REQUIRED("REFUND_MANUAL_REQUIRED", "存在还款返现应退未退金额，需人工介入"),
    REFUND_INVOKE_FAILED("REFUND_INVOKE_FAILED", "退款支付渠道代付失败，客户银行卡异常"),
    FEE_CALC_FAILED("FEE_CALC_FAILED", "算费服务调用失败"),
    REFUND_PROCESSING("REFUND_PROCESSING", "退款已发起，等待退款结果"),
    REFUND_CALLBACK_SUCCESS("REFUND_CALLBACK_SUCCESS", "退款成功"),
    REFUND_CALLBACK_FAILED("REFUND_CALLBACK_FAILED", "退款失败"),
    REFUNDING_ORDER_EXISTS("REFUNDING_ORDER_EXISTS", "订单当前已有处于执行中的退款流程"),
    LOAN_QUERY_FAILED("LOAN_QUERY_FAILED", "查询核心订单信息失败"),
    INVOICE_QUERY_SUBMIT_FAILED("INVOICE_QUERY_SUBMIT_FAILED", "DP 数据查询任务提交失败"),
    SYSTEM_ERROR("SYSTEM_ERROR", "系统异常"),
    ;

    private final String code;
    private final String desc;
}
