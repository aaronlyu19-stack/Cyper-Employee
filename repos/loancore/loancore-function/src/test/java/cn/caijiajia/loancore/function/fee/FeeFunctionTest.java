package cn.caijiajia.loancore.function.fee;

import cn.caijiajia.loancore.function.util.FeeFunctionUtils;
import com.google.common.collect.Lists;
import org.junit.Assert;
import org.junit.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

public class FeeFunctionTest {
    @Test
    public void PMT() {
        BigDecimal bigDecimal = FeeFunctionUtils.PMT(new BigDecimal("0.36"), new BigDecimal(10000), 3);
        Assert.assertEquals(new BigDecimal("3535.303633245997952"), bigDecimal);
        bigDecimal = FeeFunctionUtils.PMT(new BigDecimal("0.36"), new BigDecimal(0), 3);
        Assert.assertEquals(BigDecimal.ZERO.compareTo(bigDecimal), 0);
    }

    @Test
    public void calcFeeByDayRate() {
        BigDecimal dayFees = FeeFunctionUtils.calcFeeByDayRate(BigDecimal.valueOf(10000), BigDecimal.valueOf(0.01), 3);
        Assert.assertEquals(new BigDecimal("300").compareTo(dayFees), 0);// 10000 * 0.01 * 3
        dayFees = FeeFunctionUtils.calcFeeByDayRate(BigDecimal.valueOf(0), BigDecimal.valueOf(0.01), 3);
        Assert.assertEquals(new BigDecimal("0").compareTo(dayFees), 0);// 0 * 0.01 * 3
    }

    @Test
    public void toMonthFeeRate() {
        Assert.assertEquals(new BigDecimal("0.02").compareTo(FeeFunctionUtils.toMonthFeeRate(BigDecimal.valueOf(0.24))), 0);// 0 * 0.01 * 3
    }

    @Test
    public void overUpperLimit() {
        Assert.assertTrue(FeeFunctionUtils.overUpperLimit(BigDecimal.valueOf(0.37)));
        Assert.assertFalse(FeeFunctionUtils.overUpperLimit(BigDecimal.valueOf(0.36)));
        Assert.assertFalse(FeeFunctionUtils.overUpperLimit(BigDecimal.valueOf(0.35)));
    }

    @Test
    public void calcNominalIRR() {
        
    }

    @Test
    public void aprToIRR() {
    }

    @Test
    public void irrToAPR() {
    }

    @Test
    public void calcIRRByDay() {
    }

    @Test
    public void calcIRR() {
        List<Integer> amt1 = Lists.newArrayList(1004, 1004, 1004, 1004, 1004, 1004, 1004, 1004, 1004, 1004, 1004, 1004);
        Assert.assertEquals(new BigDecimal("0.35875746819"), FeeFunctionUtils.calcIRR(10000, amt1));
        List<BigDecimal> big1 = amt1.stream().map(BigDecimal::valueOf).collect(Collectors.toList());
        Assert.assertEquals(new BigDecimal("0.35875746819"), FeeFunctionUtils.calcIRR(BigDecimal.valueOf(10000), big1));
        amt1 = Lists.newArrayList(100441, 100442, 100443, 100439, 100422, 100436, 100479, 100496, 100444, 100455, 100433, 100422);
        Assert.assertEquals(new BigDecimal("0.35947627160"), FeeFunctionUtils.calcIRR(1000099, amt1));
        big1 = Lists.newArrayList(new BigDecimal("1004.41"),new BigDecimal("1004.42"),new BigDecimal("1004.43"),new BigDecimal("1004.39"),new BigDecimal("1004.22"),new BigDecimal("1004.36"),new BigDecimal("1004.79"),new BigDecimal("1004.96"),new BigDecimal("1004.44"),new BigDecimal("1004.55"),new BigDecimal("1004.33"),new BigDecimal("1004.22"));
        Assert.assertEquals(new BigDecimal("0.35947627160"), FeeFunctionUtils.calcIRR(new BigDecimal("10000.99"), big1));
        Assert.assertEquals(new BigDecimal("0"), FeeFunctionUtils.calcIRR(BigDecimal.ZERO, Lists.newArrayList(BigDecimal.ZERO)));
    }

    @Test
    public void divide100() {
    }

    @Test
    public void yuanToFen() {
    }
}
