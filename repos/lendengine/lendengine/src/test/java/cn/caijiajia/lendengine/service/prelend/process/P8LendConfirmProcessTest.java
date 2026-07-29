package cn.caijiajia.lendengine.service.prelend.process;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.lendengine.common.preloan.PendingLendRequestBo;
import cn.caijiajia.lendengine.common.preloan.PreLoanExtendParam;
import cn.caijiajia.lendengine.common.preloan.PreLoanFailReason;
import cn.caijiajia.lendengine.common.preloan.PreLoanProcessContext;
import cn.caijiajia.lendengine.common.req.LendConfirmReq;
import cn.caijiajia.lendengine.common.resp.LendConfirmResp;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.LendResultType;
import cn.caijiajia.lendengine.constant.MonitorStepEnum;
import cn.caijiajia.lendengine.lendapply.LendApplyProxyCommitService;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.service.route.selectbizflow.constants.BfLendApplyFlowEntranceEnum;
import cn.caijiajia.lendengine.lendcommonservice.service.cache.BizCacheService;
import cn.caijiajia.lendengine.producer.LendengineProducer;
import cn.caijiajia.lendengine.service.lend.bo.LendInput;
import cn.caijiajia.lendengine.service.lend.bo.LendResult;
import cn.caijiajia.lendengine.service.lendapply.ILendApplyService;
import cn.caijiajia.lendengine.service.lendapply.LendApply;
import cn.caijiajia.lendengine.service.prelend.PendingLendRequestService;
import cn.caijiajia.lendengine.service.prelend.PreLoanManageService;
import cn.caijiajia.loan.common.resp.order.CreateOrderResp;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.realrisk.common.constant.LoanAuditStatusEnum;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashMap;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class P8LendConfirmProcessTest {

    @Mock
    private BizCacheService mockBizCacheService;
    @Mock
    private PreLoanManageService mockPreLoanManageService;
    @Mock
    private LendengineProducer mockLendengineProducer;
    @Mock
    private ILendApplyService mockILendApplyService;
    @Mock
    private LendApplyProxyCommitService mockLendApplyProxyCommitService;
    @Mock
    private PendingLendRequestService mockPendingLendRequestService;

    @InjectMocks
    private P8LendConfirmProcess p8LendConfirmProcessUnderTest;

    @Test
    void testGetName() {
        assertThat(p8LendConfirmProcessUnderTest.getName()).isEqualTo("result");
    }

    @Test
    void testDealProcess_ThrowsException() {
        // Setup
        final ProcessContext<PreLoanProcessContext> context = null;

        // Configure BizCacheService.queryPendingLendRequestExtend(...).
        final PreLoanExtendParam extendParam = PreLoanExtendParam.builder()
                .stage(0)
                .loanLifeToken("loanLifeToken")
                .lendUse("lendUse")
                .fundLendMode("fundLendMode")
                .build();
        when(mockBizCacheService.queryPendingLendRequestExtend("lendToken")).thenReturn(extendParam);

        // Configure PreLoanSupportService.getCardsByCardId(...).
        final CardBo cardBo = new CardBo();
        cardBo.setRepaymentDay("repaymentDay");
        cardBo.setDefault(false);
        cardBo.setCardId("cardId");
        cardBo.setCardType("cardType");
        cardBo.setCardNo("cardNo");
        when(mockPreLoanManageService.getCardsByCardId("cardId", "uid")).thenReturn(cardBo);

        when(mockBizCacheService.queryPreLendCjjId("uid")).thenReturn("result");
        when(mockILendApplyService.getByBizSerial("bizSerial", false)).thenReturn(LendApply.builder().build());

        // Run the test
        assertThatThrownBy(() -> p8LendConfirmProcessUnderTest.dealProcess(context)).isInstanceOf(Exception.class);
        verify(mockPreLoanManageService).preLoanFailedWithReason("uid", "loanLifeToken", 0, "userStatus",
                PreLoanFailReason.FAILED_BY_EXPIRE, "10073", "预借款审核时效过长，超出缓存时间");
        verify(mockLendengineProducer).sendLendStepMonitorMsg(MonitorStepEnum.LEND_CONFIRM, "monitorMsg");
    }

    @Test
    void testDealProcess_BizCacheServiceQueryPendingLendRequestExtendReturnsNull() {
        // Setup
        final ProcessContext<PreLoanProcessContext> context = null;
        when(mockBizCacheService.queryPendingLendRequestExtend("lendToken")).thenReturn(null);

        // Run the test
        assertThatThrownBy(() -> p8LendConfirmProcessUnderTest.dealProcess(context))
                .isInstanceOf(RuntimeException.class);
        verify(mockPreLoanManageService).preLoanFailedWithReason("uid", "loanLifeToken", 0, "userStatus",
                PreLoanFailReason.FAILED_BY_EXPIRE, "10073", "预借款审核时效过长，超出缓存时间");
    }

    @Test
    void testDealProcess_PreLoanSupportServiceGetCardsByCardIdReturnsNull() {
        // Setup
        final ProcessContext<PreLoanProcessContext> context = null;

        // Configure BizCacheService.queryPendingLendRequestExtend(...).
        final PreLoanExtendParam extendParam = PreLoanExtendParam.builder()
                .stage(0)
                .loanLifeToken("loanLifeToken")
                .lendUse("lendUse")
                .fundLendMode("fundLendMode")
                .build();
        when(mockBizCacheService.queryPendingLendRequestExtend("lendToken")).thenReturn(extendParam);

        when(mockPreLoanManageService.getCardsByCardId("cardId", "uid")).thenReturn(null);
        when(mockBizCacheService.queryPreLendCjjId("uid")).thenReturn("result");
        when(mockILendApplyService.getByBizSerial("bizSerial", false)).thenReturn(LendApply.builder().build());

        // Run the test
        assertThatThrownBy(() -> p8LendConfirmProcessUnderTest.dealProcess(context)).isInstanceOf(Exception.class);
        verify(mockPreLoanManageService).preLoanFailedWithReason("uid", "loanLifeToken", 0, "userStatus",
                PreLoanFailReason.FAILED_BY_EXPIRE, "10073", "预借款审核时效过长，超出缓存时间");
        verify(mockLendengineProducer).sendLendStepMonitorMsg(MonitorStepEnum.LEND_CONFIRM, "monitorMsg");
    }

    @Test
    void testDealProcess_ILendApplyServiceReturnsNull() {
        // Setup
        final ProcessContext<PreLoanProcessContext> context = null;
        final ProcessResult expectedResult = ProcessResult.builder().processExecStatus(BizFlowStatus.INIT).message("message").isSaveProcessInfo(false).build();

        // Configure BizCacheService.queryPendingLendRequestExtend(...).
        final PreLoanExtendParam extendParam = PreLoanExtendParam.builder()
                .stage(0)
                .loanLifeToken("loanLifeToken")
                .lendUse("lendUse")
                .fundLendMode("fundLendMode")
                .build();
        when(mockBizCacheService.queryPendingLendRequestExtend("lendToken")).thenReturn(extendParam);

        // Configure PreLoanSupportService.getCardsByCardId(...).
        final CardBo cardBo = new CardBo();
        cardBo.setRepaymentDay("repaymentDay");
        cardBo.setDefault(false);
        cardBo.setCardId("cardId");
        cardBo.setCardType("cardType");
        cardBo.setCardNo("cardNo");
        when(mockPreLoanManageService.getCardsByCardId("cardId", "uid")).thenReturn(cardBo);

        when(mockBizCacheService.queryPreLendCjjId("uid")).thenReturn("result");
        when(mockILendApplyService.getByBizSerial("bizSerial", false)).thenReturn(null);

        // Configure LendApplyProxyCommitService.buildLendConfirmInput(...).
        final LendConfirmReq req = new LendConfirmReq();
        req.setUid("uid");
        req.setBizType("businessType");
        req.setLendSource("lendSource");
        req.setBizSerial("bizSerial");
        req.setLendCardId("lendCardId");
        req.setAssetBank("assetBank");
        req.setAssetProductId("assetId");
        req.setLendAmount(0);
        req.setStage(0);
        req.setLendType("lendSource");
        req.setLendPurpose("lendUse");
        req.setSkipVcode(false);
        req.setRepayCardId("repayCardId");
        req.setCouponId("couponId");
        req.setExtField(new HashMap<>());
        req.setNewRouteFlag(false);
        req.setRouteVersion("lendSource");
        req.setFundLendMode("fundLendMode");
        when(mockLendApplyProxyCommitService.buildLendConfirmInput(req)).thenReturn(LendInput.builder().build());

        // Configure LendApplyProxyCommitService.buildLendApplyCommitInput(...).
        final LendApplyCommitInput lendApplyCommitInput = new LendApplyCommitInput();
        lendApplyCommitInput.setUid("uid");
        lendApplyCommitInput.setBizSerial("bizSerial");
        lendApplyCommitInput.setBizType(BizTypeCode.BALANCE_TRANSFER);
        lendApplyCommitInput.setBfLendApplyFlowEntranceEnum(BfLendApplyFlowEntranceEnum.ASSET_ACCESS);
        lendApplyCommitInput.setProductCd("productCd");
        when(mockLendApplyProxyCommitService.buildLendApplyCommitInput(LendInput.builder().build()))
                .thenReturn(lendApplyCommitInput);

        // Configure LendApplyProxyCommitService.commit(...).
        final LendResult lendResult = LendResult.builder()
                .lendResultType(LendResultType.COMMON)
                .stageOrder(new CreateOrderResp())
                .assetBank("assetBank")
                .assetProductId("assetProductId")
                .lendCardId("lendCardId")
                .loanAuditStatusEnum(LoanAuditStatusEnum.INIT)
                .refuseReason("refuseReason")
                .build();
        final LendApplyCommitInput lendApplyCommitInput1 = new LendApplyCommitInput();
        lendApplyCommitInput1.setUid("uid");
        lendApplyCommitInput1.setBizSerial("bizSerial");
        lendApplyCommitInput1.setBizType(BizTypeCode.BALANCE_TRANSFER);
        lendApplyCommitInput1.setBfLendApplyFlowEntranceEnum(BfLendApplyFlowEntranceEnum.ASSET_ACCESS);
        lendApplyCommitInput1.setProductCd("productCd");
        when(mockLendApplyProxyCommitService.commit(lendApplyCommitInput1)).thenReturn(lendResult);

        // Run the test
        final ProcessResult result = p8LendConfirmProcessUnderTest.dealProcess(context);

        // Verify the results
        assertThat(result).isEqualTo(expectedResult);
        verify(mockLendengineProducer).sendLendStepMonitorMsg(MonitorStepEnum.LEND_CONFIRM, "monitorMsg");
        verify(mockPendingLendRequestService).updatePreLoanProcessingAndConfirm(PendingLendRequestBo.builder()
                .id(0)
                .lendToken("lendToken")
                .uid("uid")
                .requestedPrincipal(0)
                .actualPrincipal(0)
                .principalStrategy("principalStrategy")
                .lendCardId("cardId")
                .repayCardId("cardId")
                .businessType("businessType")
                .couponId("couponId")
                .assetBank("assetBank")
                .assetId("assetId")
                .build(), LendConfirmResp.builder()
                .assetBank("assetBank")
                .assetProductId("assetProductId")
                .orderNo("orderNo")
                .lendResultType("lendResultType")
                .lendCardId("lendCardId")
                .loanAuditStatus("loanAuditStatus")
                .refuseReason("refuseReason")
                .build());
    }

    @Test
    void testPreLendConfirm_ThrowsException() {
        // Setup
        final PreLoanExtendParam extendLendParams = PreLoanExtendParam.builder()
                .stage(0)
                .loanLifeToken("loanLifeToken")
                .lendUse("lendUse")
                .fundLendMode("fundLendMode")
                .build();
        final PendingLendRequestBo request = PendingLendRequestBo.builder()
                .id(0)
                .lendToken("lendToken")
                .uid("uid")
                .requestedPrincipal(0)
                .actualPrincipal(0)
                .principalStrategy("principalStrategy")
                .lendCardId("cardId")
                .repayCardId("cardId")
                .businessType("businessType")
                .couponId("couponId")
                .assetBank("assetBank")
                .assetId("assetId")
                .build();

        // Configure PreLoanSupportService.getCardsByCardId(...).
        final CardBo cardBo = new CardBo();
        cardBo.setRepaymentDay("repaymentDay");
        cardBo.setDefault(false);
        cardBo.setCardId("cardId");
        cardBo.setCardType("cardType");
        cardBo.setCardNo("cardNo");
        when(mockPreLoanManageService.getCardsByCardId("cardId", "uid")).thenReturn(cardBo);

        when(mockBizCacheService.queryPreLendCjjId("uid")).thenReturn("result");
        when(mockILendApplyService.getByBizSerial("bizSerial", false)).thenReturn(LendApply.builder().build());

        // Run the test
        assertThatThrownBy(
                () -> p8LendConfirmProcessUnderTest.preLendConfirm(extendLendParams, request, 0))
                .isInstanceOf(Exception.class);
        verify(mockLendengineProducer).sendLendStepMonitorMsg(MonitorStepEnum.LEND_CONFIRM, "monitorMsg");
        verify(mockPreLoanManageService).preLoanFailedWithReason("uid", "lendToken", 0, "userStatus",
                PreLoanFailReason.FAILED_BY_SUBMIT_PRE_LOAN, "10069", "借款确认异常，放款终止");
    }

    @Test
    void testPreLendConfirm_PreLoanSupportServiceGetCardsByCardIdReturnsNull() {
        // Setup
        final PreLoanExtendParam extendLendParams = PreLoanExtendParam.builder()
                .stage(0)
                .loanLifeToken("loanLifeToken")
                .lendUse("lendUse")
                .fundLendMode("fundLendMode")
                .build();
        final PendingLendRequestBo request = PendingLendRequestBo.builder()
                .id(0)
                .lendToken("lendToken")
                .uid("uid")
                .requestedPrincipal(0)
                .actualPrincipal(0)
                .principalStrategy("principalStrategy")
                .lendCardId("cardId")
                .repayCardId("cardId")
                .businessType("businessType")
                .couponId("couponId")
                .assetBank("assetBank")
                .assetId("assetId")
                .build();
        when(mockPreLoanManageService.getCardsByCardId("cardId", "uid")).thenReturn(null);
        when(mockBizCacheService.queryPreLendCjjId("uid")).thenReturn("result");
        when(mockILendApplyService.getByBizSerial("bizSerial", false)).thenReturn(LendApply.builder().build());

        // Run the test
        assertThatThrownBy(
                () -> p8LendConfirmProcessUnderTest.preLendConfirm(extendLendParams, request, 0))
                .isInstanceOf(Exception.class);
        verify(mockLendengineProducer).sendLendStepMonitorMsg(MonitorStepEnum.LEND_CONFIRM, "monitorMsg");
        verify(mockPreLoanManageService).preLoanFailedWithReason("uid", "lendToken", 0, "userStatus",
                PreLoanFailReason.FAILED_BY_SUBMIT_PRE_LOAN, "10069", "借款确认异常，放款终止");
    }

    @Test
    void testPreLendConfirm_ILendApplyServiceReturnsNull() {
        // Setup
        final PreLoanExtendParam extendLendParams = PreLoanExtendParam.builder()
                .stage(0)
                .loanLifeToken("loanLifeToken")
                .lendUse("lendUse")
                .fundLendMode("fundLendMode")
                .build();
        final PendingLendRequestBo request = PendingLendRequestBo.builder()
                .id(0)
                .lendToken("lendToken")
                .uid("uid")
                .requestedPrincipal(0)
                .actualPrincipal(0)
                .principalStrategy("principalStrategy")
                .lendCardId("cardId")
                .repayCardId("cardId")
                .businessType("businessType")
                .couponId("couponId")
                .assetBank("assetBank")
                .assetId("assetId")
                .build();
        final LendConfirmResp expectedResult = LendConfirmResp.builder()
                .assetBank("assetBank")
                .assetProductId("assetProductId")
                .orderNo("orderNo")
                .lendResultType("lendResultType")
                .lendCardId("lendCardId")
                .loanAuditStatus("loanAuditStatus")
                .refuseReason("refuseReason")
                .build();

        // Configure PreLoanSupportService.getCardsByCardId(...).
        final CardBo cardBo = new CardBo();
        cardBo.setRepaymentDay("repaymentDay");
        cardBo.setDefault(false);
        cardBo.setCardId("cardId");
        cardBo.setCardType("cardType");
        cardBo.setCardNo("cardNo");
        when(mockPreLoanManageService.getCardsByCardId("cardId", "uid")).thenReturn(cardBo);

        when(mockBizCacheService.queryPreLendCjjId("uid")).thenReturn("result");
        when(mockILendApplyService.getByBizSerial("bizSerial", false)).thenReturn(null);

        // Configure LendApplyProxyCommitService.buildLendConfirmInput(...).
        final LendConfirmReq req = new LendConfirmReq();
        req.setUid("uid");
        req.setBizType("businessType");
        req.setLendSource("lendSource");
        req.setBizSerial("bizSerial");
        req.setLendCardId("lendCardId");
        req.setAssetBank("assetBank");
        req.setAssetProductId("assetId");
        req.setLendAmount(0);
        req.setStage(0);
        req.setLendType("lendSource");
        req.setLendPurpose("lendUse");
        req.setSkipVcode(false);
        req.setRepayCardId("repayCardId");
        req.setCouponId("couponId");
        req.setExtField(new HashMap<>());
        req.setNewRouteFlag(false);
        req.setRouteVersion("lendSource");
        req.setFundLendMode("fundLendMode");
        when(mockLendApplyProxyCommitService.buildLendConfirmInput(req)).thenReturn(LendInput.builder().build());

        // Configure LendApplyProxyCommitService.buildLendApplyCommitInput(...).
        final LendApplyCommitInput lendApplyCommitInput = new LendApplyCommitInput();
        lendApplyCommitInput.setUid("uid");
        lendApplyCommitInput.setBizSerial("bizSerial");
        lendApplyCommitInput.setBizType(BizTypeCode.BALANCE_TRANSFER);
        lendApplyCommitInput.setBfLendApplyFlowEntranceEnum(BfLendApplyFlowEntranceEnum.ASSET_ACCESS);
        lendApplyCommitInput.setProductCd("productCd");
        when(mockLendApplyProxyCommitService.buildLendApplyCommitInput(LendInput.builder().build()))
                .thenReturn(lendApplyCommitInput);

        // Configure LendApplyProxyCommitService.commit(...).
        final LendResult lendResult = LendResult.builder()
                .lendResultType(LendResultType.COMMON)
                .stageOrder(new CreateOrderResp())
                .assetBank("assetBank")
                .assetProductId("assetProductId")
                .lendCardId("lendCardId")
                .loanAuditStatusEnum(LoanAuditStatusEnum.INIT)
                .refuseReason("refuseReason")
                .build();
        final LendApplyCommitInput lendApplyCommitInput1 = new LendApplyCommitInput();
        lendApplyCommitInput1.setUid("uid");
        lendApplyCommitInput1.setBizSerial("bizSerial");
        lendApplyCommitInput1.setBizType(BizTypeCode.BALANCE_TRANSFER);
        lendApplyCommitInput1.setBfLendApplyFlowEntranceEnum(BfLendApplyFlowEntranceEnum.ASSET_ACCESS);
        lendApplyCommitInput1.setProductCd("productCd");
        when(mockLendApplyProxyCommitService.commit(lendApplyCommitInput1)).thenReturn(lendResult);

        // Run the test
        final LendConfirmResp result = p8LendConfirmProcessUnderTest.preLendConfirm(extendLendParams, request, 0);

        // Verify the results
        assertThat(result).isEqualTo(expectedResult);
        verify(mockLendengineProducer).sendLendStepMonitorMsg(MonitorStepEnum.LEND_CONFIRM, "monitorMsg");
    }
}
