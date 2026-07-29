package cn.caijiajia.lendengine.lendfront.service.bizflow.impl.heavy;


import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.campaignloan.common.resp.LoanPlanResp;
import cn.caijiajia.lendengine.common.bo.PeriodBo;
import cn.caijiajia.lendengine.common.bo.RepayTypeBo;
import cn.caijiajia.lendengine.common.bo.RepaymentMethodBo;
import cn.caijiajia.lendengine.common.bo.StageBoV2;
import cn.caijiajia.lendengine.common.constant.BizFlowConstants;
import cn.caijiajia.lendengine.common.constant.BizFlowNodeEnum;
import cn.caijiajia.lendengine.lendfront.domain.CustomerStrategy;
import cn.caijiajia.lendengine.lendfront.domain.LendRouteContext;
import cn.caijiajia.lendengine.lendfront.service.bizflow.impl.AbstractLendRouteBizFlowService;
import cn.caijiajia.lendengine.lendfront.util.BizFLowUtils;
import com.google.common.collect.Lists;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;

@Service(BizFlowConstants.H_CUSTOMER_PARSE)
public class ParseCustomerStrategyService extends AbstractLendRouteBizFlowService {
	@Override
	public String getBizNodeName() {
		return BizFlowNodeEnum.H_CUSTOMER_PARSE.getBeanCode() + "-" + BizFlowNodeEnum.H_CUSTOMER_PARSE.getNodeDesc();
	}

	@Override
	public ProcessResult process(ProcessContext<LendRouteContext> processContext, LendRouteContext context) {
		parseCustomerStrategy(context);
		return createSuccessProcessResult();
	}


	/**
	 * 解析客群策略
	 *
	 * @param context
	 */
	private void parseCustomerStrategy(LendRouteContext context) {
		CustomerStrategy customerStrategy = context.getCustomerStrategy();
		LoanPlanResp loanPlanResp = customerStrategy.getSourceLoanPlanResp();
		Integer availableLimit = loanPlanResp.getAvailableLimit().intValue();
		customerStrategy.setSourceRepaymentMethodRespList(BizFLowUtils.transToRepayBoList(loanPlanResp));
		customerStrategy.setSourceAvailableLimit(availableLimit);
		context.setCustomerStrategy(customerStrategy);

		//解析出支持的期数
		LinkedHashSet<StageBoV2> stages = new LinkedHashSet<>(256);
		LinkedHashSet<RepayTypeBo> repayTypes = new LinkedHashSet<>(256);
		Set<Integer> minValueSet = new HashSet<>(64);
		Set<Integer> maxValueSet = new HashSet<>(64);
		buildCustomerInfo(customerStrategy, stages, repayTypes, minValueSet, maxValueSet);
		//期数集合
		customerStrategy.setProcessSupportStages(new ArrayList<>(stages));
		//还款方式集合
		customerStrategy.setProcessRepayTypes(new ArrayList<>(repayTypes));
		customerStrategy.setMinLendAmount(minValueSet.stream().min(Integer::compareTo).orElse(0));
		customerStrategy.setMaxLendAmount(maxValueSet.stream().max(Integer::compareTo).orElse(customerStrategy.getSourceAvailableLimit()));
	}

	/**
	 * 构建策略信息
	 *
	 * @param customerStrategy
	 * @param stages
	 * @param repayTypes
	 * @param minValueSet
	 * @param maxValueSet
	 */
	private void buildCustomerInfo(CustomerStrategy customerStrategy,
	                               LinkedHashSet<StageBoV2> stages,
	                               LinkedHashSet<RepayTypeBo> repayTypes,
	                               Set<Integer> minValueSet,
	                               Set<Integer> maxValueSet
	) {
		List<RepaymentMethodBo> repaymentMethods = customerStrategy.getSourceRepaymentMethodRespList();
		repaymentMethods.forEach(repayType -> buildProcessLogic(stages, repayTypes, minValueSet, maxValueSet, repayType));
	}

	/**
	 * 构建数据集合
	 *
	 * @param stages
	 * @param repayTypes
	 * @param minValueSet
	 * @param maxValueSet
	 * @param repayType
	 */
	private void buildProcessLogic(LinkedHashSet<StageBoV2> stages,
	                               LinkedHashSet<RepayTypeBo> repayTypes,
	                               Set<Integer> minValueSet,
	                               Set<Integer> maxValueSet,
	                               RepaymentMethodBo repayType) {

		List<StageBoV2> stageBoV2List = Lists.newArrayList();

		//主选方案
		if (!CollectionUtils.isEmpty(repayType.getRecommendedPeriodList())) {
			repayType.getRecommendedPeriodList().forEach(stage -> {
				stages.add(transToStageBoV2(stage));
				stageBoV2List.add(transToStageBoV2(stage));
				minValueSet.add(stage.getLoanAmountLimitMin());
				maxValueSet.add(stage.getLoanAmountLimitMax());
			});
		}

		//备选方案
		if (!CollectionUtils.isEmpty(repayType.getOptionalPeriodList())) {
			repayType.getOptionalPeriodList().forEach(stage -> {
				stages.add(transToStageBoV2(stage));
				stageBoV2List.add(transToStageBoV2(stage));
				minValueSet.add(stage.getLoanAmountLimitMin());
				maxValueSet.add(stage.getLoanAmountLimitMax());
			});
		}
		//还款方式
		RepayTypeBo repayTypeBo = new RepayTypeBo();
		repayTypeBo.setRepayTypCode(repayType.getRepaymentMethodCode());
		repayTypeBo.setRepayTypName(repayType.getRepaymentMethodName());
		repayTypeBo.setRemark(repayType.getRemark());
		repayTypeBo.setCornerMark(repayType.getCornerMark());
		repayTypeBo.setPriority(repayType.getPriority());
		repayTypeBo.setStageBoV2List(stageBoV2List);
		repayTypes.add(repayTypeBo);
	}

	/**
	 * 转换Bo
	 *
	 * @param periodBo
	 * @return
	 */
	private StageBoV2 transToStageBoV2(PeriodBo periodBo) {
		StageBoV2 stageBoV2 = new StageBoV2();
		stageBoV2.setMin(periodBo.getLoanAmountLimitMin());
		stageBoV2.setMax(periodBo.getLoanAmountLimitMax());
		stageBoV2.setStage(periodBo.getPeriodCode());
		stageBoV2.setCornerMark(periodBo.getCornerMark());
		stageBoV2.setRecommendRemark(periodBo.getRecommendRemark());
		return stageBoV2;
	}




}
