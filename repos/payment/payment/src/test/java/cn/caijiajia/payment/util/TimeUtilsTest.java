package cn.caijiajia.payment.util;

import org.apache.commons.lang3.time.DateUtils;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.Date;

/**
 * @author GengZhuozhuo
 * @date 2021-01-04
 */
@RunWith(PowerMockRunner.class)
public class TimeUtilsTest {

    /**
     * 超过hold时间
     */
    @Test
    public void testOvertimeByHour() {
        Date createdAt = DateUtils.addDays(new Date(), -2);

        boolean result = TimeUtils.overtimeByHour(createdAt, 12);

        Assert.assertTrue(result);
    }

    /**
     * hold 时间内
     */
    @Test
    public void testNoOvertimeByHour() {
        Date createdAt = DateUtils.addHours(new Date(), -2);

        boolean result = TimeUtils.overtimeByHour(createdAt, 12);

        Assert.assertFalse(result);
    }
}
