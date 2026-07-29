package cn.caijiajia.lendengine.util;

import cn.caijiajia.lendengine.base.BaseMockTest;
import lombok.extern.slf4j.Slf4j;
import org.junit.Assert;
import org.junit.Test;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

/**
 * DateUtil 工具类测试
 */
@Slf4j
public class DateUtilTest extends BaseMockTest {

    /**
     * 测试计算当前时间到当天结束的剩余秒数（Joda-Time 实现）
     */
    @Test
    public void testGetSecondsUntilEndOfDay() {
        // 测试当前时间
        long seconds = DateUtil.getSecondsUntilEndOfDay();
        log.info("当前时间到当天结束剩余秒数（Joda-Time）: {}", seconds);

        // 验证剩余秒数在合理范围内（0 到 86400 秒，即 24 小时）
        Assert.assertTrue("剩余秒数应该大于等于0", seconds >= 0);
        Assert.assertTrue("剩余秒数应该小于86400", seconds < 86400);

        // 测试指定时间：今天上午 10:00:00
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 10);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date testDate = cal.getTime();

        long testSeconds = DateUtil.getSecondsUntilEndOfDay(testDate);
        log.info("10:00:00 到当天结束剩余秒数（Joda-Time）: {}", testSeconds);

        // 10:00:00 到 23:59:59 应该是 13 小时 59 分 59 秒 = 50399 秒
        long expected = 13 * 3600 + 59 * 60 + 59;
        Assert.assertEquals("10:00:00到当天结束应该是50399秒", expected, testSeconds);

