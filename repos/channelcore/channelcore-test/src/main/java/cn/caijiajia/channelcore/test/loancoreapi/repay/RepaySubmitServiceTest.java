package cn.caijiajia.channelcore.test.loancoreapi.repay;

import cn.caijiajia.channelcoreapi.api.handler.bean.repay.RepaySubmitResp;
import cn.caijiajia.channelcoreapi.constants.repay.RepayStatusEnum;
import cn.caijiajia.channelcoreapi.constants.repay.RepayWayEnum;
import cn.caijiajia.channelcoreapi.domain.repay.RepayRecordBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepaySubmitBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayTrialOrderBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayTrialPlanBO;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.integration.customercenter.ICustomerCenterDelegator;
import cn.caijiajia.channelcoreapi.repository.RepayRecordRepository;
import cn.caijiajia.channelcoreapi.repository.po.RepayRecord;
import cn.caijiajia.channelcoreapi.service.repay.RepaySubmitService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RepaySubmitServiceTest {

    @Mock
    private RepayRecordRepository mockRepayRecordRepository;
    @Mock
    private DelegatorFactory mockDelegatorFactory;

    @InjectMocks
    private RepaySubmitService repaySubmitServiceUnderTest;

    @Test
    void testCheckRepaySubmitIdempotent() {
        // Setup
        // Configure RepayRecordRepository.queryByChannelSerialAndChannel(...).
        final RepayRecordBO repayRecordBO = new RepayRecordBO();
        repayRecordBO.setId(0L);
        repayRecordBO.setChannelRepaySerial("channelRepaySerial");
        repayRecordBO.setRepaySerial("repaySerial");
        repayRecordBO.setChannel("channel");
        repayRecordBO.setCuid("cuid");
        repayRecordBO.setUid("uid");
        repayRecordBO.setChannelLoanId("channelLoanId");
        repayRecordBO.setOrderNo("orderNo");
        repayRecordBO.setStages(Arrays.asList(0));
        repayRecordBO.setRepayAmount(0);
//        when(mockRepayRecordRepository.queryByChannelSerialAndChannel("channelSerial", "channel")).thenReturn(repayRecordBO);

        // Run the test
        final RepaySubmitResp result = repaySubmitServiceUnderTest.checkRepaySubmitIdempotent("channel", "channelRepaySerial");

        // Verify the results
    }

    @Test
    void testInitRepayRecord() {
        // Setup
        final RepaySubmitBO repaySubmitBO = new RepaySubmitBO();
        repaySubmitBO.setCuid("cuid");
        repaySubmitBO.setUid("uid");
        repaySubmitBO.setChannel("channel");
        repaySubmitBO.setChannelRepaySerial("channelRepaySerial");
        repaySubmitBO.setRepaySerial("repaySerial");
        repaySubmitBO.setRepayAmount(0);
        repaySubmitBO.setIncomeAmount(0);
        repaySubmitBO.setRepayWay(RepayWayEnum.AUTO_DEDUCT);
        repaySubmitBO.setChannelLoanId("channelLoanId");
        repaySubmitBO.setOrderNo("orderNo");

        // Run the test
        repaySubmitServiceUnderTest.initRepayRecord(repaySubmitBO);

        // Verify the results
        verify(mockRepayRecordRepository).save(any(RepayRecordBO.class));
    }

    @Test
    void testRepaySubmit() {
        // Setup
        final RepaySubmitBO repaySubmitBO = new RepaySubmitBO();
        repaySubmitBO.setCuid("cuid");
        repaySubmitBO.setUid("uid");
        repaySubmitBO.setChannel("channel");
        repaySubmitBO.setChannelRepaySerial("channelRepaySerial");
        repaySubmitBO.setRepaySerial("repaySerial");
        repaySubmitBO.setRepayAmount(0);
        repaySubmitBO.setIncomeAmount(0);
        repaySubmitBO.setRepayWay(RepayWayEnum.AUTO_DEDUCT);
        repaySubmitBO.setChannelLoanId("channelLoanId");
        repaySubmitBO.setOrderNo("orderNo");

        final RepayTrialOrderBO repayTrialOrderBO = new RepayTrialOrderBO();
        repayTrialOrderBO.setOrderNo("orderNo");
        repayTrialOrderBO.setRepayAmount(0);
        repayTrialOrderBO.setRepayPrincipal(0);
        repayTrialOrderBO.setRepayInterest(0);
        repayTrialOrderBO.setRepayGuaranteeFee(0);
        repayTrialOrderBO.setRepayPen(0);
        repayTrialOrderBO.setRepayPreFee(0);
        repayTrialOrderBO.setRepayLateFee(0);
        final RepayTrialPlanBO repayTrialPlanBO = new RepayTrialPlanBO();
        repayTrialPlanBO.setStagePlanNo("stagePlanNo");
        repayTrialPlanBO.setStageNo(0);
        repayTrialPlanBO.setRepayAmount(0);
        repayTrialPlanBO.setRepayPrincipal(0);
        repayTrialPlanBO.setRepayInterest(0);
        repayTrialPlanBO.setRepayGuaranteeFee(0);
        repayTrialPlanBO.setRepayPen(0);
        repayTrialPlanBO.setRepayPreFee(0);
        repayTrialPlanBO.setRepayLateFee(0);
        repayTrialOrderBO.setRepayTrialPlanList(Arrays.asList(repayTrialPlanBO));

        when(mockDelegatorFactory.getDelegator(ICustomerCenterDelegator.class)).thenReturn(null);

        // Run the test
        repaySubmitServiceUnderTest.repayApplySubmit(repaySubmitBO, repayTrialOrderBO);

        // Verify the results
        verify(mockRepayRecordRepository).update(any(RepayRecord.class));
    }

    @Test
    void testQueryRepayRecordByRepaySerial() {
        // Setup
        // Configure RepayRecordRepository.queryByRepaySerial(...).
        final RepayRecordBO repayRecordBO = new RepayRecordBO();
        repayRecordBO.setId(0L);
        repayRecordBO.setChannelRepaySerial("channelRepaySerial");
        repayRecordBO.setRepaySerial("repaySerial");
        repayRecordBO.setChannel("channel");
        repayRecordBO.setCuid("cuid");
        repayRecordBO.setUid("uid");
        repayRecordBO.setChannelLoanId("channelLoanId");
        repayRecordBO.setOrderNo("orderNo");
        repayRecordBO.setStages(Arrays.asList(0));
        repayRecordBO.setRepayAmount(0);
//        when(mockRepayRecordRepository.queryByRepaySerial("repaySerial")).thenReturn(repayRecord);

        // Run the test
//        final RepayRecord result = repaySubmitServiceUnderTest.queryRepayRecordByRepaySerial("repaySerial");

        // Verify the results
    }

    @Test
    void testQueryByChannelRepaySerial() {
        // Setup
        // Configure RepayRecordRepository.queryByChannelSerialAndChannel(...).
        final RepayRecordBO repayRecordBO = new RepayRecordBO();
        repayRecordBO.setId(0L);
        repayRecordBO.setChannelRepaySerial("channelRepaySerial");
        repayRecordBO.setRepaySerial("repaySerial");
        repayRecordBO.setChannel("channel");
        repayRecordBO.setCuid("cuid");
        repayRecordBO.setUid("uid");
        repayRecordBO.setChannelLoanId("channelLoanId");
        repayRecordBO.setOrderNo("orderNo");
        repayRecordBO.setStages(Arrays.asList(0));
        repayRecordBO.setRepayAmount(0);
//        when(mockRepayRecordRepository.queryByChannelSerialAndChannel("channelSerial", "channel")).thenReturn(repayRecordBO);

        // Run the test
        final RepayRecordBO result = repaySubmitServiceUnderTest.queryByChannelRepaySerial("channel", "channelRepaySerail");

        // Verify the results
    }

    @Test
    void testRepayUpdate() {
        // Setup
        final RepayRecordBO repayRecordBO = new RepayRecordBO();
        repayRecordBO.setId(0L);
        repayRecordBO.setChannelRepaySerial("channelRepaySerial");
        repayRecordBO.setRepaySerial("repaySerial");
        repayRecordBO.setChannel("channel");
        repayRecordBO.setCuid("cuid");
        repayRecordBO.setUid("uid");
        repayRecordBO.setChannelLoanId("channelLoanId");
        repayRecordBO.setOrderNo("orderNo");
        repayRecordBO.setStages(Arrays.asList(0));
        repayRecordBO.setRepayAmount(0);

        // Run the test
        repaySubmitServiceUnderTest.repayUpdate(repayRecordBO);

        // Verify the results
        verify(mockRepayRecordRepository).update(any(RepayRecord.class));
    }

    @Test
    void testRepayStatusUpdate() {
        // Setup
        // Run the test
        repaySubmitServiceUnderTest.repayStatusUpdate("channel", "repaySerial", RepayStatusEnum.INIT);

        // Verify the results
        verify(mockRepayRecordRepository).update(any(RepayRecord.class));
    }
}
