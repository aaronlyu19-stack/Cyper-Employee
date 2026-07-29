package cn.caijiajia.lendengine.constant;

/**
 * @author zengxiaojie
 */
public class LendengineConstants {

    /**
     * 借款路由传给路由的唯一序列号，
     */
    public final static String DECISIONFLOW_BIZSERIAL = "decisionflow_bizserial";

    public final static String API_ASSET_PPD = "API_ASSET_PPD";

    /**
     * 反欺诈账号策略key
     */
    public final static String SAFE_ACCOUNT_STRATEGY_ID = "AF_ACCOUNT_TRADE_CHECK";

    /**
     * 策略返回执行项key
     */
    public final static String SAFE_ACCOUNT_STRATEGY_CHECK_CODE = "PR_aftloan_safe_check";

    /**
     * 策略返回增验原因码
     */
    public final static String SAFE_ACCOUNT_STRATEGY_REASON_CODE = "AF_safe_check_reasoncode";

    /**
     * 策略返回增验原因
     */
    public final static String SAFE_ACCOUNT_STRATEGY_REASON = "AF_safe_check_reason";

    /**
     * 策略返回  认证通过后是否需要人脸
     */
    public final static String SAFE_ACCOUNT_STRATEGY_FACE_CHECK = "PR_aftloan_face_check";

    /**
     * 策略返回 本次常规验证连续失败次数预判值
     */
    public final static String SAFE_ACCOUNT_STRATEGY_FACE_COUNT = "PR_aftloan_face_count";

    /**
     * 默认策略 - 人脸
     */
    public final static String DEFAULT_STRATEGY_FACE = "1";
    public static final String LIGHT_PRE_LOAN_MIN_LIMIT = "preLoanMinLimit";
    public static final String LIGHT_PRE_LOAN_MAX_LIMIT = "preLoanMaxLimit";
    public static final String UID = "uid";
    public static String REPAYMENT_WAY_TYPE = "ANY_REPAY";
    public static String LEND_STEP_LEND_MATCH = "LEND_MATCH";
    public static String LEND_STEP_LEND_ROUTE = "LEND_ROUTE";

    public static final String INPUT = "input";

    public static final String ASSET_BANK = "assetBank";

}
