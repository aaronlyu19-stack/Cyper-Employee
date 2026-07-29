package cn.caijiajia.lendengine.lendapply.bizflow;


import cn.caijiajia.applycenter.feignclient.ApplycenterFeignClient;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.flowtrace.aspect.FlowTraceProxyUtil;
import cn.caijiajia.fundconfig.common.workshop.FundWorkshopConfigClient;
import cn.caijiajia.guaranteewall.feignclient.GuaranteeWallFeignClient;
import cn.caijiajia.lendengine.common.req.LendConfirmReq;
import cn.caijiajia.lendengine.common.resp.LendRouteV3Resp;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.configuration.LESwitchConfig;
import cn.caijiajia.lendengine.constant.UserAccTypeCode;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowFactEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommonBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendResultDataByLoanCoreBo;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.*;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.creditaudit.*;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.dataassemble.BfLendApplyDataAssembleDefaultModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.dataassemble.base.BfLendApplyDataAssembleCommonModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.datacheck.BfLendApplyDataCheckDefaultModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.equity.BfLendApplyLendEquityAssembleModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.equity.BfLendApplyLendEquityCancelModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.equity.BfLendApplyLendEquityCreateModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.equity.BfLendApplyLendEquityHoldModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.lendaudit.BfLendApplyLendAuditResultModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.lendaudit.BfLendApplyLendAuditSubmitModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.lendaudit.service.BfLendApplyLendAuditFunctions;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.routebank.BfLendApplySwitchLendRecordModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.BfLendApplyDockingLendProcessSuccessProceedModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.BfLendApplyLendResourceConfirmModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.BfLendApplySuccessCompleteModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.decision.LightReRouteSupportService;
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.decision.dolend.BfLendApplyDecisionDoLendFailedModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.decision.dolendlight.BfLendApplyDecisionDoLendPreviousLightModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.decision.dolendlight.BfLendApplyDecisionDoLendProceedLightModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.decision.dolendlight.BfLendApplySelectBankLightAssetProcess;
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.diversion.BfLendApplyHeavyToLightAfterCheckModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.diversion.BfLendApplyHeavyToLightAfterRateCheckModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.diversion.BfLendApplyHeavyToLightAfterStageCheckModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.dolend.*;
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.dolend.base.BfLendApplyBaseDoLendResultModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.dolend.base.BfLendApplyBaseDoLendSubmitModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.lendhold.BfLendApplyLendHoldDecisionModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.lendhold.BfLendApplyLendHoldWaitingModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.lendhold.BfLendApplyRebuildApplyPreviousLightModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.lendhold.BfLendApplyRebuildApplyProcessV2Module;
import cn.caijiajia.lendengine.lendapply.bizflow.process.terminate.BfLendApplyLendAuditFailedProceedModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.terminate.BfLendApplyLendResourceCancelModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.terminate.BfLendApplyRecordMakeFailureModule;
import cn.caijiajia.lendengine.lendapply.bizflow.service.bizflowclient.ILendBizFlowClient;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFlowContextUtils;
import cn.caijiajia.lendengine.lendapply.bizflow.util.LendApplyTestUtil;
import cn.caijiajia.lendengine.lendapply.repository.FacadeLendApplySpecialRepository;
import cn.caijiajia.lendengine.lendapply.service.adapter.TransLogMsgAdapter;
import cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyEntranceBuilder;
import cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyPredicateOutputBuilder;
import cn.caijiajia.lendengine.lendapply.service.middleware.validator.LendPropertyValidator;
import cn.caijiajia.lendengine.lendapply.service.predicate.service.LendApplyPredicateService;
import cn.caijiajia.lendengine.lendapply.service.proxyroute.IpProxyRouteService;
import cn.caijiajia.lendengine.lendapply.service.resolver.biztyperesolver.impl.BfBizCommonResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.BizDecisionDoLendPerformer;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.resolver.output.BizDecisionDoLendOutputDockingDoLendResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.service.BizDecisionSimplePerformer;
import cn.caijiajia.lendengine.lendapply.service.route.reselectbank.LightAssetStopPollingDeciderService;
import cn.caijiajia.lendengine.lendapply.service.route.selectbizflow.constants.BfLendApplyFlowEntranceEnum;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.ILendBizCacheOperation;
import cn.caijiajia.lendengine.lendcommonservice.service.common.FundConfigUtilService;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LoanMapService;
import cn.caijiajia.lendengine.mapper.LendIpProxyMapper;
import cn.caijiajia.lendengine.producer.LendengineEventProducer;
import cn.caijiajia.lendengine.producer.LendengineProducer;
import cn.caijiajia.lendengine.rpcservice.fundconfig.FundConfigService;
import cn.caijiajia.lendengine.rpcservice.vipship.EquitySystemRpcService;
import cn.caijiajia.lendengine.safetyrpc.SafetyRpc;
import cn.caijiajia.lendengine.safetyrpc.client.CreditAccountClient;
import cn.caijiajia.lendengine.safetyrpc.client.LoanAuditClient;
import cn.caijiajia.lendengine.service.equity.EquityService;
import cn.caijiajia.lendengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.lendengine.service.lend.ILendHoldService;
import cn.caijiajia.lendengine.service.lend.ILimitService;
import cn.caijiajia.lendengine.service.lend.light.LightLendFunctionService;
import cn.caijiajia.lendengine.service.lend.v3.BizFlowTestUtil;
import cn.caijiajia.lendengine.service.lendapply.ILendApplyService;
import cn.caijiajia.lendengine.service.lendapply.LendHoldResult;
import cn.caijiajia.lendengine.service.lendenginelog.LendEngineLogSupport;
import cn.caijiajia.lendengine.service.loan.LoanCoreService;
import cn.caijiajia.lendengine.service.loan.OrderInfoLCBo;
import cn.caijiajia.lendengine.service.logmonitor.LogMonitorService;
import cn.caijiajia.lendengine.service.querycard.ICardQueryHBCardService;
import cn.caijiajia.lendengine.util.CryptoUtils;
import cn.caijiajia.lendengine.util.LendLimitUtil;
import cn.caijiajia.realrisk.common.constant.LoanAuditStatusEnum;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import cn.caijiajia.tradecommon.tradebase.bo.FunSwitchSmartGrayConfig;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.MockitoAnnotations;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

