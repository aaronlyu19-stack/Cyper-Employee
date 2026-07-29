package cn.caijiajia.loancore.function.fee.repay.factory.impl;

import cn.caijiajia.loancore.function.bo.RepayEarlySettleAdvSettleFee;
import cn.caijiajia.loancore.function.bo.input.EarlySettleCalcAdvSettleFee;
import cn.caijiajia.loancore.function.fee.repay.factory.IEarlySettleAdvSettleFeeCalculator;

import java.util.List;

public class EarlySettleIAdvSettleFeeCalculatorBaffleMonthRateImpl implements IEarlySettleAdvSettleFeeCalculator {
  @Override
  public List<RepayEarlySettleAdvSettleFee> calculate(EarlySettleCalcAdvSettleFee earlySettleCalcAdvSettleFee) {
    throw new UnsupportedOperationException();
  }
}
