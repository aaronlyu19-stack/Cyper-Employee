package cn.caijiajia.lendengine.lendfront.service.bizflow.impl.heavy;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.FundsPriorityGroup;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.PeriodAmountMapping;
import cn.caijiajia.lendengine.common.bo.RepayTypeBo;
import cn.caijiajia.lendengine.common.constant.BizFlowConstants;
import cn.caijiajia.lendengine.common.constant.BizFlowNodeEnum;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.constant.LendRouteWayEnum;
import cn.caijiajia.lendengine.lendfront.constants.LFConstants;
import cn.caijiajia.lendengine.lendfront.domain.LendRouteContext;
import cn.caijiajia.lendengine.lendfront.service.bizflow.impl.AbstractLendRouteBizService;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.*;
import java.util.stream.Collectors;

@Service(BizFlowConstants.H_DOWN_GRADE_LOGIC)
public class DownGradeLogicService extends AbstractLendRouteBizService {

	@Override
	public String getBizNodeName() {
		return BizFlowNodeEnum.H_DOWN_GRADE_LOGIC.getBeanCode() + "-" + BizFlowNodeEnum.H_DOWN_GRADE_LOGIC.getNodeDesc();
	}

	@Override
	public ProcessResult process(ProcessContext<LendRouteContext> processContext, LendRouteContext context) {
		downGradeLogic(processContext, context);
		return createSuccessProcessResult();
	}

	/**
	 * 降级逻辑
	 *
	 * @param processContext
	 * @param context
	 */
	private void downGradeLogic(ProcessContext<LendRouteContext> processContext, LendRouteContext context) {
		context.getFundInfo().setOnlyUseFundFlag(true);
		route(processContext, context);
	}

	private boolean isNotPollSource(LendRouteContext context) {
		return !StringUtils.equals(context.getLendRouteV2Bo().getLendRouteWay(), LendRouteWayEnum.POLL.name());
	}

	/**
	 * @param processContext
	 * @param context
	 * @return
	 */
	private boolean route(ProcessContext<LendRouteContext> processContext, LendRouteContext context) {
		boolean flag;
		if (context.isNarrowFlag()) {
			context.getFundInfo().setStage(context.getLendRouteV2Bo().getStage());
			context.getFundInfo().setLendAmount(context.getLendRouteV2Bo().getLendAmount());
			context.getFundInfo().setCurRepayType(context.getLendRouteV2Bo().getRepayType());
			flag = routeLogic(context);
			if (!flag && isNotPollSource(context)) {
				//降级
				context.getFundInfo().setStage(null);
				context.getFundInfo().setCurRepayType(null);
				flag = routeLogic(context);
			}
			if (!flag) {
				throwErrorException(context, ErrorRspCode.NO_HIT_SORT_LIST);
			}
		} else {
			//无参数进入
			context.getFundInfo().setStage(null);
			context.getFundInfo().setCurRepayType(null);
			context.getFundInfo().setLendAmount(null);
			flag = false;
		}

		//寻找方案逻辑 指定期数如果找不到
		if (!flag) {
			//绕过bu排序
			Map<String, Object> facts = Optional.ofNullable(processContext.getFacts()).orElse(new HashMap<>());
			facts.put(BizFlowConstants.BIZ_FLOW_SWITCH_PASS_BU, false);
		}
		return flag;
	}


	/**
	 * 使用资金降级逻辑
	 *
	 * @param context
	 */
	private boolean routeLogic(LendRouteContext context) {
		return findRepayType(context);
	}


	private boolean findRepayType(LendRouteContext context) {
		return context.getFundInfo().getAssetRepayTypes().stream().filter(repayTypeBo ->
				isRepaySupport(context, repayTypeBo)).findFirst().isPresent();
	}

