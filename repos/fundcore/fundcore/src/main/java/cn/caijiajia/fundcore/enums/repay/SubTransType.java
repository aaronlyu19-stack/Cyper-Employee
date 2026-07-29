package cn.caijiajia.fundcore.enums.repay;

/**
 * @author : majunchi 
 * create at:  2022/11/15  10:36
 * @description: 入账子类型
 * */
public enum SubTransType {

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
    LEND_ADMISSION,
    /** 批扣， 大多数场景适用于资方批扣，记录日志日志，TransType记录为BATCH_DEDUCT */
    BATCH_DEDUCT,
    /** 同步还款，适用于向资方发起同步还款信息,TransType则记录SYNC_REPAY */
    SYNC_REPAY,
    /** 代偿，适用于向资方接口主动发起代偿请求， TransType记录COMPENSATORY */
    COMPENSATORY,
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
    DERATE_REPAY

}
