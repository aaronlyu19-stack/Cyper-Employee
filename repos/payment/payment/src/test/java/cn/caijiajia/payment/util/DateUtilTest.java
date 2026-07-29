package cn.caijiajia.payment.util;

import lombok.extern.slf4j.Slf4j;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;

/**
 * Name: DateUtilTest<br>
 * Date: 2018/3/27<br>
 * Time: 下午12:19<br>
 *
 * @author yaocheng
 */
@Slf4j
@Ignore
public class DateUtilTest {
    @Before
    public void setUp() {
        TestEnvironment.assertLocalEnv();
    }

    @Test
    public void getNow() {
        String now = DateUtil.getNow("yyyyMMdd");
        log.info(now);
    }

    @Test
    public void addAndSubtractHour() {
        log.info("the time: {}", DateUtil.addAndSubtractHour(24));
        log.info("the time: minus {}", DateUtil.addAndSubtractHour(-24));

    }
}

