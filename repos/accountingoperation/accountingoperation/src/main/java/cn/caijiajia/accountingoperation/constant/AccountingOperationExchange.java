package cn.caijiajia.accountingoperation.constant;

public class AccountingOperationExchange {

    public static final String EXCHANGE_ACCOUNTING_ADJUST = "accountingoperation.exchange.rebuildAdjust";

    /**
     * 人工扣款结果消息，触达类消息
     */
    public static final String EXCHANGE_REPAY_INFO = "loan.exchange.repayInfo";

    /**
     * 线下还款每日发送邮件给指定人-交换机
     */
    public static final String EMAIL_EXCHANGE = "accountingoperation.exchange.email";

    /**
     * AO还款发送短信-交换机
     */
    public static final String SMS_REPAY_EXCHANGE = "accountingoperation.exchange.repayMsgWithScene";

    /**
     * 退汇通知交换
     */
    public static final String REMITTANCE_BACK_EXCHANGE = "accountingoperation.exchange.remittanceBack";

    /**
     * 调账工单审批结果通知
     */
    public static final String ADJUST_BPM_RESULT_EXCHANGE = "accountingoperation.exchange.bpmApprove";

    /**
     * 调账结束通知
     */
    public static final String WORK_ADJUST_DONE_EXCHANGE = "accountingoperation.exchange.workAdjust";


    /**
     * 打标结果通知
     */
    public static final String BATCH_TAG_DONE_EXCHANGE = "accountingoperation.exchange.tagResultDeliver";

    /**
     * 订单解除归档通知
     */
    public static final String ORDER_UNARCHIVE_EXCHANGE = "accountingoperation.exchange.orderUnarchive";

    /**
     * 批量挂账消息通知
     */
    public static final String BATCH_CHARGE_UP_EXCHANGE = "accountingoperation.exchange.batchChargeUp";

    /**
     * 开票校验结果通知（accountingoperation → 客服开票系统）
     */
    public static final String INVOICE_CHECK_NOTIFY_EXCHANGE = "accountingoperation.exchange.invoiceCheckNotify";

}
