package cn.caijiajia.user.utils;

import cn.caijiajia.user.BaseTest;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(MockitoJUnitRunner.class)
public class PhoneNumUtilsTest extends BaseTest {

    @Test
    public void testConvert2Str() throws Exception {
        Assert.assertTrue(PhoneNumUtils.validateMobile("18012111111", "\\d+"));
        Assert.assertFalse(PhoneNumUtils.validateMobile("a18012111111", "^\\d+"));
    }

}
