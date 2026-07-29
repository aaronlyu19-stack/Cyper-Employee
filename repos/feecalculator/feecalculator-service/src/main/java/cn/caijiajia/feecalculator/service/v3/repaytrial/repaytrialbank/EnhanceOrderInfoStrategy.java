package cn.caijiajia.feecalculator.service.v3.repaytrial.repaytrialbank;

import cn.caijiajia.feecalculator.common.constant.RechargeBankStrategyEnum;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.OrderInfoBo;

/**
 * <pre>
 * 订单信息增强策略类
 * </pre>
 * Created by maxinyu on 2021-11-12.
 */
public interface EnhanceOrderInfoStrategy {

    RechargeBankStrategyEnum getStrategyNum();

    /**
     *
     * @param orderBo
     * @param repayAmount 只有富民灵活还款试算（E策略）时，会使用外部传递金额
     * @param trialScene
     */
    void doStrategy(OrderInfoBo orderBo, Integer repayAmount, String trialScene);
}