        // 测试边界情况：23:59:59
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 0);
        testDate = cal.getTime();

        testSeconds = DateUtil.getSecondsUntilEndOfDay(testDate);
        log.info("23:59:59 到当天结束剩余秒数（Joda-Time）: {}", testSeconds);
        Assert.assertTrue("23:59:59到当天结束应该小于1秒", testSeconds < 1);

        // 测试边界情况：00:00:00
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        testDate = cal.getTime();

        testSeconds = DateUtil.getSecondsUntilEndOfDay(testDate);
        log.info("00:00:00 到当天结束剩余秒数（Joda-Time）: {}", testSeconds);

        // 00:00:00 到 23:59:59 应该是 23 小时 59 分 59 秒 = 86399 秒
        expected = 23 * 3600 + 59 * 60 + 59;
        Assert.assertEquals("00:00:00到当天结束应该是86399秒", expected, testSeconds);
    }

    /**
     * 测试计算当前时间到当天结束的剩余秒数（Java 8 实现）
     */
    @Test
    public void testGetSecondsUntilEndOfDayJava8() {
        // 测试当前时间
        long seconds = DateUtil.getSecondsUntilEndOfDayJava8();
        log.info("当前时间到当天结束剩余秒数（Java 8）: {}", seconds);

        // 验证剩余秒数在合理范围内（0 到 86400 秒，即 24 小时）
        Assert.assertTrue("剩余秒数应该大于等于0", seconds >= 0);
        Assert.assertTrue("剩余秒数应该小于86400", seconds < 86400);

        // 测试指定时间：今天上午 10:00:00
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 10);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date testDate = cal.getTime();

        long testSeconds = DateUtil.getSecondsUntilEndOfDayJava8(testDate);
        log.info("10:00:00 到当天结束剩余秒数（Java 8）: {}", testSeconds);

        // 10:00:00 到 23:59:59 应该是 13 小时 59 分 59 秒 = 50399 秒
        long expected = 13 * 3600 + 59 * 60 + 59;
        Assert.assertEquals("10:00:00到当天结束应该是50399秒", expected, testSeconds);

        // 测试边界情况：23:59:59
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 0);
        testDate = cal.getTime();

        testSeconds = DateUtil.getSecondsUntilEndOfDayJava8(testDate);
        log.info("23:59:59 到当天结束剩余秒数（Java 8）: {}", testSeconds);
        Assert.assertEquals("23:59:59到当天结束应该等于0秒", 0, testSeconds);

        // 测试边界情况：00:00:00
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        testDate = cal.getTime();

        testSeconds = DateUtil.getSecondsUntilEndOfDayJava8(testDate);
        log.info("00:00:00 到当天结束剩余秒数（Java 8）: {}", testSeconds);

        // 00:00:00 到 23:59:59 应该是 23 小时 59 分 59 秒 = 86399 秒
        expected = 23 * 3600 + 59 * 60 + 59;
        Assert.assertEquals("00:00:00到当天结束应该是86399秒", expected, testSeconds);
    }

    /**
     * 测试两种实现方式的结果一致性
     */
    @Test
    public void testConsistencyBetweenImplementations() {
        // 测试多个不同时间点
        Calendar cal = Calendar.getInstance();

        for (int hour = 0; hour < 24; hour++) {
            cal.set(Calendar.HOUR_OF_DAY, hour);
            cal.set(Calendar.MINUTE, 30);
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);
            Date testDate = cal.getTime();

            long jodaSeconds = DateUtil.getSecondsUntilEndOfDay(testDate);
            long java8Seconds = DateUtil.getSecondsUntilEndOfDayJava8(testDate);

            // 两种实现方式的结果差异应该在 1 秒以内（由于毫秒舍入可能存在细微差异）
            long diff = Math.abs(jodaSeconds - java8Seconds);
            Assert.assertTrue(
                String.format("在 %02d:30:00 时，两种实现的结果差异应该在1秒以内，实际差异：%d秒", hour, diff),
                diff <= 1
            );

            log.info("时间 {}:30:00 - Joda-Time: {}秒, Java 8: {}秒, 差异: {}秒",
                hour, jodaSeconds, java8Seconds, diff);
        }
    }

    /**
     * 测试不同日期的计算
     */
    @Test
    public void testDifferentDates() throws Exception {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        // 测试 2025-01-15 14:30:00
        Date date1 = sdf.parse("2025-01-15 14:30:00");
        long seconds1 = DateUtil.getSecondsUntilEndOfDay(date1);
        log.info("2025-01-15 14:30:00 到当天结束剩余秒数: {}", seconds1);

        // 14:30:00 到 23:59:59 应该是 9 小时 29 分 59 秒 = 34199 秒
        long expected1 = 9 * 3600 + 29 * 60 + 59;
        Assert.assertEquals("14:30:00到当天结束应该是34199秒", expected1, seconds1);

        // 测试 2025-12-31 18:45:30
        Date date2 = sdf.parse("2025-12-31 18:45:30");
        long seconds2 = DateUtil.getSecondsUntilEndOfDay(date2);
        log.info("2025-12-31 18:45:30 到当天结束剩余秒数: {}", seconds2);

        // 18:45:30 到 23:59:59 应该是 5 小时 14 分 29 秒 = 18869 秒
        long expected2 = 5 * 3600 + 14 * 60 + 29;
        Assert.assertEquals("18:45:30到当天结束应该是18869秒", expected2, seconds2);
    }

    /**
     * 测试性能对比
     */
    @Test
    public void testPerformance() {
        Date now = new Date();
        int iterations = 10000;

        // 测试 Joda-Time 实现性能
        long startTime = System.nanoTime();
        for (int i = 0; i < iterations; i++) {
            DateUtil.getSecondsUntilEndOfDay(now);
        }
        long jodaTime = System.nanoTime() - startTime;

        // 测试 Java 8 实现性能
        startTime = System.nanoTime();
        for (int i = 0; i < iterations; i++) {
            DateUtil.getSecondsUntilEndOfDayJava8(now);
        }
        long java8Time = System.nanoTime() - startTime;

        log.info("性能测试（{}次迭代）:", iterations);
        log.info("  Joda-Time 实现: {} 纳秒 (平均 {} 纳秒/次)", jodaTime, jodaTime / iterations);
        log.info("  Java 8 实现: {} 纳秒 (平均 {} 纳秒/次)", java8Time, java8Time / iterations);
        log.info("  性能比: {}", (double) jodaTime / java8Time);

        // 两种实现都应该能在合理时间内完成
        Assert.assertTrue("Joda-Time实现应该足够快", jodaTime < 1000000000); // 1秒
        Assert.assertTrue("Java 8实现应该足够快", java8Time < 1000000000); // 1秒
    }
}