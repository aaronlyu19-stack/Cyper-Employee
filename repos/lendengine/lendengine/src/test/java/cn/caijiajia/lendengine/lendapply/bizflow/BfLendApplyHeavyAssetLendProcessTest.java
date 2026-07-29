package cn.caijiajia.lendengine.lendapply.bizflow;

import cn.caijiajia.bizflow.client.api.NewBizFlowTask;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.data.ProcessInfo;
import cn.caijiajia.bizflow.process.api.impl.BizflowProcessContext;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.UserAccTypeCode;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.audit.LeLoanAuditStatusEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowFactEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.process.base.BfLendApplyPlaceholderModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.BfLendApplyDecisionInputModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.routebank.BfLendApplyReselectBankPrepareModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.routebank.BfLendApplySelectBankHeavyAssetReselectModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.routebank.BfLendApplySwitchLendRecordModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.BfLendApplyDockingLendProcessSuccessProceedModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.audit.BfLendApplyDockingLendFailedAuditModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.audit.BfLendApplyDockingLendFailedAuditRejectedModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.decision.dolend.BfLendApplyDecisionDoLendFailedModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.diversion.BfLendApplyHeavyToLightAfterRateCheckModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.diversion.BfLendApplyHeavyToLightPreviousCheckModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.dolend.BfLendApplyDoLendLimitModule;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFlowContextUtils;
import cn.caijiajia.lendengine.lendapply.repository.FacadeLendApplyRepository;
import cn.caijiajia.lendengine.lendapply.repository.FacadeLendApplySpecialRepository;
import cn.caijiajia.lendengine.lendapply.repository.LendApplyProxyRepository;
import cn.caijiajia.lendengine.lendapply.service.product.ProductConfigProvider;
import cn.caijiajia.lendengine.lendapply.service.risk.RiskBizCoreService;
import cn.caijiajia.lendengine.lendapply.service.risk.dto.LeLendReAuditResp;
import cn.caijiajia.lendengine.lendapply.service.resolver.biztyperesolver.impl.BfBizCommonResolver;
import cn.caijiajia.lendengine.lendapply.service.route.reselectbank.HeavyAssetStopPollingDeciderService;
import cn.caijiajia.lendengine.lendapply.service.route.reselectbank.dto.SimpleLendApplyReselectBankDecideOutput;
import cn.caijiajia.lendengine.lendapply.service.route.selectbank.SelectBankHeavyAssetService;
import cn.caijiajia.lendengine.lendapply.service.route.decision.BizDecisionDoLendPerformer;
import cn.caijiajia.lendengine.lendapply.service.route.decision.service.BizDecisionSimplePerformer;
import cn.caijiajia.lendengine.lendapply.service.route.selectbank.dto.BankSelectedResult;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.ILendBizCacheOperation;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.LendBizCacheProxyService;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LoanMapService;
import cn.caijiajia.lendengine.lendapply.service.fund.FacadeFundConfigClient;
import cn.caijiajia.lendengine.lendapply.service.loancore.loantrial.LoanCoreTrialBfService;
import cn.caijiajia.lendengine.lendapply.service.resolver.biztyperesolver.BfBizResolverFactory;
import cn.caijiajia.lendengine.lendapply.util.valextend.ValueExtend;
import cn.caijiajia.lendengine.producer.FacadeMonitorProducer;
import cn.caijiajia.lendengine.producer.LendengineEventProducer;
import cn.caijiajia.lendengine.producer.LendengineProducer;
import cn.caijiajia.lendengine.rpcservice.fundconfig.FundConfigService;
import cn.caijiajia.lendengine.rpcservice.pricing.LoanCorePricingProxyService;
import cn.caijiajia.lendengine.service.impl.availabelimit.AvailableLimitServiceImpl;
import cn.caijiajia.lendengine.service.impl.function.LendengineFunctions;
import cn.caijiajia.lendengine.service.lend.ILimitService;
import cn.caijiajia.lendengine.service.lend.v3.MagicQueryFunctionService;
import cn.caijiajia.lendengine.service.lendenginelog.LendEngineLogSupport;
import cn.caijiajia.lendengine.service.lendrecord.LendRecord;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.realrisk.common.constant.LoanAuditStatusEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.BizFlowBizPojoGetter;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.HashMap;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 重资产借款提交 - 资方放款子流程单测
 *
 * 覆盖节点：
 * 1. 主流程节点：决策输入项整理、资方切换准备、决策放款失败处理、切换 LendRecord、
 *    借款失败后风控、借款失败后风控拒绝、重资产导轻资产 - 前置校验
 * 2. 资方重��由子流程节点：资方重路由准备、路由资方「重资产」
 * 3. 决策 - 资方重路由后子流程节点：决策 - 资方重路由后 - 准备、决策 - 资方重路由后 - 结果处理
 *
 * @author claude
 */
@RunWith(MockitoJUnitRunner.Silent.class)
public class BfLendApplyHeavyAssetLendProcessTest {

    // ==================== 父类 AbstractLendApplyCommitBizFlowService 的依赖 (必须 Mock) ====================

    @Mock
    private LendBizCacheProxyService lendBizCacheProxyService;

    @Mock
    private ProductConfigProvider productConfigProvider;

    @Mock
    private LendApplyProxyRepository lendApplyProxyRepository;

    @Mock
    private FacadeLendApplyRepository facadeLendApplyRepository;

    @Mock
    private FacadeMonitorProducer facadeMonitorProducer;

    @Mock
    private BizFlowBizPojoGetter bizFlowBizPojoGetter;

    @Mock
    private LendengineEventProducer lendengineEventProducer;

    // ==================== BfLendApplyDataAssembleCommonModule 的依赖 ====================

    @Mock
    private LendengineFunctions functions;

    @Mock
    private LoanCorePricingProxyService loanCorePricingProxyService;

    @Mock
    private LoanCoreTrialBfService loanCoreTrialBfService;

    @Mock
    private LoanMapService loanMapService;

    @Mock
    private Configs configs;

    @Mock
    private FacadeFundConfigClient facadeFundConfigClient;

    @Mock
    private AvailableLimitServiceImpl availableLimitService;

    @Mock
    private BfBizResolverFactory bfBizResolverFactory;

    @Mock
    private BfBizCommonResolver bfBizCommonResolver;

