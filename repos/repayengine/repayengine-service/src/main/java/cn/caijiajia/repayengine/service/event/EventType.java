package cn.caijiajia.repayengine.service.event;

/**
 * @author houjun
 * @date 2018/6/5 10:13
 */
public class EventType {
    /**
     * 还款事件类型
     */
    public static final String EVENTTYPE_REPAY_UPDATE = "repayengine.repayUpdate";
    /**
     * IRR36返现事件类型
     */
    public static final String EVENTTYPE_REPAY_REFUND = "repayengine.repayRefund";
    /**
     * 优惠返现事件类型
     */
    public static final String EVENTTYPE_REPAY_REBATE = "repayengine.repayRebate";
    /**
     * 还款结果消息发送
     */
    public static final String EVENTTYPE_MSG_REPAY_RESULT = "repayengine.msg.repayResult";
    /**
     * 扣款结果通知
     */
    public static final String EVENTTYPE_DEDUCT_RESULT_NOTICE = "repayengine.notice.deductResult";
    /**
     * 入账结果通知
     */
    public static final String EVENTTYPE_INCOME_RESULT_NOTIFY = "repayengine.notice.incomeNotify";

    /**
     * 入账结果推送结算
     */
    public static final String EVENTTYPE_INCOME_RESULT_TO_AS = "repayengine.notice.incomeResultToAs";

    /**
     * 公共异步补偿
     */
    public static final String EVENTTYPE_COMMON_COMPENSATE = "repayengine.common.compensate";

}