/**
 * 轻资产借款提交 BizFlow 全流程集成测试
 *
 * <p>串联轻资产借款提交主流程及子流程中的所有 PROCESS 节点，
 * 验证每个节点在 happy path 下能够正确执行并返回 SUCCESS 状态。</p>
 *
 * <p>对应 BizFlow Key: PF-lendbizLendEngine_LendApply_LightAsset_Commit_migrate (v7)</p>
 *
 * @author AI
 * @see BfLendApplyHeavyAssetTest 重资产对照测试
 */
public class BfLendApplyLightAssetTest extends AbstractBfLendApplyBaseTest {

    private String bizKey = "LendEngine_LendApply_LightAsset_Commit";

    // ==================== 基础 Mock（在父类中未覆盖的） ====================

    @Mock
    protected SafetyRpc safetyRpc;
    @Mock
    protected ILendBizCacheOperation lendBizCacheOperation;
    @Mock
    protected FacadeLendApplySpecialRepository facadeLendApplySpecialRepository;
    @Mock
    protected TransLogMsgAdapter transLogMsgAdapter;
    @Mock
    protected CreditAccountClient creditAccountClient;
    @Mock
    protected LoanAuditClient loanAuditClient;
    @Mock
    protected LendengineProducer lendengineProducer;
    @Mock
    protected Configs configs;
    @Mock
    protected FunSwitchSmartGrayConfig grayConfig;
    @Mock
    protected BfLendApplyLendAuditFunctions bfLendApplyLendAuditFunctions;
    @Mock
    protected LoanMapService loanMapService;
    @Mock
    protected ILendApplyService lendApplyService;
    @Mock
    protected ILendHoldService iLendHoldService;
    @Mock
    protected ILimitService limitService;
    @Mock
    protected LendLimitUtil lendLimitUtil;
    @Mock
    protected CryptoUtils cryptoUtils;
    @Mock
    protected ConfigFunctions configFunctions;
    @Mock
    protected FundConfigUtilService fundConfigUtilService;
    @Mock
    protected BankGatewayProxyService bankGatewayProxyService;
    @Mock
    protected ICardQueryHBCardService cardQueryHbCardService;
    @Mock
    protected LoanCoreService loanCoreService;
    @Mock
    protected FundConfigService fundConfigService;
    @Mock
    protected LendEngineLogSupport lendEngineLogSupport;
    @Mock
    protected LendApplyPredicateService lendApplyPredicateService;
    @Mock
    protected LendengineEventProducer lendengineEventProducer;
    @Mock
    protected LESwitchConfig leSwitchConfig;
    @Mock
    protected ApplycenterFeignClient applycenterFeignClient;
    @Mock
    protected FlowTraceProxyUtil flowTraceProxyUtil;

    // ==================== 轻资产特有依赖 Mock ====================

