package cn.caijiajia.user.feignDelegate;

import cn.caijiajia.mvc.threadlocal.RequestThreadLocal;
import cn.caijiajia.user.BaseTest;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.ArgumentMatchers.any;

@RunWith(MockitoJUnitRunner.class)
public class SecurityserviceDelegatorTest extends BaseTest {

    @InjectMocks
    private SecurityserviceDelegator securityserviceDelegator;
    @Mock
    private SecurityserviceFeignDelegator securityserviceFeignDelegator;

    @Test
    public void verifySign() {
        try {
            PowerMockito.mockStatic(RequestThreadLocal.class);
            PowerMockito.when(RequestThreadLocal.getRequestMethod()).thenReturn("PUT");
            PowerMockito.doNothing().when(securityserviceFeignDelegator).verifySign(any());
            securityserviceDelegator.verifySign("");
        } catch (Exception e) {
            Assert.fail(e.getMessage());
        }

        try {
            PowerMockito.when(RequestThreadLocal.getRequestMethod()).thenReturn("GET");
            PowerMockito.doNothing().when(securityserviceFeignDelegator).verifySign(any());
            securityserviceDelegator.verifySign("");
        } catch (Exception e) {
            Assert.fail(e.getMessage());
        }

    }

}
