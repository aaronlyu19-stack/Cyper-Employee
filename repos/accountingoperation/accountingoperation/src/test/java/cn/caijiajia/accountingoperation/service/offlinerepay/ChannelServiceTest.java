package cn.caijiajia.accountingoperation.service.offlinerepay;

import cn.caijiajia.accountingoperation.configuration.Configs;
import com.alibaba.fastjson.JSONObject;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import java.util.Map;
import static org.junit.Assert.*;
/**
 * ChannelService单测
 *
 * @author: wuqingwu
 * @create: 2025/10/20 10:56
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class ChannelServiceTest {


    @InjectMocks
    private ChannelService channelService;

    @Mock
    private Configs configs;

    /**
     * 测试获取公共账户类型渠道-正常场景
     */
    @Test
    public void testGetPublicChannelBizName_Success() {
        // 准备测试数据
        String mockConfig = "{\"SHUHE\":{\"CHANNEL1\":{\"ACCT_TYPE\":\"PUBLIC\",\"NAME\":\"公共渠道1\"},\"CHANNEL2\":{\"ACCT_TYPE\":\"PRIVATE\",\"NAME\":\"私人渠道\"},\"CHANNEL3\":{\"ACCT_TYPE\":\"PUBLIC\",\"NAME\":\"公共渠道2\"}}}";
        JSONObject configJson = JSONObject.parseObject(mockConfig);

        // 模拟依赖
        Mockito.when(configs.getChargeConfigsV2()).thenReturn(configJson);

        // 执行测试
        Map<String, String> result = channelService.getPublicChannelBizName();

        // 验证结果
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.containsKey("CHANNEL1"));
        assertEquals("公共渠道1", result.get("CHANNEL1"));
        assertTrue(result.containsKey("CHANNEL3"));
        assertEquals("公共渠道2", result.get("CHANNEL3"));
        assertFalse(result.containsKey("CHANNEL2"));
    }

    /**
     * 测试获取公共账户类型渠道-无公共渠道场景
     */
    @Test
    public void testGetPublicChannelBizName_NoPublicChannel() {
        // 准备测试数据 - 没有PUBLIC类型的渠道
        String mockConfig = "{\"SHUHE\":{\"CHANNEL1\":{\"ACCT_TYPE\":\"PRIVATE\",\"NAME\":\"私人渠道1\"},\"CHANNEL2\":{\"ACCT_TYPE\":\"PRIVATE\",\"NAME\":\"私人渠道2\"}}}";
        JSONObject configJson = JSONObject.parseObject(mockConfig);

        // 模拟依赖
        Mockito.when(configs.getChargeConfigsV2()).thenReturn(configJson);

        // 执行测试
        Map<String, String> result = channelService.getPublicChannelBizName();

        // 验证结果
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    /**
     * 测试获取公共账户类型渠道-空配置场景
     */
    @Test
    public void testGetPublicChannelBizName_EmptyConfig() {
        // 准备测试数据 - 空配置
        String mockConfig = "{\"SHUHE\":{}}";
        JSONObject configJson = JSONObject.parseObject(mockConfig);

        // 模拟依赖
        Mockito.when(configs.getChargeConfigsV2()).thenReturn(configJson);

        // 执行测试
        Map<String, String> result = channelService.getPublicChannelBizName();

        // 验证结果
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}
