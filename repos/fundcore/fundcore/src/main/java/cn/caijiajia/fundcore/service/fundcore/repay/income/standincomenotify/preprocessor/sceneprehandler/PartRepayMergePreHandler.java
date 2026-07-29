package cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.preprocessor.sceneprehandler;

import cn.caijiajia.assemble.element.domainobj.fundconfig.module.fundrepay.FundIncomePushRuleModule;
import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.fundconfig.common.workshop.constant.PushAmountBaseOnEnum;
import cn.caijiajia.fundcore.bo.standincomenotify.StandIncomeNotifyContext;
import cn.caijiajia.fundcore.domain.RepayDetailLog;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.enums.standincomenotify.StandIncomeScenePreType;
import cn.caijiajia.fundcore.service.fundcore.common.RepayDetailLogService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Component
public class PartRepayMergePreHandler implements IncomeScenePreHandler {

    @Autowired
    private RepayDetailLogService repayDetailLogService;
    @Autowired
    private TransLogService transLogService;

    @Override
    public void hand(StandIncomeNotifyContext context) {
        StageOrder order = context.getStageOrder();
        List<IncomeNotify.NotifyPlan> notifyPlans = context.getStageIncomeBos().stream()
                .map(StandIncomeNotifyContext.StageIncomePlanBo::getNotifyPlan).collect(Collectors.toList());
        List<Integer> stageNos = notifyPlans.stream().map(IncomeNotify.NotifyPlan::getStageNo).collect(Collectors.toList());
        List<RepayDetailLog> repayLogs =
                repayDetailLogService.queryRepayDetails(order.getStageOrderNo(), stageNos);
        Map<Integer, List<RepayDetailLog>> repayLogsMap = repayLogs.stream().collect(Collectors.groupingBy(RepayDetailLog::getStageNo));

        for (IncomeNotify.NotifyPlan notifyPlan : notifyPlans) {
            // 如果之前存在过部分入账，本次如果结清了或者本息结清了，将前面几次的金额成分添加到本次入账上下文中。
            // 需要配置的场景为，资方已我们对客收费为准的资方
            mergeHis(notifyPlan, repayLogsMap.get(notifyPlan.getStageNo()));

        }
    }

    private void mergeHis(IncomeNotify.NotifyPlan notifyPlan, List<RepayDetailLog> repayDetailLogs) {

        // 如果存在推送资方的记录，这边做下排除
        if (transLogService.getLogByOrderNoAndStageNoRangeAndTransType(notifyPlan.getStageOrderNo(), notifyPlan.getStageNo(), TransType.INCOME.name()) != null) {
            return;
        }
        notifyPlan.setPrinciple(repayDetailLogs.stream().filter(v -> v.getPrinciple() != null).mapToInt(RepayDetailLog::getPrinciple).sum());
        notifyPlan.setFee(repayDetailLogs.stream().filter(v -> v.getInterest() != null).mapToInt(RepayDetailLog::getInterest).sum());
        notifyPlan.setRealRepayAmount(repayDetailLogs.stream().filter(v -> v.getRealRepayAmount() != null).mapToInt(RepayDetailLog::getRealRepayAmount).sum());
        notifyPlan.setInterest(repayDetailLogs.stream().filter(v -> v.getFee() != null).mapToInt(RepayDetailLog::getFee).sum());
        notifyPlan.setWarrantyFee(repayDetailLogs.stream().filter(v -> v.getWarrantyFee() != null).mapToInt(RepayDetailLog::getWarrantyFee).sum());
        notifyPlan.setLateFee(repayDetailLogs.stream().filter(v -> v.getLateFee() != null).mapToInt(RepayDetailLog::getLateFee).sum());
        notifyPlan.setMerchantFee(repayDetailLogs.stream().filter(v -> v.getMerchantFee() != null).mapToInt(RepayDetailLog::getMerchantFee).sum());
        notifyPlan.setPrepaymentFee(repayDetailLogs.stream().filter(v -> v.getPrepaymentFee() != null).mapToInt(RepayDetailLog::getPrepaymentFee).sum());
        notifyPlan.setTotalAmount(repayDetailLogs.stream().filter(v -> v.getRealRepayAmount() != null).mapToInt(RepayDetailLog::getRealRepayAmount).sum());

    }

    @Override
    public boolean support(StandIncomeNotifyContext context) {
        // 再灰度内，并且已客账金额为准，合并下历史的入账金额成分
        if (context.isFundConfigCheckFlag()) {
            FundIncomePushRuleModule fundIncomePushRuleModule = context.getFundConfigFundRepayRule().getFundIncomePushRuleModule();
            return PushAmountBaseOnEnum.BASE_ON_CUST.name().equals(fundIncomePushRuleModule.getIncomePushAmountBaseOn());
        }
        // 这边默认不合并，后续都不需要合并这个操作，需要拿核心的入账明细，在还款流程中取repayDetailLog的所有记录就好
        List<String> checkItems = context.getCheckItems();
        return checkItems.contains(RepayCheckEnum.PART_REPAY_MERGE_REPAY_NOTIFY.name());
    }

    @Override
    public StandIncomeScenePreType preType() {
        return StandIncomeScenePreType.PART_REPAY_MERGE_REPAY_NOTIFY;
    }
}
