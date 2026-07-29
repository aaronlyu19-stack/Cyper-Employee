package cn.caijiajia.user.utils.parallel;

import cn.caijiajia.user.BaseTest;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.HashMap;

@RunWith(MockitoJUnitRunner.class)
public class ParameterThreadLocalUtilsTest extends BaseTest {

    @Test
    public void testSetParameterThreadLocal() throws Exception {
        try {
            ParameterThreadLocalUtils.setParameterThreadLocal(new HashMap<>());
        } catch (Exception e) {
            Assert.fail(e.getMessage());
        }
    }


    @Test
    public void testGetAllParamsMap() throws Exception {
        try {
            ParameterThreadLocalUtils.getAllParamsMap();
        } catch (Exception e) {
            Assert.fail(e.getMessage());
        }
    }
}
