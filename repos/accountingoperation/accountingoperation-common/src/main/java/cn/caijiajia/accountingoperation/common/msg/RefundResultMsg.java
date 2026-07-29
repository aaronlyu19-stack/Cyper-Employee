package cn.caijiajia.accountingoperation.common.msg;

import lombok.*;

import java.util.Date;

/**
 * 退款结果 MQ 消息体（repayengine → accountingoperation）
 * <p>
 * 字段与 repayengine 的 cn.caijiajia.repayengine.common.msg.RefundResultMsg 保持一致
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RefundResultMsg {

    /**用户标识*/
    private String uid;

    /**对应申请还款号*/
    private String repayApplyNo;

    /**对应订单号*/
    private String orderNo;

    /**退款流水号*/
    private String refundBillNo;

    /**退款类型: EARLY_SETTLE-提前结清返现, LEND_COUPON-借款优惠券返现*/
    private String refundType;

    /**支付类型: DEBIT-溢缴款, DEBIT_CARD-银行卡*/
    private String payType;

    /**退款账号（溢缴款时为账户号，银行卡时为银行卡号）*/
    private String payNo;

    /**返现时间（返现结果时间）*/
    private Date refundResultDate;

    /**返现成功金额（单位：分）*/
    private Integer refundAmount;

    /**退款状态: SUCCESS-成功, FAILURE-失败*/
    private String  refundStatus;

    /**描述*/
    private String desc;

    /**退款场景: EARLY_SETTLE-提前结清返现, INVOICE_QUERY-发票查询退款*/
    private String refundScene;
}
