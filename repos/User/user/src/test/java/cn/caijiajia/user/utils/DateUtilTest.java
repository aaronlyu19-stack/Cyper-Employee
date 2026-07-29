package cn.caijiajia.user.utils;

import cn.caijiajia.user.BaseTest;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.Date;

@RunWith(MockitoJUnitRunner.class)
public class DateUtilTest extends BaseTest {

    @Test
    public void testConver2Date() throws Exception {
        Assert.assertNotNull(DateUtil.conver2Date("2020-01-01"));
        Assert.assertNull(DateUtil.conver2Date("aaa020-01-0a"));
        Assert.assertNull(DateUtil.conver2Date(""));
    }

    @Test
    public void testConvert2Str() throws Exception {
        Assert.assertNotNull(DateUtil.convert2Str(new Date(), "yyyy-MM-dd"));
    }

    @Test
    public void testConvert2Date() throws Exception {
        Assert.assertNotNull(DateUtil.convert2Date("2020-01-01", "yyyy-MM-dd"));
        Assert.assertNull(DateUtil.convert2Date("", "yyyy-MM-dd"));
        Assert.assertNull(DateUtil.convert2Date("aa", "ayyy-MM-dd"));
    }

    @Test
    public void testString2Date() throws Exception {
        Assert.assertNotNull(DateUtil.String2Date("2020-01-01", "yyyy-MM-dd"));
        Assert.assertNull(DateUtil.String2Date("", "yyyy-MM-dd"));
        Assert.assertNull(DateUtil.String2Date("aa", "ayyy-MM-dd"));
    }

    @Test
    public void testConvertTime() throws Exception {
        Assert.assertNotNull(DateUtil.convertTime(new Date(), "end"));
        Assert.assertNotNull(DateUtil.convertTime(new Date(), ""));
    }
}
