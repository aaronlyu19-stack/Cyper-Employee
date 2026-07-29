package cn.caijiajia.repayfront.util;

import org.junit.Assert;
import org.junit.Test;

import java.time.*;
import java.util.Date;

/**
 * @author liMingLiang
 * @date 2020/4/20
 */
public class RuleUtilsTest {

    @Test
    public void dayExceed() {
        Assert.assertFalse(dayExceed(plusDay(1)));
        Assert.assertFalse(dayExceed(plusDay(5)));
        Assert.assertFalse(dayExceed(plusDay(20)));
        Assert.assertFalse(dayExceed(plusHours(25)));
        Assert.assertFalse(dayExceed(plusHours(30)));
        Assert.assertFalse(dayExceed(plusHours(35)));
        Assert.assertFalse(dayExceed(plusHours(40)));
        Assert.assertFalse(dayExceed(plusHours(46)));
        Assert.assertFalse(dayExceed(plusHours(90)));
        Assert.assertFalse(dayExceed(Date.from(Instant.now())));
        Assert.assertTrue(dayExceed(plusDay(-5)));
        Assert.assertTrue(dayExceed(plusDay(-1)));
        Assert.assertTrue(dayExceed(plusDay(-12)));
        Assert.assertTrue(dayExceed(plusHours(-24)));
        Assert.assertTrue(dayExceed(plusHours(-25)));
        Assert.assertTrue(dayExceed(plusHours(-43)));
        Assert.assertTrue(dayExceed(plusHours(-45)));
    }

    private Date plusDay(int day) {
        return Date.from(LocalDateTime.now().plusDays(day).toInstant(ZoneOffset.ofHours(8)));
    }

    private Date plusHours(int hour) {
        return Date.from(LocalDateTime.now().plusHours(hour).toInstant(ZoneOffset.ofHours(8)));
    }

    private boolean dayExceed(Date repaymentDate) {
        return RuleUtils.dayExceed(repaymentDate);
    }
}
