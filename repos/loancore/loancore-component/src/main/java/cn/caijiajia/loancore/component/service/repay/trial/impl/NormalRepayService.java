package cn.caijiajia.loancore.component.service.repay.trial.impl;

import cn.caijiajia.loancore.component.processor.repay.context.RepayOrderContext;
import cn.caijiajia.loancore.component.service.repay.trial.IRepayCalculatorService;

/**
 * 默认没有任何调整逻辑.
 */
public abstract class NormalRepayService implements IRepayCalculatorService {
    @Override
    public void calculator(RepayOrderContext calcBO) {

    }

}
