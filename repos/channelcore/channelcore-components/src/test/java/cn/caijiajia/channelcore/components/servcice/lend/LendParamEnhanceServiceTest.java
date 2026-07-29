package cn.caijiajia.channelcore.components.servcice.lend;

import cn.caijiajia.channelcore.components.base.BaseMockTest;
import cn.caijiajia.channelcore.components.domain.ChannelConfigBo;
import cn.caijiajia.channelcore.components.service.config.ConfigIntegrationService;
import cn.caijiajia.channelcore.components.service.lend.LendParamEnhanceService;
import cn.caijiajia.channelcore.constants.enums.Indicator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.function.BiConsumer;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

public class LendParamEnhanceServiceTest {
    private LendParamEnhanceService lendParamEnhanceService;
    private ConfigIntegrationService configIntegrationService;

    @BeforeEach
    public void setUp() {
        configIntegrationService = mock(ConfigIntegrationService.class);
        lendParamEnhanceService = new LendParamEnhanceService();
        // 设置依赖（Setter 注入）
        lendParamEnhanceService.setConfigIntegrationService(configIntegrationService);
    }

    @Test
    public void testExternalSpecified_bothNotBlank_shouldNotCallConsumer() {
        BiConsumer<String, String> consumer = mock(BiConsumer.class);

        lendParamEnhanceService.enhanceBankAndAssetId(Indicator.Y, "channel", "bank", "assetId", consumer);

        verify(consumer, never()).accept(anyString(), anyString());
    }

    @Test
    public void testBothBlank_useChannelConfig_callConsumer() {
        ChannelConfigBo mockConfig = new ChannelConfigBo();
        mockConfig.setBank("defaultBank");
        mockConfig.setAssetId("defaultAssetId");

        when(configIntegrationService.getChannelConfigBo("testChannel")).thenReturn(mockConfig);

        BiConsumer<String, String> consumer = mock(BiConsumer.class);

        lendParamEnhanceService.enhanceBankAndAssetId(Indicator.N, "testChannel", null, null, consumer);

        verify(consumer).accept(eq("defaultBank"), eq("defaultAssetId"));
    }

    @Test
    public void testBankBlank_onlyAssetIdProvided_throwException() {
        BiConsumer<String, String> consumer = mock(BiConsumer.class);

        Exception exception = assertThrows(RuntimeException.class, () -> {
            lendParamEnhanceService.enhanceBankAndAssetId(Indicator.Y, "channel", null, "assetId", consumer);
        });

        assertTrue(exception.getMessage().contains("bank和assetId部分为空"));
    }

    @Test
    public void testAssetIdBlank_onlyBankProvided_throwException() {
        BiConsumer<String, String> consumer = mock(BiConsumer.class);

        Exception exception = assertThrows(RuntimeException.class, () -> {
            lendParamEnhanceService.enhanceBankAndAssetId(Indicator.N, "channel", "bank", null, consumer);
        });

        assertTrue(exception.getMessage().contains("bank和assetId部分为空"));
    }
}
