package cn.caijiajia.channelcoreapi.service.repay;

import cn.caijiajia.channelcoreapi.config.RepayConfig;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.creditcore.ChannelGwStatus;
import cn.caijiajia.channelcoreapi.domain.channelgw.BaseChannelGwResult;
import cn.caijiajia.channelcoreapi.domain.repay.RepayExtendInfo;
import cn.caijiajia.channelcoreapi.domain.repay.RepayPlanNoticeBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayRecordBO;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.service.lend.LendRecordService;
import cn.caijiajia.channelcoreapi.service.repay.personalized.XYKJRepayNoticeServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 拍拍贷还款通知测试
 *
 * @author liuchenglong
 * @date 2025-07-14 16:07
 */
@ExtendWith(MockitoExtension.class)
class XYKJRepayNoticeServiceTest {

    @InjectMocks
    private XYKJRepayNoticeServiceImpl xykjNoticeService;

    @Mock
    private RepayNoticeService repayNoticeService;

    @Mock
    private RepayPlanService repayPlanService;

    @Mock
    private LendRecordService lendRecordService;

    @Mock
    private RepaySubmitService repaySubmitService;

    private RepayRecordBO repayRecord;
    private RepayConfig repayConfig;

    @BeforeEach
    void setUp() {
        repayRecord = new RepayRecordBO();
        repayRecord.setRepaySerial("RS123456");
        repayRecord.setChannel("CHANNEL1");
        repayRecord.setChannelLoanId("LOAN123");
        repayRecord.setId(1L);

        repayConfig = new RepayConfig();
        repayConfig.setRepayPlanNotify("NOTIFY_URL");
    }

    @Test
    void testAllNoticesAlreadySuccess() {
        // Arrange
        RepayExtendInfo extendInfo = new RepayExtendInfo();
        extendInfo.setRepayResultNoticeApplySuccess(Indicator.Y);
        extendInfo.setRepayResultNoticeSuccess(Indicator.Y);
        extendInfo.setRepayPlanNoticeSuccess(Indicator.Y);
        repayRecord.setRepayInfo(extendInfo);

        doNothing().when(repaySubmitService).repayUpdate((RepayRecordBO) any());
        // Act
        boolean result = xykjNoticeService.repayNotice(repayRecord, repayConfig);

        // Assert
        assertTrue(result);
        verifyNoInteractions(repayNoticeService, repayPlanService);
    }

    @Test
    void testApplyRepayResultNoticeFirstTimeSuccess() {
        // Arrange
        RepayExtendInfo extendInfo = new RepayExtendInfo();
        extendInfo.setRepayResultNoticeApplySuccess(Indicator.N);
        repayRecord.setRepayInfo(extendInfo);

        when(repayNoticeService.repayResultNotify(repayRecord, repayConfig)).thenReturn(true);

        // Act
        boolean result = xykjNoticeService.repayNotice(repayRecord, repayConfig);

        // Assert
        assertFalse(result);
        verify(repaySubmitService).updateRepayNotifySerial(anyLong(), anyString());
        verify(repayNoticeService, times(2)).repayResultNotify(repayRecord, repayConfig);
        verify(repaySubmitService).repayUpdate(repayRecord);
        assertEquals(Indicator.Y, repayRecord.getRepayInfo().getRepayResultNoticeApplySuccess());
    }

    @Test
    void testApplySuccessButQueryFailed() {
        // Arrange
        RepayExtendInfo extendInfo = new RepayExtendInfo();
        extendInfo.setRepayResultNoticeApplySuccess(Indicator.Y);
        extendInfo.setRepayResultNoticeSuccess(Indicator.N);
        extendInfo.setRepayResultNoticeStatus(ChannelGwStatus.FAIL);
        repayRecord.setRepayInfo(extendInfo);

        when(repayNoticeService.repayResultNotify(repayRecord, repayConfig)).thenReturn(false);

        // Act
        boolean result = xykjNoticeService.repayNotice(repayRecord, repayConfig);

        // Assert
        assertFalse(result);
        verify(repayNoticeService, times(1)).repayResultNotify(repayRecord, repayConfig);
        verify(repaySubmitService).repayUpdate(repayRecord);
        assertEquals(Indicator.N, repayRecord.getRepayInfo().getRepayResultNoticeApplySuccess());
    }

    @Test
    void testApplyAndQuerySuccessThenPlanNoticeSuccess() {
        // Arrange
        RepayExtendInfo extendInfo = new RepayExtendInfo();
        extendInfo.setRepayResultNoticeApplySuccess(Indicator.Y);
        extendInfo.setRepayResultNoticeSuccess(Indicator.N);
        repayRecord.setRepayInfo(extendInfo);
        BaseChannelGwResult baseChannelGwResult = new BaseChannelGwResult();
        baseChannelGwResult.setStatus(ChannelGwStatus.SUCCESS);
        when(repayNoticeService.repayResultNotify(repayRecord, repayConfig)).thenReturn(true);
        when(repayPlanService.repayPlanNotice(anyString(), any(RepayPlanNoticeBO.class))).thenReturn(baseChannelGwResult);
        when(lendRecordService.queryByChannelLoanIdAndChannel(anyString(), anyString())).thenReturn(new LendRecord());
        // Act
        boolean result = xykjNoticeService.repayNotice(repayRecord, repayConfig);

        // Assert
        assertTrue(result);
        verify(repayNoticeService, times(1)).repayResultNotify(repayRecord, repayConfig);
        verify(repayPlanService).repayPlanNotice(anyString(), any(RepayPlanNoticeBO.class));
        verify(repaySubmitService, times(1)).repayUpdate(repayRecord);
        assertEquals(Indicator.Y, repayRecord.getRepayInfo().getRepayResultNoticeSuccess());
        assertEquals(Indicator.Y, repayRecord.getRepayInfo().getRepayPlanNoticeSuccess());
    }

    @Test
    void testPlanNoticeConfigEmpty() {
        // Arrange
        RepayExtendInfo extendInfo = new RepayExtendInfo();
        extendInfo.setRepayResultNoticeApplySuccess(Indicator.Y);
        extendInfo.setRepayResultNoticeSuccess(Indicator.Y);
        repayRecord.setRepayInfo(extendInfo);

        repayConfig.setRepayPlanNotify(null);

        // Act
        boolean result = xykjNoticeService.repayNotice(repayRecord, repayConfig);

        // Assert
        assertTrue(result);
        verify(repaySubmitService).repayUpdate(repayRecord);
        assertEquals(Indicator.Y, repayRecord.getRepayInfo().getRepayPlanNoticeSuccess());
    }

    @Test
    void testPlanNoticeFailed() {
        // Arrange
        RepayExtendInfo extendInfo = new RepayExtendInfo();
        extendInfo.setRepayResultNoticeApplySuccess(Indicator.Y);
        extendInfo.setRepayResultNoticeSuccess(Indicator.Y);
        repayRecord.setRepayInfo(extendInfo);

        when(repayPlanService.repayPlanNotice(anyString(), any(RepayPlanNoticeBO.class))).thenReturn(null);

        // Act
        boolean result = xykjNoticeService.repayNotice(repayRecord, repayConfig);

        // Assert
        assertFalse(result);
        verify(repayPlanService).repayPlanNotice(anyString(), any(RepayPlanNoticeBO.class));
        verify(repaySubmitService, times(1)).repayUpdate(repayRecord);
        assertEquals(Indicator.N, repayRecord.getRepayInfo().getRepayPlanNoticeSuccess());
    }
}
