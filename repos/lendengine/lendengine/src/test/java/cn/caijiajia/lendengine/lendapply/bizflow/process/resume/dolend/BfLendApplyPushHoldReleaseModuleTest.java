package cn.caijiajia.lendengine.lendapply.bizflow.process.resume.dolend;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.lendengine.base.LEConstants;
import cn.caijiajia.lendengine.common.constant.OrderHoldTypeEnum;
import cn.caijiajia.lendengine.constant.LendExtFieldEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.repository.FacadeLendApplySpecialRepository;
import cn.caijiajia.lendengine.service.impl.function.LendengineFunctions;
import cn.caijiajia.lendengine.service.lend.ILendHoldService;
import cn.caijiajia.lendengine.service.lendapply.ILendApplyService;
import cn.caijiajia.lendengine.service.lendapply.LendApply;
import cn.caijiajia.lendengine.service.lendapply.LendApplyStatus;
import cn.caijiajia.lendengine.service.lendapply.LendHoldResult;
import cn.caijiajia.lendengine.service.lendenginelog.LendEngineLogSupport;
import org.apache.commons.lang3.tuple.ImmutablePair;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BfLendApplyPushHoldReleaseModuleTest {

    @InjectMocks
    private BfLendApplyPushHoldReleaseModule module;

    @Mock
    private ILendHoldService lendHoldService;

    @Mock
    private LendEngineLogSupport lendEngineLogSupport;

    @Mock
    private ILendApplyService lendApplyService;

    @Mock
    private LendengineFunctions functions;

    @Mock
    private FacadeLendApplySpecialRepository facadeLendApplySpecialRepository;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testOrderHoldType() {
        // When
        OrderHoldTypeEnum result = module.orderHoldType();

        // Then
        assertEquals(OrderHoldTypeEnum.PUSH_HOLD, result);
    }

    @Test
    void testCanReleaseWhenPushHoldV2ReturnsPushHold() {
        // Given
        ProcessContext<LendApplyCommitContext> processContext = mock(ProcessContext.class);
        LendApplyCommitContext context = mock(LendApplyCommitContext.class);
        LendApplyBo lendApplyBo = mock(LendApplyBo.class);

        when(processContext.getRequestParam()).thenReturn(context);
        when(context.getLendApplyBo()).thenReturn(lendApplyBo);
        when(lendHoldService.pushHoldV2(lendApplyBo)).thenReturn(new ImmutablePair<>(LendHoldResult.pushHold, "test"));

        // When
        boolean result = module.canRelease(processContext);

        // Then
        assertFalse(result);
        verify(lendHoldService, times(1)).pushHoldV2(lendApplyBo);
        verify(lendHoldService, never()).pushHoldByDecision(processContext);
    }

    @Test
    void testCanReleaseWhenPushHoldByDecisionReturnsContinueLend() {
        // Given
        ProcessContext<LendApplyCommitContext> processContext = mock(ProcessContext.class);
        LendApplyCommitContext context = mock(LendApplyCommitContext.class);
        LendApplyBo lendApplyBo = mock(LendApplyBo.class);

        when(processContext.getRequestParam()).thenReturn(context);
        when(context.getLendApplyBo()).thenReturn(lendApplyBo);
        when(lendHoldService.pushHoldV2(lendApplyBo)).thenReturn(null);
        when(lendHoldService.pushHoldByDecision(processContext)).thenReturn(new ImmutablePair<>(LendHoldResult.continueLend, "test"));

        // When
        boolean result = module.canRelease(processContext);

        // Then
        assertTrue(result);
        verify(lendHoldService, times(1)).pushHoldV2(lendApplyBo);
        verify(lendHoldService, times(1)).pushHoldByDecision(processContext);
    }
    @Test
    void testCanReleaseWhenReleaseOrderByReleaseConfigReturnsPushFail() {
        // Given
        ProcessContext<LendApplyCommitContext> processContext = mock(ProcessContext.class);
        LendApplyCommitContext context = mock(LendApplyCommitContext.class);
        LendApplyBo lendApplyBo = mock(LendApplyBo.class);
        LendApplyBo.LendRecordDataBo lendRecordDataBo = mock(LendApplyBo.LendRecordDataBo.class);

        when(processContext.getRequestParam()).thenReturn(context);
        when(context.getLendApplyBo()).thenReturn(lendApplyBo);
        when(lendApplyBo.fetchLendRecordDataBo()).thenReturn(lendRecordDataBo);
        when(lendApplyBo.getLendApplyNo()).thenReturn("testApplyNo");
        when(lendRecordDataBo.getBizSerial()).thenReturn("testBizSerial");
        when(lendHoldService.pushHoldV2(lendApplyBo)).thenReturn(null);
        when(lendHoldService.pushHoldByDecision(processContext)).thenReturn(null);
        when(lendHoldService.releaseOrderByReleaseConfig(lendApplyBo)).thenReturn(LendHoldResult.pushFail);

        // When
        boolean result = module.canRelease(processContext);

        // Then
        assertTrue(result);
        verify(lendApplyBo).setLendResultReason(LEConstants.releaseHoldToFailDesc);
        verify(lendEngineLogSupport).saveForHoldFail("testBizSerial", "testApplyNo", LEConstants.releaseHoldToFailDesc);
        verify(processContext, times(2)).addFact(any(), any());
    }
    @Test
    void testReleaseProcess() {
        // Given
        ProcessContext<LendApplyCommitContext> processContext = mock(ProcessContext.class);
        LendApplyCommitContext context = mock(LendApplyCommitContext.class);
        LendApplyBo lendApplyBo = mock(LendApplyBo.class);
        LendApplyBo.LendRecordDataBo lendRecordDataBo = mock(LendApplyBo.LendRecordDataBo.class);
        LendApplyBo.Account account = mock(LendApplyBo.Account.class);
        LendApplyCommitInput input = mock(LendApplyCommitInput.class);
        LendApply lendApply = mock(LendApply.class);
        Map<String, Object> extFieldMap = new HashMap<>();

        when(processContext.getRequestParam()).thenReturn(context);
        when(context.getLendApplyBo()).thenReturn(lendApplyBo);
        when(lendApplyBo.fetchLendRecordDataBo()).thenReturn(lendRecordDataBo);
        when(lendApplyBo.fetchAccount()).thenReturn(account);
        when(context.getInput()).thenReturn(input);
        when(input.getBizSerial()).thenReturn("testBizSerial");
        when(lendApplyService.getByBizSerial("testBizSerial", false)).thenReturn(lendApply);
        when(lendApplyBo.getExtField()).thenReturn(extFieldMap);
        when(lendRecordDataBo.getBizSerial()).thenReturn("testBizSerial");
        when(lendApplyService.safeUpdateApplyStatus(anyString(), any(), any(), anyString(), any(), any(), anyString())).thenReturn(true);
        when(lendHoldService.releaseOrderRedis(anyString(), anyString())).thenReturn(true);
        when(lendApply.getOrderNo()).thenReturn("testOrderNo");
        when(lendApply.getAssetProductId()).thenReturn("1L");
        when(account.getAccountType()).thenReturn("testAccountType");
        when(lendApply.getLendApplyNo()).thenReturn("testLendApplyNo");

        // When
        boolean result = module.releaseProcess(processContext, false);

        // Then
        assertFalse(result);
        assertTrue(extFieldMap.containsKey(LendExtFieldEnum.PUSH_HOLD_END.getKey()));
        verify(facadeLendApplySpecialRepository).updateLendApplyExtensionBySerial("testBizSerial", extFieldMap);
        verify(lendApplyService).safeUpdateApplyStatus("testBizSerial", LendApplyStatus.lending, any(), eq("推至资方前hold帐结束"), any(), any(), anyString());
        verify(functions).sendDataToMagic(anyString(), anyString(), any(Date.class), anyLong(), eq(true), any(), eq("testAccountType"));
    }



}

