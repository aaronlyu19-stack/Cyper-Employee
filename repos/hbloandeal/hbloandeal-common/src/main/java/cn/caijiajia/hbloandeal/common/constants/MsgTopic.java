package cn.caijiajia.hbloandeal.common.constants;

/**
 * @ClassName MsgTopic
 * @Author wangzhenbin
 * @Date 2019/6/19 9:35 AM
 * @Version 1.0
 **/
public class MsgTopic {

    public static final String EXCHANGE_LOANPRODUCT_PRE_LOAN_MSG = "loanproduct.exchange.preLoanMsg";

    //审核放款失败
    public static final String EXCHANGE_LOAN_FAILED = "loan.exchange.loanFailed";

    //银行返回失败
    public static final String EXCHANGE_LOAN_FAILED_BY_BANK = "loan.exchange.loanFailedByBank";

    //还款结果发送
    public static final String EXCHANGE_REPAY_V2_RESULT_MSG = "hbloandeal.exchange.repayV2ResultMsg";

    /**
     * 结清证明消息
     */
    public static final String EXCHANGE_SETTLE_CERTIFICATE = "hbloandeal.exchange.settleCertificate";

    /**
     * 结清证明消息发送到客服系统
     */
    public static final String EXCHANGE_SETTLE_CERTIFICATE_CUSTOMER_SERVICE = "hbloandeal.exchange.settleCertificateCustomerService";

    /**
     * 结清证明神策监控
     */
    public static final String EXCHANGE_SETTLE_CERTIFICATE_SENSOR = "hbloandeal.exchange.settleCertificateSensor";

}
