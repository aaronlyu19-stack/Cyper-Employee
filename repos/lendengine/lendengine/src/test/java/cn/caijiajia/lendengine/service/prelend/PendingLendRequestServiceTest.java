package cn.caijiajia.lendengine.service.prelend;

import cn.caijiajia.lendengine.common.preloan.PendingLendRequestBo;
import cn.caijiajia.lendengine.common.resp.LendConfirmResp;
import cn.caijiajia.lendengine.domain.PendingLendRequest;
import cn.caijiajia.lendengine.domain.PendingLendRequestExample;
import cn.caijiajia.lendengine.ldmapper.PendingLendRequestMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PendingLendRequestServiceTest {

    @Mock
    private PendingLendRequestMapper mockPendingLendRequestMapper;

    @InjectMocks
    private PendingLendRequestService pendingLendRequestServiceUnderTest;

    @Test
    void testGetPreLoanRequestListByUid() {
        // Setup
        // Configure PendingLendRequestMapper.selectByExample(...).
        final PendingLendRequest pendingLendRequest = new PendingLendRequest();
        pendingLendRequest.setId(0);
        pendingLendRequest.setActualPrincipal(0);
        pendingLendRequest.setBusinessType("businessType");
        pendingLendRequest.setAssetBank("bank");
        pendingLendRequest.setAssetId("assetId");
        pendingLendRequest.setOrderNo("orderNo");
        pendingLendRequest.setUserStatus("userStatus");
        pendingLendRequest.setStatus("status");
        pendingLendRequest.setFailReason("failReason");
        final List<PendingLendRequest> pendingLendRequests = Arrays.asList(pendingLendRequest);
        when(mockPendingLendRequestMapper.selectByExample(any(PendingLendRequestExample.class)))
                .thenReturn(pendingLendRequests);

        // Run the test
        final List<PendingLendRequest> result = pendingLendRequestServiceUnderTest.getPreLoanRequestListByUid("uid");

        // Verify the results
    }

    @Test
    void testGetPreLoanRequestListByUid_PendingLendRequestMapperReturnsNoItems() {
        // Setup
        when(mockPendingLendRequestMapper.selectByExample(any(PendingLendRequestExample.class)))
                .thenReturn(Collections.emptyList());

        // Run the test
        final List<PendingLendRequest> result = pendingLendRequestServiceUnderTest.getPreLoanRequestListByUid("uid");

        // Verify the results
        assertThat(result).isEqualTo(Collections.emptyList());
    }

    @Test
    void testSavePendingLendRequest() {
        // Setup
        final PendingLendRequest pendingLendRequest = new PendingLendRequest();
        pendingLendRequest.setId(0);
        pendingLendRequest.setActualPrincipal(0);
        pendingLendRequest.setBusinessType("businessType");
        pendingLendRequest.setAssetBank("bank");
        pendingLendRequest.setAssetId("assetId");
        pendingLendRequest.setOrderNo("orderNo");
        pendingLendRequest.setUserStatus("userStatus");
        pendingLendRequest.setStatus("status");
        pendingLendRequest.setFailReason("failReason");

        // Run the test
        pendingLendRequestServiceUnderTest.savePendingLendRequest(pendingLendRequest);

        // Verify the results
        verify(mockPendingLendRequestMapper).insertSelective(any(PendingLendRequest.class));
    }

    @Test
    void testQueryInitPreLoanInfo() {
        // Setup
        // Configure PendingLendRequestMapper.selectByExample(...).
        final PendingLendRequest pendingLendRequest = new PendingLendRequest();
        pendingLendRequest.setId(0);
        pendingLendRequest.setActualPrincipal(0);
        pendingLendRequest.setBusinessType("businessType");
        pendingLendRequest.setAssetBank("bank");
        pendingLendRequest.setAssetId("assetId");
        pendingLendRequest.setOrderNo("orderNo");
        pendingLendRequest.setUserStatus("userStatus");
        pendingLendRequest.setStatus("status");
        pendingLendRequest.setFailReason("failReason");
        final List<PendingLendRequest> pendingLendRequests = Arrays.asList(pendingLendRequest);
        when(mockPendingLendRequestMapper.selectByExample(any(PendingLendRequestExample.class)))
                .thenReturn(pendingLendRequests);

        // Run the test
        final PendingLendRequest result = pendingLendRequestServiceUnderTest.queryInitPreLoanInfo("uid", "lendType");

        // Verify the results
    }

    @Test
    void testQueryInitPreLoanInfo_PendingLendRequestMapperReturnsNoItems() {
        // Setup
        when(mockPendingLendRequestMapper.selectByExample(any(PendingLendRequestExample.class)))
                .thenReturn(Collections.emptyList());

        // Run the test
        final PendingLendRequest result = pendingLendRequestServiceUnderTest.queryInitPreLoanInfo("uid", "lendType");

        // Verify the results
        assertThat(result).isNull();
    }

    @Test
    void testUpdateByPrimaryKeySelective() {
        // Setup
        final PendingLendRequest update = new PendingLendRequest();
        update.setId(0);
        update.setActualPrincipal(0);
        update.setBusinessType("businessType");
        update.setAssetBank("bank");
        update.setAssetId("assetId");
        update.setOrderNo("orderNo");
        update.setUserStatus("userStatus");
        update.setStatus("status");
        update.setFailReason("failReason");

        // Run the test
        pendingLendRequestServiceUnderTest.updateByPrimaryKeySelective(update);

        // Verify the results
        verify(mockPendingLendRequestMapper).updateByPrimaryKeySelective(any(PendingLendRequest.class));
    }

    @Test
    void testFinishPreLoanStatusAndUserStatus() {
        // Setup
        // Run the test
        pendingLendRequestServiceUnderTest.finishPreLoanStatusAndUserStatus(0, "status", "userStatus", "failReason");

        // Verify the results
        verify(mockPendingLendRequestMapper).updateByPrimaryKeySelective(any(PendingLendRequest.class));
    }

    @Test
    void testUpdatePreLoanProcessingAndAsset() {
        // Setup
        // Run the test
        pendingLendRequestServiceUnderTest.updatePreLoanProcessingAndAsset(0, "bank", "assetId");

        // Verify the results
        verify(mockPendingLendRequestMapper).updateByPrimaryKeySelective(any(PendingLendRequest.class));
    }

    @Test
    void testPreLoanIsNotInit() {
        // Setup
        when(mockPendingLendRequestMapper.countByExample(any(PendingLendRequestExample.class))).thenReturn(0L);

        // Run the test
        final boolean result = pendingLendRequestServiceUnderTest.preLoanIsNotInit("uid", "lendType");

        // Verify the results
        assertThat(result).isFalse();
    }

    @Test
    void testUpdatePreLoanProcessingAndConfirm() {
        // Setup
        final PendingLendRequestBo pendingLendRequest = PendingLendRequestBo.builder()
                .id(0)
                .actualPrincipal(0)
                .businessType("businessType")
                .build();
        final LendConfirmResp lendConfirmResp = LendConfirmResp.builder()
                .assetBank("bank")
                .assetProductId("assetId")
                .orderNo("orderNo")
                .build();

        // Run the test
        pendingLendRequestServiceUnderTest.updatePreLoanProcessingAndConfirm(pendingLendRequest, lendConfirmResp);

        // Verify the results
        verify(mockPendingLendRequestMapper).updateByPrimaryKeySelective(any(PendingLendRequest.class));
    }
}
