package cn.caijiajia.channelcoreapi.api.controller.zhx;

import cn.caijiajia.channelcoreapi.api.controller.zhx.bean.GuaranteeFeatureResp;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.service.lend.LendRecordService;
import cn.caijiajia.channelcoreapi.util.DateUtil;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * {@link ZhxFeatureController#lastLentTime} 的单元测试
 */
class ZhxFeatureControllerTest {

    // 自动注入被测类实例
    @InjectMocks
    private ZhxFeatureController zhxFeatureController;

    // 手动声明需要 mock 的依赖项
    @Mock
    private LendRecordService lendRecordService;

    // 用于管理 Mockito 注解生命周期
    private AutoCloseable closeable;

    @BeforeEach
    void setUp() {
        closeable = MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void tearDown() throws Exception {
        closeable.close();
    }

    /**
     * 测试场景一：查询到有效的 LendRecord 并成功格式化 lentTime
     */
    @Test
    void testGetGuaranteePlans_SuccessfulCase() {
        // Given
        String uid = "user1";
        String channel = "channelA";
        LocalDateTime now = LocalDateTime.now();
        LendRecord mockRecord = new LendRecord().setLentTime(now);

        when(lendRecordService.queryLastByChannelAndUid(channel, uid)).thenReturn(mockRecord);

        // When
        GuaranteeFeatureResp response = zhxFeatureController.lastLentTime(uid, channel);

        // Then
        assertNotNull(response);
        Map<String, Object> result = response.getResult();
        assertNotNull(result);

        String expectedFormattedTime = DateUtil.format(now, "yyyy-MM-dd HH:mm:ss");
        assertEquals(expectedFormattedTime, result.get("lstApiRdantLoanTime"));
    }

    /**
     * 测试场景二：未查到 LendRecord 或 lentTime 为 null，期望返回空字符串
     */
    @Test
    void testGetGuaranteePlans_NoRecordOrLentTimeIsNull_ReturnsEmptyString() {
        // Case A: 返回 null 记录
        String uid = "user2";
        String channel = "channelB";

        when(lendRecordService.queryLastByChannelAndUid(channel, uid)).thenReturn(null);

        GuaranteeFeatureResp respNull = zhxFeatureController.lastLentTime(uid, channel);
        assertEquals(StringUtils.EMPTY, respNull.getResult().get("lstApiRdantLoanTime"));

        // Case B: 返回记录但 lentTime 为 null
        LendRecord emptyRecord = new LendRecord(); // 默认 lentTime 为 null
        when(lendRecordService.queryLastByChannelAndUid(channel, uid)).thenReturn(emptyRecord);

        GuaranteeFeatureResp respEmptyField = zhxFeatureController.lastLentTime(uid, channel);
        assertEquals(StringUtils.EMPTY, respEmptyField.getResult().get("lstApiRdantLoanTime"));
    }
}
