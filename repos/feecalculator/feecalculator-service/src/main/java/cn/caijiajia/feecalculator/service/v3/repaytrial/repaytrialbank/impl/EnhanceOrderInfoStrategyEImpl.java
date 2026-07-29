package cn.caijiajia.feecalculator.service.v3.repaytrial.repaytrialbank.impl;

import cn.caijiajia.feecalculator.common.constant.RechargeBankStrategyEnum;
import cn.caijiajia.feecalculator.common.constant.TrialSceneEnum;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.OrderInfoBo;
import cn.caijiajia.feecalculator.common.v3.bo.BankStagePlan;
import cn.caijiajia.feecalculator.service.constant.LogMonitorKeyEnum;
import cn.caijiajia.feecalculator.service.log.LogMonitorService;
import cn.caijiajia.feecalculator.service.v3.repaytrial.repaytrialbank.EnhanceOrderInfoStrategy;
import cn.caijiajia.feecalculator.service.v3.repaytrial.repaytrialbank.OrderInfoEnhanceService;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;


/**
 * <pre>
 * 调commonRepayTrial接口获取资方回灌计划
 * 灵活还款调资方回灌策略，byAmount调资方试算（不支持多订单试算）
 * </pre>
 * Created by maxinyu on 2021-11-16.
 */
@Service
public class EnhanceOrderInfoStrategyEImpl implements EnhanceOrderInfoStrategy {

    @Autowired
    private OrderInfoEnhanceService orderInfoEnhanceService;
    @Autowired
    private LogMonitorService logMonitorService;

    @Override
    public RechargeBankStrategyEnum getStrategyNum() {
        return RechargeBankStrategyEnum.STRATEGY_E_GET_BANK_TRIAL_PLAN;
    }

    @Override
    public void doStrategy(OrderInfoBo orderBo, Integer repayAmount, String trialScene) {

        if(CollectionUtils.isEmpty(orderBo.getBankRepayPlans())) {
            if (TrialSceneEnum.INCOME.name().equals(trialScene)) {
                logMonitorService.logMonitor(LogMonitorKeyEnum.REPAY_RECHARGE_INCOME_BANK_PLANS_DROP, String.format("策略：%s 未传入资方入账明细", getStrategyNum().name()), orderBo.getBank(), orderBo.getAssetId());
            }
            List<BankStagePlan> plans = orderInfoEnhanceService.bankPlanEnhance(orderBo, repayAmount);
            orderBo.setBankRepayPlans(plans);
        }
    }
}
