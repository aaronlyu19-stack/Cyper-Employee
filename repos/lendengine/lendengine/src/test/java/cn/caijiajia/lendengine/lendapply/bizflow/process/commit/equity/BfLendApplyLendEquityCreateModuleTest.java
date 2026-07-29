package cn.caijiajia.lendengine.lendapply.bizflow.process.commit.equity;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.rpcservice.vipship.EquitySystemRpcService;
import cn.caijiajia.lendengine.service.equity.EquityService;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class BfLendApplyLendEquityCreateModuleTest {

    @InjectMocks
    private BfLendApplyLendEquityCreateModule module = new BfLendApplyLendEquityCreateModule();

    @Mock
    private EquitySystemRpcService equitySystemRpcService;

    @Mock
    private EquityService equityService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testProcess_NoEquityNeeded() {
        LendApplyCommitContext context = mock(LendApplyCommitContext.class);
        LendApplyBo lendApplyBo = mock(LendApplyBo.class);
        LendApplyBo.EquityInfo equityInfo = mock(LendApplyBo.EquityInfo.class);

        when(context.getLendApplyBo()).thenReturn(lendApplyBo);
        when(lendApplyBo.fetchEquityInfo()).thenReturn(equityInfo);
        when(equityInfo.isHasUsedEquity()).thenReturn(false);

        ProcessResult result = module.process(mock(ProcessContext.class), context);

        assertNotNull(result);
        assertSame(result.getProcessExecStatus(), BizFlowStatus.SUCCESS);
    }

}
