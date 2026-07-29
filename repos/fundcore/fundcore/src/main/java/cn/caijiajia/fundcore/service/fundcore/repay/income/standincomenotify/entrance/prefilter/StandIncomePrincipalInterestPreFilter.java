package cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.entrance.prefilter;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigFundRepayRule;
import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.fundconfig.common.workshop.constant.PushRuleEnum;
import cn.caijiajia.fundcore.bo.standincomenotify.StandIncomeNotifyContext;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.enums.standincomenotify.StandIncomeSceneType;
import cn.caijiajia.fundcore.service.fundcore.clearing.repayadjust.ClearingRepayService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class StandIncomePrincipalInterestPreFilter implements StandIncomeNotifyPreFilter {

    @Autowired
    protected ClearingRepayService clearingRepayService;

    @Override
    public List<StandIncomeNotifyContext.StageIncomePlanBo> filter(StandIncomeNotifyContext context) {
        context.getSceneType().add(StandIncomeSceneType.PRINCIPAL_INTEREST_PAY_OFF);

        List<StandIncomeNotifyContext.StageIncomePlanBo> stageIncomePlanBos = new ArrayList<>();
        for (IncomeNotify.NotifyPlan notifyPlan : context.getIncomeNotify().getNotifyPlans()) {
            if (filterNormalPayOffPlan(notifyPlan)) {
                stageIncomePlanBos.add(StandIncomeNotifyContext.StageIncomePlanBo.builder()
                        .stageNo(notifyPlan.getStageNo())
                        .notifyPlan(notifyPlan)
                        .incomeSceneType(StandIncomeSceneType.NORMAL_PAY_OFF)
                        .build());
                continue;
            }
            if (filterPriIntPayOffPlan(notifyPlan)) {
                stageIncomePlanBos.add(StandIncomeNotifyContext.StageIncomePlanBo.builder()
                        .stageNo(notifyPlan.getStageNo())
                        .notifyPlan(notifyPlan)
                        .incomeSceneType(StandIncomeSceneType.PRINCIPAL_INTEREST_PAY_OFF)
                        .build());
            }
        }
        return stageIncomePlanBos;
    }

    @Override
    public boolean support(StandIncomeNotifyContext context) {
        if (context.isFundConfigCheckFlag()) {
            // 灰度内，资方本息结清推送资方入账
            FundConfigFundRepayRule fundConfigFundRepayRule = context.getFundConfigFundRepayRule();
            String pushWhenFundSettle = fundConfigFundRepayRule.getFundIncomePushRuleModule().getPushWhenFundSettle();
            return PushRuleEnum.PUSH.name().equals(pushWhenFundSettle) || PushRuleEnum.PUSH_WHEN_FUND_PI_SETTLE.name().equals(pushWhenFundSettle) ;
        }
        List<String> checkItems = context.getCheckItems();
        return checkItems.contains(RepayCheckEnum.PRINCIPAL_INTEREST_PAY_OFF_PUSH_FUND.name());
    }


    /**
     * 过滤本息结清的分期
     *
     * @param notifyPlan
     * @return
     */
    private boolean filterPriIntPayOffPlan(IncomeNotify.NotifyPlan notifyPlan) {
        return notifyPlan.getLeftPrinciple() == 0 && notifyPlan.getLeftFee() == 0
                && (notifyPlan.getPrinciple() > 0 || notifyPlan.getFee() > 0
                || notifyPlan.getFeeFree() > 0);
    }

    @Override
    public PreFilterScene scene() {
        return PreFilterScene.PRINCIPAL_INTEREST_PAY_OFF;
    }
}
