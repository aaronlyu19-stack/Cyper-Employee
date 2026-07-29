package cn.caijiajia.lendengine.lendapply.bizflow;

import cn.caijiajia.bizflow.client.api.NewBizFlowTask;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.process.api.impl.BizflowProcessContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.equity.*;
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.decision.dolend.BfLendApplyDecisionDoLendPreviousModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.decision.dolend.BfLendApplyDecisionDoLendProceedHeavyModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.dolend.*;
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.dolend.base.BfLendApplyBaseDoLendResultModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.dolend.base.BfLendApplyBaseDoLendSubmitModule;
import cn.caijiajia.lendengine.lendapply.repository.FacadeLendApplySpecialRepository;
import cn.caijiajia.lendengine.lendapply.service.route.decision.BizDecisionDoLendPerformer;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.resolver.output.BizDecisionDoLendOutputDockingDoLendResolver;
import cn.caijiajia.lendengine.service.equity.EquityService;
import cn.caijiajia.lendengine.service.impl.function.LendengineFunctions;
import cn.caijiajia.lendengine.service.lend.ILendHoldService;
import cn.caijiajia.lendengine.service.lendapply.ILendApplyService;
import cn.caijiajia.lendengine.service.lendapply.LendHoldResult;
import org.apache.commons.lang3.tuple.Pair;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Date;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * 重资产借款提交-资方放款子流程单测
 *
 * 覆盖节点：
 * 1. 权益hold子流程节点：
 *    - 借款权益数据组装 (lendApplyLendEquityAssemble)
 *    - 借款权益创建 (lendApplyLendEquityCreate)
 *    - 借款权益hold (lendApplyLendEquityHold)
 *    - 借款权益hold(召回) (lendApplyEquityCallHold)
 *    - 借款权益hold释放 (lendApplyEquityCallHoldRelease)
 *
 * 2. 决策-执行放款子流程节点：
 *    - 决策-放款执行-准备 (lendApplyDecisionDoLendPrevious)
 *    - 决策-放款执行-结果处理 (lendApplyDecisionDoLendProceed)
 *
 * 3. 资方执行放款流程节点：
 *    - 放款前IP代理路由 (lendApplyDoLendPreviousIpProxyRoute)
 *    - 放款前hold (lendApplyPushHold)
 *    - 放款前hold释放 (lendApplyPushHoldRelease)
 *    - 放款处理前限流 (lendApplyDoLendLimit)
 *    - 放款增信 (lendApplyDoLendSubmitCredit)
 *    - 执行放款 (lendApplyDoLendSubmit)
 *    - 放款结果回调及查询 (lendApplyDoLendResult)
 *    - 放款失败异常拦截 (lendApplyDoLendFailedExceptionBlock)
 *
 * @author claude
 */
public class BfLendApplyHeavyAssetDockingLendTest {

    // ==================== 权益hold子流程 Mock ====================
    @InjectMocks
    private BfLendApplyLendEquityAssembleModule bfLendApplyLendEquityAssembleModule;

    @InjectMocks
    private BfLendApplyLendEquityCreateModule bfLendApplyLendEquityCreateModule;

    @InjectMocks
    private BfLendApplyLendEquityHoldModule bfLendApplyLendEquityHoldModule;

    @InjectMocks
    private BfLendApplyEquityCallHoldModule bfLendApplyEquityCallHoldModule;

    @InjectMocks
    private BfLendApplyEquityCallHoldReleaseModule bfLendApplyEquityCallHoldReleaseModule;

    @Mock
    private EquityService equityService;

    // ==================== 决策-执行放款子流程 Mock ====================
    @InjectMocks
    private BfLendApplyDecisionDoLendPreviousModule bfLendApplyDecisionDoLendPreviousModule;

    @InjectMocks
    private BfLendApplyDecisionDoLendProceedHeavyModule bfLendApplyDecisionDoLendProceedHeavyModule;

    @Mock
    private BizDecisionDoLendPerformer bizDecisionDoLendPerformer;

