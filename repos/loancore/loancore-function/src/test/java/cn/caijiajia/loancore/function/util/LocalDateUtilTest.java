package cn.caijiajia.loancore.function.util;

import org.junit.Assert;
import org.junit.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/9/1 3:27 PM
 */
public class LocalDateUtilTest {

    @Test
    public void betweenDay() {
        Assert.assertEquals(-1, LocalDateUtil.betweenDay(LocalDate.of(2024,10,5), LocalDate.of(2024, 10, 4)));
        Assert.assertEquals(0, LocalDateUtil.betweenDay(LocalDate.of(2024,10,5), LocalDate.of(2024, 10, 5)));
        Assert.assertEquals(1, LocalDateUtil.betweenDay(LocalDate.of(2024,10,5), LocalDate.of(2024, 10, 6)));
        Assert.assertEquals(32, LocalDateUtil.betweenDay(LocalDate.of(2024,10,5), LocalDate.of(2024, 11, 6)));
    }

    @Test
    public void testBetweenDay() {
        Assert.assertEquals(-1, LocalDateUtil.betweenDay(LocalDateTime.of(2024,10,5,12,5,29), LocalDateTime.of(2024, 10, 4,23,1,1)));

    }
}