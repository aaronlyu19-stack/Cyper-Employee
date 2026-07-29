package cn.caijiajia.feecalculator.service.v3.repaytrial.repaytrialbank.impl;

import cn.caijiajia.feecalculator.common.constant.AdjustDimensionEnum;
import cn.caijiajia.feecalculator.common.constant.RechargeBankStrategyEnum;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.OrderInfoBo;
import cn.caijiajia.feecalculator.service.v3.repaytrial.repaytrialbank.EnhanceOrderInfoStrategy;
import org.springframework.stereotype.Service;

/**
 * <pre>
 *     提前结清纵向入账
 * </pre>
 * Created by maxinyu on 2021-11-16.
 */
@Service
public class EnhanceOrderInfoStrategyFImpl implements EnhanceOrderInfoStrategy {

    @Override
    public RechargeBankStrategyEnum getStrategyNum() {
        return RechargeBankStrategyEnum.STRATEGY_F_EARLY_SETTLE_INCOME_LONGITUDINAL;
    }

    @Override
    public void doStrategy(OrderInfoBo orderBo, Integer repayAmount, String trialScene) {
        orderBo.setIncomeDirection(AdjustDimensionEnum.LONGITUDINAL.name());
    }
}
