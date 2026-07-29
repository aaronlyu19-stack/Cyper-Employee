package cn.caijiajia.loancore.function.fee.lend;

import cn.caijiajia.loancore.common.type.CalcInterestType;
import cn.caijiajia.loancore.function.bo.CalcTermPrincipalInterestInner;
import cn.caijiajia.loancore.function.bo.TermPrincipalInterest;
import cn.caijiajia.loancore.function.bo.input.CalcTermPrincipalInterest;
import cn.caijiajia.loancore.function.fee.lend.factory.FeeFactory;
import cn.caijiajia.loancore.function.fee.lend.factory.IPrincipalAndInterestCalculator;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.function.util.FeeFunctionUtils;
import cn.caijiajia.loancore.function.util.ValidateUtil;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

/**
 * desc:本息计算类
 *
 * @author 1+7
 * @date 2024/7/29 9:27 PM
 */
public class PrincipalAndInterestFunction {

    /**
     * 1.本息计算
     */
    public static List<TermPrincipalInterest> calcTermPrincipalInterest(CalcTermPrincipalInterest calcTermPrincipalInterest) {
        check(calcTermPrincipalInterest);

        IPrincipalAndInterestCalculator principalAndInterestService = FeeFactory.getPrincipalAndInterestService(calcTermPrincipalInterest);
        ExceptionUtils.checkArgument(principalAndInterestService != null, String.format("不支持的计息方式:%s", calcTermPrincipalInterest.getRepayMethod()));
        CalcTermPrincipalInterestInner calcBO = transfer(calcTermPrincipalInterest);
        List<TermPrincipalInterest> termPrincipalInterests = principalAndInterestService.calculate(calcBO);
        if (calcTermPrincipalInterest.isFirstCalcInterestByDay()) {
            TermPrincipalInterest firstTerm = termPrincipalInterests.stream().min(Comparator.comparingInt(TermPrincipalInterest::getTermNo)).orElseThrow(IllegalArgumentException::new);
            int calcFeeDays = calcTermPrincipalInterest.getTermDaysMap().get(1);
            BigDecimal newInterest = FeeFunctionUtils.calcFeeByDayRate(calcTermPrincipalInterest.getLoanPrincipal(), FeeFunctionUtils.toDayFeeRate(calcTermPrincipalInterest.getAnnualRate()), calcFeeDays);
            firstTerm.setInterest(newInterest);
        }
        return termPrincipalInterests;
    }

    private static void check(CalcTermPrincipalInterest calcTermPrincipalInterest) {
        ValidateUtil.validate(calcTermPrincipalInterest);
        if (CalcInterestType.BY_DAY == calcTermPrincipalInterest.getCalcInterestType()) {
            ExceptionUtils.checkNotNull(calcTermPrincipalInterest.getTermDaysMap());
        }
    }

    private static CalcTermPrincipalInterestInner transfer(CalcTermPrincipalInterest calcTermPrincipalInterest) {
        CalcTermPrincipalInterestInner calcTermPrincipalInterestInner = new CalcTermPrincipalInterestInner(calcTermPrincipalInterest);
        calcTermPrincipalInterestInner.setMonthRate(FeeFunctionUtils.toMonthFeeRate(calcTermPrincipalInterest.getAnnualRate()));
        calcTermPrincipalInterestInner.setDayRate(FeeFunctionUtils.toDayFeeRate(calcTermPrincipalInterest.getAnnualRate()));
        calcTermPrincipalInterestInner.setTermRate(FeeFunctionUtils.toTermRate(calcTermPrincipalInterest.getAnnualRate(),
                calcTermPrincipalInterest.getCycleType(),calcTermPrincipalInterest.getCycleIntervalValue()));
        return calcTermPrincipalInterestInner;
    }
}
