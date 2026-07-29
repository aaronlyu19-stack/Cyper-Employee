package cn.caijiajia.lendengine.service.lend.v3.bizflow.util;

public class LendRouteV3Constants {
    public static final String PROCESS_KEY = "processKey";
    public static final String PROCESS_FULL = "fullProcess";
    public static final String PROCESS_ST = "stProcess";
    public static final String PROCESS_AD = "adProcess";
    public static final String PROCESS_TEST = "testProcess";
    // 预借款试算环节（此时风险审核中，不需要路由出资方）
    public static final String PROCESS_PL = "preLoanProcess";
    public static final String ST_HIT_CACHE_KEY = "isStHitCache";
    public static final String PROCESS_ROUTE_WAY_KEY = "lendRouteWay";

    public static final String PROCESS_RETRY_KEY = "v3ProcessRetry";
    public static final String PROCESS_RETRY_FULL = "fullRetry";

    public static final String YI_DUN_DECISION_STATUS_ACCEPT = "accept";
    public static final String YI_DUN_DECISION_STATUS_REJECT = "reject";
    public static final String YI_DUN_DECISION_RESULT = "decisionResult";
    public static final String YI_DUN_ROUTE_RESULT = "RouteResult";


    public static final String HENGINE_ROUTER_EXECUTE_ERROR = "HERouterExecuteError";

    public static final String YI_DUN_STRATEGY_BANK_LIST_KEY = "availableAssetIdList";

    public static final String YI_DUN_AD_PROCESS_START_TIME = "adProcessStartTime";
    public static final String YI_DUN_ST_PROCESS_START_TIME = "stProcessStartTime";
    public static final String GET_INPUT_TIME_COST = "preGetInputItemCost";

    /**
     * 重资产路由
     */
    public static final String MAIN_PROCESS_KEY = "PF-20201104101455";

    /**
     * 轻资产兜底路由策略
     */
    public static final String LIGHT_ROUTE_BOTTOM_PROCESS_KEY = "PF-20220523062302";
    public static final String ST_PROCESS_KEY = "PF-20201104112348";

    public static final String ST_PROCESS_FLAG = "stProcessFlag";
    public static final String ST_PROCESS_P = "P";
    public static final String ST_PROCESS_D = "D";
    /**
     * 没有可用的营销方案
     */
    public static final String ST_PROCESS_F = "F";

    public static final String ST_PROCESS_STRATEGY_WAY = "stProcessStrategyWay";
    public static final String ST_PROCESS_STRATEGY_WAY_ROUTER = "routerWay";
    public static final String ST_PROCESS_STRATEGY_WAY_YI_DUN = "yiDunWay";

	public static final String LOG_V3_WARN_V3_BIZ_KEY = "log_monitor_le_v3_biz_key";
	public static final String LOG_MONITOR_DEFAULT_ASSET_BIZ_KEY = "log_monitor_default_asset_biz_key";
	public static final String LOG_MONITOR_TC_V3 = "logMonitorTcV3";
	public static final String LOG_MONITOR_AD_V3 = "logMonitorAdV3";
	public static final String LOG_MONITOR_AD_V3_POLL = "logMonitorAdV3Poll";
	public static final String LOG_MONITOR_ASSET_V3 = "logMonitorAssetV3";
	public static final String LOG_MONITOR_AFTER_AD_1_V3 = "logMonitorAfterAd1V3";
	public static final String LOG_MONITOR_AFTER_AD_1_V3_POLL = "logMonitorAfterAd1V3Poll";
	public static final String LOG_MONITOR_AFTER_TC_1_V3 = "logMonitorAfterTc1V3";
	public static final String LOG_MONITOR_SPARKING_1_V3 = "logMonitorSparkingV3";

    public static final String LOG_MONITOR_SPARKING_MODEL_SCORE_V3 = "logMonitorSparkingModelScoreV3";
    public static final String LOG_MONITOR_FINAL_MODEL_SCORE_V3 = "logMonitorFinalModelScoreV3";
    public static final String LOG_MONITOR_DEFAULT_FUND_LEND_MODE_ERR = "logMonitorDefaultFundLendModeErr";
    //S3 JSON表名
    //logMap
    public static final String TABLE_ROUTE_V3_LOG_NAME = "ROUTE_V3_LOG_MAP";

    public static final String LOG_V3_WARN_LEND_V3_CONSUME = "log_monitor_le_v3_consume_biz_key";
    public static final String TEST_ASSET_BANK = "testBank";
    public static final String INS_NOR = "NOR";

    public static final String BLOCKED = "BLOCKED";
    public static final String EMPTY = "EMPTY";
    public static final String END = "END";
    public static final String EMPTY_STRING = "";
    public static final String ERROR = "D#999";


    public static final String ROUTER_WAY_ER = "ER";
    public static final String ROUTER_WAY_RO = "RO";
    public static final String ROUTER_WAY_AI = "AI";
    public static final String ROUTER_GRAY_YD = "AD_YD";
    public static final String ROUTER_GRAY_ER = "AD_ER";
    public static final String ROUTER_GRAY_SP = "AD_SP";
    public static final String ROUTER_GRAY_DECISION = "AD_DECISION";
    public static final String CAMPAIGN_LOAN_DOWN_CONFIG = "campaignLoanDown";
    public static final String LIGHT_STRATEGY_DOWN_CONFIG = "lightStrategyDown";

    /**
     * 决定准入走那条线
     */
    public static final String AD_ROUTE_WAY = "adRouteWay";

    /**
     * 可用资方列表(asset_bank_list)
     */
    public static final String ASSET_BANK_LIST = "a_b_l";
    /**
     * 资方对应客群
     */
    public static final String ASSET_BANK_USR_LIST = "a_b_u";
    /**
     * 资方历史通过率
     */
    public static final String ASSET_BANK_PASS_RATE = "a_b_p_r";
    /**
     * 资方模型分
     */
    public static final String ASSET_BANK_MODEL_SCORE = "a_b_m_s";
    /**
     * 资方权重
     */
    public static final String ASSET_BANK_WEIGHT = "a_b_w";
    /**
     * 资方已放金额
     */
    public static final String ASSET_BANK_LENT_AMOUNT = "a_b_l_am";

    /**
     * 资方头寸
     */
    public static final String ASSET_BANK_MAX_AMOUNT = "a_b_mx_am";

    /**
     * 进件申请金额
     */
    public static final String WILL_LEND_AMOUNT = "wi_l_am";

    public static final String RESULT = "result";

    public static final String DETAIL = "detail";

    /**
     * 外部请求输入项前缀
     */
    public static final String EXT_INPUT_PRE = "LE_EXT_INPUT_";


    /**
     * 重资产路由策略结果为空
     */
    public static final String HEAVY_ROUTE_STAGE_RESULT_EMPTY = "heavyRouteStageResultEmpty";
    /**
     * 轻资产兜底路由策略相关配置
     */
    public static final String LIGHT_OUT_ROUTE_DECISION_ACTUAL_ANNUAL_FEE_RATE = "decision_req_actualAnnualFeeRate";
    public static final String LIGHT_OUT_ROUTE_DECISION_LEND_AMOUNT = "decision_lend_amount";
    public static final String LIGHT_OUT_ROUTE_DECISION_STAGE = "r_pricing_r_StageAnnualRate";

}
