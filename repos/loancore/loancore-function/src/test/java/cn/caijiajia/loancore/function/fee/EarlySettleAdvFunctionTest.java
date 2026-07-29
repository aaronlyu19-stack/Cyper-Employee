package cn.caijiajia.loancore.function.fee;

import cn.caijiajia.loancore.common.type.EarlySettleInterestCalcType;
import cn.caijiajia.loancore.function.bo.RepayInterest;
import cn.caijiajia.loancore.function.bo.input.EarlySettleCalcInterest;
import cn.caijiajia.loancore.function.fee.repay.EarlySettleAdvFunction;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.junit.Assert;
import org.junit.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class EarlySettleAdvFunctionTest {
    @Test
    public void testCalculateInterest1() throws Throwable {
        LocalDate repayDay = LocalDate.of(2024, 9, 23);
        LocalDate withdrawDate = LocalDate.of(2024, 9, 15);
        LocalDate interestDay = LocalDate.of(2024, 9, 20);
        EarlySettleCalcInterest calcInterest = buildEarlySettleCalcInterest(repayDay, withdrawDate, interestDay);
        calcInterest.setEarlySettleInterestCalcType(EarlySettleInterestCalcType.ORDER_RATE);
        List<RepayInterest> repayInterests = EarlySettleAdvFunction.calculateInterest(calcInterest);

        RepayInterest first = repayInterests.stream().filter(it -> it.getTermNo() == 1).findFirst().orElseThrow(Exception::new);

        Assert.assertEquals(0, first.getPrincipal().compareTo(new BigDecimal("100")));
        Assert.assertEquals(0, first.getUnpaidPrincipal().compareTo(new BigDecimal("100")));
        Assert.assertEquals(0, first.getAdjustPrincipal().compareTo(BigDecimal.ZERO));
        Assert.assertEquals(0, first.getInterest().compareTo(new BigDecimal("2.7")));// 300 * 0.001 * 9
        Assert.assertEquals(0, first.getUnpaidInterest().compareTo(new BigDecimal("2.7")));
        Assert.assertEquals(0, first.getAdjustInterest().compareTo(new BigDecimal("8.3")));

        repayInterests.stream().filter(it -> it.getTermNo() > 1)
                .forEach(it -> {
                    Assert.assertEquals(0, it.getPrincipal().compareTo(new BigDecimal("100")));
                    Assert.assertEquals(0, it.getUnpaidPrincipal().compareTo(new BigDecimal("100")));
                    Assert.assertEquals(0, it.getAdjustPrincipal().compareTo(BigDecimal.ZERO));
                    Assert.assertEquals(0, it.getInterest().compareTo(BigDecimal.ZERO));
                    Assert.assertEquals(0, it.getUnpaidInterest().compareTo(BigDecimal.ZERO));
                    Assert.assertEquals(0, it.getAdjustInterest().compareTo(BigDecimal.TEN.add(BigDecimal.ONE)));
                });
        System.out.println(JSONObject.toJSONString(repayInterests));
    }

    @Test
    public void testCalculateInterest2() throws Throwable {
        LocalDate repayDay = LocalDate.of(2024, 10, 17);
        LocalDate withdrawDate = LocalDate.of(2024, 9, 15);
        LocalDate interestDay = LocalDate.of(2024, 10, 16);
        EarlySettleCalcInterest calcInterest = buildEarlySettleCalcInterest(repayDay, withdrawDate, interestDay);
        calcInterest.setEarlySettleInterestCalcType(EarlySettleInterestCalcType.ORDER_RATE);
        List<RepayInterest> repayInterests = EarlySettleAdvFunction.calculateInterest(calcInterest);

        RepayInterest first = repayInterests.stream().filter(it -> it.getTermNo() == 1).findFirst().orElseThrow(Exception::new);

        Assert.assertEquals(0, first.getPrincipal().compareTo(new BigDecimal("100")));
        Assert.assertEquals(0, first.getUnpaidPrincipal().compareTo(new BigDecimal("100")));
        Assert.assertEquals(0, first.getAdjustPrincipal().compareTo(BigDecimal.ZERO));
        Assert.assertEquals(0, first.getInterest().compareTo(new BigDecimal("0.3")));// 300 * 0.001 * 1
        Assert.assertEquals(0, first.getUnpaidInterest().compareTo(new BigDecimal("0.3")));
        Assert.assertEquals(0, first.getAdjustInterest().compareTo(new BigDecimal("10.7")));

        repayInterests.stream().filter(it -> it.getTermNo() > 1)
                .forEach(it -> {
                    Assert.assertEquals(0, it.getPrincipal().compareTo(new BigDecimal("100")));
                    Assert.assertEquals(0, it.getUnpaidPrincipal().compareTo(new BigDecimal("100")));
                    Assert.assertEquals(0, it.getAdjustPrincipal().compareTo(BigDecimal.ZERO));
                    Assert.assertEquals(0, it.getInterest().compareTo(BigDecimal.ZERO));
                    Assert.assertEquals(0, it.getUnpaidInterest().compareTo(BigDecimal.ZERO));
                    Assert.assertEquals(0, it.getAdjustInterest().compareTo(BigDecimal.TEN.add(BigDecimal.ONE)));
                });
    }

    private EarlySettleCalcInterest buildEarlySettleCalcInterest(LocalDate repayDay, LocalDate withdrawDate, LocalDate interestDay) {
        return new EarlySettleCalcInterest()
                .setEarlySettleInterestCalcType(EarlySettleInterestCalcType.ORDER_RATE)
                .setInterestDay(interestDay)
                .setRepayDay(repayDay)
                .setAnnualRate(new BigDecimal("0.36"))
                .setWithdrawDay(withdrawDate)
                .setRepayInterests(repayInterestList(withdrawDate));
    }

    private List<RepayInterest> repayInterestList(LocalDate withdrawDate) {
        List<RepayInterest> result = Lists.newArrayList();
        for (int termNo = 1; termNo <= 3; termNo++) {
            result.add(new RepayInterest().setTermNo(termNo)
                    .setPmtDueDate(withdrawDate.plusMonths(termNo))
                    .setPrincipal(new BigDecimal("100"))
                    .setUnpaidPrincipal(new BigDecimal("100"))
                    .setAdjustPrincipal(BigDecimal.ZERO)
                    .setInterest(BigDecimal.TEN)
                    .setUnpaidInterest(BigDecimal.TEN)
                    .setAdjustInterest(BigDecimal.ONE));
        }
        return result;
    }

}
