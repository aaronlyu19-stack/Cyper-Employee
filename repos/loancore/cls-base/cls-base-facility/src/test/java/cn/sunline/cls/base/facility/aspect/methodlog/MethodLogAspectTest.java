package cn.sunline.cls.base.facility.aspect.methodlog;

import cn.sunline.cls.base.facility.BaseTest;
import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.base.facility.config.MethodLogConfig;
import cn.sunline.cls.base.service.api.tnq.proto.TNQBillReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQBillResp;
import cn.sunline.cls.base.service.api.tnq.proto.TNQOrderReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQOrderResp;
import com.alibaba.fastjson.TypeReference;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.reflect.MethodSignature;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.lang.reflect.Method;
import java.util.Map;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2024/12/4.
 */
public class MethodLogAspectTest extends BaseTest {

    @InjectMocks
    private MethodLogAspect methodLogAspect;
    @Mock
    private LoanCoreAppConfig loanCoreAppConfig;


    @Test
    public void tnqOrderMethodLogTest() throws Throwable {
        String methodName = "tnqOrder";
        final ProceedingJoinPoint joinPoint = mock(ProceedingJoinPoint.class);
        final MethodSignature methodSignature = mock(MethodSignature.class);
        final Method method = mock(Method.class);
        Class declaringClass = MethodLogAspectTest.class;
        when(joinPoint.getSignature()).thenReturn(methodSignature);
        when(methodSignature.getMethod()).thenReturn(method);
        when(method.getName()).thenReturn(methodName);
        when(method.getDeclaringClass()).thenReturn(declaringClass);

        Map<String, MethodLogConfig> methodLogConfigMap = super.loanTestObject("data", "loancore_method_log_cfg.json", new TypeReference<Map<String, MethodLogConfig>>() {
        }.getType());

        when(loanCoreAppConfig.getMethodLogConfigMap()).thenReturn(methodLogConfigMap);

        when(joinPoint.getArgs()).thenReturn(new Object[]{super.loanTestObject("data", "tnqOrderReq.json", TNQOrderReq.class)});
        when(joinPoint.proceed()).thenReturn(super.loanTestObject("data", "tnqOrderResp.json", TNQOrderResp.class));

        final Object o = methodLogAspect.doAround(joinPoint);

        Assert.assertNotNull(o);
    }

    @Test
    public void tnqBillMethodLogTest() throws Throwable {
        String methodName = "tnqBill";
        final ProceedingJoinPoint joinPoint = mock(ProceedingJoinPoint.class);
        final MethodSignature methodSignature = mock(MethodSignature.class);
        final Method method = mock(Method.class);
        final Class aClass = MethodLogAspectTest.class;
        when(joinPoint.getSignature()).thenReturn(methodSignature);
        when(methodSignature.getMethod()).thenReturn(method);
        when(method.getName()).thenReturn(methodName);
        when(method.getDeclaringClass()).thenReturn(aClass);

        Map<String, MethodLogConfig> methodLogConfigMap = super.loanTestObject("data", "loancore_method_log_cfg.json", new TypeReference<Map<String, MethodLogConfig>>() {
        }.getType());
        when(loanCoreAppConfig.getMethodLogConfigMap()).thenReturn(methodLogConfigMap);

        when(joinPoint.getArgs()).thenReturn(new Object[]{super.loanTestObject("data", "tnqBillReq.json", TNQBillReq.class)});
        when(joinPoint.proceed()).thenReturn(super.loanTestObject("data", "tnqBillResp.json", TNQBillResp.class));

        final Object o = methodLogAspect.doAround(joinPoint);

        Assert.assertNotNull(o);
    }

    @Test
    public void tnqContractMethodLogTest() throws Throwable {
        String methodName = "tnqContract";
        final ProceedingJoinPoint joinPoint = mock(ProceedingJoinPoint.class);
        final MethodSignature methodSignature = mock(MethodSignature.class);
        final Method method = mock(Method.class);
        final Class aClass = MethodLogAspectTest.class;
        when(joinPoint.getSignature()).thenReturn(methodSignature);
        when(methodSignature.getMethod()).thenReturn(method);
        when(method.getName()).thenReturn(methodName);
        when(method.getDeclaringClass()).thenReturn(aClass);

        Map<String, MethodLogConfig> methodLogConfigMap = super.loanTestObject("data", "loancore_method_log_cfg.json", new TypeReference<Map<String, MethodLogConfig>>() {
        }.getType());
        when(loanCoreAppConfig.getMethodLogConfigMap()).thenReturn(methodLogConfigMap);

        when(joinPoint.getArgs()).thenReturn(new Object[]{super.loanTestObject("data", "tnqContractReq.json", TNQBillReq.class)});
        when(joinPoint.proceed()).thenReturn(super.loanTestObject("data", "tnqContractResp.json", TNQBillResp.class));

        final Object o = methodLogAspect.doAround(joinPoint);

        Assert.assertNotNull(o);
    }
}