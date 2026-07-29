package cn.caijiajia.channelcoreapi.service.repay;

import cn.caijiajia.channelcoreapi.api.handler.bean.repay.RepaySubmitReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.repay.RepaySubmitResp;
import cn.caijiajia.channelcoreapi.constants.repay.RepayStatusEnum;
import cn.caijiajia.channelcoreapi.domain.repay.RepayRecordBO;
import cn.caijiajia.channelcoreapi.repository.RepayRecordRepository;
import cn.caijiajia.channelcoreapi.repository.po.RepayRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static cn.caijiajia.channelcoreapi.constants.ResponseEnum.BIND_CARD_SMS_CHECK_ERROR;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * @author liuchenglong
 * @date 2025-06-06 13:44
 */
@ExtendWith(MockitoExtension.class)
class RepaySubmitServiceTest {
    @InjectMocks
    private RepaySubmitService repaySubmitService;

    @Mock
    private RepayRecordRepository repayRecordRepository;

    private RepayRecord sampleRepayRecord;

    @BeforeEach
    void setUp() {
        // 初始化一个示例 RepayRecord 对象
        sampleRepayRecord = new RepayRecord()
                .setChannel("TEST_CHANNEL")
                .setRepayNotifySerial("NOTIFY_123")
                .setRepayAmount(1000)
                .setCreatedAt(LocalDateTime.now())
                .setRepayStatus(cn.caijiajia.channelcoreapi.constants.repay.RepayStatusEnum.INIT);
    }

    /**
     * 当数据库中存在匹配记录时，应返回对应的 RepayRecordBO
     */
    @Test
    void testQueryByRepayNotifySerial_RecordExists() {
        // Arrange
        String channel = "TEST_CHANNEL";
        String repayNotifySerial = "NOTIFY_123";

        when(repayRecordRepository.queryByRepayNotifySerialAndChannel(channel, repayNotifySerial))
                .thenReturn(sampleRepayRecord);

        // Act
        RepayRecordBO result = repaySubmitService.queryByRepayNotifySerial(channel, repayNotifySerial);

        // Assert
        assertNotNull(result);
        assertEquals(sampleRepayRecord.getChannel(), result.getChannel());
        assertEquals(sampleRepayRecord.getRepayNotifySerial(), result.getRepayNotifySerial());
        assertEquals(sampleRepayRecord.getRepayAmount(), result.getRepayAmount());
        assertEquals(sampleRepayRecord.getRepayStatus(), result.getRepayStatus());
    }

    /**
     * 当数据库中不存在匹配记录时，应返回 null
     */
    @Test
    void testQueryByRepayNotifySerial_RecordNotExists() {
        // Arrange
        String channel = "UNKNOWN_CHANNEL";
        String repayNotifySerial = "NOT_EXISTS_SERIAL";

        when(repayRecordRepository.queryByRepayNotifySerialAndChannel(channel, repayNotifySerial))
                .thenReturn(null);

        // Act
        RepayRecordBO result = repaySubmitService.queryByRepayNotifySerial(channel, repayNotifySerial);

        // Assert
        assertNull(result);
    }

    @Test
    void testRepayVerifyCodeRetryWhenRepayIsFinish() {
        RepaySubmitResp repaySubmitResp = invokeRepayVerifyCodeRetryByRepayStatus(RepayStatusEnum.SUCCESS);
        assertNotNull(repaySubmitResp);
        assertEquals(repaySubmitResp.getRepayStatus(), RepayStatusEnum.SUCCESS.getRepayStatus());
        assertEquals(repaySubmitResp.getCode(), BIND_CARD_SMS_CHECK_ERROR.getCode());

        repaySubmitResp = invokeRepayVerifyCodeRetryByRepayStatus(RepayStatusEnum.FAILED);
        assertNotNull(repaySubmitResp);
        assertEquals(repaySubmitResp.getRepayStatus(), RepayStatusEnum.FAILED.getRepayStatus());
        assertEquals(repaySubmitResp.getCode(), BIND_CARD_SMS_CHECK_ERROR.getCode());

        repaySubmitResp = invokeRepayVerifyCodeRetryByRepayStatus(RepayStatusEnum.SUBMIT_FAILED);
        assertNotNull(repaySubmitResp);
        assertEquals(repaySubmitResp.getRepayStatus(), RepayStatusEnum.SUBMIT_FAILED.getRepayStatus());
        assertEquals(repaySubmitResp.getCode(), BIND_CARD_SMS_CHECK_ERROR.getCode());

        repaySubmitResp = invokeRepayVerifyCodeRetryByRepayStatus(RepayStatusEnum.PART_SUCCESS);
        assertNotNull(repaySubmitResp);
        assertEquals(repaySubmitResp.getRepayStatus(), RepayStatusEnum.PART_SUCCESS.getRepayStatus());
        assertEquals(repaySubmitResp.getCode(), BIND_CARD_SMS_CHECK_ERROR.getCode());
    }

    private RepaySubmitResp invokeRepayVerifyCodeRetryByRepayStatus(RepayStatusEnum repayStatus) {
        RepayRecordBO repayRecordBO = new RepayRecordBO()
                .setRepayStatus(repayStatus);
        RepaySubmitReq repaySubmitReq = new RepaySubmitReq()
                .setChannelRepaySerial("channelRepaySerial");
        return repaySubmitService.repayVerifyCodeRetry(repayRecordBO, repaySubmitReq);
    }

    /**
     * 正常输入 - ID和repayNotifySerial均有效
     * 预期：调用底层DAO的updateRepayNotifySerial方法一次
     */
    @Test
    void testUpdateRepayNotifySerial_ValidInput() {
        // Arrange
        Long id = 1L;
        String repayNotifySerial = "NOTIFY_001";

        doNothing().when(repayRecordRepository).updateRepayNotifySerial(id, repayNotifySerial);

        // Act
        repaySubmitService.updateRepayNotifySerial(id, repayNotifySerial);

        // Assert
        verify(repayRecordRepository, times(1)).updateRepayNotifySerial(id, repayNotifySerial);
    }

    /**
     * ID为null的情况
     * 预期：仍然调用底层方法，由DAO决定如何处理null值
     */
    @Test
    void testUpdateRepayNotifySerial_IdIsNull() {
        // Arrange
        String repayNotifySerial = "NOTIFY_002";

        doNothing().when(repayRecordRepository).updateRepayNotifySerial(eq(null), anyString());

        // Act
        repaySubmitService.updateRepayNotifySerial(null, repayNotifySerial);

        // Assert
        verify(repayRecordRepository, times(1)).updateRepayNotifySerial(eq(null), anyString());
    }

    /**
     * repayNotifySerial为null的情况
     * 预期：仍然调用底层方法，由DAO决定如何处理null值
     */
    @Test
    void testUpdateRepayNotifySerial_RepayNotifySerialIsNull() {
        // Arrange
        Long id = 2L;

        doNothing().when(repayRecordRepository).updateRepayNotifySerial(anyLong(), eq(null));

        // Act
        repaySubmitService.updateRepayNotifySerial(id, null);

        // Assert
        verify(repayRecordRepository, times(1)).updateRepayNotifySerial(anyLong(), eq(null));
    }
}
