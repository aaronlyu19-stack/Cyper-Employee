package cn.caijiajia.user.aop;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.user.BaseTest;
import cn.caijiajia.user.service.doublewrite.DoubleWriteFactory;
import cn.caijiajia.user.service.doublewrite.IDoubleWrite;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;

@RunWith(MockitoJUnitRunner.class)
public class DoubleWriteAspectTest extends BaseTest {
    @InjectMocks
    private DoubleWriteAspect aspect;

    @Test
    public void testDoubleWritePointCut() throws Exception {
        try {
            aspect.doubleWritePointCut();
        } catch (Exception e) {
            Assert.fail(e.getMessage());
        }
    }

    @Test
    public void testSendDoubleWriteMsg() throws Exception {
        PowerMockito.mockStatic(ParameterThreadLocal.class);
        PowerMockito.mockStatic(DoubleWriteFactory.class);
        JoinPoint joinPoint = PowerMockito.mock(ProceedingJoinPoint.class);
        Signature signature = PowerMockito.mock(Signature.class);
        IDoubleWrite iDoubleWrite = PowerMockito.mock(IDoubleWrite.class);

        PowerMockito.when(ParameterThreadLocal.getRequestChannel()).thenReturn("jxd");
        aspect.sendDoubleWriteMsg(joinPoint);

        PowerMockito.when(ParameterThreadLocal.getUid()).thenReturn("jxd-111");
        aspect.sendDoubleWriteMsg(joinPoint);

        try {
            PowerMockito.when(ParameterThreadLocal.getUid()).thenReturn("111");
            PowerMockito.when(joinPoint.getSignature()).thenReturn(signature);
            PowerMockito.when(signature.getName()).thenReturn("test");
            PowerMockito.when(signature.getDeclaringTypeName()).thenReturn("cn.caijiajia.user.mapper.AppMapper");

            Object[] args = new Object[]{};
            PowerMockito.when(joinPoint.getArgs()).thenReturn(args);
            PowerMockito.when(DoubleWriteFactory.getInstance(any())).thenReturn(iDoubleWrite);
            PowerMockito.doNothing().when(iDoubleWrite).sendDoubleWriteMsg(anyString(), any());
            aspect.sendDoubleWriteMsg(joinPoint);
        } catch (Exception e) {
            Assert.fail(e.getMessage());
        }
    }

}
