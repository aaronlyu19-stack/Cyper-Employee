package cn.caijiajia.paymentengine.common.constant;

/**
 * @version 1.0.0
 * @date 2021/9/26
 */
public class MessageTopic {
    /**
     * 发送查询银联卡bin得到的卡信息
     */
    public static final String EXCHANGE_CARD_BIN_RESULT = "paymentengine.exchange.cardbin.result";
    /**
     * 绑卡结果消息
     */
    public static final String PAYMENTENGINE_EXCHANGE_BINDCARD_RESULT = "paymentengine.exchange.bindcard.result";

    /**
     * 设置默认卡消息
     */
    public static final String PAYMENTENGINE_EXCHANGE_BIND_DEFAULTCARD = "paymentengine.exchange.bind.defaultCard";


}
