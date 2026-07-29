package cn.caijiajia.channelcoreapi.util;

import cn.caijiajia.channelcoreapi.config.ChannelApiConfigs;
import cn.caijiajia.channelcoreapi.config.CommonGrayConfig;
import cn.caijiajia.channelcoreapi.constants.CommonGraySwitch;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

/**
 * ConfigUtil Test
 *
 * @author liuchenglong
 * @date 2025-08-15 10:36
 */
@ExtendWith(MockitoExtension.class)
class ConfigUtilTest {
    @InjectMocks
    private ConfigUtil configUtil;

    @Mock
    private ChannelApiConfigs channelApiConfigs;


    /**
     * TC01: commonGraySwitch 为 null，返回 false
     */
    @Test
    void testCommonInGray_NullSwitch_ReturnsFalse() {
        boolean result = configUtil.commonInGray(null, "channel1", "prefix1");
        assertFalse(result);
    }

    /**
     * TC02: commonGrayConfig 为空，返回 false
     */
    @Test
    void testCommonInGray_EmptyConfig_ReturnsFalse() {
        when(channelApiConfigs.getCommonGrayConfig()).thenReturn(new ArrayList<>());
        boolean result = configUtil.commonInGray(CommonGraySwitch.ALREADY_REAL_NAME_MODIFY_MOBILE, "channel1", "prefix1");
        assertFalse(result);
    }

    /**
     * TC03: grayConfigName 不匹配，返回 false
     */
    @Test
    void testCommonInGray_ConfigNameNotMatch_ReturnsFalse() {
        List<CommonGrayConfig> configs = new ArrayList<>();
        CommonGrayConfig config = new CommonGrayConfig();
        config.setGrayConfigName("other_config");
        configs.add(config);
        when(channelApiConfigs.getCommonGrayConfig()).thenReturn(configs);

        boolean result = configUtil.commonInGray(CommonGraySwitch.ALREADY_REAL_NAME_MODIFY_MOBILE, "channel1", "prefix1");
        assertFalse(result);
    }

    /**
     * TC04: graySwitch 为 true，全局灰度开启，返回 true
     */
    @Test
    void testCommonInGray_GlobalSwitchOn_ReturnsTrue() {
        List<CommonGrayConfig> configs = new ArrayList<>();
        CommonGrayConfig config = new CommonGrayConfig();
        config.setGrayConfigName("already_real_name_modify_mobile");
        config.setGraySwitch(true);
        configs.add(config);
        when(channelApiConfigs.getCommonGrayConfig()).thenReturn(configs);

        boolean result = configUtil.commonInGray(CommonGraySwitch.ALREADY_REAL_NAME_MODIFY_MOBILE, "channel1", "prefix1");
        assertTrue(result);
    }

    /**
     * TC05: 渠道匹配，uid前缀匹配，返回 true
     */
    @Test
    void testCommonInGray_ChannelAndPrefixMatch_ReturnsTrue() {
        List<CommonGrayConfig> configs = new ArrayList<>();
        CommonGrayConfig config = new CommonGrayConfig();
        config.setGrayConfigName("already_real_name_modify_mobile");
        config.setGraySwitch(false);

        CommonGrayConfig.CommonChannelGrayConfig channelConfig = new CommonGrayConfig.CommonChannelGrayConfig();
        channelConfig.setChannel("channel1");
        channelConfig.setGraySwitch(true);
        channelConfig.setGrayPrefix(Collections.singletonList("prefix1"));

        config.setCommonChannelGrayConfigs(Collections.singletonList(channelConfig));
        configs.add(config);
        when(channelApiConfigs.getCommonGrayConfig()).thenReturn(configs);

        boolean result = configUtil.commonInGray(CommonGraySwitch.ALREADY_REAL_NAME_MODIFY_MOBILE, "channel1", "prefix1_abc");
        assertTrue(result);
    }

    /**
     * TC06: 渠道匹配，uid前缀不匹配，返回 false
     */
    @Test
    void testCommonInGray_PrefixNotMatch_ReturnsFalse() {
        List<CommonGrayConfig> configs = new ArrayList<>();
        CommonGrayConfig config = new CommonGrayConfig();
        config.setGrayConfigName("already_real_name_modify_mobile");
        config.setGraySwitch(false);

        CommonGrayConfig.CommonChannelGrayConfig channelConfig = new CommonGrayConfig.CommonChannelGrayConfig();
        channelConfig.setChannel("channel1");
        channelConfig.setGraySwitch(true);
        channelConfig.setGrayPrefix(Collections.singletonList("prefix1"));

        config.setCommonChannelGrayConfigs(Collections.singletonList(channelConfig));
        configs.add(config);
        when(channelApiConfigs.getCommonGrayConfig()).thenReturn(configs);

        boolean result = configUtil.commonInGray(CommonGraySwitch.ALREADY_REAL_NAME_MODIFY_MOBILE, "channel1", "other_prefix");
        assertFalse(result);
    }

    /**
     * TC07: 渠道不匹配，返回 false
     */
    @Test
    void testCommonInGray_ChannelNotMatch_ReturnsFalse() {
        List<CommonGrayConfig> configs = new ArrayList<>();
        CommonGrayConfig config = new CommonGrayConfig();
        config.setGrayConfigName("already_real_name_modify_mobile");
        config.setGraySwitch(false);

        CommonGrayConfig.CommonChannelGrayConfig channelConfig = new CommonGrayConfig.CommonChannelGrayConfig();
        channelConfig.setChannel("channel2");
        channelConfig.setGraySwitch(true);
        channelConfig.setGrayPrefix(Collections.singletonList("prefix1"));

        config.setCommonChannelGrayConfigs(Collections.singletonList(channelConfig));
        configs.add(config);
        when(channelApiConfigs.getCommonGrayConfig()).thenReturn(configs);

        boolean result = configUtil.commonInGray(CommonGraySwitch.ALREADY_REAL_NAME_MODIFY_MOBILE, "channel1", "prefix1");
        assertFalse(result);
    }

}
