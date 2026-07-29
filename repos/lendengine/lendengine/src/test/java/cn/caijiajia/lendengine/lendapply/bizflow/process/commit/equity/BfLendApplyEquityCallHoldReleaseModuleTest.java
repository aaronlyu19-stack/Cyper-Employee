package cn.caijiajia.lendengine.lendapply.bizflow.process.commit.equity;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowFactEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFlowContextUtils;
import cn.caijiajia.lendengine.service.equity.EquityService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class BfLendApplyEquityCallHoldReleaseModuleTest {

    @InjectMocks
    private BfLendApplyEquityCallHoldReleaseModule module;

    @Mock
    private BizFlowContextUtils bizFlowContextUtils;

    @Mock
    private EquityService equityService;

    @Mock
    private ProcessContext<LendApplyCommitContext> processContext;

    @Mock
    private LendApplyCommitContext lendApplyCommitContext;

    @Mock
    private LendApplyBo lendApplyBo;

    @Test
    public void testCanRelease_WhenEquityNoticeIsPresent() {
        LendApplyBo.EquityInfo equityInfo = new LendApplyBo.EquityInfo();
        equityInfo.setHasUsedEquity(true);

        when(processContext.getRequestParam()).thenReturn(lendApplyCommitContext);
        when(BizFlowContextUtils.getFactObj(processContext, BizFlowFactEnum.EQUITY_NOTICE_RESULT, LendApplyBo.EquityInfo.class))
                .thenReturn(Optional.of(equityInfo));
        when(lendApplyCommitContext.getLendApplyBo()).thenReturn(lendApplyBo);

        boolean result = module.canRelease(processContext);

        assertTrue(result);
    }

    @Test
    public void testCanRelease_WhenEquityNoticeIsNullButServiceReturnsInfo() {
        LendApplyBo.EquityInfo equityInfo = new LendApplyBo.EquityInfo();
        equityInfo.setHasUsedEquity(true);

        when(processContext.getRequestParam()).thenReturn(lendApplyCommitContext);
        when(BizFlowContextUtils.getFactObj(processContext, BizFlowFactEnum.EQUITY_NOTICE_RESULT, LendApplyBo.EquityInfo.class))
                .thenReturn(Optional.empty());
        when(equityService.getEquityNotice(anyString())).thenReturn(equityInfo);
        when(lendApplyCommitContext.getLendApplyBo()).thenReturn(lendApplyBo);

        boolean result = module.canRelease(processContext);

        assertTrue(result);
    }

    @Test
    public void testCanRelease_WhenNoEquityInfo() {
        when(processContext.getRequestParam()).thenReturn(lendApplyCommitContext);
        when(BizFlowContextUtils.getFactObj(processContext, BizFlowFactEnum.EQUITY_NOTICE_RESULT, LendApplyBo.EquityInfo.class))
                .thenReturn(Optional.empty());
        when(equityService.getEquityNotice(anyString())).thenReturn(null);

        boolean result = module.canRelease(processContext);

        assertFalse(result);
    }
}

