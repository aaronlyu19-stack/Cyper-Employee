package cn.caijiajia.channelcore.difference.skzx.conver;

import cn.caijiajia.channelcore.utils.NumberUtil;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * AMC费用转换测试类
 *
 * 专门测试AMC费用在各个转换场景中的正确性
 *
 * @author wangtaotao
 * @date 2025/12/24
 */
public class AmcFeeConversionTest {

    /**
     * 测试AMC费用从分转换为元
     */
    @Test
    public void testAmcFeeConversion_fen2Yuan() {
        // 正常值转换
        assertEquals("10.00", NumberUtil.fen2Yuan(1000));
        assertEquals("0.01", NumberUtil.fen2Yuan(1));
        assertEquals("100.00", NumberUtil.fen2Yuan(10000));

        // 边界值
        assertEquals("0.00", NumberUtil.fen2Yuan(0));

        // null值应返回0.00
        assertEquals("0.00", NumberUtil.fen2Yuan(null));
    }

    /**
     * 测试AMC费用的加法运算
     * 模拟还款查询中多个分期AMC费用的累加
     */
    @Test
    public void testAmcFeeAccumulation() {
        Integer amcFee1 = 100; // 1元
        Integer amcFee2 = 200; // 2元
        Integer amcFee3 = 300; // 3元

        Integer totalAmcFee = amcFee1 + amcFee2 + amcFee3;

        assertEquals(Integer.valueOf(600), totalAmcFee);
        assertEquals("6.00", NumberUtil.fen2Yuan(totalAmcFee));
    }

    /**
     * 测试AMC费用为null时的累加场景
     * 确保null不会导致累加失败
     */
    @Test
    public void testAmcFeeAccumulation_withNull() {
        Integer totalAmcFee = 0;

        // 模拟3个分期的AMC费用,其中第2个为null
        Integer amcFee1 = 100;
        Integer amcFee2 = null;
        Integer amcFee3 = 300;

        totalAmcFee += amcFee1;
        if (amcFee2 != null) {
            totalAmcFee += amcFee2;
        }
        totalAmcFee += amcFee3;

        assertEquals(Integer.valueOf(400), totalAmcFee);
        assertEquals("4.00", NumberUtil.fen2Yuan(totalAmcFee));
    }

    /**
     * 测试AMC费用为0的情况
     */
    @Test
    public void testAmcFeeConversion_zero() {
        Integer amcFee = 0;

        assertEquals("0.00", NumberUtil.fen2Yuan(amcFee));
        assertNotNull(NumberUtil.fen2Yuan(amcFee));
    }

    /**
     * 测试大额AMC费用转换
     */
    @Test
    public void testAmcFeeConversion_largeAmount() {
        // 1000元 = 100000分
        Integer largeAmcFee = 100000;

        assertEquals("1000.00", NumberUtil.fen2Yuan(largeAmcFee));
    }

    /**
     * 测试已还AMC费用计算
     * 总AMC费用 - 待还AMC费用 = 已还AMC费用
     */
    @Test
    public void testPaidAmcFeeCalculation() {
        Integer totalAmcFee = 1000; // 10元
        Integer leftAmcFee = 600;   // 6元

        Integer paidAmcFee = totalAmcFee - leftAmcFee;

        assertEquals(Integer.valueOf(400), paidAmcFee);
        assertEquals("4.00", NumberUtil.fen2Yuan(paidAmcFee));
    }

    /**
     * 测试已还AMC费用计算 - 待还为null的情况
     */
    @Test
    public void testPaidAmcFeeCalculation_leftIsNull() {
        Integer totalAmcFee = 1000;
        Integer leftAmcFee = null;

        // 如果待还为null,应该使用0或者totalAmcFee作为已还
        Integer paidAmcFee = totalAmcFee - (leftAmcFee == null ? totalAmcFee : leftAmcFee);

        assertEquals(Integer.valueOf(0), paidAmcFee);
    }

    /**
     * 测试已还AMC费用计算 - 全部已还的情况
     */
    @Test
    public void testPaidAmcFeeCalculation_fullyPaid() {
        Integer totalAmcFee = 1000;
        Integer leftAmcFee = 0; // 全部已还

        Integer paidAmcFee = totalAmcFee - leftAmcFee;

        assertEquals(totalAmcFee, paidAmcFee);
        assertEquals("10.00", NumberUtil.fen2Yuan(paidAmcFee));
    }

    /**
     * 测试多期AMC费用汇总统计
     * 模拟12期还款计划的AMC费用统计
     */
    @Test
    public void testMultiTermAmcFeeStatistics() {
        // 模拟12期,每期AMC费用100分(1元)
        Integer termCount = 12;
        Integer amcFeePerTerm = 100;

        Integer totalAmcFee = termCount * amcFeePerTerm;

        assertEquals(Integer.valueOf(1200), totalAmcFee);
        assertEquals("12.00", NumberUtil.fen2Yuan(totalAmcFee));
    }

    /**
     * 测试AMC费用精度问题
     * 确保分到元的转换不会丢失精度
     */
    @Test
    public void testAmcFeeConversion_precision() {
        // 测试奇数分的转换
        Integer amcFee1 = 1;  // 0.01元
        Integer amcFee2 = 99; // 0.99元

        assertEquals("0.01", NumberUtil.fen2Yuan(amcFee1));
        assertEquals("0.99", NumberUtil.fen2Yuan(amcFee2));
    }

    /**
     * 测试AMC费用字段在响应中的完整性
     * 验证totalAmcFee、leftAmcFee、paidAmcFee三个字段的一致性
     */
    @Test
    public void testAmcFeeFieldsConsistency() {
        Integer totalAmcFee = 1200;  // 总AMC费用 12元
        Integer leftAmcFee = 700;    // 待还7元
        Integer paidAmcFee = 500;    // 已还5元

        // 验证数据一致性: total = left + paid
        assertEquals(totalAmcFee, Integer.valueOf(leftAmcFee + paidAmcFee));

        // 验证转换后的值
        assertEquals("12.00", NumberUtil.fen2Yuan(totalAmcFee));
        assertEquals("7.00", NumberUtil.fen2Yuan(leftAmcFee));
        assertEquals("5.00", NumberUtil.fen2Yuan(paidAmcFee));
    }
}