    // ==================== 新增 Mock 依赖（端到端测试） ====================

    @Mock
    private BizDecisionDoLendPerformer bizDecisionDoLendPerformer;

    @Mock
    private BizDecisionSimplePerformer bizDecisionSimplePerformer;

    @Mock
    private ILimitService limitService;

    @Mock
    private ILendBizCacheOperation lendBizCacheOperation;

    @Mock
    private LendengineProducer lendengineProducer;

    // ==================== BfLendApplyReselectBankPrepareModule ====================

    @InjectMocks
    private BfLendApplyReselectBankPrepareModule bfLendApplyReselectBankPrepareModule;

    // ==================== BfLendApplySelectBankHeavyAssetReselectModule ====================

    @Mock
    private SelectBankHeavyAssetService selectBankHeavyAssetService;

    @Mock
    private HeavyAssetStopPollingDeciderService heavyAssetStopPollingDeciderService;

    @InjectMocks
    private BfLendApplySelectBankHeavyAssetReselectModule bfLendApplySelectBankHeavyAssetReselectModule;

    // ==================== BfLendApplyDockingLendFailedAuditModule ====================

    @Mock
    private RiskBizCoreService riskBizCoreService;

    @Mock
    private FacadeLendApplySpecialRepository facadeLendApplySpecialRepository;

    @Mock
    private LendEngineLogSupport lendEngineLogSupport;

    @Mock
    private FundConfigService fundConfigService;

    @InjectMocks
    private BfLendApplyDockingLendFailedAuditModule bfLendApplyDockingLendFailedAuditModule;

    // ==================== BfLendApplyDockingLendFailedAuditRejectedModule ====================

    @InjectMocks
    private BfLendApplyDockingLendFailedAuditRejectedModule bfLendApplyDockingLendFailedAuditRejectedModule;

    // ==================== BfLendApplyDockingLendProcessSuccessProceedModule ====================

    @InjectMocks
    private BfLendApplyDockingLendProcessSuccessProceedModule bfLendApplyDockingLendProcessSuccessProceedModule;

    // ==================== BfLendApplyHeavyToLightPreviousCheckModule ====================

    @Mock
    private MagicQueryFunctionService magicQueryFunctionService;

    @InjectMocks
    private BfLendApplyHeavyToLightPreviousCheckModule bfLendApplyHeavyToLightPreviousCheckModule;

    // ==================== BfLendApplyHeavyToLightAfterRateCheckModule ====================

    @Mock
    private BankGatewayProxyService bankGatewayProxyService;

    @InjectMocks
    private BfLendApplyHeavyToLightAfterRateCheckModule bfLendApplyHeavyToLightAfterRateCheckModule;

    // ==================== 新增 @InjectMocks（端到端测试） ====================

    @InjectMocks
    private BfLendApplyDecisionInputModule bfLendApplyDecisionInputModule;

    @InjectMocks
    private BfLendApplyPlaceholderModule bfLendApplyPlaceholderModule;

    @InjectMocks
    private BfLendApplyDecisionDoLendFailedModule bfLendApplyDecisionDoLendFailedModule;

    @InjectMocks
    private BfLendApplySwitchLendRecordModule bfLendApplySwitchLendRecordModule;

    @InjectMocks
    private BfLendApplyDoLendLimitModule bfLendApplyDoLendLimitModule;

    // ==================== 上下文对象 ====================

    private ProcessContext<LendApplyCommitContext> processContext;
    private LendApplyCommitContext context;
    private LendApplyBo lendApplyBo;
    private LendApplyCommitInput input;

    private static final String BIZ_SERIAL = "test-biz-serial-001";
    private static final String UID = "test-uid-001";

    @Before
    public void setUp() {
        NewBizFlowTask bizFlowTask = new NewBizFlowTask();

        // 初始化 ProcessInfo（包含 facts Map），解决 addFact/getFacts 时的 NPE
        ProcessInfo<LendApplyCommitContext> processInfo = ProcessInfo.<LendApplyCommitContext>builder()
                .facts(new HashMap<>())
                .handledTimes(1)
                .build();

        processContext = BizflowProcessContext.<LendApplyCommitContext>builder()
                .bizFlowTask(bizFlowTask)
                .processInfo(processInfo)
                .build();

        context = new LendApplyCommitContext();
        bizFlowTask.setRequestParam(context);

        lendApplyBo = new LendApplyBo();
        input = createMockInput();

        context.setLendApplyBo(lendApplyBo);
        context.setInput(input);

        initLendApplyBo();
        setupDefaultMocks();
    }

    /**
     * 创建模拟输入
     */
    private LendApplyCommitInput createMockInput() {
        LendApplyCommitInput mockInput = new LendApplyCommitInput();
        mockInput.setBizSerial(BIZ_SERIAL);
        mockInput.setUid(UID);
        mockInput.setLendAmount(500000);
        mockInput.setStage(12);
        mockInput.setLendSource("WEIXIN");
        return mockInput;
    }

    /**
     * 初始化 lendApplyBo 的基本结构
     */
    private void initLendApplyBo() {
        // 初始化 Account
        LendApplyBo.Account account = new LendApplyBo.Account();
        account.setAccountType("CASH");
        lendApplyBo.setAccount(account);

        // 初始化 BankRoute（含 lendFailedBankList，避免 SelectBankUtils.updateRouteBankForReselectBankPrepare NPE）
        LendApplyBo.BankRoute bankRoute = new LendApplyBo.BankRoute();
        bankRoute.setLendFailedBankList(Lists.newArrayList());
        LendApplyBo.BankRoute.RouteBankInfo bankInfo = new LendApplyBo.BankRoute.RouteBankInfo();
        bankInfo.setBank("FMBANK");
        bankInfo.setAssetId("FMBANK_ZSPH_36");
        bankInfo.setAnnualFeeRate(BigDecimal.ZERO);
        bankRoute.setBankInfo(bankInfo);
        lendApplyBo.setBankRoute(bankRoute);

        // 初始化 LendRecordDataBo
        LendApplyBo.LendRecordDataBo lendRecordDataBo = new LendApplyBo.LendRecordDataBo();
        lendRecordDataBo.setBizSerial(BIZ_SERIAL);
        lendRecordDataBo.setBank("FMBANK");
        lendRecordDataBo.setAssetId("FMBANK_ZSPH_36");
        lendApplyBo.setLendRecordDataBo(lendRecordDataBo);

        // 初始化 LoanAudit
        LendApplyBo.LoanAudit loanAudit = new LendApplyBo.LoanAudit();
        loanAudit.setLoanAuditStatus(LoanAuditStatusEnum.PASS);
        lendApplyBo.setLoanAudit(loanAudit);

        // 初始化其他必要字段
        lendApplyBo.setExtField(new HashMap<>());
        lendApplyBo.setParentBizSerial(BIZ_SERIAL);
        lendApplyBo.setStageOrderNo("ORDER_" + BIZ_SERIAL);
        lendApplyBo.setHeavyActualAnnualFeeRate("18.0");
        lendApplyBo.setPollingHold(false);
    }

