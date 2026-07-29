package cn.caijiajia.feecalculator.common.util;

import org.junit.Assert;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * @Desc: BigDecimal 包装工具类单元测试
 * @Author:Lu Jie
 * @Date: 2019-04-11 10:05:44
 **/
public class BigDecimalBuilderTest {


    /**
     * 当前BigDecimal取值
     */
    @Test
    public void testValueof() {
        Assert.assertEquals("BigDecimalBuilder.valueOf() Error", new BigDecimal("2.000000"), new BigDecimalBuilder(new BigDecimal("2.00")).valueof());
        Assert.assertEquals("BigDecimalBuilder.valueOf() Error", new BigDecimal("2.000000"), new BigDecimalBuilder(new BigDecimal("2.0000001")).valueof());
        Assert.assertEquals("BigDecimalBuilder.valueOf() Error", new BigDecimal("12.000000"), new BigDecimalBuilder(new BigDecimal("12.0000000")).valueof());
        Assert.assertEquals("BigDecimalBuilder.valueOf() Error", new BigDecimal("12.000000"), new BigDecimalBuilder(new BigDecimal("12.0000001")).valueof());
        Assert.assertEquals("BigDecimalBuilder.valueOf() Error", new BigDecimal("12.000001"), new BigDecimalBuilder(new BigDecimal("12.0000006")).valueof());
    }

    /**
     * 当前Integerl取值,
     * 位移后Integer取值，小数部分舍去,小数点移位,向左移动取负数，向右移动取正数
     */
    @Test
    public void testIntValue() {
        Assert.assertEquals("BigDecimalBuilder.intValue() Error", new Integer(12), new BigDecimalBuilder(new BigDecimal("12.00")).intValue());
        Assert.assertEquals("BigDecimalBuilder.intValue() Error", new Integer(12), new BigDecimalBuilder(new BigDecimal("12.0000006")).intValue());
        Assert.assertEquals("BigDecimalBuilder.intValue() Error", new Integer(12), new BigDecimalBuilder(new BigDecimal("12.4000006")).intValue());
        Assert.assertEquals("BigDecimalBuilder.intValue() Error", new Integer(12), new BigDecimalBuilder(new BigDecimal("12.5000000")).intValue());
        Assert.assertEquals("BigDecimalBuilder.intValue() Error", new Integer(12), new BigDecimalBuilder(new BigDecimal("12.5000006")).intValue());
        Assert.assertEquals("BigDecimalBuilder.intValue() Error", new Integer(12), new BigDecimalBuilder(new BigDecimal("12.5000006")).intValue(0));
        Assert.assertEquals("BigDecimalBuilder.intValue() Error", new Integer(1250), new BigDecimalBuilder(new BigDecimal("12.5000006")).intValue(2));
        Assert.assertEquals("BigDecimalBuilder.intValue() Error", new Integer(1250), new BigDecimalBuilder(new BigDecimal("12.5040006")).intValue(2));
        Assert.assertEquals("BigDecimalBuilder.intValue() Error", new Integer(1250), new BigDecimalBuilder(new BigDecimal("12.5050006")).intValue(2));
        Assert.assertEquals("BigDecimalBuilder.intValue() Error", new Integer(1250), new BigDecimalBuilder(new BigDecimal("12.5060006")).intValue(2));
        Assert.assertEquals("BigDecimalBuilder.intValue() Error", new Integer(0), new BigDecimalBuilder(new BigDecimal("12.5060006")).intValue(-2));
        Assert.assertEquals("BigDecimalBuilder.intValue() Error", new Integer(1225), new BigDecimalBuilder(new BigDecimal("122576.0006")).intValue(-2));
        Assert.assertEquals("BigDecimalBuilder.intValue() Error", new Integer(1225), new BigDecimalBuilder(new BigDecimal("122546.0006")).intValue(-2));
        Assert.assertEquals("BigDecimalBuilder.intValue() Error", new Integer(1225), new BigDecimalBuilder(new BigDecimal("122506.0006")).intValue(-2));

    }