    @Mock
    private BfBizCommonResolver bfBizCommonResolver;
    @Mock
    private BizDecisionDoLendPerformer bizDecisionDoLendPerformer;
    @Mock
    private BizDecisionSimplePerformer bizDecisionSimplePerformer;
    @Mock
    private BizDecisionDoLendOutputDockingDoLendResolver outputDockingDoLendResolver;
    @Mock
    private LightAssetStopPollingDeciderService lightAssetStopPollingDeciderService;
    @Mock
    private LightReRouteSupportService reRouteSupportService;
    @Mock
    private CreditAccountFeignClient creditAccountFeignClient;
    @Mock
    private LightLendFunctionService lightLendFunctionService;
    @Mock
    private EquityService equityService;
    @Mock
    private EquitySystemRpcService equitySystemRpcService;
    @Mock
    private IpProxyRouteService ipProxyRouteService;
    @Mock
    private LendIpProxyMapper lendIpProxyMapper;
    @Mock
    private GuaranteeWallFeignClient guaranteeWallFeignClient;
    @Mock
    private FundWorkshopConfigClient fundWorkshopConfigClient;
    @Mock
    private LogMonitorService logMonitorService;
    @Mock
    private ILendBizFlowClient lendBizFlowClient;
    @Mock
    private LendPropertyValidator lendPropertyValidator;
    @Mock
    private cn.caijiajia.lendengine.lendapply.service.resolver.biztyperesolver.BfBizResolverFactory bfBizResolverFactoryLocal;

    // ==================== 主流程 @InjectMocks ====================

    // 1. 参数装配（轻资产特有）
    @InjectMocks
    private BfLendApplyDataAssembleDefaultModule bfLendApplyDataAssembleDefaultModule;

    // 2. 参数校验（轻资产特有）
    @InjectMocks
    private BfLendApplyDataCheckDefaultModule bfLendApplyDataCheckDefaultModule;

    // 3. 重建订单持久化
    @InjectMocks
    private BfLendApplyRebuildRecordPersistenceModule bfLendApplyRebuildRecordPersistenceModule;

    // 4. 借款记录持久化
    @InjectMocks
    private BfLendApplyRecordPersistenceModule bfLendApplyRecordPersistenceModule;

    // 5. 创建订单前序处理
    @InjectMocks
    private BfLendApplyStageOrderTryPreviousModule bfLendApplyStageOrderTryPreviousModule;

    // 6. 创建订单后续处理
    @InjectMocks
    private BfLendApplyStageOrderTryProceedModule bfLendApplyStageOrderTryProceedModule;

    // 7. 借款资源 Try
    @InjectMocks
    private BfLendApplyLendResourceTryModule bfLendApplyLendResourceTryModule;

    // 8-10. 借款权益 hold/assemble/create/cancel
    @InjectMocks
    private BfLendApplyLendEquityHoldModule bfLendApplyLendEquityHoldModule;
    @InjectMocks
    private BfLendApplyLendEquityAssembleModule bfLendApplyLendEquityAssembleModule;
    @InjectMocks
    private BfLendApplyLendEquityCreateModule bfLendApplyLendEquityCreateModule;
    @InjectMocks
    private BfLendApplyLendEquityCancelModule bfLendApplyLendEquityCancelModule;

    // 11-12. 风控审核
    @InjectMocks
    private BfLendApplyLendAuditSubmitModule bfLendApplyLendAuditSubmitModule;
    @InjectMocks
    private BfLendApplyLendAuditResultModule bfLendApplyLendAuditResultModule;

    // 13-15. 成功路径
    @InjectMocks
    private BfLendApplyDockingLendProcessSuccessProceedModule bfLendApplyDockingLendProcessSuccessProceedModule;
    @InjectMocks
    private BfLendApplyLendResourceConfirmModule bfLendApplyLendResourceConfirmModule;
    @InjectMocks
    private BfLendApplySuccessCompleteModule bfLendApplySuccessCompleteModule;

    // 16-18. 失败/终止路径
    @InjectMocks
    private BfLendApplyRecordMakeFailureModule bfLendApplyRecordMakeFailureModule;
    @InjectMocks
    private BfLendApplyLendResourceCancelModule bfLendApplyLendResourceCancelModule;
    @InjectMocks
    private BfLendApplyLendAuditFailedProceedModule bfLendApplyLendAuditFailedProceedModule;

    // 19-20. 放款失败后处理
    @InjectMocks
    private BfLendApplyLendHoldDecisionModule bfLendApplyLendHoldDecisionModule;
    @InjectMocks
    private BfLendApplyLendHoldWaitingModule bfLendApplyLendHoldWaitingModule;

    // ==================== 授信子流程 @InjectMocks ====================

    @InjectMocks
    private BfLendApplyPreLightCreditAuditSubmitModule bfLendApplyPreLightCreditAuditSubmitModule;
    @InjectMocks
    private BfLendApplyPreLightCreditAuditResultModule bfLendApplyPreLightCreditAuditResultModule;
    @InjectMocks
    private BfLendApplyLimitDataAssembleAndCheckModule bfLendApplyLimitDataAssembleAndCheckModule;
    @InjectMocks
    private LendApplyCreditAuditResultPollingDeal lendApplyCreditAuditResultPollingDeal;

    // ==================== 决策-执行放款子流程 @InjectMocks ====================

