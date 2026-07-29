package cn.caijiajia.payment.common.constant;

/**
 * @author roderickWang
 * @date 2/23/17
 */
public class MessageQueueTopic {

    public static final String APP_PAY_CALLBACK = "payment.exchange.appPayCallBack";

    public static final String MERCH_PAY_RESULT = "payment.exchange.merchPayResult";

    public static final String USER_PAY_RESULT = "payment.exchange.userPayResult";

    /**
     * 发送支付信息到魔方
     */
    public static final String SEND_PAY_MONITOR_INFO = "payment.exchange.sendPayMonitorInfo";

    /**
     * 发送邮件
     */
    public static final String EMAIL = "payment.exchange.email";

    private MessageQueueTopic() {
    }
}
