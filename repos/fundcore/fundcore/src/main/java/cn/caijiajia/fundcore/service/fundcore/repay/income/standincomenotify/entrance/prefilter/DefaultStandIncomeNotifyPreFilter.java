package cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.entrance.prefilter;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.fundcore.bo.standincomenotify.StandIncomeNotifyContext;
import cn.caijiajia.fundcore.enums.standincomenotify.StandIncomeSceneType;
import cn.caijiajia.fundcore.service.fundcore.clearing.repayadjust.ClearingRepayService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
public class DefaultStandIncomeNotifyPreFilter implements StandIncomeNotifyPreFilter {

    @Autowired
    protected ClearingRepayService clearingRepayService;

    @Override
    public List<StandIncomeNotifyContext.StageIncomePlanBo> filter(StandIncomeNotifyContext context) {
        context.getSceneType().add(StandIncomeSceneType.NORMAL_PAY_OFF);

        List<StandIncomeNotifyContext.StageIncomePlanBo> stageIncomePlanBos = new ArrayList<>();
        for (IncomeNotify.NotifyPlan notifyPlan : context.getIncomeNotify().getNotifyPlans()) {
            if (filterNormalPayOffPlan(notifyPlan)) {
                stageIncomePlanBos.add(StandIncomeNotifyContext.StageIncomePlanBo.builder()
                        .stageNo(notifyPlan.getStageNo())
                        .notifyPlan(notifyPlan)
                        .incomeSceneType(StandIncomeSceneType.NORMAL_PAY_OFF)
                        .build());
            }
        }
        return stageIncomePlanBos;
    }

    @Override
    public boolean support(StandIncomeNotifyContext context) {
        return false;
    }

    @Override
    public PreFilterScene scene() {
        return PreFilterScene.DEFAULT;
    }
}
