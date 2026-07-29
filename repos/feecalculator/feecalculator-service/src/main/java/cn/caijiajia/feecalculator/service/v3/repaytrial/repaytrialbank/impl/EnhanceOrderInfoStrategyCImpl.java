package cn.caijiajia.feecalculator.service.v3.repaytrial.repaytrialbank.impl;

import cn.caijiajia.feecalculator.common.constant.RechargeBankStrategyEnum;
import cn.caijiajia.feecalculator.common.constant.TrialSceneEnum;
import cn.caijiajia.feecalculator.common.resp.repay.AdjustAmountInfoBo;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.OrderInfoBo;
import cn.caijiajia.feecalculator.common.v3.bo.BankStagePlan;
import cn.caijiajia.feecalculator.common.v3.bo.OrderConfigsBo;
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
 * 是否返回回灌计划
 * 调commonRepayTrial接口获取资方回灌计划
 * </pre>
 * Created by maxinyu on 2021-11-16.
 */
@Service
public class EnhanceOrderInfoStrategyCImpl implements EnhanceOrderInfoStrategy {

    @Autowired
    private OrderInfoEnhanceService orderInfoEnhanceService;
    @Autowired
    private LogMonitorService logMonitorService;

    @Override
    public RechargeBankStrategyEnum getStrategyNum() {
        return RechargeBankStrategyEnum.STRATEGY_C_CONFIG_BANK_TRIAL_PLAN;
    }

    @Override
    public void doStrategy(OrderInfoBo orderBo, Integer repayAmount, String trialScene) {

        OrderConfigsBo orderConfigsBo = orderBo.getRepayTrialOrderConfigs();
        if(orderConfigsBo == null || CollectionUtils.isEmpty(orderConfigsBo.getBankRepayPlans())) {
            if (TrialSceneEnum.INCOME.name().equals(trialScene)) {
                logMonitorService.logMonitor(LogMonitorKeyEnum.REPAY_RECHARGE_INCOME_BANK_PLANS_DROP, String.format("策略：%s 未传入资方入账明细", getStrategyNum().name()), orderBo.getBank(), orderBo.getAssetId());
            }
            repayAmount = orderBo.getRepayStagePlanList().stream()
                    .mapToInt(planBo -> planBo.getAdjustAmountInfoBo()
                            .values()
                            .stream()
                            .mapToInt(AdjustAmountInfoBo::getPostLeftValue)
                            .sum()).sum();
            List<BankStagePlan> plans = orderInfoEnhanceService.bankPlanEnhance(orderBo, repayAmount);
            //只调一次资方试算，下次直接从配置map中获取
            orderBo.getRepayTrialOrderConfigs().setBankRepayPlans(plans);
            //用于回灌试算
            orderBo.setBankRepayPlans(plans);
        } else {
            //用于回灌试算
            orderBo.setBankRepayPlans(orderConfigsBo.getBankRepayPlans());
        }

    }
}