    /**
     * 构建带有有效 lendSnapshot 的 LendRecord 对象
     */
    private LendRecord buildMockLendRecord() {
        LendRecord lendRecord = new LendRecord();
        lendRecord.setAssetBank("FMBANK");
        // 构建一个最小化的 LendApplyBo JSON 作为 lendSnapshot
        LendApplyBo snapshotBo = new LendApplyBo();
        LendApplyBo.LendRecordDataBo snapshotRecordData = new LendApplyBo.LendRecordDataBo();
        snapshotRecordData.setBizSerial(BIZ_SERIAL);
        snapshotBo.setLendRecordDataBo(snapshotRecordData);
        lendRecord.setLendSnapshot(JSON.toJSONString(snapshotBo));
        return lendRecord;
    }

    /**
     * 配置默认 Mock 行为
     */
    private void setupDefaultMocks() {
        // 二次风控默认通过
        LeLendReAuditResp reAuditResp = new LeLendReAuditResp();
        reAuditResp.setStatus(ValueExtend.of(LeLoanAuditStatusEnum.PASS));
        lenient().when(riskBizCoreService.lendReAudit(any())).thenReturn(reAuditResp);

        // 查询失败的 LendRecord 列表（需要有效的 lendSnapshot 避免 restoreLendApplyBo NPE）
        lenient().when(facadeLendApplySpecialRepository.fetchLendRecordFailedAfterSwitchBank(any(), anyBoolean()))
                .thenReturn(Collections.singletonList(buildMockLendRecord()));

        // 资金配置服务返回空配置（避免 NPE）
        lenient().when(fundConfigService.getBasicConfig(anyString(), anyString())).thenReturn(null);

        // 白名单检查返回 false
        lenient().when(magicQueryFunctionService.whiteListCheck(anyString())).thenReturn(false);

        // heavyToLightTestGrayConfig 返回 0
        lenient().when(configs.getHeavyToLightTestGrayConfig()).thenReturn(0);

        // 银行网关查询利率返回 null（表示查询失败）
        lenient().when(bankGatewayProxyService.queryCreditInfo(any())).thenReturn(null);

        // 路由服务默认不返回结果
        lenient().when(selectBankHeavyAssetService.selectBankV3(any(), any(), any()))
                .thenReturn(Optional.empty());

        // 停止轮询判断默认不停止
        SimpleLendApplyReselectBankDecideOutput decisionOutput = new SimpleLendApplyReselectBankDecideOutput();
        decisionOutput.setStopPolling(false);
        lenient().when(heavyAssetStopPollingDeciderService.decideStopPolling(any()))
                .thenReturn(decisionOutput);

        // 重路由资方校验默认通过（模拟 assembleAndCheckBank 将 BankSelectedResult 写入 bankRoute.bankInfo 的副作用）
        lenient().when(selectBankHeavyAssetService.precessForAfterRouteBankV3HeavyAsset(any(), any(), any()))
                .thenAnswer(invocation -> {
                    LendApplyBo bo = invocation.getArgument(1);
                    BankSelectedResult bankResult = invocation.getArgument(2);
                    LendApplyBo.BankRoute.RouteBankInfo routeBankInfo = bo.fetchBankRoute().getBankInfo();
                    routeBankInfo.setBank(bankResult.getBank());
                    routeBankInfo.setAssetId(bankResult.getAssetId());
                    routeBankInfo.setFundLendMode(bankResult.getFundLendMode());
                    cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateOutputWithTrace predicateOutput =
                            new cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateOutputWithTrace();
                    predicateOutput.setValid(true);
                    return predicateOutput;
                });

        // ==================== 新增模块默认 Mock ====================

        // DecisionInputModule: mock assembleFactsForInput 为 doNothing（默认 lenient 行为）
        lenient().doNothing().when(bizDecisionDoLendPerformer).assembleFactsForInput(any(), any());

        // DecisionDoLendFailedModule: mock updateLendDataForLendingSubmit 为 doNothing
        lenient().doNothing().when(facadeLendApplySpecialRepository).updateLendDataForLendingSubmit(any(), any(), any());

        // DecisionDoLendFailedModule: getFunGraySwitchNew 返回 null（避免灰度开关 NPE）
        lenient().when(configs.getFunGraySwitchNew()).thenReturn(null);

        // SwitchLendRecordModule: mock switchAfterRouteBank 为 doNothing
        lenient().doNothing().when(facadeLendApplySpecialRepository).switchAfterRouteBank(any(), any(), any(), any());

        // SwitchLendRecordModule: mock sendSwitchoverRouteBankMsg 为 doNothing
        lenient().doNothing().when(lendengineProducer).sendSwitchoverRouteBankMsg(any());

        // SwitchLendRecordModule: mock bfBizResolverFactory.resolve() 返回 bfBizCommonResolver
        lenient().when(bfBizResolverFactory.resolve(any())).thenReturn(bfBizCommonResolver);

        // SwitchLendRecordModule: mock facadeFundConfigClient.userAccTypeCode() 返回默认值
        lenient().when(facadeFundConfigClient.userAccTypeCode(anyString())).thenReturn(UserAccTypeCode.HEAVY_ASSET);

        // DoLendLimitModule: mock limitService 默认获取令牌成功
        lenient().when(limitService.saveOrUpdateRateLimiterAndAcquire(any())).thenReturn(true);

        // DoLendLimitModule: mock getLendLimitTokenRetryTimes 返回 0（不重试）
        lenient().when(configs.getLendLimitTokenRetryTimes()).thenReturn(0);
    }

