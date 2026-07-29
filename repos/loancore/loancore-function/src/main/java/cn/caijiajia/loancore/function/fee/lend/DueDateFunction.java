package cn.caijiajia.loancore.function.fee.lend;

import cn.caijiajia.loancore.function.bo.TermDueDate;
import cn.caijiajia.loancore.function.bo.input.CalcFirstTermDueDate;
import cn.caijiajia.loancore.function.bo.input.CalcDueDateSetOfMonthEndRule;
import cn.caijiajia.loancore.function.bo.input.CalcStmtRepayDayRule;
import cn.caijiajia.loancore.function.bo.input.CalcTermDueDate;
import cn.caijiajia.loancore.function.bo.rule.DueDateSetOfMonthEndRule;
import cn.caijiajia.loancore.function.bo.StmtRepayDay;
import cn.caijiajia.loancore.function.fee.utils.TermCalculateUtil;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.function.util.LocalDateUtil;
import cn.caijiajia.loancore.function.util.ValidateUtil;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDate;
import java.util.List;


@Slf4j
public class DueDateFunction {

    /**
     * 基于周期配置，计算默认首期还款日
     */
    public static LocalDate calcDefaultFirstTermDueDate(CalcFirstTermDueDate termDueDate) {
        ValidateUtil.validate(termDueDate);
        return TermCalculateUtil.calcNextDueDate(termDueDate.getLendingDate(), termDueDate.getCycleType(), termDueDate.getCycleIntervalValue());
    }

    /**
     * 账单调整首期还款日
     */
    public static LocalDate calcStmtRepayDayRule(CalcStmtRepayDayRule calcStmtRepayDayRule) {
        ValidateUtil.validate(calcStmtRepayDayRule);
        StmtRepayDay stmtRepayDayRule = calcStmtRepayDayRule.getStmtRepayDayRule();
        return TermCalculateUtil.calcFirstDueDateOfStmt(calcStmtRepayDayRule.getLendDate(),
                stmtRepayDayRule.getStmtDay(), stmtRepayDayRule.getPmtDay());
    }

    /**
     * 月末调整首期还款日
     */
    public static LocalDate calcRepayDaySetOfMonthEndRule(CalcDueDateSetOfMonthEndRule monthEndRule) {
        ValidateUtil.validate(monthEndRule);
        DueDateSetOfMonthEndRule dueDateSetOfMonthEndRule = monthEndRule.getDueDateSetOfMonthEndRule();
        return TermCalculateUtil.calcFirstDueDateOfMonthEndRule(monthEndRule.getLendingDate(), monthEndRule.getDefaultFirstTermDueDate(),
                dueDateSetOfMonthEndRule.getRepayDay(), dueDateSetOfMonthEndRule.getLoanDays());
    }


    /**
     * 计算各期还款日——固定首期还款日
     *
     * @param calcTermDueDate   还款日计算参数
     * @return  各期还款日信息
     */
    public static List<TermDueDate> calcTermDueDateByFirstDueDate(CalcTermDueDate calcTermDueDate) {
        ValidateUtil.validate(calcTermDueDate);
        ExceptionUtils.checkNotNull(calcTermDueDate.getFirstTermDueDate());
        List<TermDueDate> termDueDates = Lists.newArrayList();
        LocalDate firstTermDueDate = calcTermDueDate.getFirstTermDueDate();
        TermDueDate firstTermDueDateBo = TermDueDate.builder().termNo(1)
                .pmtDueDate(firstTermDueDate)
                .cycleDays(LocalDateUtil.betweenDay(calcTermDueDate.getLendingDate(), firstTermDueDate))
                .build();
        termDueDates.add(firstTermDueDateBo);
        LocalDate lastDueDate = firstTermDueDateBo.getPmtDueDate();
        for (int termNo = 2; termNo <= calcTermDueDate.getLoanTerm(); termNo++) {
            LocalDate pmtDueDate = TermCalculateUtil.calcNextDueDate(lastDueDate, calcTermDueDate.getCycleType(), calcTermDueDate.getCycleIntervalValue());
            TermDueDate term = TermDueDate.builder().termNo(termNo)
                    .pmtDueDate(pmtDueDate)
                    .cycleDays(LocalDateUtil.betweenDay(lastDueDate, pmtDueDate))
                    .build();
            termDueDates.add(term);
            lastDueDate = pmtDueDate;
        }
        return termDueDates;
    }


    /**
     * 计算各期还款日
     *
     * @param calcTermDueDate   还款日计算参数
     * @return  各期还款日信息
     */
    public static List<TermDueDate> calcTermDueDate(CalcTermDueDate calcTermDueDate) {
        ValidateUtil.validate(calcTermDueDate);
        List<TermDueDate> termDueDates = Lists.newArrayList();
        LocalDate lendingDate = calcTermDueDate.getLendingDate();
        LocalDate lastDueDate = lendingDate;
        for (int termNo = 1; termNo <= calcTermDueDate.getLoanTerm(); termNo++) {
            LocalDate pmtDueDate = TermCalculateUtil.calcDueDateByLendDate(lendingDate, termNo, calcTermDueDate.getCycleType(), calcTermDueDate.getCycleIntervalValue());
            int cycleDays = LocalDateUtil.betweenDay(lastDueDate, pmtDueDate);
            TermDueDate term = TermDueDate.builder().termNo(termNo)
                    .pmtDueDate(pmtDueDate)
                    .cycleDays(cycleDays)
                    .build();
            termDueDates.add(term);
            lastDueDate = pmtDueDate;
        }
        return termDueDates;
    }

}