    /**
     * 被加数与Integer类型加数进行加法计算
     * 被加数与BigDecimal类型加数进行加法计算
     */
    @Test
    public void testAdd() {
        Assert.assertEquals("BigDecimalBuilder.add() Error", new BigDecimal("1200.110000"), new BigDecimalBuilder(new BigDecimal("0.11")).add(1200).valueof());
        Assert.assertEquals("BigDecimalBuilder.add() Error", new BigDecimal("1.000000"), new BigDecimalBuilder(new BigDecimal("0.11")).add(new BigDecimal("0.89")).valueof());
        Assert.assertEquals("BigDecimalBuilder.add() Error", new BigDecimal("0.990000"), new BigDecimalBuilder(new BigDecimal("0.11")).add(new BigDecimal("0.88")).valueof());

    }


    /**
     * 被加数与Integer类型减数进行减法计算
     * 被加数与BigDecimal类型减数进行减法计算
     */
    @Test
    public void testSubtract() {
        Assert.assertEquals("BigDecimalBuilder.subtract() Error", new BigDecimal("0.110000"), new BigDecimalBuilder(new BigDecimal("1200.11")).subtract(1200).valueof());
        Assert.assertEquals("BigDecimalBuilder.subtract() Error", new BigDecimal("1200.000000"), new BigDecimalBuilder(new BigDecimal("1200.11")).subtract(new BigDecimal("0.11")).valueof());
    }


    /**
     * 被加数与Integer类型乘数进行乘法计算
     * 被加数与BigDecimal类型乘数进行减法计算
     */
    @Test
    public void multiply() {
        Assert.assertEquals("BigDecimalBuilder.multiply() Error", new BigDecimal("1.200000"), new BigDecimalBuilder(new BigDecimal("0.10")).multiply(new Integer(12)).valueof());
        Assert.assertEquals("BigDecimalBuilder.multiply() Error", new BigDecimal("0.000012"), new BigDecimalBuilder(new BigDecimal("0.000001")).multiply(new BigDecimal("12.00")).valueof());
        Assert.assertEquals("BigDecimalBuilder.multiply() Error", new BigDecimal("0.000001"), new BigDecimalBuilder(new BigDecimal("0.0000001")).multiply(new BigDecimal("12.00")).valueof());
        Assert.assertEquals("BigDecimalBuilder.multiply() Error", new BigDecimal("0.000002"), new BigDecimalBuilder(new BigDecimal("0.0000001")).multiply(new BigDecimal("18.00")).valueof());

    }


    /**
     * 被加数与BigDecimal类型除数进行除法计算
     * 被加数与BigDecimal类型乘数进行除法计算
     */
    @Test
    public void divide() {
        Assert.assertEquals("BigDecimalBuilder.multiply() Error", new BigDecimal("12.000000"), new BigDecimalBuilder(new BigDecimal("120.0000")).divide(new Integer(10)).valueof());
        Assert.assertEquals("BigDecimalBuilder.multiply() Error", new BigDecimal("12.000000"), new BigDecimalBuilder(new BigDecimal("120.0000")).divide(new BigDecimal("10.00")).valueof());
    }

    @Test
    public void testMain() {
        /**计算:9.00*2-5+2.20=15.20*/
        Assert.assertEquals("BigDecimalBuilder.testMain() Error", new BigDecimal("15.200000"), new BigDecimalBuilder(new BigDecimal("9.00")).multiply(2).subtract(5).add(new BigDecimal("2.20")).valueof());
        Assert.assertEquals("BigDecimalBuilder.testMain() Error", new BigDecimal("15.200000"), new BigDecimalBuilder(new BigDecimal("9.00")).multiply(2).subtract(5).add(new BigDecimal("2.200000")).valueof());

        Assert.assertEquals("BigDecimalBuilder.testMain() Error", new BigDecimal("15.200001"), new BigDecimalBuilder(new BigDecimal("9.00")).multiply(2).subtract(5).add(new BigDecimal("2.2000006")).valueof());
        Assert.assertEquals("BigDecimalBuilder.testMain() Error", new BigDecimal("15.200000"), new BigDecimalBuilder(new BigDecimal("9.00")).multiply(2).subtract(5).add(new BigDecimal("2.20")).valueof());

        Assert.assertEquals("BigDecimalBuilder.testMain() Error", new BigDecimal("15.200000").setScale(6), new BigDecimalBuilder(new BigDecimal("9.00")).multiply(2).subtract(5).add(new BigDecimal("2.2000004")).valueof());
        Assert.assertEquals("BigDecimalBuilder.testMain() Error", new BigDecimal("15.200000").setScale(6), new BigDecimalBuilder(new BigDecimal("9.00")).multiply(2).subtract(5).add(new BigDecimal("2.20")).valueof());

    }
}
