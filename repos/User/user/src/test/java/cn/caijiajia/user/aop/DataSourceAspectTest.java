package cn.caijiajia.user.aop;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.user.BaseTest;
import org.apache.commons.math3.analysis.function.Pow;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(MockitoJUnitRunner.class)
public class DataSourceAspectTest extends BaseTest {

    @InjectMocks
    private DataSourceAspect aspect;

    @Test
    public void testDataSourceWebPc() throws Exception {
        try {
            aspect.dataSourceWebPc();
        } catch (Throwable throwable) {
            Assert.fail(throwable.getMessage());
        }
    }

    @Test
    public void testSetDataSource() throws Throwable {
        try {
            ProceedingJoinPoint joinPoint = PowerMockito.mock(ProceedingJoinPoint.class);
            PowerMockito.when(joinPoint.proceed()).thenReturn(null);
            aspect.setDataSource(joinPoint);
        } catch (Throwable throwable) {
            Assert.fail(throwable.getMessage());
        }
    }
}
