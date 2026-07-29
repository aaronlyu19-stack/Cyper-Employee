package cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.sorter.stagefilter;

import cn.caijiajia.fundcore.bo.standincomenotify.StandIncomeNotifyContext;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.standincomenotify.StandIncomeStageSceneType;
import cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.helper.StandIncomeHelper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * @desc ：提前还款 分期处理器
 * @auth ：majc
 * @date ：2023/9/18
 **/
@Slf4j
@Component
public class AdvanceIncomeStageFilter implements IncomeStageFilter {


    @Autowired
    private StandIncomeHelper standIncomeHelper;

    @Override
    public void filter(StandIncomeNotifyContext context) {
        Map<Integer, StagePlan> stage2PlanMap = context.getStage2PlanMap();
        List<StandIncomeNotifyContext.StageIncomePlanBo> incomePlanBos = context.getStageIncomeBos();
        incomePlanBos.stream()
                .filter(v -> v.getStageSceneType() == null)
                .filter(v -> {
                    StagePlan plan = stage2PlanMap.get(v.getStageNo());
                    return standIncomeHelper.checkAdvanceByNow(plan,context.getIncomeRule());
                }).forEach(v -> {
                    v.setStageSceneType(stageScene());
                });
    }

    @Override
    public StandIncomeStageSceneType stageScene() {

        return StandIncomeStageSceneType.ADVANCE;
    }
}
