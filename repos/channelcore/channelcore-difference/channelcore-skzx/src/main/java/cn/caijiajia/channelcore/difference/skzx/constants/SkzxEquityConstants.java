package cn.caijiajia.channelcore.difference.skzx.constants;

/**
 * 360数科智信权益常量
 *
 * @author liuchenglong
 * @date 2025-07-31 17:10
 */
public class SkzxEquityConstants {

    private SkzxEquityConstants() {
        // 私有化构造
    }

    /**
     * 初始化
     */
    public static final String INIT = "INIT";
    /**
     * 开通
     */
    public static final String OPEN = "OPEN";
    /**
     * 退款中
     */
    public static final String REFUNDING = "REFUNDING";
    /**
     * 退款
     */
    public static final String REFUND = "REFUND";
    /**
     * 失效
     */
    public static final String EXPIRED = "EXPIRED";
    /**
     * 关闭
     */
    public static final String CLOSED = "CLOSED";


    /**
     * 客户允许售卖权益卡：BP
     */
    public static final String SUPPORT_MODEL_BP = "BP";
    /**
     * 客户无法售卖权益：OP
     */
    public static final String SUPPORT_MODEL_OP = "OP";

    /**
     * OB：勾选权益
     */
    public static final String CHECK_MODEL_OB = "OB";

    /**
     * OP：不勾选权益
     */
    public static final String CHECK_MODEL_OP = "OP";

    /**
     * 权益模式下借据年利率，支持权益模式下必填，浮点数，如利率为5‰，则传0.005，精度最大6位
     */
    public static final String EQUITY_BEN_LOAN_YEAR_RATE = "0.2399";

    /**
     * 权益模式下权益费标识，ONLY:仅仅还权益费
     */
    public static final String SERVICE_FEE_REPAY_ONLY = "ONLY";

    /**
     * 权益模式下权益费标识，NON:不含权益费
     */
    public  static final String SERVICE_FEE_REPAY_NON = "NON";
}
