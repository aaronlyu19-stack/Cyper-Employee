package cn.caijiajia.lendengine.common.constant;

public class BizFlowConstants {

	public static final String H_CUSTOMER_STRATEGY = "heavyCustomerStrategyService";
	public static final String H_FRONT_CUSTOMER_STRATEGY = "heavyFrontCustomerStrategyService";
	public static final String H_FUND_CONFIG = "heavyFundConfigService";
	public static final String H_FUND_SORT = "heavyFundSortService";
	public static final String H_TC_FILTER_FUND = "heavyTcFilterFundService";
	public static final String H_NARROW_FUND = "heavyNarrowFundService";
	public static final String H_ADMISSION = "heavyAdmissionService";
	public static final String H_BU_SORT = "heavyBuSortService";
	public static final String H_FINAL_SORT = "heavyFinalSortService";
	public static final String H_ASSEMBLY = "heavyAssemblyService";
	public static final String H_FRONT_ASSEMBLY = "fundAssemblyService";
	public static final String H_FUND_ASSEMBLY = "fundHeavyAssemblyService";
	public static final String H_BU_STRATEGY = "heavyBuStrategyService";
	public static final String H_FRONT_DOWN_GRADE_LOGIC = "frontHeaveDownGradeService";
	public static final String H_DOWN_GRADE_LOGIC = "heaveDownGradeService";
	public static final String H_CUSTOMER_PARSE = "heavyParseStrategyService";
	public static final String H_FRONT_ADMISSION = "heavyFrontAdmissionService";
	public static final String H_POST_FINAL_SORT = "heavyPostFinalService";

	public static final String L_SYNC_LIGHT_AVAILABLE_LIMIT = "syncLightAvailableLimit";
	public static final String L_LIGHT_LEND_ROUTE_STRATEGY_BOTTOM = "lightLendRouteStrategyBottom";
	public static final String L_CUSTOMER_STRATEGY = "lightCustomerStrategyService";
	public static final String L_FUND_CONFIG = "lightFundConfigService";
	public static final String L_ASSEMBLY = "lightAssemblyService";
	public static final String L_ASSEMBLY_V2 = "lightAssemblyV2Service";

	/**
	 * 推荐方案
	 */
	public static final Integer RECOMMEND_STRATEGY_FLAG = 1;
	/**
	 * 备选方案
	 */
	public static final Integer OPTIONAL_STRATEGY_FLAG = 2;

	/**
	 * 重资产
	 */
	public static final String ASSET_TYPE_HEAVY = "1";
	/**
	 * 轻资产
	 */
	public static final String ASSET_TYPE_LIGHT = "0";


	public static final String LAST_POSITION_BANK_LIST_CONF_KEY = "last_position_bank_list";
	public static final String USE_SAFE_PROCESS_FLAG_CONF_KEY = "use_safe_process_flag";
	/**
	 * confplus配置 use_safe_process_flag --> useSafeProcessFlag
	 * 开关作用 1 根据营销策略路由不出资方的时候 打开次开关可以继续以纯粹资方的逻辑进行撮合
	 * 2 开关打开的时候 使用资方范围来组装 还款方式与期数
	 */
	public static final String USE_SAFE_PROCESS_FLAG_KEY = "useSafeProcessFlag";


	public static final String USE_PART_PROCESS_FLAG_KEY = "usePartProcessFlag";
	public static final String USE_POLL_V2_FLAG_KEY = "usePollV2Flag";


	public static final String LE_SYNC_ASSET_LIMIT_SWITCH = "lendengine_sync_asset_limit_switch";
	public static final String LE2_ADMISSION_LEND_AMOUNT_UNIT_LIMIT = "lendengine_admission_lend_amount_unit_limit";
	public static final String USE_FUND_UNKNOW_STATUS_FLAG = "use_fund_unknow_stauts_flag";
	public static final String USE_FUND_UNKNOW_STATUS_FLAG_KEY = "useFundUnknowStatusFlag";


	/**
	 * 后置资方排除列表
	 */
	public static final String BANK_FIXED_EXCLUDED_MAP = "lendengine_fixed_exclued_map";

	/**
	 * 重资产路由启动
	 */
	public static final String H_LEND_ROUTE_MAIN_KEY = "lend_route_v2_main";
	public static final String L_LEND_ROUTE_MAIN_KEY = "lend_route_v2_light_fund_process";

	/**
	 * 流程Facts变量
	 * 此变量在流程中定义
	 */


	public static final String FACTS_RISK_DEAD_KEY = "originalObject";
	public static final String FACTS_ADMISSION_LIST = "leAdmissionList";
	public static final String FACTS_ADMISSION_ALL_BANKS_LIST = "leAdmissionAllBanksList";
	public static final String FACTS_ADMISSION_ALL_BANKS_LIST_STR = "leAdmissionAllBanksListStr";

	public static final String FACTS_ALL_BANKS_CREDIT_INFO_LIST = "leAllBanksCreditInfoList";
	public static final String FACTS_ALL_BANKS_CREDIT_INFO_LIST_STR = "leAllBanksCreditInfoListStr";

	public static final String FACTS_BANK = "bank";
	public static final String FACTS_BANK_CODE = "bankCode";
	public static final String FACTS_ASSET_ID = "assetId";
	public static final String FACTS_ASSET_ID_LIST = "assetIdList";
	public static final String FACTS_ACCEPT_BANK_NAME_LIST_STR = "admissionAcceptBankNameListStr";
	public static final String FACTS_BANK_ASSET = "bankAsset";
	public static final String FACTS_STRATEGY = "strategyKey";
	public static final String FACTS_SP_STRATEGY = "spStrategyKey";
	public static final String FACTS_DECISION_ROUTE_KEY = "decisionFlowRouteKey";
	public static final String FACTS_SP_STRATEGY_USER_CREDIT_KEY = "sparkingStrategyUserCreditKey";
	public static final String FACTS_HEAVY_ROUTE_AD_SUBMIT_MS = "adSubmitMs";

