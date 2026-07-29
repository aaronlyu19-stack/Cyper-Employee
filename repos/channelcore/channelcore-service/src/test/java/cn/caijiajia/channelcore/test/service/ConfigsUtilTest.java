package cn.caijiajia.channelcore.test.service;

import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.integration.http.feign.channelcoreconfig.ChannelCoreConfigDelegator;
import cn.caijiajia.channelcore.service.bo.common.CommonGrayConfig;
import cn.caijiajia.channelcore.service.bo.common.CommonSwitchConfig;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.service.consts.SwitchEnum;
import cn.caijiajia.channelcoreconfig.common.req.ChannelConfigQueryListReq;
import cn.caijiajia.channelcoreconfig.common.resp.ChannelConfigQueryListResp;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import org.junit.Before;
import org.junit.Ignore;
import com.google.common.collect.Maps;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.*;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;


/**
 * @description: 配置test
 * @author: xiajiyun
 * @createDate: 2023-05-11 1:58 下午
 */

public class ConfigsUtilTest {

    @InjectMocks
    private ConfigsUtil configsUtil;
    @Mock
    private Configs configs;
    @Mock
    private ChannelCoreConfigDelegator channelCoreConfigDelegator;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void fetchChannelConfig() throws Exception {
        String channel = "AQY";
        String garyId = "sadsa";
        String str = "[{\"grayConfigName\":\"credit_ip_channel_param_mark\",\"grayConfigLog\":true,\"commonChannelGrayConfigs\":[{\"channel\":\"JDJQ\",\"graySwitch\":true},{\"channel\":\"TCFQ\",\"graySwitch\":true,\"grayPrefix\":[]}]},{\"grayConfigName\":\"access_config\",\"grayConfigLog\":true,\"commonChannelGrayConfigs\":[{\"channel\":\"AQY\",\"graySwitch\":true},{\"channel\":\"TCFQ\",\"graySwitch\":true,\"grayPrefix\":[]}]}]";
        List<CommonGrayConfig> commonGrayConfigs = JSON.parseObject(str, new TypeReference<List<CommonGrayConfig>>() {
        });
        when(configs, "getCommonGrayConfig").thenReturn(commonGrayConfigs);
        HashMap<String, String> objectObjectHashMap = new HashMap<>();
        objectObjectHashMap.put(channel, "sss");
        when(configs, "getApiConfigMap").thenReturn(objectObjectHashMap);
        when(channelCoreConfigDelegator, "buildChannelConfigQueryListReq", any(), any(), any()).thenReturn(new ChannelConfigQueryListReq());
        when(channelCoreConfigDelegator, "queryChannelConfigList", any()).thenReturn(new ChannelConfigQueryListResp());


        CommonGraySwitch commonGraySwitch = CommonGraySwitch.ACCESS_CONFIG;
        ChannelConfig channelConfig = configsUtil.fetchChannelConfig(channel, garyId, commonGraySwitch);
        System.out.println(channelConfig);

    }


    @Test
    public void getBankCode() {
        Mockito.when(configs.getBankCodeMapConfig())
                .thenAnswer(invocationOnMock -> {
                        String result = "{\"BOCOM\":{\"name\":\"交通银行\",\"code\":\"BOCOM\"},\"BOSC\":{\"name\":\"上海银行\",\"code\":\"BOS\"},\"BOB\":{\"name\":\"北京银行\",\"code\":\"BCCB\"},\"CIB\":{\"name\":\"兴业银行\",\"code\":\"CIB\"},\"HXB\":{\"name\":\"华夏银行\",\"code\":\"HXB\"},\"PSBC\":{\"name\":\"邮储银行\",\"code\":\"PSBC\"},\"ICBC\":{\"name\":\"工商银行\",\"code\":\"ICBC\"},\"SPDB\":{\"name\":\"浦发银行\",\"code\":\"SPDB\"},\"ABC\":{\"name\":\"农业银行\",\"code\":\"ABC\"},\"BOC\":{\"name\":\"中国银行\",\"code\":\"BOC\"},\"CCB\":{\"name\":\"建设银行\",\"code\":\"CCB\"},\"CMB\":{\"name\":\"招商银行\",\"code\":\"CMB\"},\"CMBC\":{\"name\":\"民生银行\",\"code\":\"CMBC\"},\"PAB\":{\"name\":\"平安银行\",\"code\":\"PINGAN\"},\"CNCB\":{\"name\":\"中信银行\",\"code\":\"CITIC\"},\"CEB\":{\"name\":\"光大银行\",\"code\":\"CEB\"},\"CGB\":{\"name\":\"广发银行\",\"code\":\"GDB\"}}";
                        return JSON.parseObject(result, Map.class);
                });
        configsUtil.getBankCode("BOCOM");
    }
    @Test
    public void getStartNode() {
        Mockito.when(configs.getTrackingStartNodeConfigMap())
                .thenAnswer(invocationOnMock -> {
                    Map<String, Map<String, String>> trackingStartNodeConfigMap = Maps.newHashMap();
                    Map<String, String> map = Maps.newHashMap();
                    map.put("TEST", "test");
                    trackingStartNodeConfigMap.put("LEND", map);
                    return trackingStartNodeConfigMap;
                });
        String startNode = configsUtil.getStartNode("LEND", "TEST");
    }

