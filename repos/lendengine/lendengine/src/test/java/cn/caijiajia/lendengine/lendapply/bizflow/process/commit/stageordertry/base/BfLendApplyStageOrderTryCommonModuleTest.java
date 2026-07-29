package cn.caijiajia.lendengine.lendapply.bizflow.process.commit.stageordertry.base;

import cn.caijiajia.bizflow.common.api.BizFlowTask;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.data.ProcessInfo;
import cn.caijiajia.bizflow.process.api.impl.BizflowProcessContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.BlockSceneOutput;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.stageordertry.BfLendApplyStageOrderTryHeavyAssetModule;
import cn.caijiajia.lendengine.lendapply.service.loancore.loancore.LoanCoreStageOrderTryService;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.LendBizCacheProxyService;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.req.TnqBillGatherReq;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.strategy.LendBizCacheFetchStrategyEnum;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;

import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;

public class BfLendApplyStageOrderTryCommonModuleTest {

    final String ERROR_MSG = "{\"withdrawAmtLimit\":10000}";
    @InjectMocks
    private BfLendApplyStageOrderTryHeavyAssetModule bfLendApplyStageOrderTryCommonModule;
    @Mock
    private LoanCoreStageOrderTryService loanCoreStageOrderTryService;

    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);
        doThrow(ExceptionUtils.newClientExceptionWithMsg(ErrorRspCode.LEND_LIMIT_TRANSFINITE, ERROR_MSG))
                .when(loanCoreStageOrderTryService)
                .createOrderForStageOrder(any(LendApplyCommitInput.class), any(LendApplyBo.class));
    }

    @Test
    public void testProcess() {
        ProcessContext<LendApplyCommitContext> processContext = new ProcessContext<LendApplyCommitContext>() {
            @Override
            public boolean isLastTimeExecute() {
                return false;
            }

            @Override
            public boolean isFirstTimeExecute() {
                return false;
            }

            @Override
            public String getBizKey() {
                return null;
            }

            @Override
            public String getBizSerial() {
                return null;
            }

            @Override
            public LendApplyCommitContext getRequestParam() {
                return null;
            }

            @Override
            public ProcessInfo<LendApplyCommitContext> getProcessInfo() {
                return null;
            }

            @Override
            public BizFlowTask getBizFlowTask() {
                return null;
            }

            @Override
            public void addFact(String key, Object value) {

            }

            @Override
            public void addFacts(Map<String, Object> factMap) {

            }

            @Override
            public Map<String, Object> getFacts() {
                return null;
            }
        };
        LendApplyCommitContext context = new LendApplyCommitContext();
        context.setBlockSceneOutput(new BlockSceneOutput());
        context.setLendApplyBo(new LendApplyBo());
        context.setInput(new LendApplyCommitInput());
        bfLendApplyStageOrderTryCommonModule.process(processContext, context);
        assert (context.getBlockSceneOutput().getBlockScenePayload().getErrorCode() == ErrorRspCode.LEND_LIMIT_TRANSFINITE.getCode());
        assert (context.getBlockSceneOutput().getBlockScenePayload().getErrorMessage().equals(ERROR_MSG));
    }
}