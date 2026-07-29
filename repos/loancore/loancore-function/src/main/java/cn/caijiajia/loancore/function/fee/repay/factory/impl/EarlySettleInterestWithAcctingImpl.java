package cn.caijiajia.loancore.function.fee.repay.factory.impl;

import cn.caijiajia.loancore.function.bo.RepayInterest;
import cn.caijiajia.loancore.function.bo.input.EarlySettleCalcInterest;
import cn.caijiajia.loancore.function.fee.repay.factory.IEarlySettleInterestCalculator;
import org.apache.commons.lang3.ObjectUtils;

import java.math.BigDecimal;
import java.util.List;

/**
 * desc: 以计提金额结清
 *
 * @author 1+7
 * @date 2024/11/13 6:49 PM
 */
public class EarlySettleInterestWithAcctingImpl  implements IEarlySettleInterestCalculator {

    @Override
    public List<RepayInterest> calculate(EarlySettleCalcInterest interest) {
        // 本次还款分期
        List<RepayInterest> repayInterests = filterRepayTerms(interest);
        // 还款首期
        RepayInterest currentTerm = getFirstRepayInterest(interest.getRepayDay(), repayInterests);
        BigDecimal settleInterest = ObjectUtils.defaultIfNull(currentTerm.getAcctingInterest(), BigDecimal.ZERO);
        return buildRepayInterests(repayInterests, currentTerm, settleInterest);
    }
}
