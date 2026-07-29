package cn.caijiajia.channelcoreapi.service.repay;


import cn.caijiajia.channelcoreapi.config.RepayConfig;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.creditcore.ChannelGwStatus;
import cn.caijiajia.channelcoreapi.constants.loan.OrderStatus;
import cn.caijiajia.channelcoreapi.constants.repay.DeductTagEnum;
import cn.caijiajia.channelcoreapi.constants.repay.RepayStatusEnum;
import cn.caijiajia.channelcoreapi.constants.repay.RepayWayEnum;
import cn.caijiajia.channelcoreapi.domain.channelgw.BaseChannelGwResult;
import cn.caijiajia.channelcoreapi.domain.loan.StageOrderBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayExtendInfo;
import cn.caijiajia.channelcoreapi.domain.repay.RepayQueryResultBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayRecordBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayResultNotifyGwResponse;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.integration.loan.ILoanDelegator;
import cn.caijiajia.channelcoreapi.integration.loan.impl.HbLoanDelegator;
import cn.caijiajia.channelcoreapi.repository.RepayRecordRepository;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.repository.po.RepayRecord;
import cn.caijiajia.channelcoreapi.service.channelgw.ChannelGwService;
import cn.caijiajia.channelcoreapi.service.lend.LendRecordService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

/**
 * 还款通知服务测试类
 *
 * @author liuchenglong
 * @date 2025-06-10 09:41
 */
@ExtendWith(MockitoExtension.class)
class RepayNoticeServiceTest {

    @InjectMocks
    private RepayNoticeService repayNoticeService;

    @Mock
    private RepayResultService repayResultService;

    @Mock
    private LendRecordService lendRecordService;

    @Mock
    private DelegatorFactory delegatorFactory;

    @Mock
    private ChannelGwService channelGwService;

    @Mock
    private RepayRecordRepository repayRecordRepository;

    @Mock
    private HbLoanDelegator hbLoanDelegator;

    @Test
    void testRepayResultNotify_NoNotifyUrl() {
        // Arrange
        RepayRecordBO repayRecordBO = new RepayRecordBO().setChannel("TEST_CHANNEL");
        RepayConfig repayConfig = new RepayConfig();

        // Act
        boolean result = repayNoticeService.repayResultNotify(repayRecordBO, repayConfig);

        // Assert
        assertTrue(result);
    }

    @Test
    void testRepayResultNotify_QueryResultIsNull() {
        // Arrange
        RepayRecordBO repayRecordBO = new RepayRecordBO().setChannel("TEST_CHANNEL");
        RepayConfig repayConfig = new RepayConfig().setRepayResultNotifyUrl("http://test.com");

        when(repayResultService.queryApplyResult(repayRecordBO)).thenReturn(null);

        // Act
        boolean result = repayNoticeService.repayResultNotify(repayRecordBO, repayConfig);

        // Assert
        assertFalse(result);
    }

    @Test
    void testRepayResultNotify_ResultNotFinished() {
        // Arrange
        RepayRecordBO repayRecordBO = new RepayRecordBO().setChannel("TEST_CHANNEL");
        RepayConfig repayConfig = new RepayConfig().setRepayResultNotifyUrl("http://test.com");

        RepayQueryResultBO repayQueryResultBO = new RepayQueryResultBO().setRepayStatus(RepayStatusEnum.PROCESSING);
        when(repayResultService.queryApplyResult(repayRecordBO)).thenReturn(repayQueryResultBO);

        // Act
        boolean result = repayNoticeService.repayResultNotify(repayRecordBO, repayConfig);

        // Assert
        assertFalse(result);
    }


    @Test
    void testRepayResultNotify_SuccessfulSend() {
        // Arrange
        RepayRecordBO repayRecordBO = new RepayRecordBO()
                .setChannel("TEST_CHANNEL")
                .setChannelLoanId("LOAN_001")
                .setRepayInfo(new RepayExtendInfo().setDeductTag(DeductTagEnum.O))
                .setRepaySerial("REPAY_001")
                .setRepayWay(RepayWayEnum.MANUAL_REPAY);

        RepayConfig repayConfig = new RepayConfig()
                .setRepayResultNotifyUrl("http://test.com")
                .setSupportOverdueEarlySettleNotificationOne(Indicator.Y);

        RepayQueryResultBO repayQueryResultBO = new RepayQueryResultBO().setRepayStatus(RepayStatusEnum.SUCCESS);
        when(repayResultService.queryApplyResult(any())).thenReturn(repayQueryResultBO);

        LendRecord lendRecord = mock(LendRecord.class);
        when(lendRecordService.queryByChannelLoanIdAndChannel("LOAN_001", "TEST_CHANNEL")).thenReturn(lendRecord);

        StageOrderBO stageOrderBO = mock(StageOrderBO.class);
        when(stageOrderBO.getOrderStatus()).thenReturn(OrderStatus.LENDING);
        when(stageOrderBO.getStagePlanBos()).thenReturn(Collections.emptyList());
        when(delegatorFactory.getDelegator(ILoanDelegator.class)).thenReturn(hbLoanDelegator);
        when(hbLoanDelegator.getOrdersInfo(any(), any(), any(), anyBoolean()))
                .thenReturn(Collections.singletonList(stageOrderBO));

        RepayRecord repayRecord = mock(RepayRecord.class);
        when(repayRecord.getRepayInfo()).thenReturn("{}");
        when(repayRecordRepository.queryByChannelLoanIdAndChannel("TEST_CHANNEL", "LOAN_001")).thenReturn(Collections.singletonList(repayRecord));

        RepayQueryResultBO remainSettlePartResultBO = new RepayQueryResultBO()
                .setRepayStatus(RepayStatusEnum.SUCCESS).setRepayDetailList(new ArrayList<>());
        when(repayResultService.queryApplyResult(any())).thenReturn(remainSettlePartResultBO);

        RepayResultNotifyGwResponse baseChannelGwResult = new RepayResultNotifyGwResponse();
        baseChannelGwResult.setStatus(ChannelGwStatus.SUCCESS);
        when(channelGwService.sendMsg(anyString(), anyString(), any(), any())).thenReturn(baseChannelGwResult);

        // Act
        boolean result = repayNoticeService.repayResultNotify(repayRecordBO, repayConfig);

        // Assert
        assertTrue(result);
    }
}