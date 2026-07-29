package cn.caijiajia.lendengine.lendapply.bizflow;


import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.contract.common.req.ProductContractCreatedReq;
import cn.caijiajia.flowtrace.aspect.FlowTraceProxyUtil;
import cn.caijiajia.lendengine.bo.TnqBillInfo;
import cn.caijiajia.lendengine.client.delegator.CouponRpc;
import cn.caijiajia.lendengine.common.constant.FundLendModeEnum;
import cn.caijiajia.lendengine.common.req.LendConfirmReq;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.constant.UserAccTypeCode;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommonBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendResultDataByLoanCoreBo;
import cn.caijiajia.lendengine.lendapply.bizflow.process.base.BfLendApplyPlaceholderModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.BfLendApplyLendResourceTryModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.BfLendApplyRecordPersistenceModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.BfLendApplyStageOrderTryPreviousModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.BfLendApplyStageOrderTryProceedModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.dataassemble.BfLendApplyDataAssembleHeavyAssetModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.dataassemble.base.BfLendApplyDataAssembleCommonModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.lendaudit.BfLendApplyLendAuditResultModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.lendaudit.BfLendApplyLendAuditSubmitModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.lendaudit.service.BfLendApplyLendAuditFunctions;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.routebank.BfLendApplyReselectBankPrepareModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.routebank.BfLendApplySelectBankHeavyAssetReselectModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.stageordertry.BfLendApplyStageOrderTryHeavyAssetModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.BfLendApplyDockingLendProcessSuccessProceedModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.BfLendApplyLendResourceConfirmModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.BfLendApplyNotifyDockingOrderInfoModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.BfLendApplySuccessCompleteModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.audit.BfLendApplyDockingLendFailedAuditModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.audit.BfLendApplyDockingLendFailedAuditRejectedModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.decision.dolend.BfLendApplyDecisionDoLendPreviousModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.decision.dolend.BfLendApplyDecisionDoLendProceedHeavyModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.decision.dolend.BfLendApplyDecisionDoLendProceedModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.decision.dolendfailed.BfLendApplyDecisionAfterReselectBankPreviousModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.decision.dolendfailed.BfLendApplyDecisionAfterReselectBankProceedModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.diversion.BfLendApplyHeavyToLightPreviousCheckModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.dolend.BfLendApplyDoLendPreviousModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.dolend.base.BfLendApplyBaseDoLendResultModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.dolend.base.BfLendApplyBaseDoLendSubmitModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.lendhold.BfLendApplyLendHoldDecisionModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.stageorderconfirm.BfLendApplyFocusLoanZhxConfirmModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.stageorderconfirm.BfLendApplyStageOrderConfirmDefaultModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.terminate.BfLendApplyLendResourceCancelModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.terminate.BfLendApplyStageOrderCancelModule;
import cn.caijiajia.lendengine.lendapply.bizflow.util.LendApplyTestUtil;
import cn.caijiajia.lendengine.lendapply.repository.FacadeLendApplySpecialRepository;
import cn.caijiajia.lendengine.lendapply.service.adapter.TransLogMsgAdapter;
import cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyEntranceBuilder;
import cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyPredicateOutputBuilder;
import cn.caijiajia.lendengine.lendapply.service.loancore.focusloancore.FocusLoanCoreService;
import cn.caijiajia.lendengine.lendapply.service.loancore.loancore.LoanCoreStageOrderConfirmService;
import cn.caijiajia.lendengine.lendapply.service.loancore.loancore.LoanCoreStageOrderTryService;
import cn.caijiajia.lendengine.lendapply.service.predicate.impl.FundFeeLimitDefender;
import cn.caijiajia.lendengine.lendapply.service.predicate.impl.FundStageFeeRateDefender;
import cn.caijiajia.lendengine.lendapply.service.predicate.impl.FundSupportProductAndSourceDefender;
import cn.caijiajia.lendengine.lendapply.service.predicate.service.LendApplyPredicateService;
import cn.caijiajia.lendengine.lendapply.service.resolver.biztyperesolver.BfBizResolverFactory;
import cn.caijiajia.lendengine.lendapply.service.resolver.biztyperesolver.impl.BfBizCommonResolver;
import cn.caijiajia.lendengine.lendapply.service.risk.RiskBizCoreService;
import cn.caijiajia.lendengine.lendapply.service.route.decision.BizDecisionDoLendFailedPerformer;
import cn.caijiajia.lendengine.lendapply.service.route.decision.BizDecisionDoLendPerformer;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.resolver.output.BizDecisionDoLendOutputDockingDoLendResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolendfailed.constants.BizDecisionDoLendFailedActionEnum;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolendfailed.resolver.output.BizDecisionDoLendFailedOutputActionResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.service.BizDecisionSimplePerformer;
import cn.caijiajia.lendengine.lendapply.service.route.reselectbank.HeavyAssetStopPollingDeciderService;
import cn.caijiajia.lendengine.lendapply.service.route.selectbank.SelectBankHeavyAssetService;
import cn.caijiajia.lendengine.lendapply.service.route.selectbizflow.constants.BfLendApplyFlowEntranceEnum;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.ILendBizCacheOperation;
import cn.caijiajia.lendengine.lendapply.util.valextend.ValueExtend;
import cn.caijiajia.lendengine.lendcommonservice.service.common.FundConfigUtilService;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LoanMapService;
import cn.caijiajia.lendengine.producer.LendengineProducer;
import cn.caijiajia.lendengine.rpcservice.fundconfig.FundConfigService;
import cn.caijiajia.lendengine.safetyrpc.SafetyRpc;
import cn.caijiajia.lendengine.safetyrpc.client.CreditAccountClient;
import cn.caijiajia.lendengine.safetyrpc.client.LoanAuditClient;
import cn.caijiajia.lendengine.service.esign.IEsignService;
import cn.caijiajia.lendengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.lendengine.service.lend.ILendHoldService;
import cn.caijiajia.lendengine.service.lend.ILimitService;
import cn.caijiajia.lendengine.service.lend.v3.BizFlowTestUtil;
import cn.caijiajia.lendengine.service.lendapply.ILendApplyService;
import cn.caijiajia.lendengine.service.lendapply.LendHoldResult;
import cn.caijiajia.lendengine.service.lendenginelog.LendEngineLogSupport;
import cn.caijiajia.lendengine.service.loan.LoanCoreService;
import cn.caijiajia.lendengine.service.loan.OrderInfoLCBo;
import cn.caijiajia.lendengine.service.querycard.ICardQueryHBCardService;
import cn.caijiajia.lendengine.util.CryptoUtils;
import cn.caijiajia.lendengine.util.LendLimitUtil;
import cn.caijiajia.lendengine.verify.LendApplyVerifyService;
import cn.caijiajia.realrisk.common.constant.LoanAuditStatusEnum;
import cn.caijiajia.tradecommon.tradebase.bo.FunSwitchSmartGrayConfig;
import cn.sunline.gateway.common.bo.BankStageOrderBo;
import cn.sunline.gateway.proxy.FocusLoanCoreGatewayProxyService;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class BfLendApplyHeavyAssetTest extends AbstractBfLendApplyBaseTest {

    @Mock
    protected SafetyRpc safetyRpc;
    @Mock
    protected BfBizResolverFactory bfBizResolverFactory;
    @Mock
    protected ILendBizCacheOperation lendBizCacheOperation;
    @Mock
    protected FacadeLendApplySpecialRepository facadeLendApplySpecialRepository;
    @Mock
    protected LoanCoreStageOrderTryService loanCoreStageOrderTryService;
    @Mock
    protected FundFeeLimitDefender fundFeeLimitDefender;
    @Mock
    protected FundStageFeeRateDefender fundStageFeeRateDefender;
    @Mock
    protected FundSupportProductAndSourceDefender fundSupportProductAndSourceDefender;
    private String bizKey = "LendEngine_LendApply_HeavyAsset_Commit";
    @InjectMocks
    private BfLendApplyDataAssembleHeavyAssetModule bfLendApplyDataAssembleHeavyAssetModule;
    @Mock
    private BfBizCommonResolver bfBizCommonResolver;
    @InjectMocks
    private BfLendApplyRecordPersistenceModule bfLendApplyRecordPersistenceModule;
    @InjectMocks
    private BfLendApplyStageOrderTryPreviousModule bfLendApplyStageOrderTryPreviousModule;
    @InjectMocks
    private BfLendApplyStageOrderTryHeavyAssetModule bfLendApplyStageOrderTryHeavyAssetModule;
    @InjectMocks
    private BfLendApplyStageOrderTryProceedModule bfLendApplyStageOrderTryProceedModule;
    @Mock
    private TransLogMsgAdapter transLogMsgAdapter;
    @InjectMocks
    private BfLendApplyLendResourceTryModule bfLendApplyLendResourceTryModule;
    @Mock
    private CreditAccountClient creditAccountClient;
    @Mock
    private CouponRpc couponRpc;
    @InjectMocks
    private BfLendApplyLendAuditSubmitModule bfLendApplyLendAuditSubmitModule;
    @Mock
    private LoanAuditClient loanAuditClient;
    @Mock
    private LendengineProducer lendengineProducer;
    @Mock
    private Configs configs;
    @Mock
    private IEsignService esignService;
    @Mock
    private FunSwitchSmartGrayConfig grayConfig;
    @InjectMocks
    private BfLendApplyLendAuditResultModule bfLendApplyLendAuditResultModule;
    @Mock
    private BfLendApplyLendAuditFunctions bfLendApplyLendAuditFunctions;
    @InjectMocks
    private BfLendApplyDecisionDoLendPreviousModule bfLendApplyDecisionDoLendPreviousModule;
    @Mock
    private BizDecisionDoLendPerformer bizDecisionDoLendPerformer;
    @Mock
    private BizDecisionSimplePerformer bizDecisionSimplePerformer;
    @InjectMocks
    private BfLendApplyDecisionDoLendProceedHeavyModule bfLendApplyDecisionDoLendProceedModule;
    @Mock
    private BizDecisionDoLendOutputDockingDoLendResolver outputDockingDoLendResolver;
    @Mock
    private LendApplyPredicateService lendApplyPredicateService;

    @InjectMocks
    private BfLendApplyDoLendPreviousModule bfLendApplyDoLendPreviousModule;

    @Mock
    private ILendHoldService iLendHoldService;

    @Mock
    private LendLimitUtil lendLimitUtil;

    @Mock
    private ILimitService limitService;

    @InjectMocks
    private BfLendApplyBaseDoLendSubmitModule bfLendApplyBaseDoLendSubmitModule;

    @Mock
    private CryptoUtils cryptoUtils;

    @Mock
    private ConfigFunctions configFunctions;

    @Mock
    private FundConfigUtilService fundConfigUtilService;

    @InjectMocks
    private BfLendApplyBaseDoLendResultModule bfLendApplyBaseDoLendResultModule;

    @Mock
    private BankGatewayProxyService bankGatewayProxyService;

    @Mock
    private ICardQueryHBCardService cardQueryHbCardService;

    @InjectMocks
    private BfLendApplyReselectBankPrepareModule bfLendApplyReselectBankPrepareModule;

    @InjectMocks
    private BfLendApplySelectBankHeavyAssetReselectModule bfLendApplySelectBankHeavyAssetReselectModule;

    @Mock
    private SelectBankHeavyAssetService selectBankHeavyAssetService;
    @Mock
    private HeavyAssetStopPollingDeciderService heavyAssetStopPollingDeciderService;

    @InjectMocks
    private BfLendApplyDecisionAfterReselectBankPreviousModule bfLendApplyDecisionAfterReselectBankPreviousModule;
    @Mock
    private BizDecisionDoLendFailedPerformer bizDecisionDoLendFailedPerformer;

    @InjectMocks
    private BfLendApplyDecisionAfterReselectBankProceedModule bfLendApplyDecisionAfterReselectBankProceedModule;
    @Mock
    private BizDecisionDoLendFailedOutputActionResolver outputActionResolver;

    @InjectMocks
    private BfLendApplyDockingLendFailedAuditModule bfLendApplyDockingLendFailedAuditModule;
    @Mock
    private LendEngineLogSupport support;

    @Mock
    private RiskBizCoreService riskBizCoreService;

    @InjectMocks
    private BfLendApplyPlaceholderModule bfLendApplyPlaceholderModule;

    @InjectMocks
    private BfLendApplyDockingLendFailedAuditRejectedModule bfLendApplyDockingLendFailedAuditRejectedModule;

    @InjectMocks
    private BfLendApplyHeavyToLightPreviousCheckModule bfLendApplyHeavyToLightPreviousCheckModule;

    @InjectMocks
    private BfLendApplyDockingLendProcessSuccessProceedModule bfLendApplyDockingLendProcessSuccessProceedModule;

    @InjectMocks
    private BfLendApplyLendResourceConfirmModule bfLendApplyLendResourceConfirmModule;

    @InjectMocks
    private BfLendApplyStageOrderConfirmDefaultModule bfLendApplyStageOrderConfirmDefaultModule;

    @Mock
    private LoanCoreStageOrderConfirmService loanCoreStageOrderConfirmService;

    @Mock
    private LoanCoreService loanCoreService;

    @InjectMocks
    private BfLendApplyFocusLoanZhxConfirmModule bfLendApplyFocusLoanZhxConfirmModule;

    @Mock
    private FocusLoanCoreGatewayProxyService focusLoanCoreGatewayProxyService;

    @Mock
    private FocusLoanCoreService focusLoanCoreService;

    @InjectMocks
    private BfLendApplySuccessCompleteModule bfLendApplySuccessCompleteModule;

    @Mock
    private ILendApplyService lendApplyService;

    @Mock
    private LoanMapService loanMapService;

    @InjectMocks
    private BfLendApplyNotifyDockingOrderInfoModule bfLendApplyNotifyDockingOrderInfoModule;

    @InjectMocks
    private BfLendApplyLendResourceCancelModule bfLendApplyLendResourceCancelModule;

    @InjectMocks
    private BfLendApplyStageOrderCancelModule bfLendApplyStageOrderCancelModule;

    @InjectMocks
    private BfLendApplyLendHoldDecisionModule bfLendApplyLendHoldDecisionModule;

    @Mock
    private FlowTraceProxyUtil flowTraceProxyUtil;
    @Mock
    private FundConfigService fundConfigService;

    @Mock
    private LendApplyVerifyService lendApplyVerifyService;

    public static ProcessResult doProcess(ProcessContext<LendApplyCommitContext> processContext, AbstractLendApplyCommonBizFlowService service) {
        System.out.println(service.getName());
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
        Field field = null;
        try {
            field = BfLendApplyDataAssembleCommonModule.class.getDeclaredField("bfBizResolverFactory");
            field.setAccessible(true);
            field.set(bfLendApplyDataAssembleHeavyAssetModule, bfBizResolverFactory);
            field = bfLendApplyDataAssembleHeavyAssetModule.getClass().getDeclaredField("bfBizResolverFactory");
            field.setAccessible(true);
            field.set(bfLendApplyDataAssembleHeavyAssetModule, bfBizResolverFactory);
            Class<BfLendApplyDecisionDoLendProceedModule> bfLendApplyDecisionDoLendProceedModuleClass = BfLendApplyDecisionDoLendProceedModule.class;
        } catch (Exception e) {
            e.printStackTrace();
        }
        when(fundConfigService.buildDefaultFundLendMode(any(), any())).thenReturn(FundLendModeEnum.CUT_LINE_MODE.name());
        when(facadeFundConfigClient.userAccTypeCode(any())).thenReturn(UserAccTypeCode.HEAVY_ASSET);
        when(safetyRpc.queryTnqBillCount(any())).thenReturn(10L);
        when(bfBizResolverFactory.resolve(any())).thenReturn(bfBizCommonResolver);
        when(lendBizCacheProxyService.safetyTnqBillInfo(any(), any(), any())).thenReturn(new TnqBillInfo());
        when(lendBizCacheProxyService.userLimitAccount(any(), any(), any())).thenReturn(Optional.of(LendApplyTestUtil.userLimitAccount(UserAccTypeCode.HEAVY_ASSET)));
        when(lendBizCacheProxyService.safetyUserLimitAccount(any(), any(), any())).thenReturn(LendApplyTestUtil.userLimitAccount(UserAccTypeCode.HEAVY_ASSET));
        when(creditAccountClient.deductAvailableLimitTry(any())).thenReturn(LendApplyTestUtil.getBalanceResp());
        when(bizFlowBizPojoGetter.coupon(any(), any())).thenReturn(Optional.empty());
        when(bizFlowBizPojoGetter.lendCard(any(), any())).thenReturn(Optional.of(LendApplyTestUtil.getCardBo()));
        when(esignService.doProductCreditContractBlock(any(ProductContractCreatedReq.class))).thenReturn(true);
        when(configs.getFunGraySwitchNew()).thenReturn(grayConfig);
        when(loanAuditClient.loanAuditSubmitV2(any(), any(), any(), any(), anyBoolean())).thenReturn(LendApplyTestUtil.getLeLoanAuditResp(LoanAuditStatusEnum.PASS));
        when(lendBizCacheProxyService.safetyUserInfoFromPersonas(any(), any(), any())).thenReturn(LendApplyTestUtil.getUserInfo(uid));
        when(loanAuditClient.loanAuditResult(any())).thenReturn(LoanAuditStatusEnum.PASS);
        when(functions.isOverTime(any())).thenReturn(true);
        when(bizDecisionDoLendPerformer.separateFactsForOutput(any(), any())).thenReturn(new HashMap<>());
        when(outputDockingDoLendResolver.resolve(any())).thenReturn(null);
        when(iLendHoldService.pushHoldV2Process(any(), any())).thenReturn(LendHoldResult.continueLend);
        when(lendLimitUtil.acquireToken(any())).thenReturn(true);
        when(limitService.saveOrUpdateRateLimiterAndAcquire(any())).thenReturn(true);
        when(lendApplyPredicateService.simplePredicate(any(), any())).thenReturn(LendApplyPredicateOutputBuilder.buildPredicateOutputForPass());
        when(lendBizCacheProxyService.safetyLendRuleFromFundConfig(any(), any(), any(), any())).thenReturn(BizFlowTestUtil.getRule());
        // 12
        when(cryptoUtils.encryptBody(any(), any())).thenReturn(new HashMap<>());
        when(bizFlowBizPojoGetter.repayCard(any(), any())).thenReturn(Optional.of(LendApplyTestUtil.getCardBo()));
        when(lendBizCacheProxyService.safetyCustomerInfoFromPersonas(any(), any(), any())).thenReturn(LendApplyTestUtil.getCustomerInfoRes(uid));
        when(functions.getLimitForBosc(any())).thenReturn(1000000);
        when(cardQueryHbCardService.getHBCards(any())).thenReturn(LendApplyTestUtil.getCardQueryOutput());
        when(fundConfigUtilService.isLightAssetBank(any())).thenReturn(false);
        when(configFunctions.isSpecialLightAsset(any())).thenReturn(false);
        when(loanCoreTrialBfService.trialBeforeLend(any(), any(), any(), any())).thenReturn(LendApplyTestUtil.getLeLoanTrialResp());
        when(bizFlowBizPojoGetter.notSpecialCoupon(any(), any())).thenReturn(Optional.empty());
        // 13
        when(configFunctions.bgwNotFoundMinutes()).thenReturn(10000);
        when(configFunctions.bgwNotFoundTimes()).thenReturn(100);
        when(bankGatewayProxyService.queryTradeStatus(any())).thenReturn(LendApplyTestUtil.queryTradeStatus());
        when(loanMapService.lendAuditV2(any(), any(), any())).thenReturn(LendApplyTestUtil.getLeLoanAuditResp(LoanAuditStatusEnum.PASS));

        // 15
        when(heavyAssetStopPollingDeciderService.decideStopPolling(any())).thenReturn(LendApplyTestUtil.getReselectBank());
        when(selectBankHeavyAssetService.selectBankV3(any(), any(), any())).thenReturn(Optional.of(LendApplyTestUtil.getBankSelectedResult()));
        when(selectBankHeavyAssetService.precessForAfterRouteBankV3HeavyAsset(any(), any(), any())).thenReturn(LendApplyTestUtil.getSimpleLendApplyPredicateOutputWithTrace());

        // 17
        Map<String, Object> separateFacts = new HashMap<>();
        when(bizDecisionDoLendFailedPerformer.separateFactsForOutput(any(), any())).thenReturn(separateFacts);
        when(outputActionResolver.resolve(any())).thenReturn(ValueExtend.of(BizDecisionDoLendFailedActionEnum.AUDIT));

        // 18
        when(riskBizCoreService.lendReAudit(any())).thenReturn(LendApplyTestUtil.getLeLendReAuditResp(LoanAuditStatusEnum.PASS));

        // 23
        when(loanCoreStageOrderConfirmService.buildNewConfirmOrderReq(any(), any())).thenReturn(LendApplyTestUtil.getNewConfirmOrderReq());
        when(loanCoreService.queryLoanOrderV2(any())).thenReturn(new OrderInfoLCBo());
        // 24
        when(focusLoanCoreGatewayProxyService.getStageOrder(any())).thenReturn(new BankStageOrderBo());
        // 25
        when(lendBizCacheProxyService.safetyStageOrderAdaptInfo(any(), any(), any())).thenReturn(LendApplyTestUtil.getStageOrderBfAdaptInfo());
        when(functions.calcRewardAmount(any(), any(), any())).thenReturn(10);
        when(loanCoreService.getPenRate(any(), any())).thenReturn(new BigDecimal(0));
        when(configFunctions.safetyCapitalIrr(any(), any())).thenReturn(new BigDecimal(0));
        when(loanCoreService.queryTnqBillWithPlan(any(), any())).thenReturn(LendApplyTestUtil.getTNQBillRespFeign());
        // 26
        when(loanCoreService.queryTnqBillV2(any(), any())).thenReturn(LendApplyTestUtil.getTnqBillRespFeignV2());
        when(bankGatewayProxyService.loanRepayPlanNotify(any())).thenReturn(true);
        when(loanCoreService.getLendResultDataByLoanCoreBo(any(), any())).thenReturn(new LendResultDataByLoanCoreBo());
    }

    @Override
    protected String getBizKey() {
        return bizKey;
    }

    @Test
    public void heavyAssetLendApplyTest() {
        LendConfirmReq req = LendApplyTestUtil.getConfirmReq();
        req.setUid(uid);
        LendApplyCommitContext lendApplyCommitContext =
                LendApplyEntranceBuilder.buildLendApplyCommitContext(LendApplyTestUtil.createInput(req, BfLendApplyFlowEntranceEnum.HEAVY_ASSET));
        // 1. 数据组装
        ProcessContext<LendApplyCommitContext> processContext = processContext(lendApplyCommitContext);
        ProcessResult process = doProcess(processContext, bfLendApplyDataAssembleHeavyAssetModule);
        assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));
        lendApplyCommitContext.getLendApplyBo().fetchAccount().setAccountType("CASH");
        // 2. 数据校验 不做
        // 3. 订单数据持久化
        process = doProcess(processContext, bfLendApplyRecordPersistenceModule);
        assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));
        // 4. 订单前序处理(发送订单创建监控日志信息)
        process = doProcess(processContext, bfLendApplyStageOrderTryPreviousModule);
        assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));
        // 5. 借款订单Try「重资产」(调用loancore创建订单)
        process = doProcess(processContext, bfLendApplyStageOrderTryHeavyAssetModule);
        assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));
        // 6. 创建订单后续操作(订单状态修改为已提交，并持久化数据)
        process = doProcess(processContext, bfLendApplyStageOrderTryProceedModule);
        assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));
        // 7. 借款资源Try(额度锁定，优惠券锁定)
        process = doProcess(processContext, bfLendApplyLendResourceTryModule);
        assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));
        // 8. 风控审核提交
        process = doProcess(processContext, bfLendApplyLendAuditSubmitModule);
        assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));
        // 8. 风控审核结果处理
        process = doProcess(processContext, bfLendApplyLendAuditResultModule);
        assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));
        // 9. 决策-放款执行-准备(策略前输入项准备)
        process = doProcess(processContext, bfLendApplyDecisionDoLendPreviousModule);
        assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));
        // 10. 决策-放款执行-结果处理(策略输出结果处理，结果为空按照true处理)
        process = doProcess(processContext, bfLendApplyDecisionDoLendProceedModule);
        assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));
        // 11. 放款处理前置(hold账，限流)
        process = doProcess(processContext, bfLendApplyDoLendPreviousModule);
        assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));
        // 12. 执行放款(获取各种参数和分期计划，调用资方放款接口)
        when(flowTraceProxyUtil.getBean(any())).thenReturn(bfLendApplyBaseDoLendSubmitModule);
        process = doProcess(processContext, bfLendApplyBaseDoLendSubmitModule);
        assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));
        // 13. 放款结果回调及查询(查询失败次数超过配置或者间隔时间超过配置，置为失败)
        process = doProcess(processContext, bfLendApplyBaseDoLendResultModule);
        assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));
        // 14. 资方重路由准备
        process = doProcess(processContext, bfLendApplyReselectBankPrepareModule);
        assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));
        // 15. 路由资方「重资产」
        LendApplyBo.BankRoute.RouteBankInfo bankInfo = new LendApplyBo.BankRoute.RouteBankInfo();
        bankInfo.setBank("AIBANK");
        bankInfo.setAssetId("AIBANK");
        lendApplyCommitContext.getLendApplyBo().fetchBankRoute().setBankInfo(bankInfo);
        process = doProcess(processContext, bfLendApplySelectBankHeavyAssetReselectModule);
        assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));
        // 16. 决策-资方重路由后-准备(是否进行二次风控策略前置)
        process = doProcess(processContext, bfLendApplyDecisionAfterReselectBankPreviousModule);
        assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));
        // 17. 决策-资方重路由后-结果处理(将是否进行二次风控的结果放在facts内)
        process = doProcess(processContext, bfLendApplyDecisionAfterReselectBankProceedModule);
        assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));
        // 18. 借款失败后风控(二次风控审核)
        when(facadeLendApplySpecialRepository.fetchLendRecordFailedAfterSwitchBank(any(), anyBoolean()))
                .thenReturn(Arrays.asList(LendApplyTestUtil.getLendRecord(lendApplyCommitContext.getLendApplyBo())));
        doNothing().when(support).saveReAudit(any(), any(), any());
        process = doProcess(processContext, bfLendApplyDockingLendFailedAuditModule);
        assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));
        // 19. 资方切换准备
        process = doProcess(processContext, bfLendApplyPlaceholderModule);
        assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));
        // 20. 借款失败后风控拒绝
        process = doProcess(processContext, bfLendApplyDockingLendFailedAuditRejectedModule);
        assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));
        // 21. 重资产导轻资产-前置校验
        process = doProcess(processContext, bfLendApplyHeavyToLightPreviousCheckModule);
        assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));
        // 21. 资方放款流程成功后处理
        process = doProcess(processContext, bfLendApplyDockingLendProcessSuccessProceedModule);
        assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));
        // 22. 借款资源Confirm(额度confirm)
        process = doProcess(processContext, bfLendApplyLendResourceConfirmModule);
        assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));
        // 23. 借款订单Confirm「通用」
        process = doProcess(processContext, bfLendApplyStageOrderConfirmDefaultModule);
        assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));
        // 24. 借款订单confirm(中禾信特殊处理，如果hbStatus为空，需要confirm订单)
        lendApplyCommitContext.getLendApplyBo().fetchLendRecordDataBo().setAssetId("FOCUS_LOAN_ZHX");
        process = doProcess(processContext, bfLendApplyFocusLoanZhxConfirmModule);
        assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));
        // 25. 借款申请流程成功完成(修改费率、修改订单状态为成功、发送消息、发送协议事件触发协议生成)
        process = doProcess(processContext, bfLendApplySuccessCompleteModule);
        assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));
        // 26. 通知docking订单信息(查询订单信息，调用资方接口进行通知)
        process = doProcess(processContext, bfLendApplyNotifyDockingOrderInfoModule);
        assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));


        // 订单失败时处理：
        // 1. 借款资源释放
        process = doProcess(processContext, bfLendApplyLendResourceCancelModule);
        assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));
        // 2. 借款订单取消
        process = doProcess(processContext, bfLendApplyStageOrderCancelModule);
        assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));
        // 3. 借款hold帐决策
    }

}