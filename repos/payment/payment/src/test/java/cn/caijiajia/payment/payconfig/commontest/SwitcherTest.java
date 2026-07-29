package cn.caijiajia.payment.payconfig.commontest;

import cn.caijiajia.payment.Application;
import cn.caijiajia.payment.common.configuration.entity.ChannelConfigOptimize;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.junit.Assert;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

/**
 * @author liMingLiang
 * @date 2019-07-04
 */
@Slf4j
@Ignore
@RunWith(SpringRunner.class)
@SpringBootTest(classes = Application.class)
@ActiveProfiles("local")
public class SwitcherTest {

    @Test
    public void testAllTrue() {
        ChannelConfigOptimize optimize = new ChannelConfigOptimize();
        optimize.setEnabled(true);
        optimize.setUidBlockDisabled(true);
        optimize.setBizCodeBlockDisabled(true);

        Assert.assertTrue(optimize.enabled("QQQ", "WWW"));
        Assert.assertTrue(optimize.enabled("QQQ", null));
        Assert.assertTrue(optimize.enabled(null, "WWW"));
        Assert.assertTrue(optimize.enabled(null, null));
    }


    @Test
    public void testAllFalse() {
        ChannelConfigOptimize optimize = new ChannelConfigOptimize();
        optimize.setEnabled(false);
        optimize.setUidBlockDisabled(true);
        optimize.setBizCodeBlockDisabled(true);

        Assert.assertFalse(optimize.enabled("QQQ", "WWW"));
        Assert.assertFalse(optimize.enabled("QQQ", null));
        Assert.assertFalse(optimize.enabled(null, "WWW"));
        Assert.assertFalse(optimize.enabled(null, null));
    }

    @Test
    public void testUid() {
        ChannelConfigOptimize optimize = new ChannelConfigOptimize();
        optimize.setEnabled(true);
        optimize.setUidBlockDisabled(false);
        optimize.setUidStartWithEnabledList(Lists.newArrayList("WWW", "SSS"));
        optimize.setBizCodeBlockDisabled(true);

        Assert.assertTrue(optimize.enabled("QQQ", "WWW"));
        Assert.assertTrue(optimize.enabled("QQQ", null));
        Assert.assertTrue(optimize.enabled(null, "WWW"));
        Assert.assertTrue(optimize.enabled(null, null));
        Assert.assertFalse(optimize.enabled(null, "QWE"));
        Assert.assertFalse(optimize.enabled("QQQ", "QWE"));
    }


    @Test
    public void testBizCode() {
        ChannelConfigOptimize optimize = new ChannelConfigOptimize();
        optimize.setEnabled(true);
        optimize.setUidBlockDisabled(true);
        optimize.setBizCodeBlockDisabled(false);
        optimize.setBizCodeEnabledList(Lists.newArrayList("QQQ", "AAA"));

        Assert.assertTrue(optimize.enabled("QQQ", "WWW"));
        Assert.assertTrue(optimize.enabled("QQQ", null));
        Assert.assertTrue(optimize.enabled(null, "WWW"));
        Assert.assertTrue(optimize.enabled(null, null));
        Assert.assertFalse(optimize.enabled("DFG", null));
        Assert.assertFalse(optimize.enabled("WSX", "QWE"));
    }


    @Test
    public void testAll() {
        ChannelConfigOptimize optimize = new ChannelConfigOptimize();
        optimize.setEnabled(true);
        optimize.setUidBlockDisabled(false);
        optimize.setUidStartWithEnabledList(Lists.newArrayList("WWW", "SSS"));
        optimize.setBizCodeBlockDisabled(false);
        optimize.setBizCodeEnabledList(Lists.newArrayList("QQQ", "AAA"));

        Assert.assertTrue(optimize.enabled("QQQ", "WWW"));
        Assert.assertTrue(optimize.enabled("QQQ", null));
        Assert.assertTrue(optimize.enabled(null, "WWW"));
        Assert.assertTrue(optimize.enabled(null, null));
        Assert.assertFalse(optimize.enabled("DFG", null));
        Assert.assertFalse(optimize.enabled("QQQ", "QWE"));
        Assert.assertFalse(optimize.enabled("TGB", "WWW"));
        Assert.assertFalse(optimize.enabled(null, "FVG"));
    }
}