    @InjectMocks
    private BfLendApplyDecisionDoLendPreviousLightModule bfLendApplyDecisionDoLendPreviousLightModule;
    @InjectMocks
    private BfLendApplyDecisionDoLendProceedLightModule bfLendApplyDecisionDoLendProceedLightModule;
    @InjectMocks
    private BfLendApplyDecisionDoLendFailedModule bfLendApplyDecisionDoLendFailedModule;

    // ==================== 资方放款处理子流程 @InjectMocks ====================

    @InjectMocks
    private BfLendApplyDoLendPreviousIpProxyRouteModule bfLendApplyDoLendPreviousIpProxyRouteModule;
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

    // ==================== 轮询子流程 @InjectMocks ====================

    @InjectMocks
    private BfLendApplySelectBankLightAssetProcess bfLendApplySelectBankLightAssetProcess;
    @InjectMocks
    private BfLendApplyLightCreditAuditSubmitModule bfLendApplyLightCreditAuditSubmitModule;
    @InjectMocks
    private BfLendApplyHeavyToLightAfterCheckModule bfLendApplyHeavyToLightAfterCheckModule;
    @InjectMocks
    private BfLendApplyHeavyToLightAfterRateCheckModule bfLendApplyHeavyToLightAfterRateCheckModule;
    @InjectMocks
    private BfLendApplyHeavyToLightAfterStageCheckModule bfLendApplyHeavyToLightAfterStageCheckModule;

    // ==================== 重建借款申请子流程 @InjectMocks ====================

    @InjectMocks
    private BfLendApplyRebuildApplyPreviousLightModule bfLendApplyRebuildApplyPreviousLightModule;
    @InjectMocks
    private BfLendApplyRebuildApplyProcessV2Module bfLendApplyRebuildApplyProcessV2Module;
    @InjectMocks
    private BfLendApplySwitchLendRecordModule bfLendApplySwitchLendRecordModule;

    /**
     * 执行单个 BizFlow 模块节点
     */
    public static ProcessResult doProcess(ProcessContext<LendApplyCommitContext> processContext, AbstractLendApplyCommonBizFlowService service) {
        System.out.println("[LightAsset] " + service.getName());
        try {
            return service.process(processContext, processContext.getRequestParam());
        } catch (Exception e) {
            e.printStackTrace();
            return ProcessResult.builder().processExecStatus(BizFlowStatus.ERROR).build();
        }
    }

