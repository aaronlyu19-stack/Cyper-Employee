package cn.caijiajia.payment.payconfig.commontest;

import cn.caijiajia.payment.Application;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.junit.Assert;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.PropertySource;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2019-07-09
 */
@Slf4j
@Ignore
@RunWith(SpringRunner.class)
@SpringBootTest(classes = Application.class)
@ActiveProfiles("local")
public class DecisionRouteTest {

    @Test
    public void test() {
        Assert.assertEquals(2, parse("QWE,QAZ").size());
        Assert.assertEquals(1, parse("QWE  ,  QWE").size());
        Assert.assertEquals(3, parse("DDD  , ,,辅导费,,, QWE").size());
        Assert.assertEquals(4, parse("DDD  , ,,辅,dfd费,,, QWE").size());
        Assert.assertEquals(5, parse("DDD  , ,,,,dsfsdf,cv范德萨范德,萨，双方都,,, QWE").size());
        Assert.assertEquals(0, parse("  ").size());
        Assert.assertEquals(0, parse(" , ").size());
        Assert.assertEquals(0, parse("    ,").size());
        Assert.assertEquals(0, parse(",").size());
    }

    private List<String> parse(String channelStr) {
        String[] channels = channelStr.split(",");
        return Arrays.stream(channels).map(StringUtils::trimToNull).filter(Objects::nonNull).distinct().collect(Collectors.toList());
    }
}