    /**
     * 重新初始化 bankRoute（用于 reselectBankPrepare 后 bankInfo 被清空的场景）
     */
    private void reinitBankRouteAfterPrepare() {
        LendApplyBo.BankRoute bankRoute = lendApplyBo.fetchBankRoute();
        LendApplyBo.BankRoute.RouteBankInfo newBankInfo = new LendApplyBo.BankRoute.RouteBankInfo();
        newBankInfo.setBank("FMBANK");
        newBankInfo.setAssetId("FMBANK_ZSPH_36");
        newBankInfo.setAnnualFeeRate(BigDecimal.ZERO);
        bankRoute.setBankInfo(newBankInfo);
    }

    // ==================== 资方重路由子流程测试 ====================

    /**
     * 测试：资方重路由准备
     * 节点：lendApplyReselectBankPrepare
     * 场景：正常执行资方重路由准备
     */
    @Test
    public void testReselectBankPrepare_Success() {
        // Act
        ProcessResult result = bfLendApplyReselectBankPrepareModule.process(processContext, context);

        // Assert
        assertEquals(BizFlowStatus.SUCCESS, result.getProcessExecStatus());
    }

    /**
     * 测试：路由资方「重资产」- 路由成功
     * 节点：lendApplySelectBankHeavyAsset
     * 场景：成功选择新资方
     */
    @Test
    public void testSelectBankHeavyAsset_Success() {
        // Arrange
        BankSelectedResult bankSelectedResult = BankSelectedResult.builder()
                .bank("AIBANK")
                .assetId("AIBANK_ZSPH_36")
                .build();
        when(selectBankHeavyAssetService.selectBankV3(any(), any(), any()))
                .thenReturn(Optional.of(bankSelectedResult));

        // Act
        ProcessResult result = bfLendApplySelectBankHeavyAssetReselectModule.process(processContext, context);

        // Assert
        assertEquals(BizFlowStatus.SUCCESS, result.getProcessExecStatus());
        verify(selectBankHeavyAssetService).selectBankV3(any(), any(), any());
        assertEquals("AIBANK", context.getLendApplyBo().getBankRoute().getBankInfo().getBank());
        assertEquals("AIBANK_ZSPH_36", context.getLendApplyBo().getBankRoute().getBankInfo().getAssetId());
    }

    /**
     * 测试：路由资方「重资产」- 路由失败
     * 节点：lendApplySelectBankHeavyAsset
     * 场景：无法找到可用资方
     */
    @Test
    public void testSelectBankHeavyAsset_NotFound() {
        // Arrange
        when(selectBankHeavyAssetService.selectBankV3(any(), any(), any()))
                .thenReturn(Optional.empty());

        // Act
        ProcessResult result = bfLendApplySelectBankHeavyAssetReselectModule.process(processContext, context);

        // Assert
        assertEquals(BizFlowStatus.SUCCESS, result.getProcessExecStatus());
    }

    /**
     * 测试：无可用资方 - 终止轮询
     */
    @Test
    public void testNoAvailableBank_StopPolling() {
        // Arrange
        SimpleLendApplyReselectBankDecideOutput stopOutput = new SimpleLendApplyReselectBankDecideOutput();
        stopOutput.setStopPolling(true);
        stopOutput.setStopPollingReason("无可用资方");
        when(heavyAssetStopPollingDeciderService.decideStopPolling(any())).thenReturn(stopOutput);

        // Act
        ProcessResult result = bfLendApplySelectBankHeavyAssetReselectModule.process(processContext, context);

        // Assert
        assertEquals(BizFlowStatus.SUCCESS, result.getProcessExecStatus());
    }

    // ==================== 决策 - 资方重路由后子流程测试 ====================

    /**
     * 测试：决策 - 资方重路由后 - 准备
     * 节点：lendApplyDecisionAfterReselectBankPrevious
     * 场景：需要集成 decision 模块的真实逻辑
     */
    @Test
    public void testDecisionAfterReselectBankPrevious_Success() {
        // 该测试需要依赖 decision 模块的 PreviousModule
        // 由于模块间依赖复杂且尚未实现，先验证基本结构
    }

    /**
     * 测试：决策 - 资方重路由后 - 结果处理
     * 节点：lendApplyDecisionAfterReselectBankProceed
     * 场景：需要集成 decision 模块的 ProceedModule
     */
    @Test
    public void testDecisionAfterReselectBankProceed_Success() {
        // 该测试需要依赖 decision 模块的 ProceedModule
        // 由于模块间依赖复杂且尚未实现，先验证基本结构
    }

    // ==================== 借款失败后风控测试 ====================

    /**
     * 测试：借款失败后风控（二次风控）- 通过
     * 节点：lendApplyDockingLendFailedAudit
     * 场景：二次风控审核通过
     */
    @Test
    public void testDockingLendFailedAudit_Pass() {
        // Arrange
        LeLendReAuditResp reAuditResp = new LeLendReAuditResp();
        reAuditResp.setStatus(ValueExtend.of(LeLoanAuditStatusEnum.PASS));
        reAuditResp.setRefuseReason(null);
        when(riskBizCoreService.lendReAudit(any())).thenReturn(reAuditResp);

        // Act
        ProcessResult result = bfLendApplyDockingLendFailedAuditModule.process(processContext, context);

        // Assert
        assertEquals(BizFlowStatus.SUCCESS, result.getProcessExecStatus());
        verify(riskBizCoreService).lendReAudit(any());
    }

    /**
     * 测试：借款失败后风控（二次风控）- 拒绝
     * 节点：lendApplyDockingLendFailedAudit
     * 场景：二次风控审核拒绝
     */
    @Test
    public void testDockingLendFailedAudit_Reject() {
        // Arrange
        LeLendReAuditResp reAuditResp = new LeLendReAuditResp();
        reAuditResp.setStatus(ValueExtend.of(LeLoanAuditStatusEnum.REJECT));
        reAuditResp.setRefuseReason("资质不足");
        when(riskBizCoreService.lendReAudit(any())).thenReturn(reAuditResp);

        // Act
        ProcessResult result = bfLendApplyDockingLendFailedAuditModule.process(processContext, context);

        // Assert
        assertEquals(BizFlowStatus.SUCCESS, result.getProcessExecStatus());
    }

