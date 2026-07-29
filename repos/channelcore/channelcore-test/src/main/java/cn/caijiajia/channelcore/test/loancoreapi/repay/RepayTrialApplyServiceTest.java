package cn.caijiajia.channelcore.test.loancoreapi.repay;

import cn.caijiajia.channelcoreapi.config.RepayConfig;
import cn.caijiajia.channelcoreapi.constants.loan.OrderStatus;
import cn.caijiajia.channelcoreapi.domain.loan.StageOrderBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayCheckResultBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayTrialApplyBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayTrialOrderBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayTrialRecordBO;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.integration.loan.ILoanDelegator;
import cn.caijiajia.channelcoreapi.integration.loan.impl.HbLoanDelegator;
import cn.caijiajia.channelcoreapi.integration.repay.IRepayEngineDelegator;
import cn.caijiajia.channelcoreapi.integration.repay.impl.HbRepayEngineDelegator;
import cn.caijiajia.channelcoreapi.repository.RepayTrialRecordRepository;
import cn.caijiajia.channelcoreapi.service.repay.RepayCheckService;
import cn.caijiajia.channelcoreapi.service.repay.RepayTrialApplyService;
import com.google.common.collect.Lists;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RepayTrialApplyServiceTest {

    @Mock
    private RepayCheckService mockRepayCheckService;
    @Mock
    private DelegatorFactory mockDelegatorFactory;
    @Mock
    private RepayTrialRecordRepository mockRepayTrialRecordRepository;

    @InjectMocks
    private RepayTrialApplyService repayTrialApplyServiceUnderTest;

    @Test
    void testCheckRepayTrialIdempotent() {
        // Setup
        // Configure RepayTrialRecordRepository.queryByChannelSerialAndChannel(...).
        final RepayTrialRecordBO repayTrialRecordBO = new RepayTrialRecordBO();
        repayTrialRecordBO.setId(0L);
        repayTrialRecordBO.setChannelRepayTrialSerial("channelRepayTrialSerial");
        repayTrialRecordBO.setChannel("channel");
        repayTrialRecordBO.setCuid("cuid");
        repayTrialRecordBO.setUid("uid");
        repayTrialRecordBO.setChannelLoanId("channelLoanId");
        repayTrialRecordBO.setOrderNo("orderNo");
//        repayTrialRecord.setStages(Arrays.asList(0));
        repayTrialRecordBO.setRepayMode("repayMode");
        when(mockRepayTrialRecordRepository.queryByChannelSerialAndChannel("channelSerial", "channel")).thenReturn(repayTrialRecordBO);

        // Run the test
        final RepayTrialRecordBO result = repayTrialApplyServiceUnderTest.checkRepayTrialIdempotent("channel", "channelRepaySerial");

        // Verify the results
    }

    @Test
    void testRepayTrial() {
        // Setup
        final RepayTrialApplyBO repayTrialApplyBo = new RepayTrialApplyBO();
        repayTrialApplyBo.setChannelRepayTrialSerial("channelRepayTrialSerial");
        repayTrialApplyBo.setChannel("channel");
        repayTrialApplyBo.setCuid("cuid");
        repayTrialApplyBo.setChannelLoanId("channelLoanId");
        repayTrialApplyBo.setOrderNo("orderNo");
        repayTrialApplyBo.setStages(Arrays.asList(0));
        repayTrialApplyBo.setUid("uid");
        HbLoanDelegator loanDelegator = new HbLoanDelegator();
        when(mockDelegatorFactory.getDelegator(ILoanDelegator.class)).thenReturn(loanDelegator);
        StageOrderBO stageOrderBO = new StageOrderBO().setOrderNo("orderNo");
        when(loanDelegator.getOrdersInfo(any(), any(), any(), any())).thenReturn(Lists.newArrayList(stageOrderBO));
        // Configure RepayCheckService.repayChanelCheck(...).
        final RepayCheckResultBO repayCheckResultBO = new RepayCheckResultBO();
        repayCheckResultBO.setCheckResult(false);
        repayCheckResultBO.setMsg("message");
        repayCheckResultBO.setOrderNo("orderNo");
        RepayConfig repayConfig = new RepayConfig();
        when(mockRepayCheckService.repayChanelCheck(any(StageOrderBO.class), eq(Arrays.asList(0)), repayConfig)).thenReturn(repayCheckResultBO);

        // Configure RepayCheckService.repayLoanCheck(...).
        final RepayCheckResultBO repayCheckResultBO1 = new RepayCheckResultBO();
        repayCheckResultBO1.setCheckResult(false);
        repayCheckResultBO1.setMsg("message");
        repayCheckResultBO1.setOrderNo("orderNo");
        when(mockRepayCheckService.repayLoanCheck(eq("bizSerial"), any(StageOrderBO.class))).thenReturn(repayCheckResultBO1);

        // Run the test
        final RepayTrialOrderBO result = repayTrialApplyServiceUnderTest.dealTrial(repayTrialApplyBo, new StageOrderBO(), null);

        // Verify the results
        verify(mockRepayTrialRecordRepository).save(any(RepayTrialRecordBO.class));
    }

    @Test
    void testRepayTrialAndSave() {
        // Setup
        final RepayTrialApplyBO repayTrialApplyBo = new RepayTrialApplyBO();
        repayTrialApplyBo.setChannelRepayTrialSerial("channelRepayTrialSerial");
        repayTrialApplyBo.setChannel("channel");
        repayTrialApplyBo.setCuid("cuid");
        repayTrialApplyBo.setChannelLoanId("channelLoanId");
        repayTrialApplyBo.setOrderNo("orderNo");
        repayTrialApplyBo.setStages(Arrays.asList(0));
        repayTrialApplyBo.setUid("uid");

        final StageOrderBO stageOrderBo = new StageOrderBO();
        stageOrderBo.setUid("uid");
        stageOrderBo.setChannelLoanId("channelLoanId");
        stageOrderBo.setOrderNo("orderNo");
        stageOrderBo.setTotalStage(0);
        stageOrderBo.setOrderStatus(OrderStatus.EXCEED);
        stageOrderBo.setChannel("channel");
        stageOrderBo.setProductCd("productCd");
        stageOrderBo.setAssetBank("assetBank");
        stageOrderBo.setAssetId("assetId");
        stageOrderBo.setOverDueDays(0);

        when(mockDelegatorFactory.getDelegator(IRepayEngineDelegator.class)).thenReturn(new HbRepayEngineDelegator());

        // Run the test
        final RepayTrialOrderBO result = repayTrialApplyServiceUnderTest.repayTrial(repayTrialApplyBo, stageOrderBo);

        // Verify the results
        verify(mockRepayTrialRecordRepository).save(any(RepayTrialRecordBO.class));
    }
}
