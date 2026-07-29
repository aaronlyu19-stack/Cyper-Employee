package cn.caijiajia.loancore.function.fee.utils;

import cn.caijiajia.loancore.common.type.CycleType;
import cn.caijiajia.loancore.function.bo.LoanRate;
import cn.caijiajia.loancore.function.bo.TermPrincipalInterest;
import cn.caijiajia.loancore.function.bo.input.CalcInterestBaseData;
import cn.caijiajia.loancore.function.util.BigDecimalUtil;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.function.util.FeeFunctionUtils;
import com.google.common.collect.Lists;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * desc: 分期计算相关函数
 */
public class TermCalculateUtil {

    /**
     * 等额本息-按期计息
     */
    public static List<TermPrincipalInterest> equalPrincipalAndInterest(CalcInterestBaseData baseData,
                                                                        BigDecimal termRate) {
        List<TermPrincipalInterest> termBaseAmtBOS = Lists.newArrayList();
        // 每月还款总额
        final BigDecimal pmtAmount = FeeFunctionUtils.PMT(termRate, baseData.getLoanTerm(),baseData.getLoanPrincipal().negate());

        BigDecimal leftPrincipal = baseData.getLoanPrincipal();
        for (int termNo = 1; termNo <= baseData.getLoanTerm(); termNo++) {
            // 当期实际利息（按期）
            BigDecimal termInterest = FeeFunctionUtils.calcFeeByTermRate(leftPrincipal, termRate);
            // 当期本金（标准pmt - 标准利息）
            BigDecimal termPrincipal = pmtAmount.subtract(termInterest);
            // 最后一期本金兜底
            if (Objects.equals(termNo, baseData.getLoanTerm())) {
                termPrincipal = leftPrincipal;
            }
            // 剩余本金
            leftPrincipal = leftPrincipal.subtract(termPrincipal);
            termBaseAmtBOS.add(TermPrincipalInterest.builder().termNo(termNo).interest(termInterest).principal(termPrincipal).build());
        }
        checkResult(baseData, termBaseAmtBOS);
        return termBaseAmtBOS;
    }

    /**
     * 等额本息-按每月实际天数计息
     */
    public static List<TermPrincipalInterest> equalPrincipalAndInterestByDay(CalcInterestBaseData baseData,
                                                                        LoanRate loanRate,
                                                                        Map<Integer, Integer> calcInterestTypeDataMap) {
        List<TermPrincipalInterest> termBaseAmtBOS = Lists.newArrayList();
        // 每月还款总额
        final BigDecimal pmtAmount = FeeFunctionUtils.PMT(loanRate.getAnnualRate(), baseData.getLoanPrincipal(), baseData.getLoanTerm());

        BigDecimal leftPrincipal = baseData.getLoanPrincipal();
        for (int termNo = 1; termNo <= baseData.getLoanTerm(); termNo++) {
            int calcInterestDays = calcInterestTypeDataMap.get(termNo);
            // 当期实际利息（按日）
            BigDecimal termInterest = FeeFunctionUtils.calcFeeByDayRate(leftPrincipal, loanRate.getDayRate(), calcInterestDays);
            // 当期本金（标准pmt - 标准利息）
            BigDecimal termPrincipal = pmtAmount.subtract(termInterest);
            // 最后一期本金兜底
            if (Objects.equals(termNo, baseData.getLoanTerm())) {
                termPrincipal = leftPrincipal;
            }
            // 剩余本金
            leftPrincipal = leftPrincipal.subtract(termPrincipal);
            termBaseAmtBOS.add(TermPrincipalInterest.builder().termNo(termNo).interest(termInterest).principal(termPrincipal).build());
        }
        checkResult(baseData, termBaseAmtBOS);
        return termBaseAmtBOS;
    }

    /**
     * 等额本金-按期
     */
    public static List<TermPrincipalInterest> equalPrincipal(CalcInterestBaseData baseData,
                                                             LoanRate loanRate) {

        // 平均本金
        BigDecimal avgPrincipal = BigDecimalUtil.divide(baseData.getLoanPrincipal(), new BigDecimal(baseData.getLoanTerm()));

        BigDecimal leftPrincipal = baseData.getLoanPrincipal();
        List<TermPrincipalInterest> termBaseAmtBOS = Lists.newArrayList();
        for (int termNo = 1; termNo <= baseData.getLoanTerm(); termNo++) {
            // 当期利息（按期）
            BigDecimal termInterest = FeeFunctionUtils.calcFeeByTermRate(leftPrincipal, loanRate.getTermRate());
            // 当期本金
            BigDecimal termPrincipal = avgPrincipal;
            // 最后一期本金兜底
            if (Objects.equals(termNo, baseData.getLoanTerm())) {
                termPrincipal = leftPrincipal;
            }
            // 剩余本金
            leftPrincipal = leftPrincipal.subtract(termPrincipal);
            termBaseAmtBOS.add(TermPrincipalInterest.builder().termNo(termNo).interest(termInterest).principal(termPrincipal).build());
        }
        checkResult(baseData, termBaseAmtBOS);
        return termBaseAmtBOS;
    }

