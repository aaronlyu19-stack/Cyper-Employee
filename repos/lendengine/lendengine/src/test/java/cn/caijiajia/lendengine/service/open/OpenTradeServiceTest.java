package cn.caijiajia.lendengine.service.open;

import cn.caijiajia.lendengine.common.preloan.PreLoanInfoResp;
import cn.caijiajia.lendengine.domain.PendingLendRequest;
import cn.caijiajia.lendengine.service.prelend.PendingLendRequestService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OpenTradeServiceTest {

    @Mock
    private PendingLendRequestService mockPendingLendRequestService;
    @Mock
    private ModelMapper mockModelMapper;

    @InjectMocks
    private OpenTradeService openTradeServiceUnderTest;

    @Test
    void testQueryPreLoanInfo() {
        // Setup
        final PreLoanInfoResp expectedResult = PreLoanInfoResp.builder()
                .preLoanInfoList(Arrays.asList(PreLoanInfoResp.PreLoanInfo.builder().build()))
                .build();

        // Configure PendingLendRequestService.getPreLoanRequestListByUid(...).
        final PendingLendRequest pendingLendRequest = new PendingLendRequest();
        pendingLendRequest.setId(0);
        pendingLendRequest.setLendToken("lendToken");
        pendingLendRequest.setUid("uid");
        pendingLendRequest.setRequestedPrincipal(0);
        pendingLendRequest.setActualPrincipal(0);
        final List<PendingLendRequest> pendingLendRequests = Arrays.asList(pendingLendRequest);
        when(mockPendingLendRequestService.getPreLoanRequestListByUid("uid")).thenReturn(pendingLendRequests);

        when(mockModelMapper.map(any(Object.class), eq(PreLoanInfoResp.PreLoanInfo.class)))
                .thenReturn(PreLoanInfoResp.PreLoanInfo.builder().build());

        // Run the test
        final PreLoanInfoResp result = openTradeServiceUnderTest.queryPreLoanInfo("uid");

        // Verify the results
        assertThat(result).isEqualTo(expectedResult);
    }

    @Test
    void testQueryPreLoanInfo_PendingLendRequestServiceReturnsNoItems() {
        // Setup
        final PreLoanInfoResp expectedResult = PreLoanInfoResp.builder()
                .preLoanInfoList(Arrays.asList(PreLoanInfoResp.PreLoanInfo.builder().build()))
                .build();
        when(mockPendingLendRequestService.getPreLoanRequestListByUid("uid")).thenReturn(Collections.emptyList());

        // Run the test
        final PreLoanInfoResp result = openTradeServiceUnderTest.queryPreLoanInfo("uid");

        // Verify the results
        assertThat(result).isEqualTo(expectedResult);
    }
}
