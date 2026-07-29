package cn.caijiajia.fundcore.enums;

public enum TransType {
    LEND,
    DEDUCT,
    REPAY,
    PART_REPAY,
    INCOME,
    USER_PAY,
    MERCHANT_PAY,
    OFFLINE_REPAY,
    BATCH_USER_PAY,
    REFUND,
    REFUND_PART,
    REFUND_ALL,
    REPAY_ALL,
    /** 撞库， 撞库场景，TransType记录为CREDIT_ADMISSION */
    CREDIT_ADMISSION,
    /**
     * 授信流程中二次撞库
     */
    SECONDARY_ADMISSION,
    LEND_ADMISSION,
    /** 批扣， 大多数场景适用于资方批扣，记录日志日志，TransType记录为BATCH_DEDUCT */
    BATCH_DEDUCT,
    /** 同步还款，适用于向资方发起同步还款信息,TransType则记录SYNC_REPAY */
    SYNC_REPAY,
    /** 回购，适用于向资方接口主动发起回购请求， TransType记录BUY_BACK */
    BUY_BACK,
    /** 资方准入*/
    FUND_LOAN_CHECK,
    /** 代偿or回购之后客户还款,TransType则记录DEBT_REPAY */
    DEBT_REPAY,
    /** 资方准入*/
    SYNC_LOAN_PLAN,
    /** 用户状态校验 */
    USER_STATUS_CHECK,
    /**
     * 减免后推送信息流
     */
    DERATE_REPAY,
    /** 担保方授信 */
    GUARANTOR_CREDIT,
    /** 担保方放款 */
    GUARANTOR_LOAN
}
