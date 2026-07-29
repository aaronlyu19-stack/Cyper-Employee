package cn.caijiajia.repayengine.common.msg;

import lombok.*;

import java.util.Date;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RefundResultMsg {

    /**用户标示*/
    private String uid;
    /**
     * 对应申请还款号
     */
    private String repayApplyNo;
    /**
     * 对应订单号
     */
    private String orderNo;

    /**
     * 退款流水号
     */
    private String refundBillNo;
    /**
     * 退款类型
     * EARLY_SETTLE  提前结清返现
     * LEND_COUPON   借款优惠券返现
     *
     */
    private String refundType;
    /**
     * 退款类型
     * DEBIT  溢缴款
     * DEBIT_CARD   银行卡
     *
     */
    private String payType;

    /**
     * 退款账号号，不同类型含义不同
     * DEBIT  溢缴款时为账户号
     * DEBIT_CARD   银行卡时为银行卡号
     *
     */
    private String payNo;

    /**
     * 返现时间(返现结果时间)
     */
    private Date refundResultDate;

    /**
     * 返现成功金额(单位是-分)
     */
    private Integer refundAmount;

    /**
     * 一般为以下两种状态:
     * SUCCESS, FAILURE
     */
    private String refundStatus;

    /**
     * 描述
     */
    private String desc;

    /**
     * 退款场景
     * EARLY_SETTLE  提前结清返现
     * INVOICE_QUERY 发票查询退款
     */
    private String refundScene;

}
