package cn.caijiajia.loancore.function.fee.repay.factory.impl;

import cn.caijiajia.loancore.function.bo.RepayGuaranteeFee;
import cn.caijiajia.loancore.function.bo.input.EarlySettleCalcGuaranteeFee;
import cn.caijiajia.loancore.function.fee.repay.factory.IEarlySettleGuaranteeFeeCalculator;

import java.util.List;

public class EarlySettleGuaranteeFeeCalculatorDiffImpl implements IEarlySettleGuaranteeFeeCalculator {
  @Override
  public List<RepayGuaranteeFee> calculate(EarlySettleCalcGuaranteeFee guaranteeFee) {
    throw new UnsupportedOperationException();
  }
}