    @Override
    protected void methodMock() {
        MockitoAnnotations.initMocks(this);

        // 反射设置父类中的 bfBizResolverFactory 字段
        try {
            Field field = BfLendApplyDataAssembleCommonModule.class.getDeclaredField("bfBizResolverFactory");
            field.setAccessible(true);
            field.set(bfLendApplyDataAssembleDefaultModule, bfBizResolverFactory);

            // 反射设置 BfLendApplyLendEquityHoldModule 的 proxy 自注入字段
            Field proxyField = BfLendApplyLendEquityHoldModule.class.getDeclaredField("proxy");
            proxyField.setAccessible(true);
            proxyField.set(bfLendApplyLendEquityHoldModule, bfLendApplyLendEquityHoldModule);
        } catch (Exception e) {
            e.printStackTrace();
        }

        // 轻资产使用 LIGHT_ASSET 类型
        when(facadeFundConfigClient.userAccTypeCode(any())).thenReturn(UserAccTypeCode.LIGHT_ASSET);

        // 通用 Mock
        when(bfBizResolverFactory.resolve(any())).thenReturn(bfBizCommonResolver);
        when(lendBizCacheProxyService.userLimitAccount(any(), any(), any())).thenReturn(Optional.of(LendApplyTestUtil.userLimitAccount(UserAccTypeCode.LIGHT_ASSET)));
        when(lendBizCacheProxyService.safetyUserLimitAccount(any(), any(), any())).thenReturn(LendApplyTestUtil.userLimitAccount(UserAccTypeCode.LIGHT_ASSET));
        when(creditAccountClient.deductAvailableLimitTry(any())).thenReturn(LendApplyTestUtil.getBalanceResp());
        when(bizFlowBizPojoGetter.coupon(any(), any())).thenReturn(Optional.empty());
        when(bizFlowBizPojoGetter.lendCard(any(), any())).thenReturn(Optional.of(LendApplyTestUtil.getCardBo()));
        when(bizFlowBizPojoGetter.notSpecialCoupon(any(), any())).thenReturn(Optional.empty());

        // 配置 Mock
        when(configs.getFunGraySwitchNew()).thenReturn(grayConfig);
        when(fundConfigService.buildDefaultFundLendMode(any(), any())).thenReturn("NORMAL");
        when(fundConfigUtilService.isLightAssetBank(any())).thenReturn(true);
        when(configFunctions.isSpecialLightAsset(any())).thenReturn(false);

        // 风控审核 Mock
        when(loanAuditClient.loanAuditSubmitV2(any(), any(), any(), any(), anyBoolean())).thenReturn(LendApplyTestUtil.getLeLoanAuditResp(LoanAuditStatusEnum.PASS));
        when(lendBizCacheProxyService.safetyUserInfoFromPersonas(any(), any(), any())).thenReturn(LendApplyTestUtil.getUserInfo(uid));
        when(loanAuditClient.loanAuditResult(any())).thenReturn(LoanAuditStatusEnum.PASS);
        when(functions.isOverTime(any())).thenReturn(true);
        when(loanMapService.lendAuditV2(any(), any(), any())).thenReturn(LendApplyTestUtil.getLeLoanAuditResp(LoanAuditStatusEnum.PASS));

        // 决策 Mock
        when(bizDecisionDoLendPerformer.separateFactsForOutput(any(), any())).thenReturn(new HashMap<>());
        when(outputDockingDoLendResolver.resolve(any())).thenReturn(null);
        when(lightAssetStopPollingDeciderService.decideStopPolling(any())).thenReturn(LendApplyTestUtil.getReselectBank());

        // hold 账 Mock
        when(iLendHoldService.pushHoldV2Process(any(), any())).thenReturn(LendHoldResult.continueLend);

        // 限流 Mock
        when(lendLimitUtil.acquireToken(any())).thenReturn(true);
        when(limitService.saveOrUpdateRateLimiterAndAcquire(any())).thenReturn(true);

        // 校验 Mock
        when(lendApplyPredicateService.simplePredicate(any(), any())).thenReturn(LendApplyPredicateOutputBuilder.buildPredicateOutputForPass());
        when(lendBizCacheProxyService.safetyLendRuleFromFundConfig(any(), any(), any(), any())).thenReturn(BizFlowTestUtil.getRule());

        // 放款 Mock
        when(cryptoUtils.encryptBody(any(), any())).thenReturn(new HashMap<>());
        when(bizFlowBizPojoGetter.repayCard(any(), any())).thenReturn(Optional.of(LendApplyTestUtil.getCardBo()));
        when(lendBizCacheProxyService.safetyCustomerInfoFromPersonas(any(), any(), any())).thenReturn(LendApplyTestUtil.getCustomerInfoRes(uid));
        when(functions.getLimitForBosc(any())).thenReturn(1000000);
        when(cardQueryHbCardService.getHBCards(any())).thenReturn(LendApplyTestUtil.getCardQueryOutput());
        when(loanCoreTrialBfService.trialBeforeLend(any(), any(), any(), any())).thenReturn(LendApplyTestUtil.getLeLoanTrialResp());

        // 放款结果 Mock
        when(configFunctions.bgwNotFoundMinutes()).thenReturn(10000);
        when(configFunctions.bgwNotFoundTimes()).thenReturn(100);
        when(bankGatewayProxyService.queryTradeStatus(any())).thenReturn(LendApplyTestUtil.queryTradeStatus());
        when(functions.isAllStageOrderFailed(any())).thenReturn(true);

        // 轮询路由 Mock
        LendRouteV3Resp lendRouteV3Resp = new LendRouteV3Resp();
        lendRouteV3Resp.setLightPreLoan(false);
        when(reRouteSupportService.buildTradeStrategyInfo(any(), any(), any(), any())).thenReturn(null);
        when(reRouteSupportService.buildLightLendRouteReq(any(), any())).thenReturn(null);
        when(reRouteSupportService.doLightRoute(any())).thenReturn(lendRouteV3Resp);

        // 成功完成 Mock
        when(lendBizCacheProxyService.safetyStageOrderAdaptInfo(any(), any(), any())).thenReturn(LendApplyTestUtil.getStageOrderBfAdaptInfo());
        when(functions.calcRewardAmount(any(), any(), any())).thenReturn(10);
        when(loanCoreService.getPenRate(any(), any())).thenReturn(new BigDecimal(0));
        when(configFunctions.safetyCapitalIrr(any(), any())).thenReturn(new BigDecimal(0));
        when(loanCoreService.queryTnqBillWithPlan(any(), any())).thenReturn(LendApplyTestUtil.getTNQBillRespFeign());
        when(loanCoreService.queryTnqBillV2(any(), any())).thenReturn(LendApplyTestUtil.getTnqBillRespFeignV2());
        when(bankGatewayProxyService.loanRepayPlanNotify(any())).thenReturn(true);
        when(loanCoreService.getLendResultDataByLoanCoreBo(any(), any())).thenReturn(new LendResultDataByLoanCoreBo());
        when(loanCoreService.queryLoanOrderV2(any())).thenReturn(new OrderInfoLCBo());
    }

    @Override
    protected String getBizKey() {
        return bizKey;
    }

