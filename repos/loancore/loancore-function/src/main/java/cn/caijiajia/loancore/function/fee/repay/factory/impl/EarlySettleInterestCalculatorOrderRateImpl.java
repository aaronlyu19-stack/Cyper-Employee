package cn.caijiajia.loancore.function.fee.repay.factory.impl;

import cn.caijiajia.loancore.function.bo.RepayInterest;
import cn.caijiajia.loancore.function.bo.input.EarlySettleCalcInterest;
import cn.caijiajia.loancore.function.fee.repay.factory.IEarlySettleInterestCalculator;
import cn.caijiajia.loancore.function.util.FeeFunctionUtils;
import cn.caijiajia.loancore.function.util.LocalDateUtil;

import java.math.BigDecimal;
import java.util.List;

public class EarlySettleInterestCalculatorOrderRateImpl implements IEarlySettleInterestCalculator {
    @Override
    public List<RepayInterest> calculate(EarlySettleCalcInterest interest) {
        // 本次还款分期
        List<RepayInterest> repayInterests = filterRepayTerms(interest);
        RepayInterest currentTerm = getFirstRepayInterest(interest.getRepayDay(), repayInterests);
        // 计息本金
        BigDecimal leftPrinSum = calcLeftPrin(repayInterests);
        // 费率
        BigDecimal annualRate = interest.getAnnualRate();
        // 计息天数
        int calcDays = calcCalcDays(interest, currentTerm);
        BigDecimal interestByDays = FeeFunctionUtils.calcFeeByDayRate(leftPrinSum, FeeFunctionUtils.toDayFeeRate(annualRate), calcDays);
        //存在按期还款后 再提前结清
        interestByDays = interestByDays.min(currentTerm.getUnpaidInterest()).max(currentTerm.getInterest().subtract(currentTerm.getUnpaidInterest()));
        return buildRepayInterests(repayInterests, currentTerm, interestByDays);
    }


    private static BigDecimal calcLeftPrin(List<RepayInterest> repayInterests) {
        BigDecimal leftPrinSum = BigDecimal.ZERO;
        for (RepayInterest repayInterest : repayInterests) {
            leftPrinSum = leftPrinSum.add(repayInterest.getUnpaidPrincipal());
        }
        return leftPrinSum;
    }

    private static int calcCalcDays(EarlySettleCalcInterest interest, RepayInterest currentTerm) {

        int calcDays;
        if (currentTerm.getTermNo() == 1) {
            //考虑第一期还款结清后的提前结清场景？？？
            calcDays = LocalDateUtil.betweenDay(interest.getWithdrawDay(), interest.getRepayDay()) + 1;
        } else {
            RepayInterest repayInterest = interest.getRepayInterests().stream()
                    .filter(it -> it.getTermNo().equals(currentTerm.getTermNo() - 1)).findFirst().get();
            //试算逾期+提前结清场景
            calcDays = LocalDateUtil.betweenDay(repayInterest.getPmtDueDate(), interest.getRepayDay());
        }
        return calcDays;
    }

}
