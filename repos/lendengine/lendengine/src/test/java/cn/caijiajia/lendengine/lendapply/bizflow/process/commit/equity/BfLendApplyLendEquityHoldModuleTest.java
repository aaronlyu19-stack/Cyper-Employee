package cn.caijiajia.lendengine.lendapply.bizflow.process.commit.equity;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.repository.FacadeLendApplySpecialRepository;
import cn.caijiajia.lendengine.service.equity.EquityService;
import cn.caijiajia.lendengine.service.lendapply.LendApply;
import cn.caijiajia.lendengine.service.lendenginelog.LendEngineLogSupport;
import cn.caijiajia.lendengine.service.lendenginelog.constants.LogBizActionEnum;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Date;
import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class BfLendApplyLendEquityHoldModuleTest {

    @InjectMocks
    private BfLendApplyLendEquityHoldModule module;

    @Mock
    private Configs configs;

    @Mock
    private FacadeLendApplySpecialRepository facadeLendApplySpecialRepository;

    @Mock
    private LendEngineLogSupport lendEngineLogSupport;

    @Mock
    private EquityService equityService;

    @Spy
    private LendApplyBo lendApplyBo;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        module = new BfLendApplyLendEquityHoldModule();
        // 初始化mock对象
        ReflectionTestUtils.setField(module, "configs", configs);
        ReflectionTestUtils.setField(module, "facadeLendApplySpecialRepository", facadeLendApplySpecialRepository);
        ReflectionTestUtils.setField(module, "lendEngineLogSupport", lendEngineLogSupport);
        ReflectionTestUtils.setField(module, "proxy", module);
    }

    @Test
    public void testProcess_WithoutNeedHold() {
        // Arrange
        ProcessContext<LendApplyCommitContext> processContext = mock(ProcessContext.class);
        LendApplyCommitContext context = new LendApplyCommitContext();
        LendApplyBo bo = new LendApplyBo();
        bo.fetchEquityInfo().setCanUseEquity(false); // 不满足hold条件
        context.setLendApplyBo(bo);
        when(processContext.getFacts()).thenReturn(new HashMap<>());
//        when(BizFlowContextUtils.getFactObj(processContext, BizFlowFactEnum.EQUITY_NOTICE_RESULT, LendApplyBo.EquityInfo.class))
//                .thenReturn(Optional.empty());

        // Act
        ProcessResult result = module.process(processContext, context);

        // Assert
        assertNotNull(result);
        assertEquals(BizFlowStatus.SUCCESS, result.getProcessExecStatus());
    }

    @Test
    public void testEquityHoldProcess() {
        // Arrange
        LendApplyBo bo = new LendApplyBo();
        bo.fetchEquityInfo().setEquityHolding(false);
        bo.fetchEquityInfo().setCanUseEquity(true);
        bo.setLendApplyNo("123456");
        bo.fetchLendRecordDataBo().setBizSerial("123456");
        bo.setExtField(new HashMap<>());
        bo.fetchTime().setEquityHoldBeginTime(null);

        // Mock repository behavior
        when(equityService.getEquityNotice(anyString())).thenReturn(bo.fetchEquityInfo());
        doNothing().when(facadeLendApplySpecialRepository).updateLendApplyAfterCreateOrder(any(LendApply.class));
        doNothing().when(lendEngineLogSupport).saveForEquityHold(anyString(), any(LogBizActionEnum.class));
        doNothing().when(facadeLendApplySpecialRepository).updateLendApplyExtensionBySerial(anyString(), anyMap());

        // Act
        module.equityHoldProcess(bo);

        // Assert
        assertTrue(bo.fetchEquityInfo().isEquityHolding());
        assertNotNull(bo.fetchTime().getEquityHoldBeginTime());
        verify(facadeLendApplySpecialRepository, times(1)).updateLendApplyAfterCreateOrder(any(LendApply.class));
        verify(lendEngineLogSupport, times(1)).saveForEquityHold(eq("123456"), LogBizActionEnum.EQUITY_HOLD);
        verify(facadeLendApplySpecialRepository, times(1)).updateLendApplyExtensionBySerial(anyString(), anyMap());
    }

    @Test
    public void testEquityHoldEndProcess() {
        // Arrange
        LendApplyBo bo = new LendApplyBo();
        bo.fetchEquityInfo().setEquityHolding(true);
        bo.setLendApplyNo("123456");
        bo.fetchTime().setEquityHoldBeginTime(new Date());
        bo.setParentBizSerial("parent-123");
        bo.setExtField(new HashMap<>());

        // Mock repository behavior
        doNothing().when(lendEngineLogSupport).saveForEquityHold(anyString(), any(LogBizActionEnum.class));
        doNothing().when(facadeLendApplySpecialRepository).updateLendApplyExtensionBySerial(anyString(), anyMap());

        // Act
        module.equityHoldEndProcess(bo);

        // Assert
        assertFalse(bo.fetchEquityInfo().isEquityHolding());
        verify(lendEngineLogSupport, times(1)).saveForEquityHold(eq("123456"), LogBizActionEnum.EQUITY_HOLD_END);
        verify(facadeLendApplySpecialRepository, times(1)).updateLendApplyExtensionBySerial(eq("parent-123"), anyMap());
    }
}
