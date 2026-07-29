package cn.caijiajia.user.aop;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.user.BaseTest;
import cn.caijiajia.user.configuration.Configs;
import cn.caijiajia.user.domain.User;
import cn.caijiajia.user.service.UserService;
import org.aspectj.lang.JoinPoint;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.ArgumentMatchers.any;

@RunWith(MockitoJUnitRunner.class)
public class VirtualMobileAspectTest extends BaseTest {

    @InjectMocks
    private VirtualMobileAspect aspect;

    @Mock
    private UserService userService;

    @Mock
    private Configs configs;


    @Test
    public void testSaveUserPointCut() throws Exception {
        try {
            aspect.saveUserPointCut();
        } catch (Exception e) {
            Assert.fail(e.getMessage());
        }
    }


    @Test
    public void testVirtualMobileIntercept() throws Exception {

        JoinPoint joinPoint = PowerMockito.mock(JoinPoint.class);
        PowerMockito.when(configs.getVirtualMobileSwitch()).thenReturn(0);
        aspect.virtualMobileIntercept(joinPoint);

        try {
            PowerMockito.when(configs.getVirtualMobileSwitch()).thenReturn(1);
            PowerMockito.when(userService.isVirtualMobileWithException(any())).thenReturn(false);

            User user = new User();
            user.setMobile(mobile());
            Object[] args = new Object[]{user};
            PowerMockito.when(joinPoint.getArgs()).thenReturn(args);
            aspect.virtualMobileIntercept(joinPoint);
        } catch (Exception e) {
            Assert.fail(e.getMessage());
        }
    }
}
