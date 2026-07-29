package cn.caijiajia.channelcore.difference.defaults.handle.access;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.access.AccessExtendRequest;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.access.AccessInBo;
import cn.caijiajia.channelcore.service.common.access.impl.AccessExecutorServiceImpl;
import cn.caijiajia.channelcore.service.common.feature.FeatureService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.service.defaults.IAccessHandlerService;
import cn.caijiajia.channelcore.service.defaults.IAccessLogService;
import cn.caijiajia.channelcore.utils.flowNode.FlowNodeUtils;
import cn.caijiajia.flowtrace.aspect.FlowTraceProxyUtil;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.redis.client.RedisClient;
import com.alibaba.fastjson.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.mockito.Mockito.*;

public class AccessHandlerServiceTest {

    private static final String CHANNEL = "testChannel";
    private static final String MD5 = "testMd5";
    private static final String MOBILE_MD5 = "mobileMd5";
    private static final String USER_ID = "testUserId";
    private static final boolean CONCURRENT_GRAY_ON = true;
    private static final boolean CONCURRENT_GRAY_OFF = false;
    private static final boolean CACHE_GRAY_ON = true;
    private static final boolean CACHE_GRAY_OFF = false;
    @Mock
    private AccessExecutorServiceImpl accessExecutorServiceImpl;
    @Mock
    private FeatureService featureService;
    @Mock
    private IAccessHandlerService accessHandlerService;
    @Mock
    private DistributedLock distributedLock;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private RedisClient redisClientService;
    @Mock
    private FlowTraceProxyUtil proxyUtil;
    @Mock
    private IAccessLogService accessLogService;
    @Mock
    private FlowNodeUtils flowNodeUtils;
    @Spy
    @InjectMocks
    private AccessHandlerService handler;
    private AccessExtendRequest request;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        HttpReqContextLocal.creation();
        request = new AccessExtendRequest();
        request.setMd5(MD5);
        request.setMobileMd5(MOBILE_MD5);
        request.setUserId(USER_ID);
        request.setChannel(CHANNEL);
        request.setExtJsonObject(new JSONObject());

        when(featureService.getFeature(any(), any(), any(), any())).thenReturn(new JSONObject());
    }

    // ============================== accessStart 测试 ==============================
    @Test
    public void testAccessStart_ConcurrentGrayOn() {
        // 配置开关开启并发控制
        when(configsUtil.commonInGray(CommonGraySwitch.ACCESS_CONCURRENCY, CHANNEL, MD5)).thenReturn(CONCURRENT_GRAY_ON);
        handler.accessStart("bizNo", request);
    }

    @Test
    public void testAccessStart_ConcurrentGrayOff() {
        // 配置开关关闭并发控制
        when(configsUtil.commonInGray(CommonGraySwitch.ACCESS_CONCURRENCY, CHANNEL, MD5)).thenReturn(CONCURRENT_GRAY_OFF);
        handler.accessStart("bizNo", request);
        verify(handler, never()).accessConcurrency(request);
        verify(handler, times(1)).access(request);
    }

    @Test(expected = ServiceException.class)
    public void testAccessConcurrency_LockFailure() throws Exception {
        // 模拟锁获取失败
        String key = "CC:UA:access:" + MD5 + CHANNEL;
        when(distributedLock.tryLock(key, 3000, 120000)).thenReturn(false);
        handler.accessConcurrency(request);
    }

    @Test
    public void testAccessConcurrency_InterruptedException() throws Exception {
        // 模拟锁获取时中断异常
        String key = "CC:UA:access:" + MD5 + CHANNEL;
        when(distributedLock.tryLock(key, 3000, 120000)).thenThrow(InterruptedException.class);
        assertThrows(ServiceException.class, () -> handler.accessConcurrency(request));
    }

    // ============================== access 测试 ==============================
    @Test
    public void testAccess_SystemChannel() {
        // 渠道为SystemChannel，调用accessHandlerService
        DefaultResponseBody mockResp = DefaultResponseBody.success();
        when(accessHandlerService.handle(request)).thenReturn(mockResp);

        DefaultResponseBody response = handler.access(request);

    }

    @Test
    public void testAccess_NonSystemChannel_Success() {
        // 非SystemChannel，正常访问
        when(accessExecutorServiceImpl.accessRoute(any())).thenReturn(true);
        when(accessLogService.judgeRejectAccessRepeat(MD5, CHANNEL)).thenReturn(false);

        DefaultResponseBody response = handler.access(request);

        verify(accessExecutorServiceImpl, times(1)).accessRoute(any());
    }

    @Test
    public void testAccess_RepeatedAccess() {
        // 重复撞库检查返回true
        when(accessLogService.judgeRejectAccessRepeat(MD5, CHANNEL)).thenReturn(true);
        DefaultResponseBody response = handler.access(request);

        assertEquals(RespChannelCoreCode.STATUS_F.getCode(), response.getResult());
    }


    // ============================== 辅助方法 ==============================
    private AccessInBo createAccessInBo() {
        return AccessInBo.builder()
                .channel(CHANNEL)
                .md5(MD5)
                .mobileMd5(MOBILE_MD5)
                .userId(USER_ID)
                .build();
    }
}