	/**
	 * 还款宽方式是否支持
	 *
	 * @param context
	 * @param repaymentBo
	 * @return
	 */
	private boolean isRepaySupport(LendRouteContext context, RepayTypeBo repaymentBo) {
		String repayType = context.getFundInfo().getCurRepayType();
		boolean flag = ObjectUtils.isEmpty(repayType)
				|| StringUtils.equals(repayType, repaymentBo.getRepayTypCode());
		if (!flag) {
			return false;
		}

		if (CollectionUtils.isEmpty(repaymentBo.getStageBoV2List())) {
			return false;
		}

		return repaymentBo.getStageBoV2List().stream().map(stageBoV2 -> stageBoV2.getStage())
				.distinct().filter(stage -> {
					if (context.getFundInfo().getStage().equals(stage)) {
						String bizType_stage = context.getLendRouteV2Bo().getBizType() + "-" + stage;
						//优先级队列
						List<FundsPriorityGroup> priorityGroups = context.getFundInfo().getProcessBankPriorityMap().get(bizType_stage);
						if (CollectionUtils.isEmpty(priorityGroups)) {
							return false;
						}
						List<String> hitList = priorityGroups.stream()
								.filter(priorityGroup -> bankFilter(context, priorityGroup, repaymentBo.getRepayTypCode(), stage))
								.map(x -> x.getBankCode() + "-" + x.getAssetId()).collect(Collectors.toList());

						if (CollectionUtils.isNotEmpty(hitList)) {
							context.getFundInfo().setProcessHitList(hitList);
							return true;
						}
					}
					return false;
				}).findFirst().isPresent();
	}

	/**
	 * 期数是否支持
	 *
	 * @param context
	 * @param priorityGroup
	 * @param repayType
	 * @return
	 */
	private boolean bankFilter(LendRouteContext context,
	                           FundsPriorityGroup priorityGroup,
	                           String repayType, Integer stage) {
		String bankAsset = priorityGroup.getBankCode() + "-" + priorityGroup.getAssetId();
		LendRule lendRule = getLendRule(context, bankAsset);
		List<String> recordLendWarn = recordLendRuleWarn(context, bankAsset);
		if (ObjectUtils.isEmpty(lendRule)) {
			recordLendWarn.add(bankAsset);
			return false;
		}
		return filterCoreLogic(context, bankAsset, lendRule, repayType, stage);

	}

	/**
	 * 查找资方
	 *
	 * @param context
	 * @param bankAsset
	 * @param lendRule
	 * @param repayType
	 * @param
	 * @return
	 */
	private boolean filterCoreLogic(LendRouteContext context, String bankAsset,
	                                LendRule lendRule, String repayType,
	                                Integer stage) {
		LinkedHashMap<String, Object> detailMap = buildLogMap(context, repayType, stage, BizFlowConstants.NARROW_WAY_F);

		List<PeriodAmountMapping> periodAmountMappings = lendRule.getPeriodAmountMapping();
		Optional<PeriodAmountMapping> optionalPeriodAmountMapping = periodAmountMappings.
				stream().filter(period -> period.getPeriod().equals(stage)).findFirst();
		//期数过滤
		boolean stageSupport = optionalPeriodAmountMapping.isPresent();
		if (!stageSupport) {
			detailMap.put(bankAsset, "资方期数过滤");
			return false;
		}
		PeriodAmountMapping periodAmountMapping = optionalPeriodAmountMapping.get();
		//还款方式过滤
		boolean repayTypeFlag = isRepayTypeCanSupport(lendRule, repayType);
		if (!repayTypeFlag) {
			detailMap.put(bankAsset, "还款方式过滤");
			return false;
		}

		//金额过滤
		boolean isCanLend = isCanLend(context, periodAmountMapping);
		if (!isCanLend) {
			detailMap.put(bankAsset, "借款金额过滤");
			return false;
		}
		//资方与准入进行过滤
		boolean afterAdmissionFlag = isAfterAdmission(context, bankAsset);
		if (!afterAdmissionFlag) {
			detailMap.put(bankAsset, "资方准入过滤");
			return false;
		}
		context.getFundInfo().setStage(periodAmountMapping.getPeriod());
		context.getFundInfo().setCurRepayType(repayType);
		return true;
	}


	private boolean isCanLend(LendRouteContext context, PeriodAmountMapping periodAmountMapping) {
		Integer lendAmount = context.getLendRouteV2Bo().getLendAmount();
		return lendAmount >= periodAmountMapping.getMinAmt().intValue() * LFConstants.MULTIPLE_BAI
				&& lendAmount <= periodAmountMapping.getMaxAmt().intValue() * LFConstants.MULTIPLE_BAI;
	}

	/**
	 * 记录无lendRule
	 *
	 * @param context
	 * @param bankAssetKey
	 */
	protected List<String> recordLendRuleWarn(LendRouteContext context, String bankAssetKey) {
		List<String> warnLendRuleList = Optional.ofNullable(context.getFundInfo().getWarnLendRule())
				.orElse(new ArrayList<>());
		if (CollectionUtils.isEmpty(warnLendRuleList)) {
			context.getFundInfo().setWarnLendRule(warnLendRuleList);
		}
		return warnLendRuleList;
	}

}
