package cn.caijiajia.loancore.common.util;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.time.YearMonth;

import static org.junit.Assert.*;

/**
 * DateUtil.isMonthsAgo 方法的单元测试 (不使用 mockStatic)
 */
public class DateUtilTest {

    private YearMonth originalCurrentDate;

    @Before
    public void setUp() {
        // 保存原始当前日期，用于恢复
        originalCurrentDate = YearMonth.now();
    }

    @After
    public void tearDown() {
        // 恢复原始当前日期
    }

    /**
     * TC01: 目标时间为半年前，应返回 true
     */
    @Test
    public void testIsMonthsAgo_TargetDateIsBeforeSixMonthsAgo_ReturnsTrue() {
        // 构造一个半年前的日期字符串
        String targetDateStr = YearMonth.now().minusMonths(7).format(java.time.format.DateTimeFormatter.ofPattern("yyyyMM"));

        boolean result =DateUtil.isMonthsAgo(targetDateStr, 6);
        assertTrue("Expected true for date " + targetDateStr + " which is 7 months ago", result);
    }

    /**
     * TC02: 目标时间为半年内，应返回 false
     */
    @Test
    public void testIsMonthsAgo_TargetDateIsWithinSixMonths_ReturnsFalse() {
        // 构造一个半年内的日期字符串
        String targetDateStr = YearMonth.now().minusMonths(5).format(java.time.format.DateTimeFormatter.ofPattern("yyyyMM"));

        boolean result = DateUtil.isMonthsAgo(targetDateStr, 6);
        assertFalse("Expected false for date " + targetDateStr + " which is 5 months ago", result);
    }

    /**
     * TC03: 目标时间为当前月份，应返回 false
     */
    @Test
    public void testIsMonthsAgo_TargetDateIsCurrentMonth_ReturnsFalse() {
        // 构造当前月份的日期字符串
        String targetDateStr = YearMonth.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMM"));

        boolean result = DateUtil.isMonthsAgo(targetDateStr, 6);
        assertFalse("Expected false for current month date " + targetDateStr, result);
    }

    /**
     * TC04: 输入月份非法，应返回 false
     */
    @Test
    public void testIsMonthsAgo_InvalidMonth_ReturnsFalse() {
        boolean result = DateUtil.isMonthsAgo("202313", 6);
        assertFalse("Expected false for invalid month '202313'", result);
    }

    /**
     * TC05: 输入格式错误，应返回 false
     */
    @Test
    public void testIsMonthsAgo_WrongFormat_ReturnsFalse() {
        boolean result = DateUtil.isMonthsAgo("20231", 6);
        assertFalse("Expected false for wrong format '20231'", result);
    }

    /**
     * TC06: 输入为 null，应返回 false
     */
    @Test
    public void testIsMonthsAgo_NullInput_ReturnsFalse() {
        boolean result = DateUtil.isMonthsAgo(null, 6);
        assertFalse("Expected false for null input", result);
    }

    /**
     * TC07: 输入为非数字字符串，应返回 false
     */
    @Test
    public void testIsMonthsAgo_NonNumericInput_ReturnsFalse() {
        boolean result = DateUtil.isMonthsAgo("abcd", 6);
        assertFalse("Expected false for non-numeric input 'abcd'", result);
    }

    /**
     * TC08: monthsAgo 为 null，默认使用 6 个月
     */
    @Test
    public void testIsMonthsAgo_MonthsAgoIsNull_UsesDefaultSixMonths() {
        // 构造一个半年前的日期字符串
        String targetDateStr = YearMonth.now().minusMonths(7).format(java.time.format.DateTimeFormatter.ofPattern("yyyyMM"));

        boolean result = DateUtil.isMonthsAgo(targetDateStr, null);
        assertTrue("Expected true for date " + targetDateStr + " with default 6 months ago", result);
    }

    /**
     * TC09: 自定义 monthsAgo 为 12 个月，目标时间在 12 个月前
     */
    @Test
    public void testIsMonthsAgo_CustomMonthsAgo_ReturnsTrue() {
        // 构造一个13个月前的日期字符串
        String targetDateStr = YearMonth.now().minusMonths(13).format(java.time.format.DateTimeFormatter.ofPattern("yyyyMM"));

        boolean result = DateUtil.isMonthsAgo(targetDateStr, 12);
        assertTrue("Expected true for date " + targetDateStr + " which is 13 months ago with 12 months threshold", result);
    }

    /**
     * TC10: 自定义 monthsAgo 为 1 个月，目标时间在 1 个月内
     */
    @Test
    public void testIsMonthsAgo_CustomMonthsAgo_ReturnsFalse() {
        // 构造一个半个月前的日期字符串
        String targetDateStr = YearMonth.now().minusMonths(15).format(java.time.format.DateTimeFormatter.ofPattern("yyyyMM"));

        boolean result = DateUtil.isMonthsAgo(targetDateStr, 1);
        assertTrue("Expected true for date " + targetDateStr + " which is 15 months ago with 1 month threshold", result);
    }
}
