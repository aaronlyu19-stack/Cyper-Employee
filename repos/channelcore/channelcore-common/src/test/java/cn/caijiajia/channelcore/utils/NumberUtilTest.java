package cn.caijiajia.channelcore.utils;

import org.junit.Assert;
import org.junit.Ignore;
import org.junit.Test;

import java.math.BigDecimal;

/**
 * @author wuxiaoxing
 * @date 2024/8/9 16:34
 */
@Ignore
public class NumberUtilTest {

    @Test
    public void yearRate2dayRate() {
        BigDecimal bigDecimal = NumberUtil.yearRate2dayRate(35.99, 6);
        Assert.assertEquals(bigDecimal.toString(), "0.099972");

        bigDecimal = NumberUtil.yearRate2dayRate(null, 6);
        Assert.assertEquals(bigDecimal.toString(), "0.00");

        bigDecimal = NumberUtil.yearRate2dayRate(0.3599, 6);
        Assert.assertEquals(bigDecimal.toString(), "0.000999");

    }
}