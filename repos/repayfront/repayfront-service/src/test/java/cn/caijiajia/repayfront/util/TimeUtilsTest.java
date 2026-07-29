package cn.caijiajia.repayfront.util;

import org.junit.Assert;
import org.junit.Test;

import java.time.LocalTime;

/**
 * @author liMingLiang
 * @date 2020/4/22
 */
public class TimeUtilsTest {

    @Test
    public void timeInRange() {
        Assert.assertTrue(timeInRange(LocalTime.of(10, 0, 0), LocalTime.of(12, 0, 0), LocalTime.of(11, 0, 0)));
        Assert.assertTrue(timeInRange(LocalTime.of(10, 10, 0), LocalTime.of(12, 10, 0), LocalTime.of(10, 10, 0)));
        Assert.assertTrue(timeInRange(LocalTime.of(10, 20, 0), LocalTime.of(12, 20, 0), LocalTime.of(12, 20, 0)));
        Assert.assertFalse(timeInRange(LocalTime.of(10, 20, 0), LocalTime.of(12, 20, 0), LocalTime.of(2, 20, 0)));
        Assert.assertFalse(timeInRange(LocalTime.of(10, 20, 0), LocalTime.of(12, 20, 0), LocalTime.of(22, 20, 0)));

        Assert.assertTrue(timeInRange(LocalTime.of(12, 20, 0), LocalTime.of(10, 20, 0), LocalTime.of(12, 20, 0)));
        Assert.assertTrue(timeInRange(LocalTime.of(12, 20, 0), LocalTime.of(10, 20, 0), LocalTime.of(10, 20, 0)));
        Assert.assertTrue(timeInRange(LocalTime.of(12, 20, 0), LocalTime.of(10, 20, 0), LocalTime.of(14, 20, 0)));
        Assert.assertTrue(timeInRange(LocalTime.of(12, 20, 0), LocalTime.of(10, 20, 0), LocalTime.of(8, 20, 0)));
        Assert.assertFalse(timeInRange(LocalTime.of(12, 20, 0), LocalTime.of(10, 20, 0), LocalTime.of(10, 40, 0)));
        Assert.assertFalse(timeInRange(LocalTime.of(12, 20, 0), LocalTime.of(10, 20, 0), LocalTime.of(12, 10, 0)));
        Assert.assertFalse(timeInRange(LocalTime.of(12, 20, 0), LocalTime.of(10, 20, 0), LocalTime.of(11, 10, 0)));
    }

    private boolean timeInRange(LocalTime start, LocalTime end, LocalTime now) {
        return TimeUtils.timeInRange(start, end, now);
    }
}
