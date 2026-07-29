package cn.caijiajia.feecalculator.service.v3.repaytrial.repaytrialbank.impl;

import cn.caijiajia.feecalculator.common.constant.RechargeBankStrategyEnum;
import cn.caijiajia.feecalculator.common.constant.TrialSceneEnum;
import cn.caijiajia.feecalculator.common.resp.repay.AdjustAmountInfoBo;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.OrderInfoBo;
import cn.caijiajia.feecalculator.common.v3.bo.BankStagePlan;
import cn.caijiajia.feecalculator.service.constant.LogMonitorKeyEnum;
import cn.caijiajia.feecalculator.service.log.LogMonitorService;
import cn.caijiajia.feecalculator.service.v3.repaytrial.repaytrialbank.EnhanceOrderInfoStrategy;
import cn.caijiajia.feecalculator.service.v3.repaytrial.repaytrialbank.OrderInfoEnhanceService;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <pre>
 * 调commonRepayTrial接口获取资方回灌计划
 * 回灌类资方调资方试算，默认按还款分期金额试算（支持多订单试算）
 * </pre>
 * Created by maxinyu on 2021-11-12.
 */
@Service
public class EnhanceOrderInfoStrategyAImpl implements EnhanceOrderInfoStrategy {

    @Autowired
    private OrderInfoEnhanceService orderInfoEnhanceService;
    @Autowired
    private LogMonitorService logMonitorService;

    @Override
    public RechargeBankStrategyEnum getStrategyNum() {
        return RechargeBankStrategyEnum.STRATEGY_A_GET_BANK_TRIAL_PLAN;
    }

    @Override
    public void doStrategy(OrderInfoBo orderBo, Integer repayAmount, String trialScene) {

        if (CollectionUtils.isEmpty(orderBo.getBankRepayPlans()) && CollectionUtils.isEmpty(orderBo.getOrigBankRepayPlans())) {
            if (TrialSceneEnum.INCOME.name().equals(trialScene) && !BankEnum.PACFC.name().equals(orderBo.getBank())) {
                logMonitorService.logMonitor(LogMonitorKeyEnum.REPAY_RECHARGE_INCOME_BANK_PLANS_DROP, String.format("策略：%s 未传入资方入账明细", getStrategyNum().name()), orderBo.getBank(), orderBo.getAssetId());
            }
            repayAmount = orderBo.getRepayStagePlanList().stream()
                    .mapToInt(planBo -> planBo.getAdjustAmountInfoBo()
                            .values()
                            .stream()
                            .mapToInt(AdjustAmountInfoBo::getPostLeftValue)
                            .sum()).sum();
            List<BankStagePlan> plans = orderInfoEnhanceService.bankPlanEnhance(orderBo, repayAmount);
            orderBo.setBankRepayPlans(plans);
        } else {
            if (CollectionUtils.isEmpty(orderBo.getBankRepayPlans())) {
                orderBo.setBankRepayPlans(orderBo.getOrigBankRepayPlans());
            }
        }

    }
}