    @Test
    public void testFilterRiskPeriodChannels_ContainsChannel_ReturnsTrue() {
        // 准备数据
        String channel = SystemChannel.TCKJ.getChannel();
        List<String> riskPeriodChannels = Collections.singletonList(channel);

        // 模拟 configs.getRiskPeriodChannels()
        when(configs.getRiskPeriodChannels()).thenReturn(riskPeriodChannels);

        // 执行方法
        boolean result = configsUtil.filterRiskPeriodChannels(channel);

        // 验证结果
        assertTrue(result);
    }

    /**
     * 测试场景: riskPeriodChannels 不包含指定的 channel
     * 预期结果: 返回 false
     */
    @Test
    public void testFilterRiskPeriodChannels_NotContainsChannel_ReturnsFalse() {
        // 准备数据
        String targetChannel = "OTHER";
        List<String> riskPeriodChannels = Collections.singletonList(SystemChannel.TCKJ.getChannel());

        // 模拟 configs.getRiskPeriodChannels()
        when(configs.getRiskPeriodChannels()).thenReturn(riskPeriodChannels);

        // 执行方法
        boolean result = configsUtil.filterRiskPeriodChannels(targetChannel);

        // 验证结果
        assertFalse(result);
    }

    /**
     * 测试场景: riskPeriodChannels 为 null
     * 预期结果: 返回 false
     */
    @Test
    public void testFilterRiskPeriodChannels_NullList_ReturnsFalse() {
        // 模拟 configs.getRiskPeriodChannels() 返回 null
        when(configs.getRiskPeriodChannels()).thenReturn(null);

        // 执行方法
        boolean result = configsUtil.filterRiskPeriodChannels("ANY");

        // 验证结果
        assertFalse(result);
    }

    /**
     * 测试场景: riskPeriodChannels 为空列表
     * 预期结果: 返回 false
     */
    @Test
    public void testFilterRiskPeriodChannels_EmptyList_ReturnsFalse() {
        // 模拟 configs.getRiskPeriodChannels() 返回空列表
        when(configs.getRiskPeriodChannels()).thenReturn(Collections.emptyList());

        // 执行方法
        boolean result = configsUtil.filterRiskPeriodChannels("ANY");

        // 验证结果
        assertFalse(result);
    }

    /**
     * TC1: channel 为 null，返回 false
     */
    @Test
    public void testGetChannelCoreSwitch_ChannelIsNull_ReturnFalse() {
        boolean result = configsUtil.getChannelCoreSwitch(null, SwitchEnum.BIND_CARD_USE_LATEST_SERIAL);
        assertFalse(result);
    }

    /**
     * TC2: channel 为空字符串，返回 false
     */
    @Test
    public void testGetChannelCoreSwitch_ChannelIsEmpty_ReturnFalse() {
        boolean result = configsUtil.getChannelCoreSwitch("", SwitchEnum.BIND_CARD_USE_LATEST_SERIAL);
        assertFalse(result);
    }

    /**
     * TC3: key 为 null，返回 false
     */
    @Test
    public void testGetChannelCoreSwitch_KeyIsNull_ReturnFalse() {
        boolean result = configsUtil.getChannelCoreSwitch("channelA", null);
        assertFalse(result);
    }

    /**
     * TC4: channelCoreSwitchConfig 为空列表，返回 false
     */
    @Test
    public void testGetChannelCoreSwitch_ConfigListIsEmpty_ReturnFalse() {
        when(configs.getChannelCoreSwitchConfig()).thenReturn(Collections.emptyList());
        boolean result = configsUtil.getChannelCoreSwitch("channelA", SwitchEnum.BIND_CARD_USE_LATEST_SERIAL);
        assertFalse(result);
    }

