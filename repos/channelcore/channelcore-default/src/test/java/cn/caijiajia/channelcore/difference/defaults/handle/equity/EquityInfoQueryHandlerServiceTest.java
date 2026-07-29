package cn.caijiajia.channelcore.difference.defaults.handle.equity;

import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.webvo.defaults.EquityInfoQueryRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.EquityInfoQueryResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.equity.EquityServiceProxy;
import cn.caijiajia.channelcore.service.common.user.impl.UserServiceImpl;
import cn.caijiajia.channelcoreapi.domain.equity.EquityInfoBO;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * EquityInfoQueryHandlerService 单元测试类
 * 
 * @author test
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({HttpReqContextLocal.class, JSON.class})
public class EquityInfoQueryHandlerServiceTest {

    @InjectMocks
    private EquityInfoQueryHandlerService equityInfoQueryHandlerService;

    @Mock
    private UserServiceImpl userService;

    @Mock
    private EquityServiceProxy equityServiceProxy;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        // 初始化PowerMock
        PowerMockito.mockStatic(HttpReqContextLocal.class);
        PowerMockito.mockStatic(JSON.class);
    }

    /**
     * 测试用例1: 正常情况测试
     * 场景: 用户存在，股权信息查询成功
     * 预期: 返回有效的EquityInfoQueryResponse对象
     */
    @Test
    public void testHandle_NormalCase_Success() {
        // Given: 准备测试数据
        EquityInfoQueryRequest request = new EquityInfoQueryRequest();
        request.setUserId("testUserId");
        request.setAmount(Math.toIntExact(1000L));

        // Mock HttpReqContextLocal 返回渠道信息
        Map<String, Object> argsMap = new HashMap<>();
        argsMap.put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, "testChannel");
        PowerMockito.when(HttpReqContextLocal.getArgs()).thenReturn(argsMap);

        // Mock userService 返回用户信息
        UserInfo userInfo = new UserInfo();
        userInfo.setUid("testUid");
        when(userService.queryByCuidAndChannel("testUserId", "testChannel")).thenReturn(userInfo);

        // Mock equityServiceProxy 返回股权信息
        EquityInfoBO equityInfoBO = new EquityInfoBO();
        when(equityServiceProxy.getEquityInfo("testChannel", "testUid", Math.toIntExact(1000L))).thenReturn(equityInfoBO);

        // Mock JSON 转换
        String jsonString = "{\"equityId\":\"testEquityId\",\"equityName\":\"Test Equity\"}";
        PowerMockito.when(JSON.toJSONString(equityInfoBO)).thenReturn(jsonString);
        PowerMockito.when(JSON.parseObject(jsonString, EquityInfoQueryResponse.class)).thenReturn(new EquityInfoQueryResponse());

        // When: 执行被测方法
        EquityInfoQueryResponse response = equityInfoQueryHandlerService.handle(request);

        // Then: 验证结果
        assertNotNull("响应对象不应为null", response);
        verify(userService).queryByCuidAndChannel("testUserId", "testChannel");
        verify(equityServiceProxy).getEquityInfo("testChannel", "testUid", Math.toIntExact(1000L));
    }

    /**
     * 测试用例2: 用户不存在异常测试
     * 场景: 用户不存在
     * 预期: 抛出ServiceException异常
     */
    @Test
    public void testHandle_UserNotExist_ThrowServiceException() {
        // Given: 准备测试数据
        EquityInfoQueryRequest request = new EquityInfoQueryRequest();
        request.setUserId("nonExistUserId");

        // Mock HttpReqContextLocal 返回渠道信息
        Map<String, Object> argsMap = new HashMap<>();
        argsMap.put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, "testChannel");
        PowerMockito.when(HttpReqContextLocal.getArgs()).thenReturn(argsMap);

        // Mock userService 返回null，模拟用户不存在
        when(userService.queryByCuidAndChannel("nonExistUserId", "testChannel")).thenReturn(null);

        // When & Then: 执行被测方法并验证异常
        try {
            equityInfoQueryHandlerService.handle(request);
            fail("应该抛出ServiceException异常");
        } catch (ServiceException e) {
            assertEquals("错误码应该匹配", ChannelBusinessErrorEnum.USER_NOT_EXIST.getCode(), e.getErrorCode());
        }

        // 验证userService被调用，但equityServiceProxy不应该被调用
        verify(userService).queryByCuidAndChannel("nonExistUserId", "testChannel");
        verify(equityServiceProxy, never()).getEquityInfo(anyString(), anyString(), Math.toIntExact(anyLong()));
    }

    /**
     * 测试用例3: 空请求参数测试
     * 场景: 请求参数为null
     * 预期: 抛出NullPointerException异常
     */
    @Test(expected = NullPointerException.class)
    public void testHandle_NullRequest_ThrowNullPointerException() {
        // When: 执行被测方法
        equityInfoQueryHandlerService.handle(null);
    }

    /**
     * 测试用例4: 渠道信息为空测试
     * 场景: HTTP上下文中渠道信息为空
     * 预期: 正常处理，渠道参数为null
     */
    @Test
    public void testHandle_EmptyChannel_Success() {
        // Given: 准备测试数据
        EquityInfoQueryRequest request = new EquityInfoQueryRequest();
        request.setUserId("testUserId");

        // Mock HttpReqContextLocal 返回空渠道信息
        Map<String, Object> argsMap = new HashMap<>();
        PowerMockito.when(HttpReqContextLocal.getArgs()).thenReturn(argsMap);

        // Mock userService 返回用户信息
        UserInfo userInfo = new UserInfo();
        userInfo.setUid("testUid");
        when(userService.queryByCuidAndChannel("testUserId", null)).thenReturn(userInfo);

        // Mock equityServiceProxy 返回股权信息
        EquityInfoBO equityInfoBO = new EquityInfoBO();
        when(equityServiceProxy.getEquityInfo(null, "testUid", Math.toIntExact(0L))).thenReturn(equityInfoBO);

        // Mock JSON 转换
        PowerMockito.when(JSON.toJSONString(equityInfoBO)).thenReturn("{}");
        PowerMockito.when(JSON.parseObject("{}", EquityInfoQueryResponse.class)).thenReturn(new EquityInfoQueryResponse());

        // When: 执行被测方法
        EquityInfoQueryResponse response = equityInfoQueryHandlerService.handle(request);

        // Then: 验证结果
        verify(userService).queryByCuidAndChannel("testUserId", null);
    }
}
