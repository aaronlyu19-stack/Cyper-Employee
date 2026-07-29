package cn.caijiajia.lendengine.lendfront.configuration;

import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;
import cn.caijiajia.fundconfig.common.constant.ConfigContextConts;
import cn.caijiajia.fundconfig.common.req.ProductConfigReq;
import cn.caijiajia.fundconfig.common.virtual.tables.FundsPartner;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.RiskControlRule;
import cn.caijiajia.lendengine.common.constant.BizFlowConstants;
import cn.caijiajia.tradecommon.tradebase.bo.FunSwitchSmartGrayConfig;
import lombok.Getter;
import lombok.Setter;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@AppConf
@Setter
@Getter
public class LFConfigs {

	/**
	 * 资方优先级排序
	 *   key  cash-stage, List[]
	 */
	@ConfElement(name = ConfigContextConts.BANK_ASSET_PRIORITY)
	private Map<String, ProductConfigReq> bankPrioryMap;


	/**
	 * 资金配置信息
	 */
	@ConfElement(name = ConfigContextConts.LEND_RULE_CONFIG)
	private Map<String, LendRule> fundsLendRule;

	/**
	 * 配置后置资方
	 */
	@ConfElement(name = BizFlowConstants.LAST_POSITION_BANK_LIST_CONF_KEY)
	private List<String> lastPositionBankList;


	/**
	 * 开关配置
	 */
	@ConfElement(name=BizFlowConstants.USE_SAFE_PROCESS_FLAG_CONF_KEY)
	private Map<String, Boolean> downgradeMap;

	/**
	 * 资金方信息
	 */
	@ConfElement(name = ConfigContextConts.FUNDS_PARTNER_CONFIG)
	private Map<String, FundsPartner> fundsPartnerConfig;

	/**
	 * 风控准入key
	 * key  RiskControlRule
	 */
	@ConfElement(name = ConfigContextConts.RISK_CONTROL_RULE)
	private Map<String, RiskControlRule> riskControlRuleMap = new HashMap<>();

	/**
	 * 是否同步轻资产额度开关
	 */
	@ConfElement(name = BizFlowConstants.LE_SYNC_ASSET_LIMIT_SWITCH)
	private Integer syncLightAssetLimit = 0;

	@ConfElement(name = BizFlowConstants.LE2_ADMISSION_LEND_AMOUNT_UNIT_LIMIT)
	private Map<String, Integer> lendAmountUnitMap;


	/**
	 * 判断轻资产
	 */
	@ConfElement(name = "loanproduct_seamless_bank")
	private List<String> seamlessBanks;


	@ConfElement(name = BizFlowConstants.USE_FUND_UNKNOW_STATUS_FLAG)
	private Map<String, Boolean> unKnowStatusMap;

	@ConfElement(name = "loanproduct_firstLend_Optimize")
	private Integer firstLendOptimize = 1;

	/**
	 * 路由排除逻辑配置
	 */
	@ConfElement(name = BizFlowConstants.BANK_FIXED_EXCLUDED_MAP)
	private Map<String,List<String>> specialExclude;

	/**
	 * 统一灰度开关
	 */
	@ConfElement(name = "lendengine_fun_gray_switch_new")
	private FunSwitchSmartGrayConfig funGraySwitch;

	@ConfElement(name = "ScheduleLightAsset")
	private Map<String,String> tcLightAssetMap;

}
