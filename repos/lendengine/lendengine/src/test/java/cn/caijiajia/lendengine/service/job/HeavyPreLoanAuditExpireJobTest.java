package cn.caijiajia.lendengine.service.job;

import cn.caijiajia.lendengine.common.preloan.*;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.lendengine.domain.PendingLendRequest;
import cn.caijiajia.lendengine.producer.LendengineProducer;
import cn.caijiajia.lendengine.service.prelend.PendingLendRequestService;
import cn.caijiajia.schedulerplus.client.JobResult;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HeavyPreLoanAuditExpireJobTest {

    @Mock
    private LendengineProducer mockLendengineProducer;
    @Mock
    private Configs mockConfigs;
    @Mock
    private PendingLendRequestService mockPendingLendRequestService;

    @InjectMocks
    private HeavyPreLoanAuditExpireJob heavyPreLoanAuditExpireJobUnderTest;

    @Test
    void testExecute() {
        // Setup
        // Configure Configs.getPreLendExpireConfig(...).
        final PreLendExpireConfigBo preLendExpireConfigBo = PreLendExpireConfigBo.builder()
                .preLoanExpireDay(1)
                .preLoanCreatedAtIntervalHour(0)
                .build();
        when(mockConfigs.getPreLendExpireConfig()).thenReturn(preLendExpireConfigBo);

        // Configure PendingLendRequestService.queryExpirePreLoanInfo(...).
        final PendingLendRequest pendingLendRequest = new PendingLendRequest();
        pendingLendRequest.setId(0);
        pendingLendRequest.setLendToken("lendToken");
        pendingLendRequest.setUid("uid");
        pendingLendRequest.setRequestedPrincipal(0);
        pendingLendRequest.setActualPrincipal(0);
        final List<PendingLendRequest> pendingLendRequests = Arrays.asList(pendingLendRequest);
        when(mockPendingLendRequestService.queryExpirePreLoanInfo(
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(),
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), LendTypeCode.PRELOAN))
                .thenReturn(pendingLendRequests);

        when(mockPendingLendRequestService.updatePreLoan(any(PendingLendRequest.class), eq(PreLoanStatus.LEND_FAILED),
                eq(PreLoanFailReason.FAILED_BY_EXPIRE))).thenReturn(0);

        // Run the test
        final JobResult result = heavyPreLoanAuditExpireJobUnderTest.execute("s");

        // Verify the results
        verify(mockLendengineProducer).sendPreLoanProcessMsg(LendOperationRecordBo.builder()
                .loanLifeToken("lendToken")
                .reasonCode("reasonCode")
                .reasonDesc("reasonDesc")
                .build());
        verify(mockLendengineProducer).sendHeavyPreLoanMsg("uid", PreLoanMsgTypeEnum.PRE_LOAN_AUDIT_FAILED);
    }

    @Test
    void testExecute_PendingLendRequestServiceQueryExpirePreLoanInfoReturnsNoItems() {
        // Setup
        // Configure Configs.getPreLendExpireConfig(...).
        final PreLendExpireConfigBo preLendExpireConfigBo = PreLendExpireConfigBo.builder()
                .preLoanExpireDay(1)
                .preLoanCreatedAtIntervalHour(0)
                .build();
        when(mockConfigs.getPreLendExpireConfig()).thenReturn(preLendExpireConfigBo);

        when(mockPendingLendRequestService.queryExpirePreLoanInfo(
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(),
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), LendTypeCode.PRELOAN))
                .thenReturn(Collections.emptyList());

        // Run the test
        final JobResult result = heavyPreLoanAuditExpireJobUnderTest.execute("s");

        // Verify the results
    }

    @Test
    void testGetExpirePreLoanInfos() {
        // Setup
        // Configure Configs.getPreLendExpireConfig(...).
        final PreLendExpireConfigBo preLendExpireConfigBo = PreLendExpireConfigBo.builder()
                .preLoanExpireDay(1)
                .preLoanCreatedAtIntervalHour(0)
                .build();
        when(mockConfigs.getPreLendExpireConfig()).thenReturn(preLendExpireConfigBo);

        // Configure PendingLendRequestService.queryExpirePreLoanInfo(...).
        final PendingLendRequest pendingLendRequest = new PendingLendRequest();
        pendingLendRequest.setId(0);
        pendingLendRequest.setLendToken("lendToken");
        pendingLendRequest.setUid("uid");
        pendingLendRequest.setRequestedPrincipal(0);
        pendingLendRequest.setActualPrincipal(0);
        final List<PendingLendRequest> pendingLendRequests = Arrays.asList(pendingLendRequest);
        when(mockPendingLendRequestService.queryExpirePreLoanInfo(
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(),
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), LendTypeCode.PRELOAN))
                .thenReturn(pendingLendRequests);

        // Run the test
        final List<PendingLendRequest> result = heavyPreLoanAuditExpireJobUnderTest.getExpirePreLoanInfos();

        // Verify the results
    }

    @Test
    void testGetExpirePreLoanInfos_PendingLendRequestServiceReturnsNoItems() {
        // Setup
        // Configure Configs.getPreLendExpireConfig(...).
        final PreLendExpireConfigBo preLendExpireConfigBo = PreLendExpireConfigBo.builder()
                .preLoanExpireDay(1)
                .preLoanCreatedAtIntervalHour(0)
                .build();
        when(mockConfigs.getPreLendExpireConfig()).thenReturn(preLendExpireConfigBo);

        when(mockPendingLendRequestService.queryExpirePreLoanInfo(
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(),
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), LendTypeCode.PRELOAN))
                .thenReturn(Collections.emptyList());

        // Run the test
        final List<PendingLendRequest> result = heavyPreLoanAuditExpireJobUnderTest.getExpirePreLoanInfos();

        // Verify the results
        assertThat(result).isEqualTo(Collections.emptyList());
    }
}
