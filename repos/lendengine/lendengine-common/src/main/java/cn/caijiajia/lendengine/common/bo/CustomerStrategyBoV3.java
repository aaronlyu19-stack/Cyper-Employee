package cn.caijiajia.lendengine.common.bo;

import cn.caijiajia.campaignloan.common.resp.LoanPlanResp;
import lombok.Data;

import java.util.List;

@Data
public class CustomerStrategyBoV3 {
	/**
	 * 原始数据(备份查看)
	 */
	private LoanPlanResp sourceLoanPlanResp;

	/**
	 * 原始营销策略
	 */
	private List<RepaymentMethodBo> sourceRepaymentMethodRespList;

	/**
	 * 用户实际额度
	 */
	private Integer sourceAvailableLimit;

	/**
	 * 支持期数
	 */
	private List<StageBoV3> processSupportStages;

	/**
	 * 支持的还款方式
	 */
	private List<RepayTypeBoV3> processRepayTypes;

	/**
	 * 最高策略可借
	 */
	private Integer maxLendAmount;

	/**
	 * 最低策略可借
	 */
	private Integer minLendAmount;

	/**
	 * 期数最高可借
	 */
	private Integer stageMaxAmount;

	/**
	 * 期数最低可借
	 */
	private Integer stageMinAmount;

	/**
	 * 策略key
	 */
	private String strategyKey;
}