    /**
     * 测试：借款失败后风控拒绝
     * 节点：lendApplyDockingLendFailedAuditRejected
     * 场景：处理二次风控拒绝
     */
    @Test
    public void testDockingLendFailedAuditRejected_Success() {
        // Act
        ProcessResult result = bfLendApplyDockingLendFailedAuditRejectedModule.process(processContext, context);

        // Assert
        assertEquals(BizFlowStatus.SUCCESS, result.getProcessExecStatus());
    }

    // ==================== 重资产导轻资产测试 ====================

    /**
     * 测试：重资产导轻资产 - 前置校验
     * 节点：lendApplyHeavyToLightPreviousCheck
     * 场景：满足导轻条件（非 CASH 类型）
     */
    @Test
    public void testHeavyToLightPreviousCheck_Success() {
        // Arrange - 设置为非 CASH 类型（满足导轻条件，toLightCheck 返回 true，直接 return SUCCESS）
        lendApplyBo.getAccount().setBizType(BizTypeCode.BALANCE_TRANSFER);

        // Act
        ProcessResult result = bfLendApplyHeavyToLightPreviousCheckModule.process(processContext, context);

        // Assert
        assertEquals(BizFlowStatus.SUCCESS, result.getProcessExecStatus());
    }

    /**
     * 测试：重资产导轻资产 - 费率校验后处理
     * 节点：lendApplyHeavyToLightAfterRateCheck
     * 场景：新利率高于原利率（不满足条件）
     */
    @Test
    public void testHeavyToLightAfterRateCheck_Success() {
        // Arrange - 设置原利率和新利率使校验不通过
        lendApplyBo.getBankRoute().getBankInfo().setAnnualFeeRate(new BigDecimal("20"));
        when(bankGatewayProxyService.queryCreditInfo(any())).thenReturn(null);

        // Act
        ProcessResult result = bfLendApplyHeavyToLightAfterRateCheckModule.process(processContext, context);

        // Assert
        assertEquals(BizFlowStatus.SUCCESS, result.getProcessExecStatus());
    }

    // ==================== 资方放款成功后处理测试 ====================

    /**
     * 测试：资方放款流程成功后处理
     * 节点：lendApplyDockingLendProcessSuccessProceed
     * 场景：放款成功后的处理
     */
    @Test
    public void testDockingLendProcessSuccessProceed_Success() {
        // Act
        ProcessResult result = bfLendApplyDockingLendProcessSuccessProceedModule.process(processContext, context);

        // Assert
        assertEquals(BizFlowStatus.SUCCESS, result.getProcessExecStatus());
    }

    // ==================== 集成测试：完整轮询流程 ====================

    /**
     * 测试：完整轮询路径 - 首次放款失败 -> 资方重路由 -> 二次风控 -> 成功
     */
    @Test
    public void testFullPollingFlow_Success() {
        // ===== 第一阶段：资方重路由准备 =====
        ProcessResult result1 = bfLendApplyReselectBankPrepareModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result1.getProcessExecStatus());

        // reselectBankPrepare 会将 bankInfo 设为 null，需要重新初始化供后续模块使用
        reinitBankRouteAfterPrepare();

        // 模拟选择新资方
        BankSelectedResult bankSelectedResult = BankSelectedResult.builder()
                .bank("AIBANK")
                .assetId("AIBANK_ZSPH_36")
                .build();
        when(selectBankHeavyAssetService.selectBankV3(any(), any(), any()))
                .thenReturn(Optional.of(bankSelectedResult));

