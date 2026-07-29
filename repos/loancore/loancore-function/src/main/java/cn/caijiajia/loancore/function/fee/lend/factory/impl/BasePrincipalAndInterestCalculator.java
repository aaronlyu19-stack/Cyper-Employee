package cn.caijiajia.loancore.function.fee.lend.factory.impl;

import cn.caijiajia.loancore.function.bo.CalcTermPrincipalInterestInner;
import cn.caijiajia.loancore.function.bo.LoanRate;
import cn.caijiajia.loancore.function.bo.TermPrincipalInterest;
import cn.caijiajia.loancore.function.bo.input.CalcInterestBaseData;
import cn.caijiajia.loancore.function.bo.input.CalcTermPrincipalInterest;
import cn.caijiajia.loancore.function.fee.lend.factory.IPrincipalAndInterestCalculator;

import java.util.List;
import java.util.Map;

public abstract class BasePrincipalAndInterestCalculator implements IPrincipalAndInterestCalculator {

    public List<TermPrincipalInterest> calculate(CalcTermPrincipalInterestInner calcTermPrincipalInterestInner) {
        CalcInterestBaseData calcInterestBaseData = convertCalcInterestBaseData(calcTermPrincipalInterestInner);
        Map<Integer, Integer> termDaysMap = calcTermPrincipalInterestInner.getCalcTermPrincipalInterest().getTermDaysMap();
        LoanRate loanRate = convertLoanRate(calcTermPrincipalInterestInner);
        return doCalculate(calcInterestBaseData, loanRate, termDaysMap);
    }

    protected abstract List<TermPrincipalInterest> doCalculate(CalcInterestBaseData baseData,
                                                               LoanRate loanRate,
                                                               Map<Integer, Integer> integerCalcInterestTypeDataMap);

    private CalcInterestBaseData convertCalcInterestBaseData(CalcTermPrincipalInterestInner interestInner) {
        CalcTermPrincipalInterest calcTermPrincipalInterest = interestInner.getCalcTermPrincipalInterest();
        CalcInterestBaseData calcInterestBaseData = new CalcInterestBaseData();
        calcInterestBaseData.setLendingDate(calcTermPrincipalInterest.getLendingDate());
        calcInterestBaseData.setLoanPrincipal(calcTermPrincipalInterest.getLoanPrincipal());
        calcInterestBaseData.setLoanTerm(calcTermPrincipalInterest.getLoanTerm());
        return calcInterestBaseData;
    }

    private LoanRate convertLoanRate(CalcTermPrincipalInterestInner interestInner) {
        LoanRate loanRate = new LoanRate();
        loanRate.setAnnualRate(interestInner.getCalcTermPrincipalInterest().getAnnualRate());
        loanRate.setMonthRate(interestInner.getMonthRate());
        loanRate.setTermRate(interestInner.getTermRate());
        loanRate.setDayRate(interestInner.getDayRate());
        return loanRate;
    }
}
