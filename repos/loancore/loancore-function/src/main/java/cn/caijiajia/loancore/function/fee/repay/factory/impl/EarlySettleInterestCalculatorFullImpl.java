package cn.caijiajia.loancore.function.fee.repay.factory.impl;

import cn.caijiajia.loancore.function.bo.RepayInterest;
import cn.caijiajia.loancore.function.bo.input.EarlySettleCalcInterest;
import cn.caijiajia.loancore.function.fee.repay.factory.IEarlySettleInterestCalculator;

import java.util.List;

public class EarlySettleInterestCalculatorFullImpl implements IEarlySettleInterestCalculator {
  @Override
  public List<RepayInterest> calculate(EarlySettleCalcInterest interest) {
    //不做任何调整
    return interest.getRepayInterests();
  }
}
