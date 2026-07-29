package cn.caijiajia.channelcore.service.migrate;

import cn.caijiajia.channelcore.entity.config.ChannelMigrateInterfaceGrayConfig;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.feign.client.HttpClientServiceTemplate;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static cn.caijiajia.channelcore.constants.channelfront.Constants.BIZ_REQUEST_INTERFACE_CODE;
import static org.junit.Assert.*;
import static org.mockito.Matchers.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * ApiMigrateService单元测试类
 *
 * @author liuchenglong
 * @date 2025-07-01 17:46
 */
@RunWith(PowerMockRunner.class)
public class ApiMigrateServiceTest {

    @InjectMocks
    private ApiMigrateService apiMigrateService;

    @Mock
    private Configs configs;

    @Mock
    private HttpClientServiceTemplate httpClient;

    @Mock
    private IMigrateGrayDecision iMigrateGrayDecision;

    @Mock
    private List<IMigrateGrayDecision> migrateGrayDecisionList;
    private static final String CHANNEL = "TC";
    private static final String REQUEST_BODY = "{}";

    private static final String INTERFACE_CODE = "TEST_INTERFACE";
    private static final String RAW_BODY = "{}";

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * 配置为空时返回false
     */
    @Test
    public void testCompleteMigrate_ConfigEmpty() {
        when(configs.getApiTotalMigrateChannelList()).thenReturn(null);
        assertFalse(apiMigrateService.completeMigrate("TC"));
    }

    /**
     * 配置非空但不包含channel时返回false
     */
    @Test
    public void testCompleteMigrate_NotInList() {
        List<String> list = Collections.singletonList("OTHER");
        when(configs.getApiTotalMigrateChannelList()).thenReturn(list);
        assertFalse(apiMigrateService.completeMigrate("TC"));
    }

    /**
     * 配置非空且包含channel时返回true
     */
    @Test
    public void testCompleteMigrate_InList() {
        List<String> list = Collections.singletonList("TC");
        when(configs.getApiTotalMigrateChannelList()).thenReturn(list);
        assertTrue(apiMigrateService.completeMigrate("TC"));
    }


    /**
     * 灰度配置为空时返回false
     */
    @Test
    public void testInGray_ConfigEmpty() {
        when(configs.getMigrateInterfaceGrayMap()).thenReturn(Collections.emptyMap());
        assertFalse(apiMigrateService.inGray(CHANNEL, REQUEST_BODY));
    }

    /**
     * 渠道无灰度配置或开关关闭时返回false
     */
    @Test
    public void testInGray_ChannelNotConfiguredOrSwitchOff() {
        Map<String, ChannelMigrateInterfaceGrayConfig> map = new HashMap<>();

        // 情况1：渠道不存在
        when(configs.getMigrateInterfaceGrayMap()).thenReturn(map);
        assertFalse(apiMigrateService.inGray(CHANNEL, REQUEST_BODY));

        // 情况2：开关关闭
        ChannelMigrateInterfaceGrayConfig config = new ChannelMigrateInterfaceGrayConfig();
        config.setGraySwitch(false);
        map.put(CHANNEL, config);
        when(configs.getMigrateInterfaceGrayMap()).thenReturn(map);
        assertFalse(apiMigrateService.inGray(CHANNEL, REQUEST_BODY));
    }

    /**
     * 无可用灰度决策实现时返回false
     */
    @Test
    public void testInGray_NoGrayDecision() {
        ChannelMigrateInterfaceGrayConfig config = new ChannelMigrateInterfaceGrayConfig();
        config.setGraySwitch(true);

        Map<String, ChannelMigrateInterfaceGrayConfig> map = Collections.singletonMap(CHANNEL, config);
        when(configs.getMigrateInterfaceGrayMap()).thenReturn(map);

        when(migrateGrayDecisionList.isEmpty()).thenReturn(true);
        assertFalse(apiMigrateService.inGray(CHANNEL, REQUEST_BODY));
    }

