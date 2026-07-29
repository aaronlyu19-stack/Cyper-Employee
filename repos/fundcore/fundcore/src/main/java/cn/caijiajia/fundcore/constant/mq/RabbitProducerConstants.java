package cn.caijiajia.fundcore.constant.mq;

public class RabbitProducerConstants {


    /**
     * 授信信息变更
     */
    public static final String EXCHANGE_FUNDCORE_CREDIT_CHANGE_MSG = "fundcore.credit.changeMsg";

    /**
     * 授信信息变更
     */
    public static final String EXCHANGE_FUNDCORE_VERIFY_CARD_MSG = "fundcore.verify.card.changeMsg";

    /**
     * 二清实结算通知
     */
    public static final String EXCHANGE_FUNDCORE_CLEAR_ACTUAL_SETTLEMENT = "fundcore.exchange.clear.actual.settlement";

    /**
     * 证明上送结果消息
     */
    public static final String EXCHANGE_FUNDCORE_CERT_BATCH_UPLOAD_RESULT_MSG = "fundcore.exchange.cert.upload.result";


    /**
     * 清结算分期变更汇总消息
     */
    public static final String EXCHANGE_FUNDCORE_CLEARING_SETTLEMENT_PLAN_SUMMARY_MSG = "fundcore.clearing.settlement.plan.summary";

    public RabbitProducerConstants() {
    }

}
