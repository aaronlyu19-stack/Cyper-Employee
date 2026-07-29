package cn.caijiajia.loancore.function.fee.repay.factory;

import cn.caijiajia.loancore.function.bo.RepayEarlySettleAdvSettleFee;
import cn.caijiajia.loancore.function.bo.input.EarlySettleCalcAdvSettleFee;

import java.util.List;

/**
 * desc: 保费计算类
 *
 * @author 1+7
 * @date 2024/8/7 9:37 AM
 */
public interface IEarlySettleAdvSettleFeeCalculator {

    List<RepayEarlySettleAdvSettleFee> calculate(EarlySettleCalcAdvSettleFee earlySettleCalcAdvSettleFee);
}
