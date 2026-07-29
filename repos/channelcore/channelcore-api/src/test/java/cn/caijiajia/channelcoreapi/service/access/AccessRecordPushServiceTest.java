package cn.caijiajia.channelcoreapi.service.access;

import cn.caijiajia.bizevent.service.EventProducer;
import cn.caijiajia.channelcoreapi.constants.CommonGraySwitch;
import cn.caijiajia.channelcoreapi.domain.access.AccessBO;
import cn.caijiajia.channelcoreapi.repository.AccessRepository;
import cn.caijiajia.channelcoreapi.repository.po.AccessRecord;
import cn.caijiajia.channelcoreapi.util.ConfigUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Map;

import static cn.caijiajia.channelcore.constants.ChannelParamConstants.DEFAULT_UID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * <p>
 * Copyright (C) 2025/10/28 Shanghai Shuhe.Co.Ltd. All rights reserved.
 * create date: 2025/10/28 17:51
 * <p>
 *
 * @author YR
 * @version V1.0.0
 * @desc 实时上报推送
 * @datetime 2025/10/28 17:51
 **/
@ExtendWith(MockitoExtension.class)
public class AccessRecordPushServiceTest {
    @InjectMocks
    private AccessRecordPushService accessRecordPushService;

    @Mock
    private EventProducer eventProducer;

    @Mock
    private ConfigUtil configUtil;

    @Mock
    private AccessRepository accessRepository;

    private AccessBO testAccessBo;
    private AccessRecord testAccessRecord;

    @BeforeEach
    public void setUp() {
        testAccessBo = new AccessBO();
        testAccessBo.setChannel("test_channel");
        testAccessBo.setIdNoMd5("test_md5");
        testAccessBo.setUid("test_uid");
        testAccessBo.setAccessScene(cn.caijiajia.channelcoreapi.constants.access.AccessScene.ACCESS);
        testAccessBo.setChannelAccessSerial("test_serial");

        testAccessRecord = new AccessRecord();
        testAccessRecord.setId(1L);
        testAccessRecord.setChannel("test_channel");
        testAccessRecord.setAccessScene(cn.caijiajia.channelcoreapi.constants.access.AccessScene.ACCESS);
        testAccessRecord.setIdNoMd5("test_md5");
        testAccessRecord.setCreatedAt(LocalDateTime.now());
        testAccessRecord.setAccessInfo("{\"uid\":\"test_uid\",\"mobileMd5\":\"test_mobile_md5\"}");
        testAccessRecord.setUid("test_uid");
        testAccessRecord.setMobileMd5("test_mobile_md5");
    }

    @Test
    public void testIsGray() {
        // Given
        String channel = "test_channel";
        String md5 = "test_md5";
        when(configUtil.commonInGray(CommonGraySwitch.ACCESS_RECORD_SYNC_EVENT, channel, md5))
                .thenReturn(true);

        // When
        boolean result = accessRecordPushService.isGray(channel, md5);

        // Then
        assertTrue(result);
        verify(configUtil).commonInGray(CommonGraySwitch.ACCESS_RECORD_SYNC_EVENT, channel, md5);
    }

    @Test
    public void testIsGray_False() {
        // Given
        String channel = "test_channel";
        String md5 = "test_md5";
        when(configUtil.commonInGray(CommonGraySwitch.ACCESS_RECORD_SYNC_EVENT, channel, md5))
                .thenReturn(false);

        // When
        boolean result = accessRecordPushService.isGray(channel, md5);

        // Then
        assertFalse(result);
        verify(configUtil).commonInGray(CommonGraySwitch.ACCESS_RECORD_SYNC_EVENT, channel, md5);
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
        verifyNoInteractions(configUtil);
    }

    @Test
    public void testPushAccessRecord_NullAccessBo() {
        // When
        accessRecordPushService.pushAccessRecord(null);

        // Then
        // 应该正常返回，不抛异常
        verifyNoInteractions(eventProducer);
    }

    @Test
    public void testPushAccessRecord_NotInGray() {
        // Given
        when(configUtil.commonInGray(CommonGraySwitch.ACCESS_RECORD_SYNC_EVENT, "test_channel", "test_md5"))
                .thenReturn(false);

        // When
        accessRecordPushService.pushAccessRecord(testAccessBo);

        // Then
        verifyNoInteractions(eventProducer);
    }

    @Test
    public void testPushAccessRecord_NonAccessType() {
        // Given
        when(configUtil.commonInGray(CommonGraySwitch.ACCESS_RECORD_SYNC_EVENT, "test_channel", "test_md5"))
                .thenReturn(true);
        testAccessBo.setAccessScene(cn.caijiajia.channelcoreapi.constants.access.AccessScene.CREDIT_APPLY);

        // When
        accessRecordPushService.pushAccessRecord(testAccessBo);

        // Then
        verifyNoInteractions(eventProducer);
    }

