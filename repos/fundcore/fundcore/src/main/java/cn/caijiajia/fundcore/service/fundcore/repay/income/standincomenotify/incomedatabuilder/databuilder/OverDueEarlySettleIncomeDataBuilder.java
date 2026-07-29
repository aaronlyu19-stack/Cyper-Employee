package cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.incomedatabuilder.databuilder;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigFundRepayRule;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.fundrepay.FundIncomeOverdueMultiPushModule;
import cn.caijiajia.fundconfig.common.workshop.constant.PushRuleEnum;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.standincomenotify.StandIncomeNotifyContext;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.standincomenotify.StandIncomeDataBuilderType;
import cn.caijiajia.fundcore.enums.standincomenotify.StandIncomeStageSceneType;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @desc ：结清场景构建
 * @auth ：majc
 * @date ：2023/10/10
 **/
@Slf4j
@Component
public class OverDueEarlySettleIncomeDataBuilder implements IncomeDataBuilder {

    @Autowired
    private RepayPlanService repayPlanService;

    /**
     * @param context
     * @param stageIncomePlanBos
     * @return
     */
    @Override
    public List<Integer> hand(StandIncomeNotifyContext context, List<StandIncomeNotifyContext.StageIncomePlanBo> stageIncomePlanBos) {
        List<Integer> filterStages = new ArrayList<>();
        FundIncomeOverdueMultiPushModule fundIncomeOverdueMultiPushModule = context.getFundConfigFundRepayRule().getFundIncomeOverdueMultiPushModule();
        // 如果不是 合并推送，那就是分开推送。暂且不配置。
        List<RepayPlanItemBo> repayPlans = new ArrayList<>();
        stageIncomePlanBos.forEach(v -> {
            if (v.getStageSceneType().equals(StandIncomeStageSceneType.OVER_DUE_IN)) {
                context.getIncomeStageBatchList().add(Pair.of(v.getStageNo(), Arrays.asList(v.getStageNo())));
                filterStages.add(v.getStageNo());
            } else {
                if (PushRuleEnum.OVERDUE_CURRENT_SETTLE_NEXT_DAY_PUSH.name().equals(fundIncomeOverdueMultiPushModule.getOverdueEarlySettleePushLogic())) {
                    Map<Integer, StagePlan> stage2PlanMap = context.getStage2PlanMap();
                    v.setHold(true);
                    v.setInterTemporalFlag(true);
                    v.setAbleIncome(false);
                    RepayPlanItemBo repayPlanItemBo = new RepayPlanItemBo();
                    repayPlanItemBo.setDuePushDate(DateUtils.dateToString(DateUtils.addDay(new Date(), 1), DateStyle.YYYY_MM_DD));
                    repayPlanItemBo.setOrderId(context.getStageOrder().getId().longValue());
                    repayPlanItemBo.setStagePlanNo(stage2PlanMap.get(v.getStageNo()).getStagePlanNo());
                    repayPlans.add(repayPlanItemBo);
                }
            }
        });

        repayPlans.forEach(repayPlanService::updateRepayPlan);

        return filterStages;
    }

    @Override
    public boolean support(StandIncomeNotifyContext context, List<StandIncomeNotifyContext.StageIncomePlanBo> stageIncomePlanBos) {
        if (CollectionUtils.isNotEmpty(stageIncomePlanBos)) {
            FundConfigFundRepayRule fundConfigFundRepayRule = context.getFundConfigFundRepayRule();
            if (context.isFundConfigCheckFlag()
                    && !PushRuleEnum.PUSH_IN_ONE.name().equals(fundConfigFundRepayRule.getFundIncomeOverdueMultiPushModule().getOverdueEarlySettleePushLogic())) {
                // 灰度开，并且包含逾期，包含最后一期提前还
                List<Integer> integers = stageIncomePlanBos.stream().map(StandIncomeNotifyContext.StageIncomePlanBo::getStageNo).collect(Collectors.toList());
                boolean lastStage = context.getStageOrder().getTotalStage().equals(Collections.max(integers));
                // 包含最后一期，期次数量大于1，并且不是所有的都是逾期
                return lastStage && stageIncomePlanBos.size() > 1
                        && !stageIncomePlanBos.stream().allMatch(v -> v.getStageSceneType().equals(StandIncomeStageSceneType.OVER_DUE_IN));
            }
        }

        return false;
    }

    @Override
    public StandIncomeDataBuilderType scene() {
        return StandIncomeDataBuilderType.OVER_DUE_EARLY_SETTLE;
    }
}
