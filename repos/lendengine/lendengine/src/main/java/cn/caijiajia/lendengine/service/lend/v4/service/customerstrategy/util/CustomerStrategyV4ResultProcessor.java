package cn.caijiajia.lendengine.service.lend.v4.service.customerstrategy.util;

import cn.caijiajia.lendengine.common.bo.*;
import cn.caijiajia.lendengine.lendfront.util.BizFLowUtils;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.PostCusStV3Service;
import com.google.common.collect.Maps;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 由以下类改造而来
 * {@link PostCusStV3Service}
 *
 * @author limingliang
 */
public class CustomerStrategyV4ResultProcessor {

    private CustomerStrategyV4ResultProcessor() {
    }

    public static void parseCustomerStrategy(CustomerStrategyBoV3 customerStrategy) {
        parseSourceLoanPlanResp(customerStrategy);
        setRepayAndStage(customerStrategy);
    }


    private static void parseSourceLoanPlanResp(CustomerStrategyBoV3 customerStrategy) {
        customerStrategy.setSourceRepaymentMethodRespList(BizFLowUtils.transToRepayBoList(customerStrategy.getSourceLoanPlanResp()));
        if (customerStrategy.getSourceLoanPlanResp().getAvailableLimit() != null) {
            customerStrategy.setSourceAvailableLimit(customerStrategy.getSourceLoanPlanResp().getAvailableLimit().intValue());
        }
    }

    private static void setRepayAndStage(CustomerStrategyBoV3 customerStrategy) {
        LinkedHashSet<StageBoV3> stages = new LinkedHashSet<>(256);
        LinkedHashSet<RepayTypeBoV3> repayTypes = new LinkedHashSet<>(256);
        Set<Integer> minValueSet = new HashSet<>(64);
        Set<Integer> maxValueSet = new HashSet<>(64);
        List<RepaymentMethodBo> repaymentMethods = customerStrategy.getSourceRepaymentMethodRespList();
        repaymentMethods.forEach(repayType -> buildProcessLogic(stages, repayTypes, minValueSet, maxValueSet, repayType));

        //期数集合
        customerStrategy.setProcessSupportStages(new ArrayList<>(stages));
        //还款方式集合
        customerStrategy.setProcessRepayTypes(new ArrayList<>(repayTypes));
        customerStrategy.setMinLendAmount(minValueSet.stream().min(Integer::compareTo).orElse(0));
        customerStrategy.setMaxLendAmount(maxValueSet.stream().max(Integer::compareTo).orElse(customerStrategy.getSourceAvailableLimit()));
    }


    private static void buildProcessLogic(LinkedHashSet<StageBoV3> stages,
                                          LinkedHashSet<RepayTypeBoV3> repayTypes,
                                          Set<Integer> minValueSet,
                                          Set<Integer> maxValueSet,
                                          RepaymentMethodBo repayType) {

        Map<Integer, StageBoV3> stageBoV3Map = Maps.newHashMap();

        //主选方案
        if (!CollectionUtils.isEmpty(repayType.getRecommendedPeriodList())) {
            repayType.getRecommendedPeriodList().forEach(stage -> {
                stages.add(transToStageBoV3(stage));
                stageBoV3Map.put(stage.getPeriodCode(), transToStageBoV3(stage));
                minValueSet.add(stage.getLoanAmountLimitMin());
                maxValueSet.add(stage.getLoanAmountLimitMax());
            });
        }

        //备选方案
        if (!CollectionUtils.isEmpty(repayType.getOptionalPeriodList())) {
            repayType.getOptionalPeriodList().forEach(stage -> {
                stages.add(transToStageBoV3(stage));
                if (!stageBoV3Map.containsKey(stage.getPeriodCode())) {
                    stageBoV3Map.put(stage.getPeriodCode(), transToStageBoV3(stage));
                }
                minValueSet.add(stage.getLoanAmountLimitMin());
                maxValueSet.add(stage.getLoanAmountLimitMax());
            });
        }
        //还款方式
        RepayTypeBoV3 repayTypeBo = new RepayTypeBoV3();
        repayTypeBo.setRepayTypCode(repayType.getRepaymentMethodCode());
        repayTypeBo.setRepayTypName(repayType.getRepaymentMethodName());
        repayTypeBo.setRemark(repayType.getRemark());
        repayTypeBo.setCornerMark(repayType.getCornerMark());
        repayTypeBo.setPriority(repayType.getPriority());
        repayTypeBo.setStageBoV3List(stageBoV3Map.values().stream()
                .sorted(((o1, o2) -> o2.getStage() - o1.getStage()))
                .collect(Collectors.toList()));
        repayTypes.add(repayTypeBo);
    }


    private static StageBoV3 transToStageBoV3(PeriodBo periodBo) {
        StageBoV3 stageBoV3 = new StageBoV3();
        stageBoV3.setMin(periodBo.getLoanAmountLimitMin());
        stageBoV3.setMax(periodBo.getLoanAmountLimitMax());
        stageBoV3.setStage(periodBo.getPeriodCode());
        stageBoV3.setCornerMark(periodBo.getCornerMark());
        stageBoV3.setRecommendRemark(periodBo.getRecommendRemark());
        stageBoV3.setPriority(periodBo.getPriority());
        return stageBoV3;
    }

}
