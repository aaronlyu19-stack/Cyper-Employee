package cn.caijiajia.loancore.function.fee.repay;

import cn.caijiajia.loancore.function.bo.RepayGuaranteeFee;
import cn.caijiajia.loancore.function.bo.RepayInterest;
import cn.caijiajia.loancore.function.bo.input.EarlySettleCalcGuaranteeFee;
import cn.caijiajia.loancore.function.bo.input.EarlySettleCalcInterest;
import cn.caijiajia.loancore.function.fee.repay.factory.EarlySettleFactory;
import cn.caijiajia.loancore.function.fee.repay.factory.IEarlySettleGuaranteeFeeCalculator;
import cn.caijiajia.loancore.function.fee.repay.factory.IEarlySettleInterestCalculator;
import cn.caijiajia.loancore.function.util.ValidateUtil;

import java.util.List;

public class EarlySettleAdvFunction {
  public static List<RepayInterest> calculateInterest(EarlySettleCalcInterest interest){
    ValidateUtil.validate(interest);
    IEarlySettleInterestCalculator interestCalculator = EarlySettleFactory.getInterestCalculator(interest.getEarlySettleInterestCalcType());
    return interestCalculator.calculate(interest);
  }
  public static List<RepayGuaranteeFee> calculateGuaranteeFee(EarlySettleCalcGuaranteeFee guaranteeFee){
    ValidateUtil.validate(guaranteeFee);
    IEarlySettleGuaranteeFeeCalculator guaranteeFeeCalculator = EarlySettleFactory.getGuaranteeFeeCalculator(guaranteeFee.getEarlySettleGuaranteeFeeCalcType());
    return guaranteeFeeCalculator.calculate(guaranteeFee);
  }

}
