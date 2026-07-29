package cn.caijiajia.payment.util;

import org.junit.Test;

import java.math.BigDecimal;

import static org.junit.Assert.*;

/**
 * MoneyUtil 单元测试
 *
 * @author Chongming Zhou
 */
public class MoneyUtilTest {

    @Test
    public void testFenInteger2YuanBigDecimal() {
        // 正常情况
        BigDecimal result = MoneyUtil.fenInteger2YuanBigDecimal(1000);
        assertEquals("10.00", result.toString());

        // null 情况
        assertNull(MoneyUtil.fenInteger2YuanBigDecimal(null));

        // 零值
        BigDecimal zero = MoneyUtil.fenInteger2YuanBigDecimal(0);
        assertEquals("0.00", zero.toString());

        // 小额
        BigDecimal small = MoneyUtil.fenInteger2YuanBigDecimal(50);
        assertEquals("0.50", small.toString());
    }

    @Test
    public void testFenLong2YuanBigDecimal() {
        // 正常情况
        BigDecimal result = MoneyUtil.fenLong2YuanBigDecimal(1000L);
        assertEquals("10.00", result.toString());

        // null 情况
        assertNull(MoneyUtil.fenLong2YuanBigDecimal(null));

        // 零值
        BigDecimal zero = MoneyUtil.fenLong2YuanBigDecimal(0L);
        assertEquals("0.00", zero.toString());

        // 小额
        BigDecimal small = MoneyUtil.fenLong2YuanBigDecimal(50L);
        assertEquals("0.50", small.toString());

        // 大额
        BigDecimal large = MoneyUtil.fenLong2YuanBigDecimal(123456789L);
        assertEquals("1234567.89", large.toString());
    }

    @Test
    public void testFenLong2YuanWithComma_NormalCases() {
        // 小额：10元
        String result1 = MoneyUtil.fenLong2YuanWithComma(1000L);
        assertEquals("10.00", result1);

        // 中等金额：1,234.56元
        String result2 = MoneyUtil.fenLong2YuanWithComma(123456L);
        assertEquals("1,234.56", result2);

        // 大额：1,234,567.89元
        String result3 = MoneyUtil.fenLong2YuanWithComma(123456789L);
        assertEquals("1,234,567.89", result3);

        // 超大额：12,345,678.90元
        String result4 = MoneyUtil.fenLong2YuanWithComma(1234567890L);
        assertEquals("12,345,678.90", result4);
    }

    @Test
    public void testFenLong2YuanWithComma_EdgeCases() {
        // null 情况
        assertNull(MoneyUtil.fenLong2YuanWithComma(null));

        // 零值
        String zero = MoneyUtil.fenLong2YuanWithComma(0L);
        assertEquals("0.00", zero);

        // 小于1元的金额：0.50元
        String small1 = MoneyUtil.fenLong2YuanWithComma(50L);
        assertEquals("0.50", small1);

        // 小于1元的金额：0.01元
        String small2 = MoneyUtil.fenLong2YuanWithComma(1L);
        assertEquals("0.01", small2);

        // 小于1元的金额：0.99元
        String small3 = MoneyUtil.fenLong2YuanWithComma(99L);
        assertEquals("0.99", small3);
    }

    @Test
    public void testFenLong2YuanWithComma_ThousandSeparator() {
        // 测试千分符在不同数量级的表现

        // 1千：不应有千分符
        String thousand = MoneyUtil.fenLong2YuanWithComma(100000L);
        assertEquals("1,000.00", thousand);

        // 1万
        String tenThousand = MoneyUtil.fenLong2YuanWithComma(1000000L);
        assertEquals("10,000.00", tenThousand);

        // 10万
        String hundredThousand = MoneyUtil.fenLong2YuanWithComma(10000000L);
        assertEquals("100,000.00", hundredThousand);

        // 100万
        String million = MoneyUtil.fenLong2YuanWithComma(100000000L);
        assertEquals("1,000,000.00", million);

        // 1000万
        String tenMillion = MoneyUtil.fenLong2YuanWithComma(1000000000L);
        assertEquals("10,000,000.00", tenMillion);
    }

    @Test
    public void testFenLong2YuanWithComma_DecimalPlaces() {
        // 测试小数位数精度

        // 整数金额
        String integer = MoneyUtil.fenLong2YuanWithComma(100000L);
        assertEquals("1,000.00", integer);
        assertTrue(integer.endsWith(".00"));

        // 一位小数（实际会显示两位）
        String oneDecimal = MoneyUtil.fenLong2YuanWithComma(100010L);
        assertEquals("1,000.10", oneDecimal);

        // 两位小数
        String twoDecimals = MoneyUtil.fenLong2YuanWithComma(100099L);
        assertEquals("1,000.99", twoDecimals);
    }

    @Test
    public void testFenLong2YuanWithComma_RealWorldScenarios() {
        // 真实业务场景测试

        // 订单金额：99.99元
        String orderAmount = MoneyUtil.fenLong2YuanWithComma(9999L);
        assertEquals("99.99", orderAmount);

        // 退款金额：1,580.00元
        String refundAmount = MoneyUtil.fenLong2YuanWithComma(158000L);
        assertEquals("1,580.00", refundAmount);

        // 账户余额：25,680.50元
        String balance = MoneyUtil.fenLong2YuanWithComma(2568050L);
        assertEquals("25,680.50", balance);

        // 交易金额：158,888.88元
        String transactionAmount = MoneyUtil.fenLong2YuanWithComma(15888888L);
        assertEquals("158,888.88", transactionAmount);
    }
}
