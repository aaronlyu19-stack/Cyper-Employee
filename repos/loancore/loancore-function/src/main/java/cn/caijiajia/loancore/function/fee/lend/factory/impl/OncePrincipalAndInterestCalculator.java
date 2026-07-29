package cn.caijiajia.loancore.function.fee.lend.factory.impl;

import cn.caijiajia.loancore.common.type.CycleType;
import cn.caijiajia.loancore.function.bo.CalcTermPrincipalInterestInner;
import cn.caijiajia.loancore.function.bo.TermPrincipalInterest;
import cn.caijiajia.loancore.function.bo.input.CalcTermPrincipalInterest;
import cn.caijiajia.loancore.function.fee.lend.factory.IPrincipalAndInterestCalculator;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.function.util.FeeFunctionUtils;
import com.google.common.collect.Lists;

import java.math.BigDecimal;
import java.util.List;

/**
 * desc: 一次性还本付息
 *
 * @author 1+7
 * @date 2024/8/6 7:50 PM
 */
public class OncePrincipalAndInterestCalculator implements IPrincipalAndInterestCalculator {
    @Override
    public List<TermPrincipalInterest> calculate(CalcTermPrincipalInterestInner calcBO) {
        CalcTermPrincipalInterest principalInterest = calcBO.getCalcTermPrincipalInterest();
        ExceptionUtils.checkArgument(CycleType.D == principalInterest.getCycleType());
        ExceptionUtils.checkArgument(principalInterest.getLoanTerm() == 1);
        int cycleDays = principalInterest.getTermDaysMap().get(1);
        BigDecimal interest = FeeFunctionUtils.calcFeeByDayRate(principalInterest.getLoanPrincipal(),
                calcBO.getDayRate(), cycleDays);
        TermPrincipalInterest termBaseAmtBO = TermPrincipalInterest.builder().termNo(1)
                .principal(principalInterest.getLoanPrincipal()).interest(interest).build();
        return Lists.newArrayList(termBaseAmtBO);
    }
}
