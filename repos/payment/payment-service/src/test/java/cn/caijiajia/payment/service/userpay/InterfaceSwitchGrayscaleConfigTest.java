package cn.caijiajia.payment.service.userpay;

import cn.caijiajia.payment.common.configuration.entity.InterfaceSwitchGrayscaleConfig;
import cn.caijiajia.payment.common.configuration.entity.UserPayConfigV2;
import cn.caijiajia.payment.common.constant.ThirdPartyChannel;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.Collections;
import java.util.Optional;

import static org.junit.Assert.*;

@RunWith(PowerMockRunner.class)
@PrepareForTest({InterfaceSwitchGrayscaleConfig.class})
public class InterfaceSwitchGrayscaleConfigTest {

    private InterfaceSwitchGrayscaleConfig interfaceSwitchGrayscaleConfig;

    private UserPayConfigV2.PayGwConfig payGwConfig;

    @Before
    public void setUp() {
        interfaceSwitchGrayscaleConfig = new InterfaceSwitchGrayscaleConfig();

        payGwConfig = new UserPayConfigV2.PayGwConfig();
        payGwConfig.setAppId("appId");
        payGwConfig.setInterfaceId("interfaceId");

        interfaceSwitchGrayscaleConfig.setPayGwConfigMap(Collections.singletonMap("1", payGwConfig));
    }

    @Test
    public void testMatchGrayscaleInput_ShouldReturnFalse_WhenUidIsNull() {
        assertFalse(interfaceSwitchGrayscaleConfig.matchGrayscaleInput(null, "ALIPAY"));
    }

    @Test
    public void testMatchGrayscaleInput_ShouldReturnFalse_WhenPayChannelIsNull() {
        assertFalse(interfaceSwitchGrayscaleConfig.matchGrayscaleInput("123", null));
    }

    @Test
    public void testMatchGrayscaleInput_ShouldReturnFalse_WhenChannelsDoNotMatch() {
        interfaceSwitchGrayscaleConfig.setPayChannel(ThirdPartyChannel.WYZXPAY.name());
        assertFalse(interfaceSwitchGrayscaleConfig.matchGrayscaleInput("123", ThirdPartyChannel.ALIPAY.name()));
    }

    @Test
    public void testMatchGrayscaleInput_ShouldReturnTrue_WhenChannelsMatchAndUidMatchesPrefix() {
        interfaceSwitchGrayscaleConfig.setPayChannel(ThirdPartyChannel.WYZXPAY.name());
        interfaceSwitchGrayscaleConfig.setUidPrefixes(Lists.newArrayList("123", "456"));
        assertTrue(interfaceSwitchGrayscaleConfig.matchGrayscaleInput("123456", ThirdPartyChannel.WYZXPAY.name()));
    }

    @Test
    public void testMatchGrayscale_ShouldReturnFalse_WhenUidIsNull() {
        assertFalse(interfaceSwitchGrayscaleConfig.matchGrayscale(null, "ALIPAY"));
    }

    @Test
    public void testMatchGrayscale_ShouldReturnFalse_WhenRealChannelIsNull() {
        assertFalse(interfaceSwitchGrayscaleConfig.matchGrayscale("123", null));
    }

    @Test
    public void testMatchGrayscale_ShouldReturnFalse_WhenChannelsDoNotMatch() {
        interfaceSwitchGrayscaleConfig.setRealChannel(ThirdPartyChannel.WYZXCONTRACTPAY.name());
        assertFalse(interfaceSwitchGrayscaleConfig.matchGrayscale("123", ThirdPartyChannel.ALIPAY.name()));
    }

    @Test
    public void testMatchGrayscale_ShouldReturnTrue_WhenChannelsMatchAndUidMatchesPrefix() {
        interfaceSwitchGrayscaleConfig.setRealChannel(ThirdPartyChannel.WYZXCONTRACTPAY.name());
        interfaceSwitchGrayscaleConfig.setUidPrefixes(Lists.newArrayList("123", "456"));
        assertTrue(interfaceSwitchGrayscaleConfig.matchGrayscale("123456", ThirdPartyChannel.WYZXCONTRACTPAY.name()));
    }

    @Test
    public void testGetPayGwConfig_ShouldReturnEmpty_WhenGrayscaleNotMatched() {
        Optional<UserPayConfigV2.PayGwConfig> payGwConfig = interfaceSwitchGrayscaleConfig.getPayGwConfig("123", "ALIPAY", "STEP1");
        assertFalse(payGwConfig.isPresent());
    }

    @Test
    public void testGetPayGwConfig_ShouldReturnConfig_WhenGrayscaleMatchedAndConfigIsValid() {
        interfaceSwitchGrayscaleConfig.setPayChannel(ThirdPartyChannel.WYZXPAY.name());
        interfaceSwitchGrayscaleConfig.setUidPrefixes(Lists.newArrayList("123"));
        UserPayConfigV2.PayGwConfig payGwConfig = new UserPayConfigV2.PayGwConfig();
        payGwConfig.setAppId("appId");
        payGwConfig.setInterfaceId("interfaceId");
        interfaceSwitchGrayscaleConfig.setPayGwConfigMap(Collections.singletonMap("STEP1", payGwConfig));

        Optional<UserPayConfigV2.PayGwConfig> result = interfaceSwitchGrayscaleConfig.getPayGwConfig("123456", ThirdPartyChannel.WYZXCONTRACTPAY.name(), "STEP1");
        assertTrue(result.isPresent());
        assertEquals(payGwConfig, result.get());
    }

    @Test
    public void testGetPayGwConfig_ShouldReturnEmpty_WhenConfigIsInvalid() {
        interfaceSwitchGrayscaleConfig.setPayChannel(ThirdPartyChannel.WYZXPAY.name());
        interfaceSwitchGrayscaleConfig.setUidPrefixes(Lists.newArrayList("123"));
        UserPayConfigV2.PayGwConfig payGwConfig = new UserPayConfigV2.PayGwConfig();
        // Invalid configuration
        interfaceSwitchGrayscaleConfig.setPayGwConfigMap(Collections.singletonMap("STEP1", payGwConfig));

        Optional<UserPayConfigV2.PayGwConfig> result = interfaceSwitchGrayscaleConfig.getPayGwConfig("123456", ThirdPartyChannel.WYZXPAY.name(), "STEP1");
        assertFalse(result.isPresent());
    }

}
