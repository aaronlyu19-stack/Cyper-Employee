package cn.caijiajia.lendengine.lendfront.service.bizflow.impl.heavy;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.FundsPriorityGroup;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.PeriodAmountMapping;
import cn.caijiajia.lendengine.common.bo.PeriodBo;
import cn.caijiajia.lendengine.common.bo.RepaymentMethodBo;
import cn.caijiajia.lendengine.common.constant.BizFlowConstants;
import cn.caijiajia.lendengine.common.constant.BizFlowNodeEnum;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.constant.LendRouteWayEnum;
import cn.caijiajia.lendengine.lendfront.configuration.LFConfigs;
import cn.caijiajia.lendengine.lendfront.domain.LendRouteContext;
import cn.caijiajia.lendengine.lendfront.service.bizflow.impl.AbstractLendRouteBizService;
import cn.caijiajia.lendengine.lendfront.util.LFExceptionUtils;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.*;
import java.util.stream.Collectors;


/**
 * 此处已经经过头寸和准入逻辑
 * 根据营销策略从策略锁定范围
 */
@Service(BizFlowConstants.H_NARROW_FUND)
@Slf4j
public class NarrowFundService extends AbstractLendRouteBizService {

	@Autowired
	LFConfigs configs;


	@Override
	public String getBizNodeName() {
		return BizFlowNodeEnum.H_NARROW_FUND.getBeanCode() + "-" + BizFlowNodeEnum.H_NARROW_FUND.getNodeDesc();
	}

	@Override
	public ProcessResult process(ProcessContext<LendRouteContext> processContext, LendRouteContext context) {
		try {
			narrowSortList(processContext, context);
		} catch (CjjClientException | CjjServerException e) {
			if (e.getCode() == ErrorRspCode.NO_HIT_SORT_LIST.getCode()) {
				//先去降级逻辑
				return createSuccessProcessResult();
			}
			throwErrorException(context, e.getCode(), e.getMessage());
		} catch (Exception e) {
			throw LFExceptionUtils.newClientException(ErrorRspCode.LEND_ROUTE_ERROR);
		}
		return createSuccessProcessResult();
	}


	/**
	 * 路由 满足 借款金额 还款方式 期数的 资方排序列表
	 *
	 * @param context
	 */
	private void narrowSortList(ProcessContext<LendRouteContext> processContext, LendRouteContext context) {
		boolean flag = false;
		//锁定范围
		if (context.isNarrowFlag()) {
			flag = routeLogicWithPara(context);
			if (!flag) {
				throwErrorException(context, ErrorRspCode.NO_HIT_SORT_LIST);
			}
		}
		if (!flag) {
			//绕过bu排序
			Map<String, Object> facts = processContext.getFacts();
			facts.put(BizFlowConstants.BIZ_FLOW_SWITCH_PASS_BU, false);
		}
	}


	private boolean routeLogicWithPara(LendRouteContext context) {
		boolean flag;
		context.getFundInfo().setStage(context.getLendRouteV2Bo().getStage());
		context.getFundInfo().setLendAmount(context.getLendRouteV2Bo().getLendAmount());
		context.getFundInfo().setCurRepayType(context.getLendRouteV2Bo().getRepayType());
		//寻找方案逻辑 指定期数如果找不到
		flag = routeLogicWithParaLogic(context);
		if (!flag && isNotPollSource(context)) {
			//降级
			context.getFundInfo().setStage(null);
			context.getFundInfo().setCurRepayType(null);
			flag = routeLogicWithNoPara(context);
		}
		return flag;
	}

	private boolean isNotPollSource(LendRouteContext context) {
		return !StringUtils.equals(context.getLendRouteV2Bo().getLendRouteWay(), LendRouteWayEnum.POLL.name());
	}


