package cn.caijiajia.payment.common.enums;

/**
 * 支付系统关键能力埋点编号
 */
public class FlowNodeConstant {

    /**
     * 协议签约-预签约
     */
    public static final String SIGN_CONTRACT_PRE_VALIDATION_CARD_CODE = "00004";

    /**
     * 代付-过策略前
     */
    public static final String MERCH_PAY_TACTICS_CODE = "00001";

    /**
     * 代付-申请前
     */
    public static final String MERCH_PAY_APPLY_CODE = "00002";

    /**
     * 代收申请
     */
    public static final String USER_PAY_APPLY_CODE = "11705";

    /**
     * 交易结果查询
     */
    public static final String SEARCH_LOG_CODE = "11706";

}
