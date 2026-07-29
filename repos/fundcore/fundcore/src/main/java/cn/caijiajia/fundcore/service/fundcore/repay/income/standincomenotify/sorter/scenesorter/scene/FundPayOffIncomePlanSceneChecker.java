//package cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.sorter.scenesorter.scene;
//
//import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
//import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.RepayRule;
//import cn.caijiajia.fundcore.bo.standincomenotify.StandIncomeNotifyContext;
//import cn.caijiajia.fundcore.domain.StagePlan;
//import cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.sorter.scenesorter.CommIncomePlanSceneChecker;
//import cn.caijiajia.loanutil.enums.BankEnum;
//import lombok.extern.slf4j.Slf4j;
//import org.apache.commons.lang3.tuple.Pair;
//import org.springframework.stereotype.Component;
//
//import java.util.ArrayList;
//import java.util.List;
//import java.util.Map;
//
///**
// * @desc ：资方结清后， 任然需要入账的资方
// * @auth ：majc
// * @date ：2023/10/30
// **/
//@Slf4j
//@Component
//public class FundPayOffIncomePlanSceneChecker extends CommIncomePlanSceneChecker {
//    @Override
//    public boolean checkAbleIncomeByOrder(StandIncomeNotifyContext context) {
//        IncomeNotify incomeNotify = context.getIncomeNotify();
//        incomeNotify.setBizSerial(incomeNotify.getBizSerial().concat("_0"));
//        return true;
//    }
//
//    @Override
//    public Pair<Boolean,Boolean> checkAbleIncomeByPlan(StandIncomeNotifyContext.StageIncomePlanBo incomePlanBo, StandIncomeNotifyContext context) {
//        Map<Integer, StagePlan> stage2PlanMap = context.getStage2PlanMap();
//        RepayRule repayRule = context.getRepayRule();
//        boolean gracePeriod = standIncomeHelper.checkGracePeriod(stage2PlanMap.get(incomePlanBo.getStageNo()), repayRule);
//        return Pair.of(!gracePeriod, isDebit(incomePlanBo));
//    }
//
//    @Override
//    public boolean support(StandIncomeNotifyContext context) {
//        List<String> banks = new ArrayList<>();
//        banks.add(BankEnum.PACFC.name());
//        return banks.contains(context.getBank());
//    }
//}
