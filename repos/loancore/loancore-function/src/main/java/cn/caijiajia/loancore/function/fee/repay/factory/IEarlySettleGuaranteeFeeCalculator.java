package cn.caijiajia.loancore.function.fee.repay.factory;

import cn.caijiajia.loancore.function.bo.RepayGuaranteeFee;
import cn.caijiajia.loancore.function.bo.input.EarlySettleCalcGuaranteeFee;

import java.util.List;

/**
 * desc: 保费计算类
 *
 * @author 1+7
 * @date 2024/8/7 9:37 AM
 */
public interface IEarlySettleGuaranteeFeeCalculator {

    List<RepayGuaranteeFee> calculate(EarlySettleCalcGuaranteeFee guaranteeFee);
}
