package cn.caijiajia.paymentengine.common.constant;

/**
 * @author wuxiaoxing
 * @create 2019-02-12 09:51
 */
public class EventType {
    /**
     * 交易查询
     */
    public static final String EVENTTYPE_PAYTRADE_QUERY = "paymentengine.paytradequery";

    /**
     * 重试补偿
     */
    public static final String EVENTTYPE_PAYTRADE_COMPENSATE = "paymentengine.paytradecompensate";

    /**
     * 打款查询
     */
    public static final String EVENTTYPE_DEPOSITY_QUERY = "paymentengine.depositytradequery";

}