    /**
     * 灰度决策不支持该渠道时返回false
     */
    @Test
    public void testInGray_DecisionNotSupportChannel() {
        ChannelMigrateInterfaceGrayConfig config = new ChannelMigrateInterfaceGrayConfig();
        config.setGraySwitch(true);

        Map<String, ChannelMigrateInterfaceGrayConfig> map = Collections.singletonMap(CHANNEL, config);
        when(configs.getMigrateInterfaceGrayMap()).thenReturn(map);

        IMigrateGrayDecision decision = mock(IMigrateGrayDecision.class);
        when(decision.supportChannels()).thenReturn(Collections.emptyList());

        when(migrateGrayDecisionList.isEmpty()).thenReturn(false);
        when(migrateGrayDecisionList.iterator()).thenReturn(Collections.singletonList(decision).iterator());

        assertFalse(apiMigrateService.inGray(CHANNEL, REQUEST_BODY));
    }

    /**
     * 灰度决策支持该渠道且inGray返回true时返回true
     */
    @Test
    public void testInGray_DecisionSupportAndReturnTrue() {
        ChannelMigrateInterfaceGrayConfig config = new ChannelMigrateInterfaceGrayConfig();
        config.setGraySwitch(true);

        Map<String, ChannelMigrateInterfaceGrayConfig> map = Collections.singletonMap(CHANNEL, config);
        when(configs.getMigrateInterfaceGrayMap()).thenReturn(map);

        when(migrateGrayDecisionList.isEmpty()).thenReturn(false);
        when(migrateGrayDecisionList.iterator()).thenReturn(Collections.singletonList(iMigrateGrayDecision).iterator());
        when(iMigrateGrayDecision.supportChannels()).thenReturn(Collections.singletonList(CHANNEL));
        when(iMigrateGrayDecision.inGray(any(), any(), any(), any())).thenReturn(true);

        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_INTERFACE_CODE, "TEST_INTERFACE");

        assertTrue(apiMigrateService.inGray(CHANNEL, REQUEST_BODY));
        HttpReqContextLocal.clear();
    }

    /**
     * 映射配置为空时抛出异常
     */
    @Test
    public void testInvokeChannelGw_MappingEmpty() {
        when(configs.getChannelInterfaceGwUriMapping()).thenReturn(null);

        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_INTERFACE_CODE, INTERFACE_CODE);
        CjjClientException exception = assertThrows(CjjClientException.class, () ->
                apiMigrateService.invokeChannelGw(CHANNEL, RAW_BODY));
        HttpReqContextLocal.clear();
        assertEquals(500, exception.getCode());
        assertTrue(exception.getMessage().contains("渠道接口与网关地址映射配置缺失"));
    }

    /**
     * 接口映射为空时抛出异常
     */
    @Test
    public void testInvokeChannelGw_InterfaceMappingEmpty() {
        Map<String, Map<String, String>> mapping = new HashMap<>();
        Map<String, String> channelMap = new HashMap<>();

        when(configs.getChannelInterfaceGwUriMapping()).thenReturn(mapping);
        mapping.put(CHANNEL, channelMap);

        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_INTERFACE_CODE, INTERFACE_CODE);
        CjjClientException exception = assertThrows(CjjClientException.class, () ->
                apiMigrateService.invokeChannelGw(CHANNEL, RAW_BODY));
        HttpReqContextLocal.clear();
        assertEquals(500, exception.getCode());
        assertTrue(exception.getMessage().contains("渠道接口与网关地址映射配置缺失"));
    }

    /**
     * 正常调用返回成功
     */
    @Test
    public void testInvokeChannelGw_Success() {
        Map<String, Map<String, String>> mapping = new HashMap<>();
        Map<String, String> channelMap = new HashMap<>();
        channelMap.put(INTERFACE_CODE, "/test/uri");

        when(configs.getChannelInterfaceGwUriMapping()).thenReturn(mapping);
        mapping.put(CHANNEL, channelMap);

        String expectedResponse = "{\"status\": \"success\"}";
        when(httpClient.doPostJson(anyString(), anyString(), anyString(), anyMap(), any())).thenReturn(expectedResponse);

        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_INTERFACE_CODE, INTERFACE_CODE);
        String result = apiMigrateService.invokeChannelGw(CHANNEL, RAW_BODY);
        HttpReqContextLocal.clear();
        assertEquals(expectedResponse, result);
    }
}
