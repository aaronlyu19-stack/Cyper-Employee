package cn.caijiajia.repayengine.common.constant;

/**
 * @author liMingLiang, updated by lujie
 * @date 2018/11/29
 */
public class MessageTopic {
    /**
     * 统一还款结果消息:一次还款申请的所有扣款单均扣款完成发送
     * 消费者-loanproduct.queue.repayResult
     * 消费者-cnloan.queue.repayResult
     * 消费者-autodeduct.queue.repayResult
     */
    public static final String EXCHANGE_REPAY_RESULT = "repayengine.exchange.repayResult";

    /**
     * 结清返现结果消息
     */
    public static final String EXCHANGE_REFUND_RESULT = "repayengine.exchange.refundResult";

}
