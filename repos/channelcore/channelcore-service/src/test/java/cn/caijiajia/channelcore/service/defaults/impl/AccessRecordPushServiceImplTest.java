package cn.caijiajia.channelcore.service.defaults.impl;

import cn.caijiajia.bizevent.service.EventProducer;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.AccessLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.AccessLog;
import cn.caijiajia.channelcore.enums.AccessStepEnum;
import cn.caijiajia.channelcore.service.common.logmonitor.LogMonitorService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.service.consts.LogMonitorKey;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Date;
import java.util.Map;

import static cn.caijiajia.channelcore.constants.ChannelParamConstants.DEFAULT_UID;
import static org.junit.Assert.*;
import static org.mockito.Matchers.*;
import static org.mockito.Mockito.*;

/**
 * AccessRecordPushServiceImpl 单元测试
 *
 * @author YR
 * @date 2025/01/27
 */
public class AccessRecordPushServiceImplTest {

    @InjectMocks
    private AccessRecordPushServiceImpl accessRecordPushService;

    @Mock
    private EventProducer eventProducer;

    @Mock
    private ConfigsUtil configsUtil;

    @Mock
    private AccessLogWrapMapper accessLogWrapMapper;

    @Mock
    private LogMonitorService logMonitorService;

    private AccessLog testAccessLog;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        testAccessLog = new AccessLog();
        testAccessLog.setId(1L);
        testAccessLog.setChannel("test_channel");
        testAccessLog.setProductId(AccessStepEnum.ACCESS.name());
        testAccessLog.setMd5("test_md5");
        testAccessLog.setCreatedAt(new Date());
        testAccessLog.setExtInfo("{\"uid\":\"test_uid\",\"mobileMd5\":\"test_mobile_md5\"}");
    }

    @Test
    public void testIsGray() {
        // Given
        String channel = "test_channel";
        String md5 = "test_md5";
        when(configsUtil.commonInGray(CommonGraySwitch.ACCESS_RECORD_SYNC_EVENT, channel, md5))
                .thenReturn(true);

        // When
        boolean result = accessRecordPushService.isGray(channel, md5);

        // Then
        assertTrue(result);
        verify(configsUtil).commonInGray(CommonGraySwitch.ACCESS_RECORD_SYNC_EVENT, channel, md5);
    }

    @Test
    public void testIsGray_False() {
        // Given
        String channel = "test_channel";
        String md5 = "test_md5";
        when(configsUtil.commonInGray(CommonGraySwitch.ACCESS_RECORD_SYNC_EVENT, channel, md5))
                .thenReturn(false);

        // When
        boolean result = accessRecordPushService.isGray(channel, md5);

        // Then
        assertFalse(result);
        verify(configsUtil).commonInGray(CommonGraySwitch.ACCESS_RECORD_SYNC_EVENT, channel, md5);
    }

    @Test
    public void testIsGray_NullMd5() {
        // Given
        String channel = "test_channel";
        String md5 = null;

        // When
        boolean result = accessRecordPushService.isGray(channel, md5);

        // Then
        assertFalse(result);
        verifyZeroInteractions(configsUtil);
    }

    @Test
    public void testPushAccessRecord_NullAccessLog() {
        // When
        accessRecordPushService.pushAccessRecord(null);

        // Then
        // 应该正常返回，不抛异常
        verifyZeroInteractions(eventProducer);
    }

    @Test
    public void testPushAccessRecord_NotInGray() {
        // Given
        when(configsUtil.commonInGray(CommonGraySwitch.ACCESS_RECORD_SYNC_EVENT, "test_channel", "test_md5"))
                .thenReturn(false);

        // When
        accessRecordPushService.pushAccessRecord(testAccessLog);

        // Then
        verifyZeroInteractions(eventProducer);
    }

    @Test
    public void testPushAccessRecord_NonAccessType() {
        // Given
        when(configsUtil.commonInGray(CommonGraySwitch.ACCESS_RECORD_SYNC_EVENT, "test_channel", "test_md5"))
                .thenReturn(true);
        testAccessLog.setProductId(AccessStepEnum.CREDIT_APPLY.name());

        // When
        accessRecordPushService.pushAccessRecord(testAccessLog);

        // Then
        verifyZeroInteractions(eventProducer);
    }

    @Test
    public void testPushAccessRecord_EmptyExtInfo() {
        // Given
        when(configsUtil.commonInGray(CommonGraySwitch.ACCESS_RECORD_SYNC_EVENT, "test_channel", "test_md5"))
                .thenReturn(true);
        testAccessLog.setExtInfo("");

        // When
        accessRecordPushService.pushAccessRecord(testAccessLog);

        // Then
        verifyZeroInteractions(eventProducer);
    }

    @Test
    public void testPushAccessRecord_InvalidUid() {
        // Given
        when(configsUtil.commonInGray(CommonGraySwitch.ACCESS_RECORD_SYNC_EVENT, "test_channel", "test_md5"))
                .thenReturn(true);
        testAccessLog.setExtInfo("{\"uid\":\"" + DEFAULT_UID + "\",\"mobileMd5\":\"test_mobile_md5\"}");

        // When
        accessRecordPushService.pushAccessRecord(testAccessLog);

        // Then
        verifyZeroInteractions(eventProducer);
    }

    @Test
    public void testPushAccessRecord_EmptyUid() {
        // Given
        when(configsUtil.commonInGray(CommonGraySwitch.ACCESS_RECORD_SYNC_EVENT, "test_channel", "test_md5"))
                .thenReturn(true);
        testAccessLog.setExtInfo("{\"uid\":\"\",\"mobileMd5\":\"test_mobile_md5\"}");

        // When
        accessRecordPushService.pushAccessRecord(testAccessLog);

        // Then
        verifyZeroInteractions(eventProducer);
    }

    @Test
    public void testPushAccessRecord_Success() {
        // Given
        when(configsUtil.commonInGray(CommonGraySwitch.ACCESS_RECORD_SYNC_EVENT, "test_channel", "test_md5"))
                .thenReturn(true);

        // When
        accessRecordPushService.pushAccessRecord(testAccessLog);

        // Then
        verify(eventProducer).send(eq("usr_api_clk_acc"), anyLong(), eq("test_uid"), any(Map.class));
        verify(accessLogWrapMapper).updateByPrimaryKeySelective(testAccessLog);
        assertTrue(testAccessLog.getExtInfo().contains("if_record_pushed_flag"));
        assertTrue(testAccessLog.getExtInfo().contains("\"1\""));
    }

    @Test
    public void testPushAccessRecord_Exception() {
        // Given
        when(configsUtil.commonInGray(CommonGraySwitch.ACCESS_RECORD_SYNC_EVENT, "test_channel", "test_md5"))
                .thenReturn(true);
        doThrow(new RuntimeException("Test exception")).when(eventProducer)
                .send(anyString(), anyLong(), anyString(), anyMap());

        // When
        accessRecordPushService.pushAccessRecord(testAccessLog);

        // Then
        verify(logMonitorService).logMonitor(LogMonitorKey.ACCESS_RECORD_SEND_EVENT_ERROR);
    }

    @Test
    public void testMarkPushed() {
        // Given
        testAccessLog.setExtInfo("{\"uid\":\"test_uid\"}");

        // When
        accessRecordPushService.markPushed(testAccessLog);

        // Then
        assertTrue(testAccessLog.getExtInfo().contains("if_record_pushed_flag"));
        assertTrue(testAccessLog.getExtInfo().contains("\"1\""));
        verify(accessLogWrapMapper).updateByPrimaryKeySelective(testAccessLog);
    }

    @Test
    public void testMarkPushed_EmptyExtInfo() {
        // Given
        testAccessLog.setExtInfo("");

        // When
        accessRecordPushService.markPushed(testAccessLog);

        // Then
        assertTrue(testAccessLog.getExtInfo().contains("if_record_pushed_flag"));
        assertTrue(testAccessLog.getExtInfo().contains("\"1\""));
        verify(accessLogWrapMapper).updateByPrimaryKeySelective(testAccessLog);
    }

    @Test
    public void testMarkPushed_NullExtInfo() {
        // Given
        testAccessLog.setExtInfo(null);

        // When
        accessRecordPushService.markPushed(testAccessLog);

        // Then
        assertTrue(testAccessLog.getExtInfo().contains("if_record_pushed_flag"));
        assertTrue(testAccessLog.getExtInfo().contains("\"1\""));
        verify(accessLogWrapMapper).updateByPrimaryKeySelective(testAccessLog);
    }

    @Test
    public void testIsPushed_True() {
        // Given
        testAccessLog.setExtInfo("{\"if_record_pushed_flag\":\"1\"}");

        // When
        boolean result = accessRecordPushService.isPushed(testAccessLog);

        // Then
        assertTrue(result);
    }

    @Test
    public void testIsPushed_False() {
        // Given
        testAccessLog.setExtInfo("{\"if_record_pushed_flag\":\"0\"}");

        // When
        boolean result = accessRecordPushService.isPushed(testAccessLog);

        // Then
        assertFalse(result);
    }

    @Test
    public void testIsPushed_EmptyExtInfo() {
        // Given
        testAccessLog.setExtInfo("");

        // When
        boolean result = accessRecordPushService.isPushed(testAccessLog);

        // Then
        assertFalse(result);
    }

    @Test
    public void testIsPushed_NullExtInfo() {
        // Given
        testAccessLog.setExtInfo(null);

        // When
        boolean result = accessRecordPushService.isPushed(testAccessLog);

        // Then
        assertFalse(result);
    }

    @Test
    public void testIsPushed_InvalidJson() {
        // Given
        testAccessLog.setExtInfo("invalid_json");

        // When
        boolean result = accessRecordPushService.isPushed(testAccessLog);

        // Then
        assertFalse(result);
    }

    @Test
    public void testBuildMessage() {
        // Given
        String uid = "test_uid";
        String mobileMd5 = "test_mobile_md5";
        Date createdAt = new Date();
        testAccessLog.setCreatedAt(createdAt);

        // When
        Map<String, Object> result = accessRecordPushService.buildMessage(testAccessLog, uid, mobileMd5);

        // Then
        assertEquals("test_channel", result.get("channel"));
        assertEquals("test_md5", result.get("idNoMd5"));
        assertEquals("test_uid", result.get("uid"));
        assertEquals("test_mobile_md5", result.get("mobileMd5"));
        assertEquals(createdAt.getTime(), result.get("createdAt"));
    }

    @Test
    public void testPushMessage() {
        // Given
        String channel = "test_channel";
        String uid = "test_uid";
        Map<String, Object> message = new java.util.HashMap<>();
        message.put("test", "value");

        // When
        accessRecordPushService.pushMessage(channel, uid, message);

        // Then
        verify(eventProducer).send(eq("usr_api_clk_acc"), anyLong(), eq(uid), eq(message));
    }
}