	public static final String FACTS_ADMISSION_RESULT = "leAdmissionResultList";

	public static final String FACTS_PRE_FILTER_RESULT = "lePreFilterList";
	public static final String FACTS_LOAN_SUCCESS_RATE = "loanSuccessRate";
	public static final String FACTS_LOAN_AGING = "lendingAging";


	//预借款接口撞库通过的资方列表
	public static final String PRE_LOAN_ACCEPT_CREDIT_ASSET_ID_LIST = "preLoanAcceptCreditAssetIdList";
	public static final String PRE_LOAN_ACCEPT_CREDIT_RESULT_NOT_EMPTY = "preLoanAcceptCreditReturnNotEmpty";

	public static final String FACTS_UID = "uid";

	/**
	 * BU facts
	 */
	public static final String FACTS_BANK_ASSET_LIST = "bankAssetList";
	public static final String FACTS_RESULT_LIST = "resultList";

	/**
	 * 工作流走向开关
	 * 工作流降级路线分支导向
	 */
	public static final String BIZ_FLOW_SWITCH_DOWN_GRADE = "downGradeWay";

	/**
	 * 工作流走向开关
	 * 工作流降级路线分支导向
	 */
	public static final String BIZ_FLOW_SWITCH_PART_DOWN_GRADE = "partDownGradeWay";
	public static final String BIZ_IS_NARROW_FLAG = "narrowFlag";

	/**
	 * 轮询开关
	 */
	public static final String BIZ_FLOW_SWITCH_ROUTE_WAY = "lendRouteWay";


	/**
	 * 是否走Bu流程
	 * true 走
	 * false 不走
	 */
	public static final String BIZ_FLOW_SWITCH_PASS_BU = "passBuFlag";

	/**
	 * 营销方案存在 撮合为空 通过资方路由
	 * 撮合结果降级
	 */
	public static final String BIZ_FLOW_SWITCH_FUND_GRADE = "fundGradeWay";


	/**
	 * 轮询组合开关
	 */
	public static final String FACTS_COMBINATION_POLL = "normalFlag";
	public static final String FACTS_LEND_AMOUNT_UNIT = "lendAmountUnit";


	public static final String FACTS_OS = "os";
	public static final String FACTS_IV = "iv";
	public static final String FACTS_AVAILABLE_LIMIT = "sourceAvailableLimit";
	public static final String FACTS_LEND_ROUTE_WAY = "lendRouteWay";


	public static final String NARROW_WAY_C = "C";
	public static final String NARROW_WAY_F = "F";
	public static final String NARROW_WAY_DOWN_GRADE = "DG";


	/**
	 * 准入前置过滤特殊资方
	 */
	public static final String EXCLUDE_BANK = "lendengine_front_exclude_bank";

	/**
	 * 告警相关配置
	 */
	public static final String WARN_TC_BIZ_KEY = "lendV2TcWarnKey";
	public static final String WARN_AD_BIZ_KEY = "lendV2AdWarnKey";
	public static final String WARN_AD_NARROW_KEY = "lendV2NarrowWarnKey";

	public static final String DECISION_OUT_PUT_KEY = "OUTPUT";

	/**
	 * 轻资产路由V2相关key
	 */
	/**
	 * 策略结果
	 * 	YES：是
	 * 	NO：否
	 */
	public static final String LIGHT_ROUTE_DECISION_RESULT_KEY = "decisionResult";
	public static final String LIGHT_ROUTE_DECISION_RESULT_PASS = "YES";

	public static final String LIGHT_ROUTE_VERSION_INPUT = "lightRouteVersion";

	public static final String WHITE_LIST_NOT_EMPTY = "whiteListNotEmpty";
	public static final String BASE_FUNDS_EMPTY = "baseFundsEmpty";
	public static final String AD_RESULT_NOT_EMPTY = "adResultNotEmpty";

	public static final String PRE_FILTER_RESULT_EMPTY = "preFilterResultEmpty";
	public static final String PRE_LOAN_AD_RESULT_NOT_EMPTY = "preLoanAdResultNotEmpty";
	public static final String ALLOW_PRE_LOAN = "allowPreLoan";
	public static final String HAS_LIGHT_ACCOUNT = "hasLightAccount";

	/**
	 * 拒绝码
	 */
	public static final String LIGHT_ROUTE_REJECT_NO_KEY = "rejectNo";
	/**
	 * 拒绝原因
	 */
	public static final String LIGHT_ROUTE_REJECT_REASON_KEY = "rejectReason";
	/**
	 * 是否执行撞库
	 */
	public static final String LIGHT_ROUTE_AC_ZC_KEY = "isAcZc";
	public static final String FACTS_PRE_LOAN_ADMISSION_LIST = "lePreLoanAdmissionList";
	public static final String FACTS_PRE_LOAN_ADMISSION_RESULT = "lePreLoanAdmissionResultList";
	public static final String FACTS_LEND_ROUTE_PROCESS_HIT_LIST = "processHitList";
	public static final String FACTS_BUSINESS_MODEL= "businessModel";

	// 重转轻-走轻资产交易路由灰度
	public static final String H_2_L_STRATEGY_TRANSFER_FLAG = "h2lStrategy";

	// 轻资产轮询灰度
	public static final String LIGHT_RE_ROUTE_LENT_FLAG = "lightReRouteGray";

	// 轻资产已经轮询资方标注
	public static final String LIGHT_RE_ROUTE_POLLING_BANK = "pollingBanks";

}