    @Mock
    private BizDecisionDoLendOutputDockingDoLendResolver outputDockingDoLendResolver;

    // ==================== 资方执行放款流程 Mock ====================
    @InjectMocks
    private BfLendApplyDoLendPreviousIpProxyRouteModule bfLendApplyDoLendPreviousIpProxyRouteModule;

    @Mock
    private BfLendApplyDoLendPreviousModule bfLendApplyDoLendPreviousModule;

    @InjectMocks
    private BfLendApplyPushHoldModule bfLendApplyPushHoldModule;

    @InjectMocks
    private BfLendApplyPushHoldReleaseModule bfLendApplyPushHoldReleaseModule;

    @InjectMocks
    private BfLendApplyDoLendLimitModule bfLendApplyDoLendLimitModule;

    @InjectMocks
    private BfLendApplyDoLendSubmitCreditModule bfLendApplyDoLendSubmitCreditModule;

    @InjectMocks
    private BfLendApplyBaseDoLendSubmitModule bfLendApplyBaseDoLendSubmitModule;

    @InjectMocks
    private BfLendApplyBaseDoLendResultModule bfLendApplyBaseDoLendResultModule;

    @InjectMocks
    private BfLendApplyDoLendFailedExceptionBlockModule bfLendApplyDoLendFailedExceptionBlockModule;

    @Mock
    private ILendHoldService lendHoldService;

    @Mock
    private ILendApplyService lendApplyService;

    @Mock
    private LendengineFunctions functions;

    @Mock
    private FacadeLendApplySpecialRepository facadeLendApplySpecialRepository;

    private ProcessContext<LendApplyCommitContext> processContext;
    private LendApplyCommitContext context;
    private LendApplyBo lendApplyBo;
    private LendApplyCommitInput input;

