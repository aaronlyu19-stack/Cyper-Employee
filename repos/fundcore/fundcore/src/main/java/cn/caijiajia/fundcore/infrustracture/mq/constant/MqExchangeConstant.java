package cn.caijiajia.fundcore.infrustracture.mq.constant;

/**
 * EXCHANGE名称
 *
 * @Author wangjingyuan
 * @Date 2019-06-19 19:25
 * @Version 1.0
 **/
public abstract class MqExchangeConstant {

    /**
     * esign
     */
    public static final String ESIGN_EXCHANGE_NAME = "esign.exchange.sign";

    /**
     * 协议回灌
     */
    public static final String EXCHANGE_ESIGN_SECOND = "esign.exchange.secondSign";

    /**
     * 待结清
     */
    public static final String EXCHANGE_SETTLEMENT = "accountsettlement.exchange.specialSettlementNotice";

    /**
     * 轻资产订单结清时：抛出结清消息
     */
    public static final String EXCHANGE_ORDER_PAYOFF = "fundcore.exchange.orderPayOff";

    /**
     * 还款结果消息，根据状态区分成功、失败
     */
    public static final String EXCHANGE_REPAY_RESULT = "fundcore.exchange.repayResult.msg";

    /**
     * 授信完成消息
     */
    public static final String EXCHANGE_CREDIT_FINISH_RESULT = "fundcore.exchange.credit.finish.msg";

    /**
     * 订单业务流节点状态
     */
    public static final String EXCHANGE_BIZ_FLOW_STATUS_CHANGE = "fundcore.exchange.bizFlow.status.msg";



    /**
     * 批扣回调通知时间
     */
    public static final String EXCHANGE_BATCH_NOTIFY = "usr_rpy_ast_at_ddt";

    /**
     * 对资文件上传消息
     */
    public static final String EXCHANGE_FUND_FILE_TRANSFER = "fundcore.exchange.fund.file.transfer";

    /**
     * 灰度对比消息
     */
    public static final String EXCHANGE_GRAY_COMPARE = "fundcore.exchange.gray.compare";

}
