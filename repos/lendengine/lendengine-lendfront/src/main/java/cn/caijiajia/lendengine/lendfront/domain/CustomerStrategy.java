package cn.caijiajia.lendengine.lendfront.domain;

import cn.caijiajia.campaignloan.common.resp.LoanPlanResp;
import cn.caijiajia.lendengine.common.bo.RepayTypeBo;
import cn.caijiajia.lendengine.common.bo.RepaymentMethodBo;
import cn.caijiajia.lendengine.common.bo.StageBoV2;
import lombok.*;

import java.util.List;
import java.util.Map;

/**
 * 营销客群推荐
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerStrategy {
	/**
	 * 原始数据(备份查看)
	 */
	private LoanPlanResp sourceLoanPlanResp;

	/**
	 *  原始营销策略
	 */
	private List<RepaymentMethodBo> sourceRepaymentMethodRespList;

	/**
	 *  bu排序返回
	 */

	private List<Map<String, Object>> sourceResultList;

	/**
	 * 用户实际额度
	 */
	private Integer sourceAvailableLimit;

	/**
	 * 支持期数
	 */
	private List<StageBoV2> processSupportStages;

	/**
	 * 支持的还款方式
	 *
	 */
	private List<RepayTypeBo> processRepayTypes;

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
