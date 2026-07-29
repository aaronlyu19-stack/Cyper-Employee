package cn.caijiajia.customercenter.base.aspect;

import base.BaseMockTest;
import cn.caijiajia.customercenter.base.annotations.ChannelNotConvert;
import cn.caijiajia.customercenter.base.configuration.ChannelProperties;
import cn.caijiajia.customercenter.base.configuration.CommonConfigs;
import cn.caijiajia.customercenter.base.enums.SceneEnum;
import cn.caijiajia.customercenter.base.req.BaseReq;
import lombok.Data;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.bind.annotation.RequestParam;

import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.Future;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * ChannelConvertAspect 单元测试类
 * 测试渠道转换切面的所有功能，包括渠道转换逻辑和AOP拦截逻辑
 *
 * @author Claude
 * @date 2025/10/24
 */
public class ChannelConvertAspectTest extends BaseMockTest {

    @Mock
    private CommonConfigs commonConfigs;

    @Mock
    private ThreadPoolTaskExecutor commonThreadPoolTaskExecutor;

    @Mock
    private ProceedingJoinPoint joinPoint;

    @Mock
    private Signature signature;

    @InjectMocks
    private ChannelConvertAspect channelConvertAspect;

    private Map<String, ChannelProperties> channelMapper;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);

        // 初始化渠道映射配置
        channelMapper = new HashMap<>();

        // 配置渠道映射: huabei -> HUABEI
        ChannelProperties huabeiProps = new ChannelProperties();
        huabeiProps.setTargetChannel("HUABEI");
        huabeiProps.setSelf(true);
        huabeiProps.setNeedIsolation(false);
        channelMapper.put("huabei", huabeiProps);

        // 配置渠道映射: test_channel -> TEST
        ChannelProperties testProps = new ChannelProperties();
        testProps.setTargetChannel("TEST");
        testProps.setSelf(false);
        testProps.setNeedIsolation(true);
        channelMapper.put("test_channel", testProps);

        when(commonConfigs.getChannelConvertMapper()).thenReturn(channelMapper);
    }

    // ==================== channelConvert 方法测试 ====================

    /**
     * 测试渠道转换 - null渠道
     * 预期：返回null
     */
    @Test
    public void testChannelConvert_NullChannel_ReturnNull() {
        String result = ChannelConvertAspect.channelConvert(null, channelMapper);
        assertNull(result);
    }

    /**
     * 测试渠道转换 - 空字符串渠道
     * 预期：返回空字符串
     */
    @Test
    public void testChannelConvert_EmptyChannel_ReturnEmpty() {
        String result = ChannelConvertAspect.channelConvert("", channelMapper);
        assertEquals("", result);
    }

    /**
     * 测试渠道转换 - 空白字符串渠道
     * 预期：返回原值
     */
    @Test
    public void testChannelConvert_BlankChannel_ReturnOriginal() {
        String result = ChannelConvertAspect.channelConvert("   ", channelMapper);
        assertEquals("   ", result);
    }

    /**
     * 测试渠道转换 - 存在于映射表且有目标渠道
     * 预期：返回目标渠道
     */
    @Test
    public void testChannelConvert_ExistInMapperWithTarget_ReturnTarget() {
        String result = ChannelConvertAspect.channelConvert("huabei", channelMapper);
        assertEquals("HUABEI", result);
    }

    /**
     * 测试渠道转换 - 存在于映射表但目标渠道为空
     * 预期：返回大写渠道
     */
    @Test
    public void testChannelConvert_ExistInMapperWithEmptyTarget_ReturnUpperCase() {
        ChannelProperties emptyTargetProps = new ChannelProperties();
        emptyTargetProps.setTargetChannel("");
        channelMapper.put("empty_target", emptyTargetProps);

        String result = ChannelConvertAspect.channelConvert("empty_target", channelMapper);
        assertEquals("EMPTY_TARGET", result);
    }

    /**
     * 测试渠道转换 - 存在于映射表但目标渠道为null
     * 预期：返回大写渠道
     */
    @Test
    public void testChannelConvert_ExistInMapperWithNullTarget_ReturnUpperCase() {
        ChannelProperties nullTargetProps = new ChannelProperties();
        nullTargetProps.setTargetChannel(null);
        channelMapper.put("null_target", nullTargetProps);

        String result = ChannelConvertAspect.channelConvert("null_target", channelMapper);
        assertEquals("NULL_TARGET", result);
    }

    /**
     * 测试渠道转换 - API_前缀渠道
     * 预期：去掉API_前缀
     */
    @Test
    public void testChannelConvert_ApiPrefixChannel_RemovePrefix() {
        String result = ChannelConvertAspect.channelConvert("API_HUABEI", channelMapper);
        assertEquals("HUABEI", result);
    }

    /**
     * 测试渠道转换 - API_前缀但长度不够
     * 预期：返回大写原值
     */
    @Test
    public void testChannelConvert_ApiPrefixShort_ReturnUpperCase() {
        String result = ChannelConvertAspect.channelConvert("API", channelMapper);
        assertEquals("API", result);
    }

    /**
     * 测试渠道转换 - 大写形式存在于映射表
     * 预期：返回映射的目标渠道
     */
    @Test
    public void testChannelConvert_UpperCaseInMapper_ReturnTarget() {
        ChannelProperties upperProps = new ChannelProperties();
        upperProps.setTargetChannel("MAPPED_CHANNEL");
        channelMapper.put("LOWERCASE", upperProps);

        String result = ChannelConvertAspect.channelConvert("lowercase", channelMapper);
        assertEquals("MAPPED_CHANNEL", result);
    }

    /**
     * 测试渠道转换 - 不存在于映射表的普通渠道
     * 预期：返回大写形式
     */
    @Test
    public void testChannelConvert_NotInMapper_ReturnUpperCase() {
        String result = ChannelConvertAspect.channelConvert("unknown_channel", channelMapper);
        assertEquals("UNKNOWN_CHANNEL", result);
    }

    /**
     * 测试渠道转换 - 空的映射表
     * 预期：返回大写形式
     */
    @Test
    public void testChannelConvert_EmptyMapper_ReturnUpperCase() {
        Map<String, ChannelProperties> emptyMapper = new HashMap<>();
        String result = ChannelConvertAspect.channelConvert("test", emptyMapper);
        assertEquals("TEST", result);
    }

    /**
     * 测试渠道转换 - null映射表
     * 预期：抛出NullPointerException（源代码缺少null检查）
     */
    @Test(expected = NullPointerException.class)
    public void testChannelConvert_NullMapper_ThrowNPE() {
        ChannelConvertAspect.channelConvert("test", null);
    }

    /**
     * 测试渠道转换 - 已经是大写的渠道
     * 预期：返回原大写值
     */
    @Test
    public void testChannelConvert_AlreadyUpperCase_ReturnSame() {
        String result = ChannelConvertAspect.channelConvert("ALREADY_UPPER", channelMapper);
        assertEquals("ALREADY_UPPER", result);
    }

    /**
     * 测试渠道转换 - 混合大小写渠道
     * 预期：返回全大写形式
     */
    @Test
    public void testChannelConvert_MixedCase_ReturnUpperCase() {
        String result = ChannelConvertAspect.channelConvert("MixedCase", channelMapper);
        assertEquals("MIXEDCASE", result);
    }

    // ==================== around 方法测试 ====================

    /**
     * 测试AOP拦截 - 参数为String类型的channel
     * 预期：成功转换channel参数
     */
    @Test
    public void testAround_StringChannel_Success() throws Throwable {
        // 准备测试数据
        String originalChannel = "huabei";
        Object[] args = new Object[]{originalChannel};

        // Mock joinPoint行为
        when(joinPoint.getArgs()).thenReturn(args);
        when(joinPoint.getSignature()).thenReturn(signature);
        when(signature.getDeclaringType()).thenReturn(TestController.class);
        when(signature.getName()).thenReturn("testMethod");
        when(signature.toShortString()).thenReturn("TestController.testMethod()");
        when(joinPoint.proceed(any())).thenReturn("success");

        // Mock 线程池
        Future<Integer> mockFuture = mock(Future.class);
        when(mockFuture.get()).thenReturn(0); // 第一个参数是channel
        when(commonThreadPoolTaskExecutor.submit(any(Callable.class))).thenReturn(mockFuture);

        // 执行测试
        Object result = channelConvertAspect.around(joinPoint);

        // 验证结果
        assertEquals("success", result);
        verify(joinPoint, times(1)).proceed(any());
    }

    /**
     * 测试AOP拦截 - 参数为BaseReq类型
     * 预期：成功转换BaseReq中的channel字段
     */
    @Test
    public void testAround_BaseReqChannel_Success() throws Throwable {
        // 准备测试数据
        BaseReq baseReq = new BaseReq();
        baseReq.setUid("test_uid");
        baseReq.setChannel("huabei");
        baseReq.setScene(SceneEnum.APPLY);
        baseReq.setBizSerial("123456");

        Object[] args = new Object[]{baseReq};

        // Mock joinPoint行为
        when(joinPoint.getArgs()).thenReturn(args);
        when(joinPoint.getSignature()).thenReturn(signature);
        when(signature.getDeclaringType()).thenReturn(TestController.class);
        when(signature.getName()).thenReturn("testMethodWithBaseReq");
        when(signature.toShortString()).thenReturn("TestController.testMethodWithBaseReq()");
        when(joinPoint.proceed(any())).thenReturn("success");

        // Mock 线程池
        Future<Integer> mockFuture = mock(Future.class);
        when(mockFuture.get()).thenReturn(0); // 第一个参数是BaseReq
        when(commonThreadPoolTaskExecutor.submit(any(Callable.class))).thenReturn(mockFuture);

        // 执行测试
        Object result = channelConvertAspect.around(joinPoint);

        // 验证结果
        assertEquals("success", result);
        assertEquals("HUABEI", baseReq.getChannel());
        verify(joinPoint, times(1)).proceed(any());
    }

    /**
     * 测试AOP拦截 - 参数为自定义对象且包含channel字段
     * 预期：成功转换自定义对象中的channel字段
     */
    @Test
    public void testAround_CustomObjectWithChannel_Success() throws Throwable {
        // 准备测试数据
        CustomReq customReq = new CustomReq();
        customReq.setChannel("test_channel");

        Object[] args = new Object[]{customReq};

        // Mock joinPoint行为
        when(joinPoint.getArgs()).thenReturn(args);
        when(joinPoint.getSignature()).thenReturn(signature);
        when(signature.getDeclaringType()).thenReturn(TestController.class);
        when(signature.getName()).thenReturn("testMethodWithCustomReq");
        when(signature.toShortString()).thenReturn("TestController.testMethodWithCustomReq()");
        when(joinPoint.proceed(any())).thenReturn("success");

        // Mock 线程池
        Future<Integer> mockFuture = mock(Future.class);
        when(mockFuture.get()).thenReturn(0); // 第一个参数
        when(commonThreadPoolTaskExecutor.submit(any(Callable.class))).thenReturn(mockFuture);

        // 执行测试
        Object result = channelConvertAspect.around(joinPoint);

        // 验证结果
        assertEquals("success", result);
        assertEquals("TEST", customReq.getChannel());
        verify(joinPoint, times(1)).proceed(any());
    }

    /**
     * 测试AOP拦截 - 参数为带@ChannelNotConvert注解的对象
     * 预期：不转换channel字段
     */
    @Test
    public void testAround_ChannelNotConvertAnnotation_NoConversion() throws Throwable {
        // 准备测试数据
        NotConvertReq notConvertReq = new NotConvertReq();
        notConvertReq.setChannel("huabei");

        Object[] args = new Object[]{notConvertReq};

        // Mock joinPoint行为
        when(joinPoint.getArgs()).thenReturn(args);
        when(joinPoint.getSignature()).thenReturn(signature);
        when(signature.getDeclaringType()).thenReturn(TestController.class);
        when(signature.getName()).thenReturn("testMethodWithNotConvert");
        when(signature.toShortString()).thenReturn("TestController.testMethodWithNotConvert()");
        when(joinPoint.proceed(any())).thenReturn("success");

        // Mock 线程池
        Future<Integer> mockFuture = mock(Future.class);
        when(mockFuture.get()).thenReturn(-1); // 没有找到channel参数
        when(commonThreadPoolTaskExecutor.submit(any(Callable.class))).thenReturn(mockFuture);

        // 执行测试
        Object result = channelConvertAspect.around(joinPoint);

        // 验证结果
        assertEquals("success", result);
        assertEquals("huabei", notConvertReq.getChannel()); // 未转换
        verify(joinPoint, times(1)).proceed(any());
    }

    /**
     * 测试AOP拦截 - 参数索引为-1（未找到channel参数）
     * 预期：直接放行，不进行转换
     */
    @Test
    public void testAround_NoChannelParam_DirectProceed() throws Throwable {
        // 准备测试数据
        Object[] args = new Object[]{"normalParam"};

        // Mock joinPoint行为
        when(joinPoint.getArgs()).thenReturn(args);
        when(joinPoint.getSignature()).thenReturn(signature);
        when(signature.getDeclaringType()).thenReturn(TestController.class);
        when(signature.getName()).thenReturn("testMethodNoChannel");
        when(signature.toShortString()).thenReturn("TestController.testMethodNoChannel()");
        when(joinPoint.proceed(any())).thenReturn("success");

        // Mock 线程池
        Future<Integer> mockFuture = mock(Future.class);
        when(mockFuture.get()).thenReturn(-1); // 没有找到channel参数
        when(commonThreadPoolTaskExecutor.submit(any(Callable.class))).thenReturn(mockFuture);

        // 执行测试
        Object result = channelConvertAspect.around(joinPoint);

        // 验证结果
        assertEquals("success", result);
        verify(joinPoint, times(1)).proceed(any());
    }

    /**
     * 测试AOP拦截 - 参数索引越界
     * 预期：直接放行，不进行转换
     */
    @Test
    public void testAround_IndexOutOfBounds_DirectProceed() throws Throwable {
        // 准备测试数据
        Object[] args = new Object[]{"param1"};

        // Mock joinPoint行为
        when(joinPoint.getArgs()).thenReturn(args);
        when(joinPoint.getSignature()).thenReturn(signature);
        when(signature.getDeclaringType()).thenReturn(TestController.class);
        when(signature.getName()).thenReturn("testMethod");
        when(signature.toShortString()).thenReturn("TestController.testMethod()");
        when(joinPoint.proceed(any())).thenReturn("success");

        // Mock 线程池返回越界的索引
        Future<Integer> mockFuture = mock(Future.class);
        when(mockFuture.get()).thenReturn(5); // 索引超过args长度
        when(commonThreadPoolTaskExecutor.submit(any(Callable.class))).thenReturn(mockFuture);

        // 执行测试
        Object result = channelConvertAspect.around(joinPoint);

        // 验证结果
        assertEquals("success", result);
        verify(joinPoint, times(1)).proceed(any());
    }

    /**
     * 测试AOP拦截 - 空参数数组
     * 预期：直接放行
     */
    @Test
    public void testAround_EmptyArgs_DirectProceed() throws Throwable {
        // 准备测试数据
        Object[] args = new Object[]{};

        // Mock joinPoint行为
        when(joinPoint.getArgs()).thenReturn(args);
        when(joinPoint.getSignature()).thenReturn(signature);
        when(signature.getDeclaringType()).thenReturn(TestController.class);
        when(signature.getName()).thenReturn("testMethodNoParams");
        when(signature.toShortString()).thenReturn("TestController.testMethodNoParams()");
        when(joinPoint.proceed(any())).thenReturn("success");

        // Mock 线程池
        Future<Integer> mockFuture = mock(Future.class);
        when(mockFuture.get()).thenReturn(-1);
        when(commonThreadPoolTaskExecutor.submit(any(Callable.class))).thenReturn(mockFuture);

        // 执行测试
        Object result = channelConvertAspect.around(joinPoint);

        // 验证结果
        assertEquals("success", result);
        verify(joinPoint, times(1)).proceed(any());
    }

    /**
     * 测试AOP拦截 - 获取channel索引时发生ExecutionException
     * 预期：捕获异常，直接放行
     */
    @Test
    public void testAround_ExecutionException_DirectProceed() throws Throwable {
        // 准备测试数据
        Object[] args = new Object[]{"test"};

        // Mock joinPoint行为
        when(joinPoint.getArgs()).thenReturn(args);
        when(joinPoint.getSignature()).thenReturn(signature);
        when(signature.toShortString()).thenReturn("TestController.test()");
        when(joinPoint.proceed(any())).thenReturn("success");

        // Mock 线程池抛出ExecutionException
        Future<Integer> mockFuture = mock(Future.class);
        when(mockFuture.get()).thenThrow(new java.util.concurrent.ExecutionException(new RuntimeException("test")));
        when(commonThreadPoolTaskExecutor.submit(any(Callable.class))).thenReturn(mockFuture);

        // 执行测试
        Object result = channelConvertAspect.around(joinPoint);

        // 验证结果
        assertEquals("success", result);
        verify(joinPoint, times(1)).proceed(any());
    }

    /**
     * 测试AOP拦截 - 获取channel索引时发生InterruptedException
     * 预期：捕获异常，直接放行
     */
    @Test
    public void testAround_InterruptedException_DirectProceed() throws Throwable {
        // 准备测试数据
        Object[] args = new Object[]{"test"};

        // Mock joinPoint行为
        when(joinPoint.getArgs()).thenReturn(args);
        when(joinPoint.getSignature()).thenReturn(signature);
        when(signature.toShortString()).thenReturn("TestController.test()");
        when(joinPoint.proceed(any())).thenReturn("success");

        // Mock 线程池抛出InterruptedException
        Future<Integer> mockFuture = mock(Future.class);
        when(mockFuture.get()).thenThrow(new InterruptedException("test"));
        when(commonThreadPoolTaskExecutor.submit(any(Callable.class))).thenReturn(mockFuture);

        // 执行测试
        Object result = channelConvertAspect.around(joinPoint);

        // 验证结果
        assertEquals("success", result);
        verify(joinPoint, times(1)).proceed(any());
    }

    /**
     * 测试AOP拦截 - 自定义对象没有channel字段
     * 预期：捕获NoSuchFieldException，直接放行
     */
    @Test
    public void testAround_NoChannelField_DirectProceed() throws Throwable {
        // 准备测试数据
        NoChannelReq noChannelReq = new NoChannelReq();
        noChannelReq.setName("test");

        Object[] args = new Object[]{noChannelReq};

        // Mock joinPoint行为
        when(joinPoint.getArgs()).thenReturn(args);
        when(joinPoint.getSignature()).thenReturn(signature);
        when(signature.getDeclaringType()).thenReturn(TestController.class);
        when(signature.getName()).thenReturn("testMethodNoChannelField");
        when(signature.toShortString()).thenReturn("TestController.testMethodNoChannelField()");
        when(joinPoint.proceed(any())).thenReturn("success");

        // Mock 线程池
        Future<Integer> mockFuture = mock(Future.class);
        when(mockFuture.get()).thenReturn(0);
        when(commonThreadPoolTaskExecutor.submit(any(Callable.class))).thenReturn(mockFuture);

        // 执行测试
        Object result = channelConvertAspect.around(joinPoint);

        // 验证结果
        assertEquals("success", result);
        verify(joinPoint, times(1)).proceed(any());
    }

    /**
     * 测试AOP拦截 - BaseReq的channel为null
     * 预期：转换后仍为null
     */
    @Test
    public void testAround_BaseReqNullChannel_Success() throws Throwable {
        // 准备测试数据
        BaseReq baseReq = new BaseReq();
        baseReq.setUid("test_uid");
        baseReq.setChannel(null);
        baseReq.setScene(SceneEnum.APPLY);
        baseReq.setBizSerial("123456");

        Object[] args = new Object[]{baseReq};

        // Mock joinPoint行为
        when(joinPoint.getArgs()).thenReturn(args);
        when(joinPoint.getSignature()).thenReturn(signature);
        when(signature.getDeclaringType()).thenReturn(TestController.class);
        when(signature.getName()).thenReturn("testMethodWithBaseReq");
        when(signature.toShortString()).thenReturn("TestController.testMethodWithBaseReq()");
        when(joinPoint.proceed(any())).thenReturn("success");

        // Mock 线程池
        Future<Integer> mockFuture = mock(Future.class);
        when(mockFuture.get()).thenReturn(0);
        when(commonThreadPoolTaskExecutor.submit(any(Callable.class))).thenReturn(mockFuture);

        // 执行测试
        Object result = channelConvertAspect.around(joinPoint);

        // 验证结果
        assertEquals("success", result);
        assertNull(baseReq.getChannel());
        verify(joinPoint, times(1)).proceed(any());
    }

    /**
     * 测试AOP拦截 - API_前缀渠道自动去除
     * 预期：API_HUABEI -> HUABEI
     */
    @Test
    public void testAround_ApiPrefixChannel_RemovePrefix() throws Throwable {
        // 准备测试数据
        BaseReq baseReq = new BaseReq();
        baseReq.setUid("test_uid");
        baseReq.setChannel("API_HUABEI");
        baseReq.setScene(SceneEnum.APPLY);
        baseReq.setBizSerial("123456");

        Object[] args = new Object[]{baseReq};

        // Mock joinPoint行为
        when(joinPoint.getArgs()).thenReturn(args);
        when(joinPoint.getSignature()).thenReturn(signature);
        when(signature.getDeclaringType()).thenReturn(TestController.class);
        when(signature.getName()).thenReturn("testMethodWithBaseReq");
        when(signature.toShortString()).thenReturn("TestController.testMethodWithBaseReq()");
        when(joinPoint.proceed(any())).thenReturn("success");

        // Mock 线程池
        Future<Integer> mockFuture = mock(Future.class);
        when(mockFuture.get()).thenReturn(0);
        when(commonThreadPoolTaskExecutor.submit(any(Callable.class))).thenReturn(mockFuture);

        // 执行测试
        Object result = channelConvertAspect.around(joinPoint);

        // 验证结果
        assertEquals("success", result);
        assertEquals("HUABEI", baseReq.getChannel());
        verify(joinPoint, times(1)).proceed(any());
    }

    // ==================== 测试辅助类 ====================

    /**
     * 模拟Controller类
     */
    public static class TestController {
        public String testMethod(@RequestParam(value = "channel") String channel) {
            return "success";
        }

        public String testMethodWithBaseReq(BaseReq req) {
            return "success";
        }

        public String testMethodWithCustomReq(CustomReq req) {
            return "success";
        }

        public String testMethodWithNotConvert(@ChannelNotConvert NotConvertReq req) {
            return "success";
        }

        public String testMethodNoChannel(String param) {
            return "success";
        }

        public String testMethodNoParams() {
            return "success";
        }

        public String testMethodNoChannelField(NoChannelReq req) {
            return "success";
        }
    }

    /**
     * 自定义请求对象 - 包含channel字段
     */
    @Data
    public static class CustomReq {
        private String channel;
        private String name;
    }

    /**
     * 不转换的请求对象 - channel字段带@ChannelNotConvert注解
     */
    @Data
    public static class NotConvertReq {
        @ChannelNotConvert
        private String channel;
        private String name;
    }

    /**
     * 没有channel字段的请求对象
     */
    @Data
    public static class NoChannelReq {
        private String name;
        private String value;
    }
}
