package cn.caijiajia.loancore.common.constant;

/**
 * <pre>
 * 通用常量配置
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/22
 */
public class Constants {

    /**
     * 默认支付订单外部流水号
     */
    public static final String DEFAULT_ORIG_ORDER_ID = "-1";
    /**
     * 默认推送台账事件ID
     */
    public static final Integer DEFAULT_EVENT_ID = 1;
    /**
     * 默认订单期数
     */
    public static final Integer DEFAULT_TERM_NO = 1;
    /**
     * 默认订单结清期数
     */
    public static final Integer DEFAULT_PAID_TERM_NO = 0;
    /**
     * 默认jpa版本号
     */
    public static final Integer DEFAULT_JPA_VERSION = 0;
    /**
     * 默认账龄
     */
    public static final String AGE_CD_0 = "0";
    /**
     * 默认资金包
     */
    public static final String DEFAULT_ASSET_ID = "*";
    /**
     * 默认渠道
     */
    public static final String DEFAULT_CHANNEL_ID = "*";

    public static final String UNCHECK_FLAG = "UNCHECK";

    /**
     * 联合贷子订单序列号key
     */
    public static final String JOINT_SUB_BILL_NO_KEY = "joint_sub_bill_no";

    /**
     * 联合贷子订单号固定标识
     */
    public static final String JOINT_SUB_BILL_NO_FLAG = "J";
}
