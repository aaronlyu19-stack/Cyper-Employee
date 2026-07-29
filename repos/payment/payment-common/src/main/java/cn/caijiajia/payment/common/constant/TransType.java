/**
 *
 */
package cn.caijiajia.payment.common.constant;

/**
 * @author gogogo
 *
 */
public enum TransType {

    /**
     * 代付
     */
    MERCH_PAY,

    /**
     * 还款，代扣
     */
    USER_PAY,

    /**
     * 对公打款
     */
    CORPORATE_MERCH_PAY,

    /**
     * 对公提现
     */
    CORPORATE_WITHDRAW,

    /**
     * 提现
     */
    WITHDRAW,

    /**
     * 信用卡还款
     */
    CREDIT_REPAY,

    /**
     * 代扣签约 sign_log 表数据
     */
    SIGN,

    /**
     * 协议签约 sign_contract_no_log 表数据
     */
    SIGN_CONTRACT,

    /**
     * 验卡， validation_log 表数据
     */
    VALIDATION_CARD,

    /**
     * 微信退款，目前 paymentjob 在使用该配置，后续订单表稳定可以去掉
     */
    /**
     * 退款
     */
    REFUND,

    /**
     * 代付开户
     */
    MERCHPAY_OPEN_ACCOUNT,
}
