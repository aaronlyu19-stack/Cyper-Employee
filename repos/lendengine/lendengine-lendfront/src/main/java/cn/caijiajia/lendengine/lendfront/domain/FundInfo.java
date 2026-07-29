package cn.caijiajia.lendengine.lendfront.domain;

import cn.caijiajia.fundconfig.common.req.ProductConfigReq;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.FundsPriorityGroup;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.RiskControlRule;
import cn.caijiajia.lendengine.common.bo.RepayTypeBo;
import cn.caijiajia.lendengine.common.bo.StageBoV2;
import lombok.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 资金信息
 */

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FundInfo {

	// -------- 以下为元数据-------------

	/**
	 * 资方优先级排序
	 *   key  cash-stage, List[]
	 */
	private Map<String, ProductConfigReq> sourcePrioryMap;

	/**
	 * lendRule
	 */
	private Map<String, LendRule> sourceLendRuleMap;

	/**
	 * 具体某个资方的配置
	 */
	private LendRule sourceLendRule;

	/**
	 * 策略key
 	 */
	private Map<String, RiskControlRule> sourceRiskControlRuleMap;


	/**
	 * 入参来源 前台 还是轮询
	 */
	private String sourceRouteWay;

	/**
	 * 是否轻重资产
	 */
	private String sourceAssetType;


	/**
	 * 头寸
	 */
	private Map<String, Map<String, String>> sourceTcLimitMap;




	// -------- 以下为过程数据-----------

	/**
	 * bank+assetId
	 * 记录经过准入的策略的资方集合
	 */
	private List<String> processAfterAdmission;


	/**
	 * bank+assetId
	 * 资方返回当前头寸过滤结果
	 */
	private Map<String,String> processTcResultMap;


	/**
	 * 元重资产资方优先级
	 * CASH-3
	 */
	private Map<String, List<FundsPriorityGroup>> processBankPriorityMap;


	/**
	 * 经过bu排序的结果的资方
	 */
	private List<String> processSortAfterBu;

	/**
	 * 最终排序结果
	 */
	private List<String> processSortFinal;

	/**
	 * 最终排序结果
	 */
	private List<String> beforePostprocessSortFinal;

	/**
	 * 轻资产最终借款方案
	 */
	private String lightLastAssemblyData;

	/**
	 * 经过头寸过滤后的资方信息 bizType-List<AssetInfo>
	 *
	 */
	private Map<String, FundsPriorityGroup> processAfterTcFilterBanks;


	/**
	 * bank+assertId
	 * sourceFundConfigPriority衍生数据
	 * 基础数据
	 */
	private Map<String,FundsPriorityGroup> processBeginBank;



	/**
	 * bank key
	 * list bank-assetId
	 * 基础数据
	 */
	private Map<String,List<String>> processBankMap;



	/**
	 * 前置过滤日志
	 */
	private LinkedHashMap<String,List<String>> frontAdmissionLogMap;

	/**
	 *
	 *  经过准入放款的资方集合
	 */
	private Map<String, FundsPriorityGroup> processAfterAdmissionBanks;

	/**
	 * 资方排序日志列表
	 * 后面可以删除
	 */
	private Map<String,List<String>> processPrioryList;


	/**
	 *
	 * 经过头寸+准入过滤后的 命中排序列表
	 */
	private List<String> processHitList;

	/**
	 * 资方支持的还款类型
	 */
	private List<RepayTypeBo> assetRepayTypes;

	/**
	 * 资方支持期数合集
	 */
	private List<StageBoV2> assetStages;


	/**
	 * 无lendRule告警集合
	 */
	private List<String> warnLendRule;


	/**
	 * BIZTYPE-STAGE没有资方排序列表
	 */
	private List<String> warnBizTypeBankList;
	/**
	 * 资金未知状态
	 */
	private List<String> warnUnKnowAmountStatus;

	/**
	 * 资方无策略告警
	 */
	private List<String> warnStrategyList;


	/**
	 * 放款情况
	 */
	private List<String> warnMissBankLimit;

	/**
	 * 轻资产营销和资金首次撮合结果
	 */
	private String lightCampaignFundLoanData;

	/**
	 * 轻资产还款方式
	 */
	private String lightCampaignFundRepayTypes;

	/**
	 * 轻资产营销和资金撮合聚合结果
	 */
	private String lightGroupCampaignFundAssemblyData;

	// -------- 资方路由参数-----------

	/**
	 * 资方支持的最大借款金额
	 */
	private Integer assetMaxLendLimit;

	/**
	 * 资方支持的最小借款金额
	 */
	private Integer assetMinLendLimit;

	/**
	 *  期数
	 */
	private Integer stage;


	/**
	 * 借款金额
	 */
	private Integer lendAmount;


	/**
	 * 还款方式
	 */
	private String curRepayType;


	/**
	 * 过滤细节
	 */
	private LinkedHashMap<String, LinkedHashMap<String, Object>> filterLogicLog;


	/**
	 * 只用资金寻找资方
	 */
	private boolean onlyUseFundFlag = false;


	/**
	 * 期数过滤日志
	 */
	private Map<String,List<String>> logStageFilter;

	/**
	 * 熔断集合
	 */
	private Map<String,Boolean> fuseMap;

}