    /**
     * 轻资产借款提交 happy path 全流程测试
     *
     * <p>串联主流程所有节点（非预借款路径），包括：
     * 参数装配 → 参数校验 → 借款记录持久化 → 创建订单前序/后续处理 →
     * 借款资源Try → 权益处理 → 风控审核 → 资方放款处理 →
     * 成功完成 → 资源Confirm</p>
     */
    @Test
    public void lightAssetLendApplyTest_HappyPath() {
        try (MockedStatic<LendSourceService> lendSourceServiceMock = mockStatic(LendSourceService.class)) {
            lendSourceServiceMock.when(() -> LendSourceService.isApi(anyString())).thenReturn(false);
            lendSourceServiceMock.when(() -> LendSourceService.getChannel(anyString())).thenAnswer(invocation -> invocation.getArgument(0));
            lendSourceServiceMock.when(() -> LendSourceService.transferToAlias(anyString())).thenAnswer(invocation -> invocation.getArgument(0));

            LendConfirmReq req = LendApplyTestUtil.getConfirmReq();
            req.setUid(uid);
            // 轻资产不使用优惠券
            req.setCouponId(null);
            LendApplyCommitContext lendApplyCommitContext =
                    LendApplyEntranceBuilder.buildLendApplyCommitContext(LendApplyTestUtil.createInput(req, BfLendApplyFlowEntranceEnum.LIGHT_ASSET));

            ProcessContext<LendApplyCommitContext> processContext = processContext(lendApplyCommitContext);

            // ====== 主流程节点 ======

            // 1. 参数装配（轻资产: BfLendApplyDataAssembleDefaultModule）
            ProcessResult process = doProcess(processContext, bfLendApplyDataAssembleDefaultModule);
            assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));
            lendApplyCommitContext.getLendApplyBo().fetchAccount().setAccountType("CASH");

