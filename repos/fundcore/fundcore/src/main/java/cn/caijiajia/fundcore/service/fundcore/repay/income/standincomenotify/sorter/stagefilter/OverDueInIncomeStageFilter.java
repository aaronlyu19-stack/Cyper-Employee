package cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.sorter.stagefilter;

import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.RepayRule;
import cn.caijiajia.fundcore.bo.standincomenotify.StandIncomeNotifyContext;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.standincomenotify.StandIncomeStageSceneType;
import cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.helper.StandIncomeHelper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @desc ：逾期内 分期处理器
 * @auth ：majc
 * @date ：2023/9/18
 **/
@Slf4j
@Component
public class OverDueInIncomeStageFilter implements IncomeStageFilter {

    @Autowired
    private StandIncomeHelper standIncomeHelper;

    @Override
    public void filter(StandIncomeNotifyContext context) {

        Map<Integer, StagePlan> stage2PlanMap = context.getStage2PlanMap();
        RepayRule repayRule = context.getRepayRule();
        context.getStageIncomeBos().stream()
                .filter(v -> v.getStageSceneType() == null)
                .filter(v -> {
                    StagePlan plan = stage2PlanMap.get(v.getStageNo());
                    return standIncomeHelper.checkOverDueInGrace(plan, context.getIncomeRule());
                }).forEach(v -> {
                    v.setStageSceneType(stageScene());
                });

    }


    @Override
    public StandIncomeStageSceneType stageScene() {
        return StandIncomeStageSceneType.OVER_DUE_IN;
    }
}