    @Test
    public void testPushAccessRecord_InvalidUid() {
        // Given
        when(configUtil.commonInGray(CommonGraySwitch.ACCESS_RECORD_SYNC_EVENT, "test_channel", "test_md5"))
                .thenReturn(true);
        testAccessBo.setUid(DEFAULT_UID);

        // When
        accessRecordPushService.pushAccessRecord(testAccessBo);

        // Then
        verifyNoInteractions(eventProducer);
    }

    @Test
    public void testPushAccessRecord_EmptyUid() {
        // Given
        when(configUtil.commonInGray(CommonGraySwitch.ACCESS_RECORD_SYNC_EVENT, "test_channel", "test_md5"))
                .thenReturn(true);
        testAccessBo.setUid("");

        // When
        accessRecordPushService.pushAccessRecord(testAccessBo);

        // Then
        verifyNoInteractions(eventProducer);
    }

    @Test
    public void testPushAccessRecord_NullUid() {
        // Given
        when(configUtil.commonInGray(CommonGraySwitch.ACCESS_RECORD_SYNC_EVENT, "test_channel", "test_md5"))
                .thenReturn(true);
        testAccessBo.setUid(null);

        // When
        accessRecordPushService.pushAccessRecord(testAccessBo);

        // Then
        verifyNoInteractions(eventProducer);
    }

    @Test
    public void testPushAccessRecord_Success() {
        // Given
        when(configUtil.commonInGray(CommonGraySwitch.ACCESS_RECORD_SYNC_EVENT, "test_channel", "test_md5"))
                .thenReturn(true);
        when(accessRepository.findByChannelAndRequestSerialWithoutNull("test_channel", "test_serial"))
                .thenReturn(testAccessRecord);

        // When
        accessRecordPushService.pushAccessRecord(testAccessBo);

        // Then
        verify(eventProducer).send(eq("usr_api_clk_acc"), anyLong(), eq("test_uid"), any(Map.class));
        verify(accessRepository).update(testAccessRecord);
        assertTrue(testAccessRecord.getAccessInfo().contains("if_record_pushed_flag"));
        assertTrue(testAccessRecord.getAccessInfo().contains("\"1\""));
    }

    @Test
    public void testPushAccessRecord_Exception() {
        // Given
        when(configUtil.commonInGray(CommonGraySwitch.ACCESS_RECORD_SYNC_EVENT, "test_channel", "test_md5"))
                .thenReturn(true);
        when(accessRepository.findByChannelAndRequestSerialWithoutNull("test_channel", "test_serial"))
                .thenReturn(testAccessRecord);
        doThrow(new RuntimeException("Test exception")).when(eventProducer)
                .send(anyString(), anyLong(), anyString(), anyMap());

        // When
        assertDoesNotThrow(() -> accessRecordPushService.pushAccessRecord(testAccessBo));

        // Then
        // 异常被catch，不会传播
    }

    @Test
    public void testMarkPushed() {
        // Given
        testAccessRecord.setAccessInfo("{\"uid\":\"test_uid\"}");

        // When
        accessRecordPushService.markPushed(testAccessRecord);

        // Then
        assertTrue(testAccessRecord.getAccessInfo().contains("if_record_pushed_flag"));
        assertTrue(testAccessRecord.getAccessInfo().contains("\"1\""));
        verify(accessRepository).update(testAccessRecord);
    }

    @Test
    public void testMarkPushed_EmptyExtInfo() {
        // Given
        testAccessRecord.setAccessInfo("");

        // When
        accessRecordPushService.markPushed(testAccessRecord);

        // Then
        assertTrue(testAccessRecord.getAccessInfo().contains("if_record_pushed_flag"));
        assertTrue(testAccessRecord.getAccessInfo().contains("\"1\""));
        verify(accessRepository).update(testAccessRecord);
    }

    @Test
    public void testMarkPushed_NullExtInfo() {
        // Given
        testAccessRecord.setAccessInfo(null);

        // When
        accessRecordPushService.markPushed(testAccessRecord);

        // Then
        assertTrue(testAccessRecord.getAccessInfo().contains("if_record_pushed_flag"));
        assertTrue(testAccessRecord.getAccessInfo().contains("\"1\""));
        verify(accessRepository).update(testAccessRecord);
    }

    @Test
    public void testBuildMessage() {
        // Given
        String uid = "test_uid";
        LocalDateTime createdAt = LocalDateTime.now();
        testAccessRecord.setCreatedAt(createdAt);

        // When
        Map<String, Object> result = accessRecordPushService.buildMessage(testAccessRecord, uid);

        // Then
        assertEquals("test_channel", result.get("channel"));
        assertEquals("test_md5", result.get("idNoMd5"));
        assertEquals("test_uid", result.get("uid"));
        assertEquals("test_mobile_md5", result.get("mobileMd5"));
        assertEquals(createdAt.atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli(), result.get("createdAt"));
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
