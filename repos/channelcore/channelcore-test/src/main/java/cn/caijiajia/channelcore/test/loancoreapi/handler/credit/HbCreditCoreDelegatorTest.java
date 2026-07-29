
package cn.caijiajia.channelcoreapi.integration.creditcore.impl;

import cn.caijiajia.channelcoreapi.constants.CallError;
import cn.caijiajia.channelcoreapi.constants.creditcore.CreditName;
import cn.caijiajia.channelcoreapi.domain.creditcore.LbsCreditBO;
import cn.caijiajia.channelcoreapi.integration.BaseHbDelegator;
import cn.caijiajia.channelcoreapi.integration.creditcore.ICreditCoreDelegator;
import cn.caijiajia.creditcore.common.constant.CreditCollectStatusEnum;
import cn.caijiajia.creditcore.common.req.CreditDataCollectReq;
import cn.caijiajia.creditcore.common.resp.CreditDataCollectResp;
import cn.caijiajia.creditcore.feignclient.CreditcoreFeignClient;
import com.google.common.collect.Maps;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Date;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
public class HbCreditCoreDelegatorTest {

    @InjectMocks
    private HbCreditCoreDelegator hbCreditCoreDelegator;

    @Mock
    private CreditcoreFeignClient creditcoreFeignClient;

    @Value("${creditcore.tokenId}")
    private String creditCoreTokenId;

    @BeforeEach
    public void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);
        
        // 使用反射设置tokenId字段值
        java.lang.reflect.Field field = BaseHbDelegator.class.getDeclaredField("creditCoreTokenId");
        field.setAccessible(true);
        field.set(hbCreditCoreDelegator, "test-token-id");
    }

    @Test
    public void test_dataCollect_success() throws Exception {
        // 准备测试数据
        String channel = "test-channel";
        String uid = "test-uid";
        CreditName creditName = CreditName.LBS_GEO;
        LbsCreditBO param = new LbsCreditBO();
        
        // 创建mock响应
        Map<String, Object> expectedData = Maps.newHashMap();
        expectedData.put("key", "value");
        
        CreditDataCollectResp mockResponse = mock(CreditDataCollectResp.class);
        when(mockResponse.getCollectStatus()).thenReturn(CreditCollectStatusEnum.SUCCESS);
        when(mockResponse.getData()).thenReturn(expectedData);
        
        // 设置feign client的mock行为
        when(creditcoreFeignClient.dataCollect(any(CreditDataCollectReq.class))).thenReturn(mockResponse);

        // 调用被测方法
        Map<String, Object> result = hbCreditCoreDelegator.dataCollect(channel, uid, creditName, param);

        // 验证结果
        assertNotNull(result);
        assertEquals(expectedData, result);
        
        // 验证交互
        verify(creditcoreFeignClient, times(1)).dataCollect(any(CreditDataCollectReq.class));
    }

    @Test
    public void test_dataCollect_fail_status() throws Exception {
        // 准备测试数据
        String channel = "test-channel";
        String uid = "test-uid";
        CreditName creditName = CreditName.LBS_GEO;
        LbsCreditBO param = new LbsCreditBO();
        
        // 创建mock响应
        CreditDataCollectResp mockResponse = mock(CreditDataCollectResp.class);
        when(mockResponse.getCollectStatus()).thenReturn(CreditCollectStatusEnum.FAIL);
        
        // 设置feign client的mock行为
        when(creditcoreFeignClient.dataCollect(any(CreditDataCollectReq.class))).thenReturn(mockResponse);

        // 调用被测方法
        Map<String, Object> result = hbCreditCoreDelegator.dataCollect(channel, uid, creditName, param);

        // 验证结果
        assertNotNull(result);
        assertTrue(result.isEmpty());
        
        // 验证交互
        verify(creditcoreFeignClient, times(1)).dataCollect(any(CreditDataCollectReq.class));
    }

    @Test
    public void test_dataCollect_exception() throws Exception {
        // 准备测试数据
        String channel = "test-channel";
        String uid = "test-uid";
        CreditName creditName = CreditName.LBS_GEO;
        LbsCreditBO param = new LbsCreditBO();

        // 设置feign client抛出异常
        when(creditcoreFeignClient.dataCollect(any(CreditDataCollectReq.class))).thenThrow(new RuntimeException("Network error"));

        // 调用被测方法
        Map<String, Object> result = hbCreditCoreDelegator.dataCollect(channel, uid, creditName, param);

        // 验证结果
        assertNotNull(result);
        assertTrue(result.isEmpty());
        
        // 验证交互
        verify(creditcoreFeignClient, times(1)).dataCollect(any(CreditDataCollectReq.class));
    }
}