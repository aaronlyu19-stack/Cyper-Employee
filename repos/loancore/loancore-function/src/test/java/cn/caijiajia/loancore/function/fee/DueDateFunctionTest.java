package cn.caijiajia.loancore.function.fee;

import cn.caijiajia.loancore.common.type.CycleType;
import cn.caijiajia.loancore.function.bo.TermDueDate;
import cn.caijiajia.loancore.function.bo.input.CalcFirstTermDueDate;
import cn.caijiajia.loancore.function.bo.input.CalcTermDueDate;
import cn.caijiajia.loancore.function.exception.LoanBizException;
import cn.caijiajia.loancore.function.fee.lend.DueDateFunction;
import org.junit.Assert;
import org.junit.Test;

import java.time.LocalDate;
import java.util.List;

public class DueDateFunctionTest {

    @Test(expected = LoanBizException.class)
    public void calcFirstTermDueDateException() {
        DueDateFunction.calcDefaultFirstTermDueDate(null);
    }

    @Test(expected = LoanBizException.class)
    public void calcFirstTermDueDateExceptionField() {
        CalcFirstTermDueDate calcFirstTermDueDate = new CalcFirstTermDueDate();
        DueDateFunction.calcDefaultFirstTermDueDate(calcFirstTermDueDate);
    }

    @Test
    public void calcFirstTermDueDate() {
        LocalDate lendingDate = LocalDate.of(2024, 1, 31);
        CalcFirstTermDueDate calcFirstTermDueDate = new CalcFirstTermDueDate();
        calcFirstTermDueDate.setLendingDate(lendingDate);
        calcFirstTermDueDate.setCycleType(CycleType.M);
        calcFirstTermDueDate.setCycleIntervalValue(1);
        LocalDate firstDueDate = DueDateFunction.calcDefaultFirstTermDueDate(calcFirstTermDueDate);
        Assert.assertEquals(firstDueDate, lendingDate.plusMonths(1));
    }


    @Test
    public void calcTermDueDate() {
        LocalDate lendingDate = LocalDate.of(2024, 1, 31);
        List<TermDueDate> dueDates = DueDateFunction.calcTermDueDate(CalcTermDueDate.builder()
                .loanTerm(11)
                .lendingDate(lendingDate)
                .cycleIntervalValue(1)
                .cycleType(CycleType.M)
                .build());
        System.out.println(dueDates);
        Assert.assertEquals(dueDates.size(), 11);
        Assert.assertEquals(dueDates.get(0).getPmtDueDate(), LocalDate.of(2024, 2, 29));
        Assert.assertEquals(dueDates.get(0).getCycleDays(),29);
        Assert.assertEquals(dueDates.get(1).getPmtDueDate(), LocalDate.of(2024, 3, 31));
        Assert.assertEquals(dueDates.get(1).getCycleDays(),31);
        Assert.assertEquals(dueDates.get(2).getPmtDueDate(), LocalDate.of(2024, 4, 30));
        Assert.assertEquals(dueDates.get(2).getCycleDays(),30);
    }

    /**
     * 固定首期还款日
     */
    @Test
    public void calcTermDueDateByFirst() {
        LocalDate lendingDate = LocalDate.of(2024, 1, 20);
        List<TermDueDate> dueDates = DueDateFunction.calcTermDueDateByFirstDueDate(CalcTermDueDate.builder()
                .loanTerm(11)
                .lendingDate(lendingDate)
                .firstTermDueDate(LocalDate.of(2024, 2, 29))
                .cycleIntervalValue(1)
                .cycleType(CycleType.M)
                .build());
        System.out.println(dueDates);
        Assert.assertEquals(dueDates.size(), 11);
        Assert.assertEquals(dueDates.get(0).getPmtDueDate(), LocalDate.of(2024, 2, 29));
        Assert.assertEquals(dueDates.get(0).getCycleDays(),40);
        Assert.assertEquals(dueDates.get(1).getPmtDueDate(), LocalDate.of(2024, 3, 29));
        Assert.assertEquals(dueDates.get(1).getCycleDays(),29);
        Assert.assertEquals(dueDates.get(2).getPmtDueDate(), LocalDate.of(2024, 4, 29));
        Assert.assertEquals(dueDates.get(2).getCycleDays(),31);
        Assert.assertEquals(dueDates.get(3).getPmtDueDate(), LocalDate.of(2024, 5, 29));
        Assert.assertEquals(dueDates.get(3).getCycleDays(),30);

    }

}