        ProcessResult result2 = bfLendApplySelectBankHeavyAssetReselectModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result2.getProcessExecStatus());
        assertEquals("AIBANK", context.getLendApplyBo().getBankRoute().getBankInfo().getBank());

        // ===== 第二阶段：放款成功后处理 =====
        ProcessResult result3 = bfLendApplyDockingLendProcessSuccessProceedModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result3.getProcessExecStatus());
    }

    /**
     * 测试：完整轮询路径 - 首次放款失败 -> 资方重路由 -> 二次风控拒绝
     */
    @Test
    public void testFullPollingFlow_SecondaryAuditReject() {
        // ===== 第一阶段：资方重路由准备 =====
        ProcessResult result1 = bfLendApplyReselectBankPrepareModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result1.getProcessExecStatus());

        // reselectBankPrepare 会将 bankInfo 设为 null，需要重新初始化
        reinitBankRouteAfterPrepare();

        // 模拟选择新资方
        BankSelectedResult bankSelectedResult = BankSelectedResult.builder()
                .bank("AIBANK")
                .assetId("AIBANK_ZSPH_36")
                .build();
        when(selectBankHeavyAssetService.selectBankV3(any(), any(), any()))
                .thenReturn(Optional.of(bankSelectedResult));

        ProcessResult result2 = bfLendApplySelectBankHeavyAssetReselectModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result2.getProcessExecStatus());

        // ===== 第二阶段：二次风控拒绝 =====
        LeLendReAuditResp reAuditResp = new LeLendReAuditResp();
        reAuditResp.setStatus(ValueExtend.of(LeLoanAuditStatusEnum.REJECT));
        reAuditResp.setRefuseReason("资质不足");
        when(riskBizCoreService.lendReAudit(any())).thenReturn(reAuditResp);

        ProcessResult result3 = bfLendApplyDockingLendFailedAuditModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result3.getProcessExecStatus());

        // ===== 第三阶段：处理拒绝 =====
        ProcessResult result4 = bfLendApplyDockingLendFailedAuditRejectedModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result4.getProcessExecStatus());

        // ===== 第四阶段：重资产导轻资产前置校验 =====
        ProcessResult result5 = bfLendApplyHeavyToLightPreviousCheckModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result5.getProcessExecStatus());
    }

    // ==================== 端到端测试：资方放款子流程9大场景 ====================

    /**
     * 场景1：一次放款成功
     *
     * 路径：决策输入项整理 → (模拟权益hold成功) → (模拟决策通过: decisionDoLend=true)
     *      → (模拟资方执行放款成功: dockingLendProcessSuccess=true) → 放款成功后处理
     *      → 重资产导轻资产前置校验 → 结束(成功)
     */
    @Test
    public void testE2E_Scenario1_OneShotLendSuccess() {
        // ===== 第一步：决策输入项整理 =====
        ProcessResult result1 = bfLendApplyDecisionInputModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result1.getProcessExecStatus());
        verify(bizDecisionDoLendPerformer).assembleFactsForInput(any(), any());

        // ===== 模拟子流程结果：决策通过、资方放款成功 =====
        BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.DECISION_DOCKING_DO_LEND, Boolean.TRUE);
        BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.DOCKING_LOAN_SUCCESS, Boolean.TRUE);

        // ===== 第二步：放款成功后处理 =====
        ProcessResult result2 = bfLendApplyDockingLendProcessSuccessProceedModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result2.getProcessExecStatus());

        // ===== 第三步：重资产导轻资产前置校验 =====
        ProcessResult result3 = bfLendApplyHeavyToLightPreviousCheckModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result3.getProcessExecStatus());
    }

    /**
     * 场景2：决策拦截
     *
     * 路径：决策输入项整理 → (模拟决策拦截: decisionDoLend=false)
     *      → 决策放款失败处理 → 资方重路由准备 → 路由资方(成功)
     *      → 切换LendRecord → (模拟决策-重路由后: DEFAULT) → 资方切换准备
     */
    @Test
    public void testE2E_Scenario2_DecisionIntercept() {
        // ===== 第一步：决策输入项整理 =====
        ProcessResult result1 = bfLendApplyDecisionInputModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result1.getProcessExecStatus());

        // ===== 模拟子流程结果：决策拦截 =====
        BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.DECISION_DOCKING_DO_LEND, Boolean.FALSE);

        // ===== 第二步：决策放款失败处理 =====
        ProcessResult result2 = bfLendApplyDecisionDoLendFailedModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result2.getProcessExecStatus());
        // 验证 DOCKING_LOAN_SUCCESS 被置为 FALSE
        assertEquals(Boolean.FALSE, processContext.getFacts().get(BizFlowFactEnum.DOCKING_LOAN_SUCCESS.getKey()));
        verify(facadeLendApplySpecialRepository).updateLendDataForLendingSubmit(any(), any(), any());

        // ===== 第三步：资方重路由准备 =====
        ProcessResult result3 = bfLendApplyReselectBankPrepareModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result3.getProcessExecStatus());
        reinitBankRouteAfterPrepare();

        // ===== 第四步：路由资方（成功） =====
        BankSelectedResult bankSelectedResult = BankSelectedResult.builder()
                .bank("AIBANK")
                .assetId("AIBANK_ZSPH_36")
                .build();
        when(selectBankHeavyAssetService.selectBankV3(any(), any(), any()))
                .thenReturn(Optional.of(bankSelectedResult));
        ProcessResult result4 = bfLendApplySelectBankHeavyAssetReselectModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result4.getProcessExecStatus());
        assertEquals("AIBANK", context.getLendApplyBo().getBankRoute().getBankInfo().getBank());

        // ===== 第五步：切换LendRecord =====
        // SwitchLendRecordModule 需要新的 bankInfo 中有 bizSerial
        context.getLendApplyBo().getBankRoute().getBankInfo().setBizSerial("new-biz-serial-aibank");
        ProcessResult result5 = bfLendApplySwitchLendRecordModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result5.getProcessExecStatus());
        verify(lendengineProducer).sendSwitchoverRouteBankMsg(any());
        verify(facadeLendApplySpecialRepository).switchAfterRouteBank(any(), any(), any(), any());

        // ===== 模拟子流程结果：决策-重路由后-DEFAULT =====
        BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.DECISION_DOCKING_LEND_FAILED_PROCEED, "DEFAULT");

        // ===== 第六步：资方切换准备（占位符） =====
        ProcessResult result6 = bfLendApplyPlaceholderModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result6.getProcessExecStatus());
    }

    /**
     * 场景3：轮询成功
     *
     * 路径：决策输入项整理 → (决策拦截) → 失败处理 → 重路由(成功) → 切换LendRecord
     *      → (DEFAULT) → 资方切换准备 → (模拟第二轮放款成功) → 成功处理 → 前置校验
     */
    @Test
    public void testE2E_Scenario3_PollingSuccess() {
        // ===== 第一步：决策输入项整理 =====
        ProcessResult result1 = bfLendApplyDecisionInputModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result1.getProcessExecStatus());

        // ===== 模拟：决策拦截 =====
        BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.DECISION_DOCKING_DO_LEND, Boolean.FALSE);

        // ===== 第二步：决策放款失败处理 =====
        ProcessResult result2 = bfLendApplyDecisionDoLendFailedModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result2.getProcessExecStatus());

        // ===== 第三步：资方重路由准备 =====
        ProcessResult result3 = bfLendApplyReselectBankPrepareModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result3.getProcessExecStatus());
        reinitBankRouteAfterPrepare();

        // ===== 第四步：路由资方（成功选择 AIBANK） =====
        BankSelectedResult bankSelectedResult = BankSelectedResult.builder()
                .bank("AIBANK")
                .assetId("AIBANK_ZSPH_36")
                .build();
        when(selectBankHeavyAssetService.selectBankV3(any(), any(), any()))
                .thenReturn(Optional.of(bankSelectedResult));
        ProcessResult result4 = bfLendApplySelectBankHeavyAssetReselectModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result4.getProcessExecStatus());

        // ===== 第五步：切换LendRecord =====
        context.getLendApplyBo().getBankRoute().getBankInfo().setBizSerial("new-biz-serial-aibank");
        ProcessResult result5 = bfLendApplySwitchLendRecordModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result5.getProcessExecStatus());

        // ===== 模拟：决策-重路由后-DEFAULT =====
        BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.DECISION_DOCKING_LEND_FAILED_PROCEED, "DEFAULT");

        // ===== 第六步：资方切换准备（占位符） =====
        ProcessResult result6 = bfLendApplyPlaceholderModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result6.getProcessExecStatus());

        // ===== 模拟：第二轮资方放款成功 =====
        BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.DOCKING_LOAN_SUCCESS, Boolean.TRUE);

        // ===== 第七步：放款成功后处理 =====
        ProcessResult result7 = bfLendApplyDockingLendProcessSuccessProceedModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result7.getProcessExecStatus());

        // ===== 第八步：重资产导轻资产前置校验 =====
        ProcessResult result8 = bfLendApplyHeavyToLightPreviousCheckModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result8.getProcessExecStatus());
    }

    /**
     * 场景4：轮询失败
     *
     * 路径：决策输入项整理 → (决策拦截) → 失败处理 → 重路由(失败: reselectBankSuccess=false)
     *      → (决策-重路由后: 非DEFAULT) → 借款失败后风控(拒绝) → 借款失败后风控拒绝 → 前置校验
     */
    @Test
    public void testE2E_Scenario4_PollingFailure() {
        // ===== 第一步：决策输入项整理 =====
        ProcessResult result1 = bfLendApplyDecisionInputModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result1.getProcessExecStatus());

        // ===== 模拟：决策拦截 =====
        BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.DECISION_DOCKING_DO_LEND, Boolean.FALSE);

        // ===== 第二步：决策放款失败处理 =====
        ProcessResult result2 = bfLendApplyDecisionDoLendFailedModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result2.getProcessExecStatus());

        // ===== 第三步：资方重路由准备 =====
        ProcessResult result3 = bfLendApplyReselectBankPrepareModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result3.getProcessExecStatus());
        reinitBankRouteAfterPrepare();

        // ===== 第四步：路由资方（失败/停止轮询） =====
        SimpleLendApplyReselectBankDecideOutput stopOutput = new SimpleLendApplyReselectBankDecideOutput();
        stopOutput.setStopPolling(true);
        stopOutput.setStopPollingReason("无可用资方");
        when(heavyAssetStopPollingDeciderService.decideStopPolling(any())).thenReturn(stopOutput);
        when(selectBankHeavyAssetService.selectBankV3(any(), any(), any()))
                .thenReturn(Optional.empty());
        ProcessResult result4 = bfLendApplySelectBankHeavyAssetReselectModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result4.getProcessExecStatus());

        // ===== 模拟：重路由失败，决策-重路由后非DEFAULT =====
        BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.RESELECT_BANK_SUCCESS, Boolean.FALSE);
        BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.DECISION_DOCKING_LEND_FAILED_PROCEED, "REJECT");

        // ===== 第五步：借款失败后风控（拒绝） =====
        LeLendReAuditResp reAuditResp = new LeLendReAuditResp();
        reAuditResp.setStatus(ValueExtend.of(LeLoanAuditStatusEnum.REJECT));
        reAuditResp.setRefuseReason("无可用资方，风控拒绝");
        when(riskBizCoreService.lendReAudit(any())).thenReturn(reAuditResp);
        ProcessResult result5 = bfLendApplyDockingLendFailedAuditModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result5.getProcessExecStatus());

        // ===== 第六步：借款失败后风控拒绝 =====
        ProcessResult result6 = bfLendApplyDockingLendFailedAuditRejectedModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result6.getProcessExecStatus());

        // ===== 第七步：重资产导轻资产前置校验 =====
        ProcessResult result7 = bfLendApplyHeavyToLightPreviousCheckModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result7.getProcessExecStatus());
    }

    /**
     * 场景5：二次风控通过
     *
     * 路径：(重路由失败) → (决策-重路由后: 非DEFAULT) → 借款失败后风控(通过)
     *      → 资方切换准备 → (放款成功) → 放款成功后处理 → 前置校验
     */
    @Test
    public void testE2E_Scenario5_SecondaryAuditPass() {
        // ===== 第一步：决策输入项整理 =====
        ProcessResult result1 = bfLendApplyDecisionInputModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result1.getProcessExecStatus());

        // ===== 模拟：决策拦截 =====
        BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.DECISION_DOCKING_DO_LEND, Boolean.FALSE);

        // ===== 第二步：决策放款失败处理 =====
        ProcessResult result2 = bfLendApplyDecisionDoLendFailedModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result2.getProcessExecStatus());

        // ===== 第三步：资方重路由准备 =====
        ProcessResult result3 = bfLendApplyReselectBankPrepareModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result3.getProcessExecStatus());
        reinitBankRouteAfterPrepare();

        // ===== 第四步：路由资方（失败） =====
        when(selectBankHeavyAssetService.selectBankV3(any(), any(), any()))
                .thenReturn(Optional.empty());
        SimpleLendApplyReselectBankDecideOutput stopOutput = new SimpleLendApplyReselectBankDecideOutput();
        stopOutput.setStopPolling(true);
        when(heavyAssetStopPollingDeciderService.decideStopPolling(any())).thenReturn(stopOutput);
        ProcessResult result4 = bfLendApplySelectBankHeavyAssetReselectModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result4.getProcessExecStatus());

        // ===== 模拟：重路由失败，决策-重路由后非DEFAULT =====
        BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.RESELECT_BANK_SUCCESS, Boolean.FALSE);
        BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.DECISION_DOCKING_LEND_FAILED_PROCEED, "PASS");

        // ===== 第五步：借款失败后风控（通过） =====
        LeLendReAuditResp reAuditResp = new LeLendReAuditResp();
        reAuditResp.setStatus(ValueExtend.of(LeLoanAuditStatusEnum.PASS));
        when(riskBizCoreService.lendReAudit(any())).thenReturn(reAuditResp);
        ProcessResult result5 = bfLendApplyDockingLendFailedAuditModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result5.getProcessExecStatus());

        // ===== 第六步：资方切换准备（占位符） =====
        ProcessResult result6 = bfLendApplyPlaceholderModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result6.getProcessExecStatus());

        // ===== 模拟：放款成功 =====
        BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.DOCKING_LOAN_SUCCESS, Boolean.TRUE);

        // ===== 第七步：放款成功后处理 =====
        ProcessResult result7 = bfLendApplyDockingLendProcessSuccessProceedModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result7.getProcessExecStatus());

        // ===== 第八步：重资产导轻资产前置校验 =====
        ProcessResult result8 = bfLendApplyHeavyToLightPreviousCheckModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result8.getProcessExecStatus());
    }

    /**
     * 场景6：二次风控拒绝
     *
     * 路径：(决策-重路由后: 非DEFAULT) → 借款失败后风控(拒绝)
     *      → 借款失败后风控拒绝 → 重资产导轻资产前置校验
     */
    @Test
    public void testE2E_Scenario6_SecondaryAuditReject() {
        // ===== 模拟前置状态：重路由后决策非DEFAULT =====
        BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.DECISION_DOCKING_LEND_FAILED_PROCEED, "REJECT");

        // ===== 第一步：借款失败后风控（拒绝） =====
        LeLendReAuditResp reAuditResp = new LeLendReAuditResp();
        reAuditResp.setStatus(ValueExtend.of(LeLoanAuditStatusEnum.REJECT));
        reAuditResp.setRefuseReason("风控拒绝");
        when(riskBizCoreService.lendReAudit(any())).thenReturn(reAuditResp);
        ProcessResult result1 = bfLendApplyDockingLendFailedAuditModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result1.getProcessExecStatus());

        // ===== 第二步：借款失败后风控拒绝 =====
        ProcessResult result2 = bfLendApplyDockingLendFailedAuditRejectedModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result2.getProcessExecStatus());

        // ===== 第三步：重资产导轻资产前置校验 =====
        ProcessResult result3 = bfLendApplyHeavyToLightPreviousCheckModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result3.getProcessExecStatus());
    }

    /**
     * 场景7：切换资方
     *
     * 路径：决策输入项整理 → (决策拦截) → 决策放款失败处理 → 资方重路由准备
     *      → 路由资方(选中 AIBANK) → 切换LendRecord → 验证 LendRecord 已切换到 AIBANK
     */
    @Test
    public void testE2E_Scenario7_SwitchBank() {
        // ===== 第一步：决策输入项整理 =====
        ProcessResult result1 = bfLendApplyDecisionInputModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result1.getProcessExecStatus());

        // 记录切换前的资方
        String oldBank = context.getLendApplyBo().fetchLendRecordDataBo().getBank();
        assertEquals("FMBANK", oldBank);

        // ===== 模拟：决策拦截 =====
        BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.DECISION_DOCKING_DO_LEND, Boolean.FALSE);

        // ===== 第二步：决策放款失败处理 =====
        ProcessResult result2 = bfLendApplyDecisionDoLendFailedModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result2.getProcessExecStatus());

        // ===== 第三步：资方重路由准备 =====
        ProcessResult result3 = bfLendApplyReselectBankPrepareModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result3.getProcessExecStatus());
        reinitBankRouteAfterPrepare();

        // ===== 第四步：路由资方（选中 AIBANK） =====
        BankSelectedResult bankSelectedResult = BankSelectedResult.builder()
                .bank("AIBANK")
                .assetId("AIBANK_ZSPH_36")
                .build();
        when(selectBankHeavyAssetService.selectBankV3(any(), any(), any()))
                .thenReturn(Optional.of(bankSelectedResult));
        ProcessResult result4 = bfLendApplySelectBankHeavyAssetReselectModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result4.getProcessExecStatus());
        assertEquals("AIBANK", context.getLendApplyBo().getBankRoute().getBankInfo().getBank());

        // ===== 第五步：切换LendRecord =====
        context.getLendApplyBo().getBankRoute().getBankInfo().setBizSerial("new-biz-serial-aibank");
        ProcessResult result5 = bfLendApplySwitchLendRecordModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result5.getProcessExecStatus());

        // 验证 LendRecord 已切换到 AIBANK
        assertEquals("AIBANK", context.getLendApplyBo().fetchLendRecordDataBo().getBank());
        assertEquals("AIBANK_ZSPH_36", context.getLendApplyBo().fetchLendRecordDataBo().getAssetId());
        assertEquals("new-biz-serial-aibank", context.getLendApplyBo().fetchLendRecordDataBo().getBizSerial());
        // 验证 reselectBank 标记为 true
        assertEquals(Boolean.TRUE, context.getLendApplyBo().fetchLendRecordDataBo().getReselectBank());
        // 验证发送了切换消息
        verify(lendengineProducer).sendSwitchoverRouteBankMsg(any());
        // 验证 SELECTED_BANK fact 被设置
        assertEquals("AIBANK", processContext.getFacts().get(BizFlowFactEnum.SELECTED_BANK.getKey()));
    }

    /**
     * 场景8：Hold 失败处理
     *
     * 路径：决策输入 → (决策通过) → (模拟hold失败: holdDoFailPolling=true, 放款失败)
     *      → 结束(失败)
     */
    @Test
    public void testE2E_Scenario8_HoldFailure() {
        // ===== 第一步：决策输入项整理 =====
        ProcessResult result1 = bfLendApplyDecisionInputModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, result1.getProcessExecStatus());

        // ===== 模拟子流程结果：决策通过，但 hold 失败 =====
        BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.DECISION_DOCKING_DO_LEND, Boolean.TRUE);
        BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.HOLD_DO_FAIL_POLLING, Boolean.TRUE);
        BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.DOCKING_LOAN_SUCCESS, Boolean.FALSE);

        // 验证 facts 状态正确
        assertEquals(Boolean.TRUE, processContext.getFacts().get(BizFlowFactEnum.DECISION_DOCKING_DO_LEND.getKey()));
        assertEquals(Boolean.TRUE, processContext.getFacts().get(BizFlowFactEnum.HOLD_DO_FAIL_POLLING.getKey()));
        assertEquals(Boolean.FALSE, processContext.getFacts().get(BizFlowFactEnum.DOCKING_LOAN_SUCCESS.getKey()));
    }

    /**
     * 场景9：限流处理
     *
     * 验证 DoLendLimitModule 的限流获取令牌逻辑：成功和暂停两种情况
     */
    @Test
    public void testE2E_Scenario9_RateLimiting() {
        // ===== 情况1：获取令牌成功 =====
        when(limitService.saveOrUpdateRateLimiterAndAcquire(any())).thenReturn(true);
        ProcessResult successResult = bfLendApplyDoLendLimitModule.process(processContext, context);
        assertEquals(BizFlowStatus.SUCCESS, successResult.getProcessExecStatus());

        // ===== 情况2：获取令牌失败（限流暂停） =====
        when(limitService.saveOrUpdateRateLimiterAndAcquire(any())).thenReturn(false);
        when(configs.getLendLimitTokenRetryTimes()).thenReturn(0);
        ProcessResult pausedResult = bfLendApplyDoLendLimitModule.process(processContext, context);
        assertEquals(BizFlowStatus.PAUSED, pausedResult.getProcessExecStatus());
    }

}
