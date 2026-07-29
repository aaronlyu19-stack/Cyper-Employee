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

/**
 * @desc ：结清场景构建
 * @auth ：majc
 * @date ：2023/10/10
 **/
@Slf4j
@Component
public class OverDueNorMalIncomeDataBuilder implements IncomeDataBuilder {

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

        List<RepayPlanItemBo> repayPlans = new ArrayList<>();
        stageIncomePlanBos.forEach(v -> {
            // 逾期的单独拆分出来
            if (v.getStageSceneType().equals(StandIncomeStageSceneType.OVER_DUE_IN)) {
                context.getIncomeStageBatchList().add(Pair.of(v.getStageNo(), Arrays.asList(v.getStageNo())));
                filterStages.add(v.getStageNo());
            } else {
                // 非逾期的需要次日推送
                if (PushRuleEnum.OVERDUE_CURRENT_OTHER_NEXT_DAY_PUSH.name().equals(fundIncomeOverdueMultiPushModule.getOverdueMixNonoverduePushLogic())) {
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
                // 非逾期无需次日推送
            }
        });

        repayPlans.forEach(repayPlanService::updateRepayPlan);

        return filterStages;
    }

    @Override
    public boolean support(StandIncomeNotifyContext context, List<StandIncomeNotifyContext.StageIncomePlanBo> stageIncomePlanBos) {
        FundConfigFundRepayRule fundConfigFundRepayRule = context.getFundConfigFundRepayRule();

        if (context.isFundConfigCheckFlag() && CollectionUtils.isNotEmpty(stageIncomePlanBos)
                && !PushRuleEnum.PUSH_IN_ONE.name().equals(fundConfigFundRepayRule.getFundIncomeOverdueMultiPushModule().getOverdueMixNonoverduePushLogic())) {
            // 灰度开，并且包含逾期与非逾期的一起
            return stageIncomePlanBos.stream().anyMatch(v -> v.getStageSceneType().equals(StandIncomeStageSceneType.OVER_DUE_IN))
                    && stageIncomePlanBos.stream().anyMatch(v -> DateUtils.compareDate(new Date(), context.getStage2PlanMap().get(v.getStageNo()).getRepayDate()) <= 0);
        }

        return false;
    }

    @Override
    public StandIncomeDataBuilderType scene() {
        return StandIncomeDataBuilderType.OVER_DUE_NORMAL_REPAY;
    }
}
