package cn.caijiajia.lendengine.service.prelend.process;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.lendengine.common.preloan.PreLoanFailReason;
import cn.caijiajia.lendengine.common.preloan.PreLoanProcessContext;
import cn.caijiajia.lendengine.common.req.LendRouteV3Req;
import cn.caijiajia.lendengine.common.resp.LendRouteV3Resp;
import cn.caijiajia.lendengine.service.lend.v3.LendRouteV3Service;
import cn.caijiajia.lendengine.service.prelend.PendingLendRequestService;
import cn.caijiajia.lendengine.service.prelend.PreLoanManageService;
import cn.caijiajia.riskaccountengine.common.req.GetLimitReq;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class P6LendRouteProcessTest {

    @Mock
    private LendRouteV3Service mockLendRouteV3Service;
    @Mock
    private PreLoanManageService mockPreLoanManageService;
    @Mock
    private CreditAccountFeignClient mockCreditAccountFeignClient;
    @Mock
    private PendingLendRequestService mockPendingLendRequestService;

    @InjectMocks
    private P6LendRouteProcess p6LendRouteProcessUnderTest;

    @Test
    void testGetName() {
        assertThat(p6LendRouteProcessUnderTest.getName()).isEqualTo("result");
    }

    @Test
    void testDealProcess() {
        // Setup
        final ProcessContext<PreLoanProcessContext> context = null;
        final ProcessResult expectedResult = ProcessResult.builder().processExecStatus(BizFlowStatus.INIT).message("message").isSaveProcessInfo(false).build();

        // Configure CreditAccountFeignClient.listLimitsV1(...).
        final GetLimitResp getLimitResp = new GetLimitResp();
        getLimitResp.setUid("uid");
        getLimitResp.setBusinessType("businessType");
        getLimitResp.setBusinessTypeName("businessTypeName");
        getLimitResp.setParentBusinessType("parentBusinessType");
        getLimitResp.setRiskAvailableAcl(0);
        final List<GetLimitResp> getLimitResps = Arrays.asList(getLimitResp);
        final GetLimitReq getLimitReq = new GetLimitReq();
        getLimitReq.setUid("uid");
        getLimitReq.setAccountNo("accountNo");
        getLimitReq.setBusinessTypes(Arrays.asList("value"));
        getLimitReq.setRequireMarketLimit(false);
        getLimitReq.setRequireBlockCode(false);
        when(mockCreditAccountFeignClient.listLimitsV1(getLimitReq)).thenReturn(getLimitResps);

        // Configure LendRouteV3Service.lendRoute(...).
        final LendRouteV3Resp lendRouteV3Resp = LendRouteV3Resp.builder()
                .assetBank("assetBank")
                .assetProductId("assetProductId")
                .fundLendMode("fundLendMode")
                .build();
        when(mockLendRouteV3Service.lendRoute(LendRouteV3Req.builder()
                .lendAmount(0)
                .stage(0)
                .repayType("repaymentWayType")
                .bizSerial("bizSerial")
                .assetType("assetType")
                .lendType("assetType")
                .repayCardId("repayCardId")
                .build())).thenReturn(lendRouteV3Resp);

        when(mockPendingLendRequestService.preLoanIsNotInit("uid", "lendType")).thenReturn(false);

        // Run the test
        final ProcessResult result = p6LendRouteProcessUnderTest.dealProcess(context);

        // Verify the results
        assertThat(result).isEqualTo(expectedResult);
        verify(mockPendingLendRequestService).updatePreLoanProcessingAndAsset(0, "assetBank", "assetProductId");
    }

    @Test
    void testDealProcess_CreditAccountFeignClientReturnsNoItems() {
        // Setup
        final ProcessContext<PreLoanProcessContext> context = null;

        // Configure CreditAccountFeignClient.listLimitsV1(...).
        final GetLimitReq getLimitReq = new GetLimitReq();
        getLimitReq.setUid("uid");
        getLimitReq.setAccountNo("accountNo");
        getLimitReq.setBusinessTypes(Arrays.asList("value"));
        getLimitReq.setRequireMarketLimit(false);
        getLimitReq.setRequireBlockCode(false);
        when(mockCreditAccountFeignClient.listLimitsV1(getLimitReq)).thenReturn(Collections.emptyList());

        // Run the test
        assertThatThrownBy(() -> p6LendRouteProcessUnderTest.dealProcess(context)).isInstanceOf(Exception.class);
        verify(mockPreLoanManageService).preLoanFailedWithReason("uid", "bizSerial", 0, "userStatus",
                PreLoanFailReason.FAILED_BY_ROUTE_ASSET, "10068", "路由资方异常，放款终止");
    }

    @Test
    void testDealProcess_LendRouteV3ServiceReturnsNull() {
        // Setup
        final ProcessContext<PreLoanProcessContext> context = null;

        // Configure CreditAccountFeignClient.listLimitsV1(...).
        final GetLimitResp getLimitResp = new GetLimitResp();
        getLimitResp.setUid("uid");
        getLimitResp.setBusinessType("businessType");
        getLimitResp.setBusinessTypeName("businessTypeName");
        getLimitResp.setParentBusinessType("parentBusinessType");
        getLimitResp.setRiskAvailableAcl(0);
        final List<GetLimitResp> getLimitResps = Arrays.asList(getLimitResp);
        final GetLimitReq getLimitReq = new GetLimitReq();
        getLimitReq.setUid("uid");
        getLimitReq.setAccountNo("accountNo");
        getLimitReq.setBusinessTypes(Arrays.asList("value"));
        getLimitReq.setRequireMarketLimit(false);
        getLimitReq.setRequireBlockCode(false);
        when(mockCreditAccountFeignClient.listLimitsV1(getLimitReq)).thenReturn(getLimitResps);

        when(mockLendRouteV3Service.lendRoute(LendRouteV3Req.builder()
                .lendAmount(0)
                .stage(0)
                .repayType("repaymentWayType")
                .bizSerial("bizSerial")
                .assetType("assetType")
                .lendType("assetType")
                .repayCardId("repayCardId")
                .build())).thenReturn(null);

        // Run the test
        assertThatThrownBy(() -> p6LendRouteProcessUnderTest.dealProcess(context))
                .isInstanceOf(CjjServerException.class);
        verify(mockPreLoanManageService).preLoanFailedWithReason("uid", "bizSerial", 0, "userStatus",
                PreLoanFailReason.FAILED_BY_ROUTE_ASSET, "10068", "路由资方异常，放款终止");
    }

    @Test
    void testDealProcess_PendingLendRequestServicePreLoanIsNotInitReturnsTrue() {
        // Setup
        final ProcessContext<PreLoanProcessContext> context = null;

        // Configure CreditAccountFeignClient.listLimitsV1(...).
        final GetLimitResp getLimitResp = new GetLimitResp();
        getLimitResp.setUid("uid");
        getLimitResp.setBusinessType("businessType");
        getLimitResp.setBusinessTypeName("businessTypeName");
        getLimitResp.setParentBusinessType("parentBusinessType");
        getLimitResp.setRiskAvailableAcl(0);
        final List<GetLimitResp> getLimitResps = Arrays.asList(getLimitResp);
        final GetLimitReq getLimitReq = new GetLimitReq();
        getLimitReq.setUid("uid");
        getLimitReq.setAccountNo("accountNo");
        getLimitReq.setBusinessTypes(Arrays.asList("value"));
        getLimitReq.setRequireMarketLimit(false);
        getLimitReq.setRequireBlockCode(false);
        when(mockCreditAccountFeignClient.listLimitsV1(getLimitReq)).thenReturn(getLimitResps);

        // Configure LendRouteV3Service.lendRoute(...).
        final LendRouteV3Resp lendRouteV3Resp = LendRouteV3Resp.builder()
                .assetBank("assetBank")
                .assetProductId("assetProductId")
                .fundLendMode("fundLendMode")
                .build();
        when(mockLendRouteV3Service.lendRoute(LendRouteV3Req.builder()
                .lendAmount(0)
                .stage(0)
                .repayType("repaymentWayType")
                .bizSerial("bizSerial")
                .assetType("assetType")
                .lendType("assetType")
                .repayCardId("repayCardId")
                .build())).thenReturn(lendRouteV3Resp);

        when(mockPendingLendRequestService.preLoanIsNotInit("uid", "lendType")).thenReturn(true);

        // Run the test
        assertThatThrownBy(() -> p6LendRouteProcessUnderTest.dealProcess(context))
                .isInstanceOf(CjjServerException.class);
        verify(mockPreLoanManageService).preLoanFailedWithReason("uid", "bizSerial", 0, "userStatus",
                PreLoanFailReason.FAILED_BY_ROUTE_ASSET, "10068", "路由资方异常，放款终止");
    }
}