	private boolean findRepayType(LendRouteContext context, RepaymentMethodBo repayType) {
		//主选
		if (CollectionUtils.isNotEmpty(repayType.getRecommendedPeriodList())) {
			LinkedHashMap<Integer, List<PeriodBo>> recommendMap = distinguishMap(
					context.getFundInfo().getStage(),
					repayType.getRecommendedPeriodList());
			if (findRepaymentIsSupport(context, recommendMap, repayType)) {
				return true;
			}
		}
		if (CollectionUtils.isNotEmpty(repayType.getOptionalPeriodList())) {
			//备选
			LinkedHashMap<Integer, List<PeriodBo>> optionalMap = distinguishMap(
					context.getFundInfo().getStage(),
					repayType.getOptionalPeriodList());
			return findRepaymentIsSupport(context, optionalMap, repayType);
		}
		return false;
	}


	/**
	 * 使用营销策略
	 *
	 * @param context 上下文
	 */
	private boolean routeLogicWithParaLogic(LendRouteContext context) {
		//锁定还款方式
		Optional<RepaymentMethodBo> optionalRepayMethod = context.getCustomerStrategy()
				.getSourceRepaymentMethodRespList()
				.stream().filter(bo -> StringUtils.equals(bo.getRepaymentMethodCode(),
						context.getFundInfo().getCurRepayType())).findFirst();
		if (!optionalRepayMethod.isPresent()) {
			return false;
		}
		RepaymentMethodBo repayType = optionalRepayMethod.get();
		return findRepayType(context, repayType);
	}


	/**
	 * 无参降级路由
	 *
	 * @param context 上下文
	 */
	private boolean routeLogicWithNoPara(LendRouteContext context) {
		Optional<RepaymentMethodBo> optional = context.getCustomerStrategy()
				.getSourceRepaymentMethodRespList()
				.stream().filter(repayType -> findRepayType(context, repayType)).findFirst();
		return optional.isPresent();
	}


	/**
	 * 方案是否支持
	 *
	 * @param context             上下文数据
	 * @param map                 主选或者备选
	 * @param repaymentMethodResp 还款方式
	 * @return
	 */
	private boolean findRepaymentIsSupport(LendRouteContext context,
	                                       Map<Integer, List<PeriodBo>> map,
	                                       RepaymentMethodBo repaymentMethodResp) {
		//优先
		List<PeriodBo> recommendList = map.get(BizFlowConstants.RECOMMEND_STRATEGY_FLAG);
		if (CollectionUtils.isNotEmpty(recommendList)) {
			return findStage(context, recommendList, repaymentMethodResp);
		}
		//可用
		List<PeriodBo> optionalList = map.get(BizFlowConstants.OPTIONAL_STRATEGY_FLAG);
		if (CollectionUtils.isNotEmpty(optionalList)) {
			return findStage(context, optionalList, repaymentMethodResp);
		}

		return false;
	}

	/**
	 * 期数的支持情况
	 *
	 * @param context 上下文数据
	 * @param periodRespList    期数合集
	 * @param repaymentMethodBo 还款方式
	 * @return
	 */
	private boolean findStage(LendRouteContext context,
	                          List<PeriodBo> periodRespList,
	                          RepaymentMethodBo repaymentMethodBo) {
		return periodRespList.stream()
				.sorted(Comparator.comparing(PeriodBo::getPriority))
				.filter(periodBo -> stageLogic(context, periodBo, repaymentMethodBo)).findFirst().isPresent();
	}

	/**
	 * 两种情况
	 * 第一次来设置期数默认值 结束
	 * 锁定范围则寻找资方
	 *
	 * @param context 上下文数据
	 * @param periodBo 期数合集
	 * @param repaymentMethodBo 还款方式
	 * @return
	 */
	private boolean stageLogic(LendRouteContext context, PeriodBo periodBo, RepaymentMethodBo repaymentMethodBo) {
		//锁定范围
		if (context.isNarrowFlag()) {
			return filterStage(context, periodBo) && filterBankPriority(context, periodBo, repaymentMethodBo);
		} else {
			return true;
		}
	}


	private boolean filterStage(LendRouteContext context, PeriodBo periodBo) {
		boolean flag = true;
		if (!ObjectUtils.isEmpty(context.getFundInfo().getStage())) {
			boolean filterStage = periodBo.getPeriodCode().equals(context.getFundInfo().getStage());
			if (!filterStage) {
				flag = false;
			}
		}
		return flag;
	}