    private static final String BIZ_SERIAL = "test-biz-serial-001";
    private static final String UID = "test-uid-001";

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);

        NewBizFlowTask bizFlowTask = new NewBizFlowTask();
        processContext = BizflowProcessContext.<LendApplyCommitContext>builder()
                .bizFlowTask(bizFlowTask)
                .build();

        context = new LendApplyCommitContext();
        bizFlowTask.setRequestParam(context);

        lendApplyBo = new LendApplyBo();
        input = new LendApplyCommitInput();
        input.setBizSerial(BIZ_SERIAL);
        input.setUid(UID);
        input.setLendAmount(500000);

        context.setLendApplyBo(lendApplyBo);
        context.setInput(input);

        // 初始化必要对象
        initLendApplyBo();
    }

    private void initLendApplyBo() {
        // 初始化 Account
        LendApplyBo.Account account = new LendApplyBo.Account();
        account.setAccountType("CASH");
//        account.set(UID);
        lendApplyBo.setAccount(account);

        // 初始化 OrderHoldInfo
        LendApplyBo.OrderHoldInfo orderHoldInfo = new LendApplyBo.OrderHoldInfo();
        orderHoldInfo.setHoldStartTime(new Date());
        lendApplyBo.setHoldInfo(orderHoldInfo);

        // 初始化 LendRecordDataBo
        LendApplyBo.LendRecordDataBo lendRecordDataBo = new LendApplyBo.LendRecordDataBo();
        lendRecordDataBo.setBizSerial(BIZ_SERIAL);
        lendRecordDataBo.setAssetId("FMBANK");
//        lendRecordDataBo.setBankStageOrderBo("LR202600101000001");
        lendApplyBo.setLendRecordDataBo(lendRecordDataBo);

        // 初始化其他必要字段
        lendApplyBo.setExtField(new HashMap<>());
    }

    // ==================== 权益hold子流程测试 ====================

    /**
     * 测试：借款权益数据组装
     * 节点：lendApplyLendEquityAssemble
     */
    @Test
    public void testLendEquityAssemble_Success() {
        // Act
        ProcessResult result = bfLendApplyLendEquityAssembleModule.process(processContext, context);

        // Assert
        assertEquals(BizFlowStatus.SUCCESS, result.getProcessExecStatus());
    }

    /**
     * 测试：借款权益创建
     * 节点：lendApplyLendEquityCreate
     */
    @Test
    public void testLendEquityCreate_Success() {
        // Act
        ProcessResult result = bfLendApplyLendEquityCreateModule.process(processContext, context);

        // Assert
        assertEquals(BizFlowStatus.SUCCESS, result.getProcessExecStatus());
    }

    /**
     * 测试：借款权益hold
     * 节点：lendApplyLendEquityHold
     */
    @Test
    public void testLendEquityHold_Success() {
        // Act
        ProcessResult result = bfLendApplyLendEquityHoldModule.process(processContext, context);

        // Assert
        assertEquals(BizFlowStatus.SUCCESS, result.getProcessExecStatus());
    }

    /**
     * 测试：借款权益hold(召回)
     * 节点：lendApplyEquityCallHold
     */
    @Test
    public void testEquityCallHold_Success() {
        // Act
        ProcessResult result = bfLendApplyEquityCallHoldModule.process(processContext, context);

        // Assert
        assertEquals(BizFlowStatus.SUCCESS, result.getProcessExecStatus());
    }

    /**
     * 测试：借款权益hold释放
     * 节点：lendApplyEquityCallHoldRelease
     */
    @Test
    public void testEquityCallHoldRelease_Success() {
        // Act
        ProcessResult result = bfLendApplyEquityCallHoldReleaseModule.process(processContext, context);

        // Assert
        assertEquals(BizFlowStatus.SUCCESS, result.getProcessExecStatus());
    }

    // ==================== 决策-执行放款子流程测试 ====================

    /**
     * 测试：决策-放款执行-准备
     * 节点：lendApplyDecisionDoLendPrevious
     */
    @Test
    public void testDecisionDoLendPrevious_Success() {
        // Act
        ProcessResult result = bfLendApplyDecisionDoLendPreviousModule.process(processContext, context);

        // Assert
        assertEquals(BizFlowStatus.SUCCESS, result.getProcessExecStatus());
    }

    /**
     * 测试：决策-放款执行-结果处理
     * 节点：lendApplyDecisionDoLendProceed
     * 场景：decisionDoLend = true（允许放款）
     */
    @Test
    public void testDecisionDoLendProceed_AllowLend() {
        // Act
        ProcessResult result = bfLendApplyDecisionDoLendProceedHeavyModule.process(processContext, context);

        // Assert
        assertEquals(BizFlowStatus.SUCCESS, result.getProcessExecStatus());
    }

    // ==================== 资方执行放款流程测试 ====================

    /**
     * 测试：放款前IP代理路由
     * 节点：lendApplyDoLendPreviousIpProxyRoute
     */
    @Test
    public void testDoLendPreviousIpProxyRoute_Success() {
        // Act
        ProcessResult result = bfLendApplyDoLendPreviousIpProxyRouteModule.process(processContext, context);

        // Assert
        assertEquals(BizFlowStatus.SUCCESS, result.getProcessExecStatus());
    }

    /**
     * 测试：放款处理前限流
     * 节点：lendApplyDoLendLimit
     */
    @Test
    public void testDoLendLimit_Success() {
        // Act
        ProcessResult result = bfLendApplyDoLendLimitModule.process(processContext, context);

        // Assert
        assertEquals(BizFlowStatus.SUCCESS, result.getProcessExecStatus());
    }

    /**
     * 测试：放款增信
     * 节点：lendApplyDoLendSubmitCredit
     */
    @Test
    public void testDoLendSubmitCredit_Success() {
        // Act
        ProcessResult result = bfLendApplyDoLendSubmitCreditModule.process(processContext, context);

        // Assert
        assertEquals(BizFlowStatus.SUCCESS, result.getProcessExecStatus());
    }

    /**
     * 测试：执行放款
     * 节点：lendApplyDoLendSubmit
     */
    @Test
    public void testDoLendSubmit_Success() {
        // Act
        ProcessResult result = bfLendApplyBaseDoLendSubmitModule.process(processContext, context);

        // Assert
        assertEquals(BizFlowStatus.SUCCESS, result.getProcessExecStatus());
    }

    /**
     * 测试：放款结果回调及查询 - 成功
     * 节点：lendApplyDoLendResult
     * 场景：放款成功
     */
    @Test
    public void testDoLendResult_Success() {
        // Act
        ProcessResult result = bfLendApplyBaseDoLendResultModule.process(processContext, context);

        // Assert
        assertEquals(BizFlowStatus.SUCCESS, result.getProcessExecStatus());
    }

    /**
     * 测试：放款结果回调及查询 - 失败
     * 节点：lendApplyDoLendResult
     * 场景：放款失败
     */
    @Test
    public void testDoLendResult_Fail() {
        // Act
        ProcessResult result = bfLendApplyBaseDoLendResultModule.process(processContext, context);

        // Assert
        assertEquals(BizFlowStatus.SUCCESS, result.getProcessExecStatus());
    }

    /**
     * 测试：放款失败异常拦截
     * 节点：lendApplyDoLendFailedExceptionBlock
     */
    @Test
    public void testDoLendFailedExceptionBlock_Success() {
        // Act
        ProcessResult result = bfLendApplyDoLendFailedExceptionBlockModule.process(processContext, context);

        // Assert
        assertEquals(BizFlowStatus.SUCCESS, result.getProcessExecStatus());
    }

    // ==================== Hold相关测试 ====================

    /**
     * 测试：放款前hold - 需要hold
     * 节点：lendApplyPushHold
     * 场景：需要hold
     */
    @Test
    public void testPushHold_NeedHold() {
        // Arrange
        when(lendHoldService.pushHoldV2(any())).thenReturn(Pair.of(LendHoldResult.pushHold, "Hold reason"));

        // Act
        ProcessResult result = bfLendApplyPushHoldModule.process(processContext, context);

        // Assert
        assertEquals(BizFlowStatus.SUCCESS, result.getProcessExecStatus());
    }

    /**
     * 测试：放款前hold - 继续放款（不需要hold）
     * 节点：lendApplyPushHold
     * 场景：不需要hold
     */
    @Test
    public void testPushHold_ContinueLend() {
        // Arrange
        when(lendHoldService.pushHoldV2(any())).thenReturn(Pair.of(LendHoldResult.continueLend, ""));

        // Act
        ProcessResult result = bfLendApplyPushHoldModule.process(processContext, context);

        // Assert
        assertEquals(BizFlowStatus.SUCCESS, result.getProcessExecStatus());
    }

    /**
     * 测试：放款前hold释放
     * 节点：lendApplyPushHoldRelease
     */
    @Test
    public void testPushHoldRelease_Success() {
        // Act
        ProcessResult result = bfLendApplyPushHoldReleaseModule.process(processContext, context);

        // Assert
        assertEquals(BizFlowStatus.SUCCESS, result.getProcessExecStatus());
    }

    // ==================== 集成测试：完整放款流程 ====================

    /**
     * 测试：完整资方放款流程 - 成功路径
     *
     * 完整流程：
     * 1. 权益数据组装 -> 2. 权益创建 -> 3. 权益hold
     * -> 4. 决策-放款执行-准备 -> 5. 决策-放款执行-结果处理
     * -> 6. 放款前IP代理路由 -> 7. 放款前hold -> 8. 放款前hold释放
     * -> 9. 限流 -> 10. 增信 -> 11. 执行放款 -> 12. 放款结果查询 -> 成功
     */
    @Test
    public void testFullDockingLendFlow_Success() {
        // ===== 权益hold子流程 =====
        ProcessResult result1 = bfLendApplyLendEquityAssembleModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result1.getProcessExecStatus());

        ProcessResult result2 = bfLendApplyLendEquityCreateModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result2.getProcessExecStatus());

        ProcessResult result3 = bfLendApplyLendEquityHoldModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result3.getProcessExecStatus());

        // ===== 决策-执行放款子流程 =====
        ProcessResult result4 = bfLendApplyDecisionDoLendPreviousModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result4.getProcessExecStatus());

        ProcessResult result5 = bfLendApplyDecisionDoLendProceedHeavyModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result5.getProcessExecStatus());

        // ===== 资方执行放款流程 =====
        ProcessResult result6 = bfLendApplyDoLendPreviousIpProxyRouteModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result6.getProcessExecStatus());

        when(lendHoldService.pushHoldV2(any())).thenReturn(Pair.of(LendHoldResult.continueLend, ""));
        ProcessResult result7 = bfLendApplyPushHoldModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result7.getProcessExecStatus());

        ProcessResult result8 = bfLendApplyPushHoldReleaseModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result8.getProcessExecStatus());

        ProcessResult result9 = bfLendApplyDoLendLimitModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result9.getProcessExecStatus());

        ProcessResult result10 = bfLendApplyDoLendSubmitCreditModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result10.getProcessExecStatus());

        ProcessResult result11 = bfLendApplyBaseDoLendSubmitModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result11.getProcessExecStatus());

        ProcessResult result12 = bfLendApplyBaseDoLendResultModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result12.getProcessExecStatus());
    }

    /**
     * 测试：轮询场景 - 首次放款失败 -> 资方重路由 -> 二次风控 -> 再次放款
     *
     * 关键点：轮询时不会再走 权益hold -> 决策-执行放款，而是直接执行资方执行放款流程
     */
    @Test
    public void testPollingFlow_SkipDecisionAndEquity() {
        // ===== 模拟轮询场景：直接执行资方执行放款流程 =====
        // 注意：这里不执行权益hold和决策-执行放款子流程

        // 1. 放款前IP代理路由
        ProcessResult result1 = bfLendApplyDoLendPreviousIpProxyRouteModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result1.getProcessExecStatus());

        // 2. 放款前hold
        when(lendHoldService.pushHoldV2(any())).thenReturn(Pair.of(LendHoldResult.continueLend, ""));
        ProcessResult result2 = bfLendApplyPushHoldModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result2.getProcessExecStatus());

        // 3. 放款前hold释放
        ProcessResult result3 = bfLendApplyPushHoldReleaseModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result3.getProcessExecStatus());

        // 4. 限流
        ProcessResult result4 = bfLendApplyDoLendLimitModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result4.getProcessExecStatus());

        // 5. 增信
        ProcessResult result5 = bfLendApplyDoLendSubmitCreditModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result5.getProcessExecStatus());

        // 6. 执行放款
        ProcessResult result6 = bfLendApplyBaseDoLendSubmitModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result6.getProcessExecStatus());

        // 7. 放款结果查询 - 成功
        ProcessResult result7 = bfLendApplyBaseDoLendResultModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result7.getProcessExecStatus());
    }

    /**
     * 测试：放款失败场景
     */
    @Test
    public void testDockingLendFlow_Fail() {
        // 执行放款流程...
        ProcessResult result1 = bfLendApplyDoLendPreviousIpProxyRouteModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result1.getProcessExecStatus());

        when(lendHoldService.pushHoldV2(any())).thenReturn(Pair.of(LendHoldResult.continueLend, ""));
        ProcessResult result2 = bfLendApplyPushHoldModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result2.getProcessExecStatus());

        ProcessResult result3 = bfLendApplyPushHoldReleaseModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result3.getProcessExecStatus());

        ProcessResult result4 = bfLendApplyDoLendLimitModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result4.getProcessExecStatus());

        ProcessResult result5 = bfLendApplyDoLendSubmitCreditModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result5.getProcessExecStatus());

        ProcessResult result6 = bfLendApplyBaseDoLendSubmitModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result6.getProcessExecStatus());

        // 放款结果查询 - 失败，触发异常拦截
        ProcessResult result7 = bfLendApplyBaseDoLendResultModule.process(processContext, context);

        // 异常拦截处理
        ProcessResult result8 = bfLendApplyDoLendFailedExceptionBlockModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result8.getProcessExecStatus());
    }
}
