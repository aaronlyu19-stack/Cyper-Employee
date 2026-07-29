
package cn.caijiajia.channelcoreapi.service.credit;

import cn.caijiajia.channelcoreapi.config.CreditConfig;
import cn.caijiajia.channelcoreapi.repository.po.CreditApplyRecord;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.domain.credit.CreditResultBO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * 测试类：CreditQueryServiceTest
 * 测试目标方法：enhanceNextApplyTimeAfterReject
 */
class CreditQueryServiceTest {

    private CreditQueryService creditQueryService;
    private ChannelConfigService channelConfigService;

    @BeforeEach
    void setUp() {
        // 初始化被测服务并注入 mock 的 channelConfigService
        creditQueryService = new CreditQueryService();
        channelConfigService = mock(ChannelConfigService.class);
        creditQueryService.channelConfigService = channelConfigService;
    }

    /**
     * 测试用例 TC01:
     * 场景：nextApplyTimeAfterReject 为 null，不应设置 nextApplyTimeAfterReject
     */
    @Test
    void testEnhanceNextApplyTimeAfterReject_WhenNextApplyTimeIsNull_ShouldNotSet() {
        // Arrange
        String channel = "test_channel";
        LocalDateTime createdAt = LocalDateTime.of(2024, 1, 1, 12, 0);

        CreditApplyRecord record = mock(CreditApplyRecord.class);
        when(record.getCreatedAt()).thenReturn(createdAt);

        CreditResultBO resultBO = new CreditResultBO();

        CreditConfig config = new CreditConfig();
        config.setNextApplyTimeAfterReject(null); // 不设置冷却天数
        when(channelConfigService.getCreditConfig(channel)).thenReturn(config);

        // Act
        creditQueryService.enhanceNextApplyTimeAfterReject(channel, record, resultBO);

        // Assert
        assertNull(resultBO.getNextApplyTimeAfterReject(), "不应设置下次申请时间");
    }

    /**
     * 测试用例 TC02:
     * 场景：nextApplyTimeAfterReject 为 7，应设置 nextApplyTimeAfterReject 为创建时间 + 7 天
     */
    @Test
    void testEnhanceNextApplyTimeAfterReject_WhenNextApplyTimeIsNotNull_ShouldSetCorrectly() {
        // Arrange
        String channel = "test_channel";
        LocalDateTime createdAt = LocalDateTime.of(2024, 1, 1, 12, 0);

        CreditApplyRecord record = mock(CreditApplyRecord.class);
        when(record.getCreatedAt()).thenReturn(createdAt);

        CreditResultBO resultBO = new CreditResultBO();

        CreditConfig config = new CreditConfig();
        config.setNextApplyTimeAfterReject(7); // 冷却 7 天
        when(channelConfigService.getCreditConfig(channel)).thenReturn(config);

        // Act
        creditQueryService.enhanceNextApplyTimeAfterReject(channel, record, resultBO);

        // Assert
        LocalDateTime expectedTime = createdAt.plusDays(7);
        assertEquals(expectedTime, resultBO.getNextApplyTimeAfterReject(), "下次申请时间应为创建时间 + 7 天");
    }
}