	/**
	 * 资金的排序列表选中
	 * 过滤
	 * 设置
	 *
	 * @param context
	 * @param periodBo
	 * @return
	 */
	private boolean filterBankPriority(LendRouteContext context,
	                                   PeriodBo periodBo,
	                                   RepaymentMethodBo repayType) {
		String sortKey = context.getLendRouteV2Bo().getBizType() + "-" + periodBo.getPeriodCode();
		//biz-stage的资方排序列表
		List<FundsPriorityGroup> priorityGroups = context.getFundInfo().getProcessBankPriorityMap().get(sortKey);
		if (CollectionUtils.isEmpty(priorityGroups)) {
			List<String> warnList = Optional.ofNullable(context.getFundInfo().getWarnBizTypeBankList()).orElse(new ArrayList<>());
			warnList.add(sortKey);
			context.getFundInfo().setWarnBizTypeBankList(warnList);
			return false;
		}

		List<String> hitList = priorityGroups.stream()
				.filter(fundsPriorityGroup ->
						filterCoreLogic(context, periodBo, fundsPriorityGroup, repayType))
				.map(priorityGroup -> priorityGroup.getBankCode() + "-" + priorityGroup.getAssetId())
				.collect(Collectors.toList());

		if (CollectionUtils.isNotEmpty(hitList)) {
			context.getFundInfo().setStage(periodBo.getPeriodCode());
			context.getFundInfo().setCurRepayType(repayType.getRepaymentMethodCode());
			context.getFundInfo().setProcessHitList(hitList);
			return true;
		}
		return false;
	}


	/**
	 * 用准入后的资方对当前选中排序列表进行过滤
	 *
	 * @param context
	 * @param periodBo
	 * @param fundsPriorityGroup
	 * @param repayType
	 * @return
	 */
	private boolean filterCoreLogic(LendRouteContext context,
	                                PeriodBo periodBo,
	                                FundsPriorityGroup fundsPriorityGroup,
	                                RepaymentMethodBo repayType
	) {
		String bankAsset = fundsPriorityGroup.getBankCode() + "-" + fundsPriorityGroup.getAssetId();
		//日志记录
		LinkedHashMap<String, Object> detailMap = buildLogMap(context, repayType.getRepaymentMethodCode(), periodBo.getPeriodCode(),BizFlowConstants.NARROW_WAY_C);
		LendRule lendRule = getLendRule(context, bankAsset);
		if (ObjectUtils.isEmpty(lendRule)) {
			detailMap.put(bankAsset, "lendRule为空过滤");
			return false;
		}
		//资方期数是否支持
		boolean isBankSupport = isBankSupport(lendRule, periodBo);
		if (!isBankSupport) {
			detailMap.put(bankAsset, "资方期数过滤");
			return false;
		}
		//资方与准入进行过滤
		boolean afterAdmissionFlag = isAfterAdmission(context, bankAsset);
		if (!afterAdmissionFlag) {
			detailMap.put(bankAsset, "资方准入过滤");
			return false;
		}
		//还款方式是否支持
		boolean repayTypeFlag = isRepayTypeCanSupport(lendRule, repayType.getRepaymentMethodCode());
		if (!repayTypeFlag) {
			detailMap.put(bankAsset, "还款方式过滤");
			return false;
		}
		//todo 稳定了要替换掉
		LinkedHashMap<String, Object> lendLogMap = new LinkedHashMap<>();
		boolean canLend = isCanLend(context, periodBo, bankAsset, lendLogMap);
		if (!canLend) {
			detailMap.put(bankAsset, lendLogMap);
			//detailMap.put(bankAsset, "还款方式过滤");
			return false;
		}
		return true;
	}


	private boolean isBankSupport(LendRule lendRule, PeriodBo periodBo) {
		if (CollectionUtils.isEmpty(lendRule.getPeriodAmountMapping())) {
			return false;
		}
		return lendRule.getPeriodAmountMapping().stream()
				.map(PeriodAmountMapping::getPeriod).collect(Collectors.toList())
				.contains(periodBo.getPeriodCode());

	}




}