    /**
     * 等额本金-按日
     */
    public static List<TermPrincipalInterest> equalPrincipalByDay(CalcInterestBaseData baseData,
                                                             LoanRate loanRate,
                                                             Map<Integer, Integer> calcInterestTypeDataMap) {
        // 平均本金
        BigDecimal avgPrincipal = BigDecimalUtil.divide(baseData.getLoanPrincipal(), new BigDecimal(baseData.getLoanTerm()));

        BigDecimal leftPrincipal = baseData.getLoanPrincipal();
        List<TermPrincipalInterest> termBaseAmtBOS = Lists.newArrayList();
        for (int termNo = 1; termNo <= baseData.getLoanTerm(); termNo++) {
            int calcInterestDays = calcInterestTypeDataMap.get(termNo);
            // 当期利息（按日）
            BigDecimal termInterest = FeeFunctionUtils.calcFeeByDayRate(leftPrincipal, loanRate.getDayRate(), calcInterestDays);
            // 当期本金
            BigDecimal termPrincipal = avgPrincipal;
            // 最后一期本金兜底
            if (Objects.equals(termNo, baseData.getLoanTerm())) {
                termPrincipal = leftPrincipal;
            }
            // 剩余本金
            leftPrincipal = leftPrincipal.subtract(termPrincipal);
            termBaseAmtBOS.add(TermPrincipalInterest.builder().termNo(termNo).interest(termInterest).principal(termPrincipal).build());
        }
        checkResult(baseData, termBaseAmtBOS);
        return termBaseAmtBOS;
    }

    public static LocalDate calcFirstDueDateOfMonthEndRule(LocalDate lendingDate,
                                                           LocalDate firstPmtDueDate,
                                                           Integer repayDay,
                                                           List<Integer> loanDays) {
        if (loanDays.contains(lendingDate.getDayOfMonth())) {
            firstPmtDueDate = firstPmtDueDate.withDayOfMonth(repayDay);
        }
        return firstPmtDueDate;
    }

    /**
     * 计算账期制首期还款日
     */
    public static LocalDate calcFirstDueDateOfStmt(LocalDate lendDate, Integer stmtDay, Integer pmtDay) {
        int nowDay = lendDate.getDayOfMonth();
        // 出账日
        LocalDate stmtDate = calcStmtDay(lendDate, stmtDay, pmtDay, nowDay);
        // 还款日所在月
        LocalDate repayMonth;
        if (pmtDay < stmtDay) {
            repayMonth = stmtDate.plusMonths(1);
        } else {
            repayMonth = stmtDate;
        }
        return repayMonth.withDayOfMonth(pmtDay).atStartOfDay().toLocalDate();
    }

    private static LocalDate calcStmtDay(LocalDate lendDate,
                                         Integer stmtDay,
                                         Integer pmtDay,
                                         int nowDay) {
        if (nowDay < stmtDay) {
            return lendDate.withDayOfMonth(pmtDay);
        }
        return lendDate.withDayOfMonth(pmtDay).plusMonths(1);
    }

    /**
     * 计算下一期还款日
     */
    public static LocalDate calcNextDueDate(LocalDate startDate,
                                            CycleType cycleType,
                                            int val) {
        return calcDateByCycle(startDate, cycleType, val);
    }

    private static LocalDate calcDateByCycle(LocalDate startDate, CycleType cycleType, int val) {
        LocalDate dueDate = null;
        switch (cycleType) {
            case Y:
                dueDate = startDate.plusYears(val);
                break;
            case M:
                dueDate = startDate.plusMonths(val);
                break;
            case D:
                dueDate = startDate.plusDays(val);
                break;
            default:
        }
        return dueDate;
    }

    /**
     * 根据起息日，计算对应期数还款日
     */
    public static LocalDate calcDueDateByLendDate(LocalDate lendDate, int ternNo,
                                                  CycleType cycleType,
                                                  int cycleVal) {
        int val = ternNo * cycleVal;
        return calcDateByCycle(lendDate, cycleType, val);
    }

    /**
     * 先息后本
     * @return
     */
    public static List<TermPrincipalInterest> interestBeforePrincipal(CalcInterestBaseData baseData,
                                                               LoanRate loanRate) {
        BigDecimal leftPrincipal = baseData.getLoanPrincipal();
        List<TermPrincipalInterest> termBaseAmtBOS = Lists.newArrayList();
        for (int termNo = 1; termNo <= baseData.getLoanTerm(); termNo++) {
            // 当期利息（按期）
            BigDecimal termInterest = FeeFunctionUtils.calcFeeByTermRate(leftPrincipal, loanRate.getTermRate());
            BigDecimal termPrincipal = BigDecimal.ZERO;
            if (Objects.equals(termNo, baseData.getLoanTerm())) {
                // 最后一期本金兜底
                termPrincipal = leftPrincipal;
            }
            // 剩余本金
            leftPrincipal = leftPrincipal.subtract(termPrincipal);
            termBaseAmtBOS.add(TermPrincipalInterest.builder().termNo(termNo).interest(termInterest).principal(termPrincipal).build());
        }
        checkResult(baseData, termBaseAmtBOS);
        return termBaseAmtBOS;
    }

    private static void checkResult(CalcInterestBaseData baseData, List<TermPrincipalInterest> termBos) {
        BigDecimal principalResult = BigDecimal.ZERO;
        for (TermPrincipalInterest principalInterest : termBos) {
            principalResult = principalResult.add(principalInterest.getPrincipal());
        }
        ExceptionUtils.checkArgument(BigDecimalUtil.equals(baseData.getLoanPrincipal(), principalResult), "本金计算异常");
    }


}