    /**
     * TC5: 没有匹配的 switchEnum，返回 false
     */
    @Test
    public void testGetChannelCoreSwitch_NoMatchingSwitchEnum_ReturnFalse() {
        List<CommonSwitchConfig> configList = new ArrayList<>();
        CommonSwitchConfig config = new CommonSwitchConfig();
        config.setSwitchEnum("OTHER_SWITCH");
        configList.add(config);
        when(configs.getChannelCoreSwitchConfig()).thenReturn(configList);

        boolean result = configsUtil.getChannelCoreSwitch("channelA", SwitchEnum.BIND_CARD_USE_LATEST_SERIAL);
        assertFalse(result);
    }

    /**
     * TC6: 有匹配的 switchEnum，但没有匹配的 channel，返回 false
     */
    @Test
    public void testGetChannelCoreSwitch_NoMatchingChannel_ReturnFalse() {
        List<CommonSwitchConfig> configList = new ArrayList<>();
        CommonSwitchConfig config = new CommonSwitchConfig();
        config.setSwitchEnum("BIND_CARD_USE_LATEST_SERIAL");
        List<CommonSwitchConfig.CommonChannelGrayConfig> grayConfigs = new ArrayList<>();
        CommonSwitchConfig.CommonChannelGrayConfig grayConfig = new CommonSwitchConfig.CommonChannelGrayConfig();
        grayConfig.setChannel("channelB");
        grayConfig.setGraySwitch(true);
        grayConfigs.add(grayConfig);
        config.setCommonChannelGrayConfigs(grayConfigs);
        configList.add(config);
        when(configs.getChannelCoreSwitchConfig()).thenReturn(configList);

        boolean result = configsUtil.getChannelCoreSwitch("channelA", SwitchEnum.BIND_CARD_USE_LATEST_SERIAL);
        assertFalse(result);
    }

    /**
     * TC7: 有匹配的 switchEnum 和 channel，且 graySwitch 为 true，返回 true
     */
    @Test
    public void testGetChannelCoreSwitch_MatchingConfigAndGraySwitchTrue_ReturnTrue() {
        List<CommonSwitchConfig> configList = new ArrayList<>();
        CommonSwitchConfig config = new CommonSwitchConfig();
        config.setSwitchEnum("BIND_CARD_USE_LATEST_SERIAL");
        List<CommonSwitchConfig.CommonChannelGrayConfig> grayConfigs = new ArrayList<>();
        CommonSwitchConfig.CommonChannelGrayConfig grayConfig = new CommonSwitchConfig.CommonChannelGrayConfig();
        grayConfig.setChannel("channelA");
        grayConfig.setGraySwitch(true);
        grayConfigs.add(grayConfig);
        config.setCommonChannelGrayConfigs(grayConfigs);
        configList.add(config);
        when(configs.getChannelCoreSwitchConfig()).thenReturn(configList);

        boolean result = configsUtil.getChannelCoreSwitch("channelA", SwitchEnum.BIND_CARD_USE_LATEST_SERIAL);
        assertTrue(result);
    }

    /**
     * TC8: 有匹配的 switchEnum 和 channel，且 graySwitch 为 false，返回 false
     */
    @Test
    public void testGetChannelCoreSwitch_MatchingConfigAndGraySwitchFalse_ReturnFalse() {
        List<CommonSwitchConfig> configList = new ArrayList<>();
        CommonSwitchConfig config = new CommonSwitchConfig();
        config.setSwitchEnum("BIND_CARD_USE_LATEST_SERIAL");
        List<CommonSwitchConfig.CommonChannelGrayConfig> grayConfigs = new ArrayList<>();
        CommonSwitchConfig.CommonChannelGrayConfig grayConfig = new CommonSwitchConfig.CommonChannelGrayConfig();
        grayConfig.setChannel("channelA");
        grayConfig.setGraySwitch(false);
        grayConfigs.add(grayConfig);
        config.setCommonChannelGrayConfigs(grayConfigs);
        configList.add(config);
        when(configs.getChannelCoreSwitchConfig()).thenReturn(configList);

        boolean result = configsUtil.getChannelCoreSwitch("channelA", SwitchEnum.BIND_CARD_USE_LATEST_SERIAL);
        assertFalse(result);
    }

}