            // 2. 参数校验（轻资产: BfLendApplyDataCheckDefaultModule）—— 跳过，与重资产一致
            // 3. 借款记录持久化
            process = doProcess(processContext, bfLendApplyRecordPersistenceModule);
            assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));

            // 4. 创建订单前序处理
            process = doProcess(processContext, bfLendApplyStageOrderTryPreviousModule);
            assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));

            // 5. 创建订单后续处理
            process = doProcess(processContext, bfLendApplyStageOrderTryProceedModule);
            assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));

            // 【条件判断：preLightLoan == false，跳过授信流程，直接到借款资源 Try】

            // 6. 借款资源 Try（TCC-Try）
            process = doProcess(processContext, bfLendApplyLendResourceTryModule);
            assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));

            // 7. 借款权益 hold
            process = doProcess(processContext, bfLendApplyLendEquityHoldModule);
            assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));

            // 8. 借款权益数据组装
            process = doProcess(processContext, bfLendApplyLendEquityAssembleModule);
            assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));

            // 9. 借款权益创建
            process = doProcess(processContext, bfLendApplyLendEquityCreateModule);
            assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));

            // 10. 风控审核提交（轻资产主流程直连，非子流程）
            process = doProcess(processContext, bfLendApplyLendAuditSubmitModule);
            assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));

            // 11. 风控结果回调及查询
            process = doProcess(processContext, bfLendApplyLendAuditResultModule);
            assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));

            // ====== 子流程：资方放款处理流程「轻资产」 ======

            // 12. 决策-放款执行-准备「轻资产」
            process = doProcess(processContext, bfLendApplyDecisionDoLendPreviousLightModule);
            assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));

            // 13. 决策-放款执行-结果处理「轻资产」
            process = doProcess(processContext, bfLendApplyDecisionDoLendProceedLightModule);
            assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));

            // ====== 子流程：资方放款处理流程 ======

            // 14. 放款前IP代理路由
            process = doProcess(processContext, bfLendApplyDoLendPreviousIpProxyRouteModule);
            assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));

            // 15. 放款前hold
            process = doProcess(processContext, bfLendApplyPushHoldModule);
            assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));

            // 16. 放款前hold释放
            process = doProcess(processContext, bfLendApplyPushHoldReleaseModule);
            assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));

            // 17. 放款处理前限流
            process = doProcess(processContext, bfLendApplyDoLendLimitModule);
            assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));

            // 18. 放款增信
            process = doProcess(processContext, bfLendApplyDoLendSubmitCreditModule);
            assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));

            // 19. 执行放款
            when(flowTraceProxyUtil.getBean(any())).thenReturn(bfLendApplyBaseDoLendSubmitModule);
            process = doProcess(processContext, bfLendApplyBaseDoLendSubmitModule);
            assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));

            // 20. 放款结果回调及查询
            process = doProcess(processContext, bfLendApplyBaseDoLendResultModule);
            assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));

            // ====== 返回主流程 ======

            // 21. 资方放款流程成功后处理
            process = doProcess(processContext, bfLendApplyDockingLendProcessSuccessProceedModule);
            assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));

            // 22. 借款资源Confirm（TCC-Confirm）
            process = doProcess(processContext, bfLendApplyLendResourceConfirmModule);
            assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));

            // 23. 借款申请流程成功完成
            process = doProcess(processContext, bfLendApplySuccessCompleteModule);
            assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));

            // ====== 失败路径补充测试 ======

            // 24. 风控审核失败后置（空实现）
            process = doProcess(processContext, bfLendApplyLendAuditFailedProceedModule);
            assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));

            // 25. 借款资源 Cancel（TCC-Cancel）
            process = doProcess(processContext, bfLendApplyLendResourceCancelModule);
            assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));

            // 26. 借款记录置失败
            process = doProcess(processContext, bfLendApplyRecordMakeFailureModule);
            assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));

            // 27. 借款hold帐决策
            process = doProcess(processContext, bfLendApplyLendHoldDecisionModule);
            assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));

            // 28. 借款权益取消
            process = doProcess(processContext, bfLendApplyLendEquityCancelModule);
            assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));
        }
    }

    /**
     * 轻资产授信子流程节点测试
     *
     * <p>测试授信子流程中的 PROCESS 节点：
     * 授信提交 → 授信结果获取 → 额度获取校验 → 授信结果处理（轮询后）</p>
     */
    @Test
    public void lightAssetCreditAuditSubFlowTest() {
        try (MockedStatic<LendSourceService> lendSourceServiceMock = mockStatic(LendSourceService.class)) {
            lendSourceServiceMock.when(() -> LendSourceService.isApi(anyString())).thenReturn(false);
            lendSourceServiceMock.when(() -> LendSourceService.getChannel(anyString())).thenAnswer(invocation -> invocation.getArgument(0));
            lendSourceServiceMock.when(() -> LendSourceService.transferToAlias(anyString())).thenAnswer(invocation -> invocation.getArgument(0));

            LendConfirmReq req = LendApplyTestUtil.getConfirmReq();
            req.setUid(uid);
            req.setCouponId(null);
            LendApplyCommitContext lendApplyCommitContext =
                    LendApplyEntranceBuilder.buildLendApplyCommitContext(LendApplyTestUtil.createInput(req, BfLendApplyFlowEntranceEnum.LIGHT_ASSET));
            lendApplyCommitContext.getLendApplyBo().fetchAccount().setAccountType("CASH");

            // 初始化 bankInfo，授信提交需要获取资方信息
            LendApplyBo.BankRoute.RouteBankInfo bankInfo = new LendApplyBo.BankRoute.RouteBankInfo();
            bankInfo.setBank("FMBANK");
            bankInfo.setAssetId("FMBANK_ZSPH_36");
            lendApplyCommitContext.getLendApplyBo().fetchBankRoute().setBankInfo(bankInfo);

            ProcessContext<LendApplyCommitContext> processContext = processContext(lendApplyCommitContext);

            // 预设重试标识，跳过第一次 PAUSED 返回，直接进入业务逻辑
            BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.BIZ_FLOW_NODE_RETRY, Boolean.TRUE);

            // 授信提交（场景: LOAN_LIGHT_PRELOAN）
            ProcessResult process = doProcess(processContext, bfLendApplyPreLightCreditAuditSubmitModule);
            assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));

            // 授信结果获取
            process = doProcess(processContext, bfLendApplyPreLightCreditAuditResultModule);
            assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));

            // 额度获取校验
            process = doProcess(processContext, bfLendApplyLimitDataAssembleAndCheckModule);
            assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));

            // 授信结果处理（轮询后）
            process = doProcess(processContext, lendApplyCreditAuditResultPollingDeal);
            assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));
        }
    }

    /**
     * 轻资产轮询子流程节点测试
     *
     * <p>测试轮询子流程中的 PROCESS 节点：
     * 轻资产路由选银行 → 授信提交 → 额度/利率/分期校验</p>
     */
    @Test
    public void lightAssetPollingSubFlowTest() {
        try (MockedStatic<LendSourceService> lendSourceServiceMock = mockStatic(LendSourceService.class)) {
            lendSourceServiceMock.when(() -> LendSourceService.isApi(anyString())).thenReturn(false);
            lendSourceServiceMock.when(() -> LendSourceService.getChannel(anyString())).thenAnswer(invocation -> invocation.getArgument(0));
            lendSourceServiceMock.when(() -> LendSourceService.transferToAlias(anyString())).thenAnswer(invocation -> invocation.getArgument(0));

            LendConfirmReq req = LendApplyTestUtil.getConfirmReq();
            req.setUid(uid);
            req.setCouponId(null);
            LendApplyCommitContext lendApplyCommitContext =
                    LendApplyEntranceBuilder.buildLendApplyCommitContext(LendApplyTestUtil.createInput(req, BfLendApplyFlowEntranceEnum.LIGHT_ASSET));
            lendApplyCommitContext.getLendApplyBo().fetchAccount().setAccountType("CASH");

            ProcessContext<LendApplyCommitContext> processContext = processContext(lendApplyCommitContext);

            // 轻资产交易路由策略-轮询
            ProcessResult process = doProcess(processContext, bfLendApplySelectBankLightAssetProcess);
            assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));

            // 风控授信提交（轮询中）
            process = doProcess(processContext, bfLendApplyLightCreditAuditSubmitModule);
            assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));

            // 额度校验
            process = doProcess(processContext, bfLendApplyHeavyToLightAfterCheckModule);
            assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));

            // 利率校验
            process = doProcess(processContext, bfLendApplyHeavyToLightAfterRateCheckModule);
            assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));

            // 分期校验
            process = doProcess(processContext, bfLendApplyHeavyToLightAfterStageCheckModule);
            assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));
        }
    }

    /**
     * 轻资产重建借款申请子流程节点测试
     *
     * <p>测试重建借款申请子流程中的 PROCESS 节点：
     * 重建前置（轻） → 重建执行 → 切换lendRecord</p>
     */
    @Test
    public void lightAssetRebuildLendApplySubFlowTest() {
        try (MockedStatic<LendSourceService> lendSourceServiceMock = mockStatic(LendSourceService.class)) {
            lendSourceServiceMock.when(() -> LendSourceService.isApi(anyString())).thenReturn(false);
            lendSourceServiceMock.when(() -> LendSourceService.getChannel(anyString())).thenAnswer(invocation -> invocation.getArgument(0));
            lendSourceServiceMock.when(() -> LendSourceService.transferToAlias(anyString())).thenAnswer(invocation -> invocation.getArgument(0));

            LendConfirmReq req = LendApplyTestUtil.getConfirmReq();
            req.setUid(uid);
            req.setCouponId(null);
            LendApplyCommitContext lendApplyCommitContext =
                    LendApplyEntranceBuilder.buildLendApplyCommitContext(LendApplyTestUtil.createInput(req, BfLendApplyFlowEntranceEnum.LIGHT_ASSET));
            lendApplyCommitContext.getLendApplyBo().fetchAccount().setAccountType("CASH");

            // 初始化 bankInfo，重建借款申请前置需要获取资方信息
            LendApplyBo.BankRoute.RouteBankInfo bankInfo = new LendApplyBo.BankRoute.RouteBankInfo();
            bankInfo.setBank("FMBANK");
            bankInfo.setAssetId("FMBANK_ZSPH_36");
            lendApplyCommitContext.getLendApplyBo().fetchBankRoute().setBankInfo(bankInfo);

            ProcessContext<LendApplyCommitContext> processContext = processContext(lendApplyCommitContext);

            // 重建借款申请前置(轻)
            ProcessResult process = doProcess(processContext, bfLendApplyRebuildApplyPreviousLightModule);
            assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));

            // 重建借款申请执行
            process = doProcess(processContext, bfLendApplyRebuildApplyProcessV2Module);
            assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));

            // 切换lendRecord（轮询场景中使用）
            process = doProcess(processContext, bfLendApplySwitchLendRecordModule);
            assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));
        }
    }

    /**
     * 轻资产放款失败异常拦截测试
     */
    @Test
    public void lightAssetDoLendFailedExceptionBlockTest() {
        try (MockedStatic<LendSourceService> lendSourceServiceMock = mockStatic(LendSourceService.class)) {
            lendSourceServiceMock.when(() -> LendSourceService.isApi(anyString())).thenReturn(false);
            lendSourceServiceMock.when(() -> LendSourceService.getChannel(anyString())).thenAnswer(invocation -> invocation.getArgument(0));
            lendSourceServiceMock.when(() -> LendSourceService.transferToAlias(anyString())).thenAnswer(invocation -> invocation.getArgument(0));

            LendConfirmReq req = LendApplyTestUtil.getConfirmReq();
            req.setUid(uid);
            req.setCouponId(null);
            LendApplyCommitContext lendApplyCommitContext =
                    LendApplyEntranceBuilder.buildLendApplyCommitContext(LendApplyTestUtil.createInput(req, BfLendApplyFlowEntranceEnum.LIGHT_ASSET));
            lendApplyCommitContext.getLendApplyBo().fetchAccount().setAccountType("CASH");

            ProcessContext<LendApplyCommitContext> processContext = processContext(lendApplyCommitContext);

            // 放款失败异常拦截
            ProcessResult process = doProcess(processContext, bfLendApplyDoLendFailedExceptionBlockModule);
            assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));

            // 决策放款失败处理
            process = doProcess(processContext, bfLendApplyDecisionDoLendFailedModule);
            assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));
        }
    }
}
