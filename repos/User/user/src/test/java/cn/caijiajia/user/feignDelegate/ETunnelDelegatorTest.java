package cn.caijiajia.user.feignDelegate;

import cn.caijiajia.user.BaseTest;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.*;

import static org.mockito.ArgumentMatchers.any;

@RunWith(MockitoJUnitRunner.class)
public class ETunnelDelegatorTest extends BaseTest {

    @InjectMocks
    private ETunnelDelegator eTunnelDelegator;
    @Mock
    private ETunnelFeignClient eTunnelFeignClient;

    /**
     * 判断手机是否是虚拟号
     * @return
     */
    @Test
    public void isVirtualMobile(){
        List<Map<String,String>> userTags = new ArrayList<>();
        try {
            PowerMockito.when(eTunnelFeignClient.getUserTags(any(), any(), any(), any(), any())).thenReturn(userTags);
            eTunnelDelegator.isVirtualMobile(mobile());
            Assert.fail();
        } catch (Exception e) {
            // unit test
        }
        userTags.add(Collections.singletonMap("IF_MOB_IN_FAK_LST", "1"));
        PowerMockito.when(eTunnelFeignClient.getUserTags(any(), any(), any(), any(), any())).thenReturn(userTags);
        boolean virtualMobile = eTunnelDelegator.isVirtualMobile(mobile());
        Assert.assertTrue(virtualMobile);
    }
}
