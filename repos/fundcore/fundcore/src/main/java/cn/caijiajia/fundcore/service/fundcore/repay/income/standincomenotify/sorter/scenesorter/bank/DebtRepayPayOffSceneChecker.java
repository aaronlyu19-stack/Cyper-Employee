package cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.sorter.scenesorter.bank;

import cn.caijiajia.fundcore.bo.standincomenotify.StandIncomeNotifyContext;
import cn.caijiajia.fundcore.enums.standincomenotify.StandIncomeSceneType;
import cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.sorter.scenesorter.CommIncomePlanSceneChecker;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * @author liuhai
 * @Date : 2025/7/7
 */
@Slf4j
@Component
public class DebtRepayPayOffSceneChecker extends CommIncomePlanSceneChecker {
    @Override
    public Pair<Boolean, Boolean> checkAbleIncomeByOrder(StandIncomeNotifyContext context) {
        Pair<Boolean, Boolean> booleanBooleanPair = super.checkAbleIncomeByOrder(context);
        if (booleanBooleanPair.getRight()) {
            //默认为true走下面分期纬度判断
            return Pair.of(true, true);
        }
        return booleanBooleanPair;
    }

    @Override
    public Pair<Boolean, Boolean> checkAbleIncomeByPlan(StandIncomeNotifyContext.StageIncomePlanBo stageIncomePlanBo, StandIncomeNotifyContext context) {
        Pair<Boolean, Boolean> booleanBooleanPair = super.checkAbleIncomeByPlan(stageIncomePlanBo, context);
        if (booleanBooleanPair.getRight()) {
            //判断代偿后还款必须客账结清才推送
            if (!stageIncomePlanBo.getIncomeSceneType().equals(StandIncomeSceneType.NORMAL_PAY_OFF)) {
                return Pair.of(false, false);
            }
        }
        Pair<Boolean, Boolean> booleanBooleanPairBuyBack = super.checkAbleIncomeByOrder(context);
        if (booleanBooleanPairBuyBack.getRight()) {
            //回购的场景,判断必须客账结清才推送
            if (!stageIncomePlanBo.getIncomeSceneType().equals(StandIncomeSceneType.NORMAL_PAY_OFF)) {
                return Pair.of(false, false);
            }
        }
        return booleanBooleanPair;
    }

    @Override
    public boolean support(StandIncomeNotifyContext context) {
        List<String> banks = new ArrayList<>();
        banks.add(BankEnum.HECFC.name());
        banks.add(BankEnum.ZHONGANBX.name());
        return banks.contains(context.getBank());
    }

}
