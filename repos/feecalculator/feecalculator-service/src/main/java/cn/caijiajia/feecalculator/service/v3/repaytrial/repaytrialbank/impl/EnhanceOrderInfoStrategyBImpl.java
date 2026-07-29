package cn.caijiajia.feecalculator.service.v3.repaytrial.repaytrialbank.impl;

import cn.caijiajia.feecalculator.common.constant.RechargeBankStrategyEnum;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.OrderInfoBo;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.StagePlanInfoBo;
import cn.caijiajia.feecalculator.common.v3.bo.BankStagePlan;
import cn.caijiajia.feecalculator.service.v3.repaytrial.repaytrialbank.EnhanceOrderInfoStrategy;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <pre>
 * 根据回灌计划重新指定还款分期号
 * 逾期90+天纵向跨期入账，支持RE传一期，还多期逻辑
 * </pre>
 * Created by maxinyu on 2021-11-16.
 */
@Service
public class EnhanceOrderInfoStrategyBImpl implements EnhanceOrderInfoStrategy {

    @Override
    public RechargeBankStrategyEnum getStrategyNum() {
        return RechargeBankStrategyEnum.STRATEGY_B_REPAY_PLAN_NOS;
    }

    @Override
    public void doStrategy(OrderInfoBo orderBo, Integer repayAmount, String trialScene) {

        List<String> repayPlanNos = orderBo.getRepayStagePlanNos();
        //分期与分期号映射关系
        Map<Integer, String> orignPlanNosMap = orderBo.getOriginalStagePlanList().stream().collect(Collectors.toMap(StagePlanInfoBo::getStageNo,StagePlanInfoBo::getStagePlanNo));
        for (BankStagePlan bankStagePlan : orderBo.getBankRepayPlans()) {
            String stagePlanNo = orignPlanNosMap.get(bankStagePlan.getStageNo());
            if(!repayPlanNos.contains(stagePlanNo)){
                repayPlanNos.add(stagePlanNo);
            }
        }

    }
}
