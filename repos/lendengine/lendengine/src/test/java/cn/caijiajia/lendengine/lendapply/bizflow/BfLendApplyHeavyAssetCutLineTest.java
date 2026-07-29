package cn.caijiajia.lendengine.lendapply.bizflow;

import cn.caijiajia.applycenter.common.constant.cutline.CutLineModeEnum;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.contract.common.req.ProductContractCreatedReq;
import cn.caijiajia.lendengine.bo.TnqBillInfo;
import cn.caijiajia.lendengine.client.delegator.CouponRpc;
import cn.caijiajia.lendengine.common.constant.FundLendModeEnum;
import cn.caijiajia.lendengine.common.req.LendConfirmReq;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.constant.UserAccTypeCode;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommonBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.BfLendApplyLendResourceTryModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.BfLendApplyRecordPersistenceModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.BfLendApplyStageOrderTryPreviousModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.BfLendApplyStageOrderTryProceedModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.dataassemble.BfLendApplyDataAssembleHeavyAssetModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.dataassemble.base.BfLendApplyDataAssembleCommonModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.lendaudit.cutline.BfLendApplyLendAuditInnerResultModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.lendaudit.cutline.BfLendApplyLendAuditInnerSubmitModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.lendaudit.cutline.BfLendApplyLendAuditThirdPartyResultModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.lendaudit.cutline.BfLendApplyLendAuditThirdPartySubmitModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.lendaudit.service.BfLendApplyLendAuditFunctions;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.stageordertry.BfLendApplyStageOrderTryHeavyAssetModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.decision.dolend.BfLendApplyDecisionDoLendPreviousModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.decision.dolend.BfLendApplyDecisionDoLendProceedHeavyModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.decision.dolend.BfLendApplyDecisionDoLendProceedModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.dolend.BfLendApplyDoLendPreviousModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.dolend.base.BfLendApplyBaseDoLendResultModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.dolend.base.BfLendApplyBaseDoLendSubmitModule;
import cn.caijiajia.lendengine.lendapply.bizflow.util.LendApplyTestUtil;
import cn.caijiajia.lendengine.lendapply.repository.FacadeLendApplySpecialRepository;
import cn.caijiajia.lendengine.lendapply.service.adapter.TransLogMsgAdapter;
import cn.caijiajia.lendengine.lendapply.service.cutline.LendApplyCutLineAuditCommonService;
import cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyEntranceBuilder;
import cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyPredicateOutputBuilder;
import cn.caijiajia.lendengine.lendapply.service.loancore.loancore.LoanCoreStageOrderTryService;
import cn.caijiajia.lendengine.lendapply.service.predicate.impl.FundFeeLimitDefender;
import cn.caijiajia.lendengine.lendapply.service.predicate.impl.FundStageFeeRateDefender;
import cn.caijiajia.lendengine.lendapply.service.predicate.impl.FundSupportProductAndSourceDefender;
import cn.caijiajia.lendengine.lendapply.service.predicate.service.LendApplyPredicateService;
import cn.caijiajia.lendengine.lendapply.service.resolver.biztyperesolver.BfBizResolverFactory;
import cn.caijiajia.lendengine.lendapply.service.resolver.biztyperesolver.impl.BfBizCommonResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.BizDecisionDoLendPerformer;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.resolver.output.BizDecisionDoLendOutputDockingDoLendResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.service.BizDecisionSimplePerformer;
import cn.caijiajia.lendengine.lendapply.service.route.selectbizflow.constants.BfLendApplyFlowEntranceEnum;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.ILendBizCacheOperation;
import cn.caijiajia.lendengine.lendcommonservice.service.common.FundConfigUtilService;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LoanMapService;
import cn.caijiajia.lendengine.producer.LendengineProducer;
import cn.caijiajia.lendengine.rpcservice.fundconfig.FundConfigService;
import cn.caijiajia.lendengine.safetyrpc.SafetyRpc;
import cn.caijiajia.lendengine.safetyrpc.client.CreditAccountClient;
import cn.caijiajia.lendengine.safetyrpc.client.CutLineLoanAuditClient;
import cn.caijiajia.lendengine.safetyrpc.client.LoanAuditClient;
import cn.caijiajia.lendengine.safetyrpc.client.dto.LeLoanAuditResp;
import cn.caijiajia.lendengine.service.esign.IEsignService;
import cn.caijiajia.lendengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.lendengine.service.lend.ILendHoldService;
import cn.caijiajia.lendengine.service.lend.ILimitService;
import cn.caijiajia.lendengine.service.lendapply.LendHoldResult;
import cn.caijiajia.lendengine.service.querycard.ICardQueryHBCardService;
import cn.caijiajia.lendengine.util.CryptoUtils;
import cn.caijiajia.lendengine.util.LendLimitUtil;
import cn.caijiajia.realrisk.common.constant.LoanAuditStatusEnum;
import cn.caijiajia.realrisk.common.resp.LoanAuditResp;
import cn.caijiajia.riskbizcore.common.req.LoanAuditReq;
import cn.caijiajia.tradecommon.tradebase.bo.FunSwitchSmartGrayConfig;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.when;

public class BfLendApplyHeavyAssetCutLineTest extends AbstractBfLendApplyBaseTest {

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
    private BfLendApplyLendAuditInnerSubmitModule bfLendApplyLendAuditSubmitModule;
    @InjectMocks
    private BfLendApplyLendAuditThirdPartySubmitModule bfLendApplyLendAuditThirdPartySubmitModule;
    @Mock
    private CutLineLoanAuditClient cutLineLoanAuditClient;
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
    private BfLendApplyLendAuditInnerResultModule bfLendApplyLendAuditResultModule;
    @InjectMocks
    private BfLendApplyLendAuditThirdPartyResultModule bfLendApplyLendAuditThirdPartyResultModule;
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

    @Mock
    private FundConfigService fundConfigService;

    @Mock
    private LendApplyCutLineAuditCommonService lendApplyCutLineAuditCommonService;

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
//            Field predicateServiceList = bfLendApplyDecisionDoLendProceedModuleClass.getDeclaredField("predicateServiceList");
//            predicateServiceList.setAccessible(true);
//
//            predicateServiceList.set(bfLendApplyDecisionDoLendProceedModule, new ArrayList<>());

            field = BfLendApplyLendAuditInnerSubmitModule.class.getDeclaredField("loanMapService");
            field.setAccessible(true);
            field.set(bfLendApplyLendAuditSubmitModule, new LoanMapService());

            field = BfLendApplyLendAuditInnerResultModule.class.getDeclaredField("loanMapService");
            field.setAccessible(true);
            field.set(bfLendApplyLendAuditResultModule, new LoanMapService());

            field = BfLendApplyLendAuditThirdPartySubmitModule.class.getDeclaredField("loanMapService");
            field.setAccessible(true);
            field.set(bfLendApplyLendAuditThirdPartySubmitModule, new LoanMapService());

            field = BfLendApplyLendAuditThirdPartyResultModule.class.getDeclaredField("loanMapService");
            field.setAccessible(true);
            field.set(bfLendApplyLendAuditThirdPartyResultModule, new LoanMapService());
        } catch (Exception e) {
            e.printStackTrace();
        }
        LeLoanAuditResp auditReq = LeLoanAuditResp.of(LoanAuditResp.builder().loanAuditStatus(LoanAuditStatusEnum.AUDIT).refuseReason("风控审核中").build());

        when(fundConfigService.buildDefaultFundLendMode(any(), any())).thenReturn(FundLendModeEnum.CUT_LINE_MODE.name());
        when(facadeFundConfigClient.userAccTypeCode(any())).thenReturn(UserAccTypeCode.HEAVY_ASSET);
        when(safetyRpc.queryTnqBillCount(any())).thenReturn(10L);
        when(bfBizResolverFactory.resolve(any())).thenReturn(bfBizCommonResolver);
        when(lendBizCacheProxyService.safetyTnqBillInfo(any(), any(), any())).thenReturn(new TnqBillInfo());
        when(lendBizCacheProxyService.userLimitAccount(any(), any(), any())).thenReturn(Optional.of(LendApplyTestUtil.userLimitAccount(UserAccTypeCode.HEAVY_ASSET)));
        when(lendBizCacheProxyService.safetyUserLimitAccount(any(), any(), any())).thenReturn(LendApplyTestUtil.userLimitAccount(UserAccTypeCode.HEAVY_ASSET));
        when(creditAccountClient.deductAvailableLimitTry(any())).thenReturn(LendApplyTestUtil.getBalanceResp());
        when(bizFlowBizPojoGetter.coupon(any(), any())).thenReturn(Optional.empty());
        when(cutLineLoanAuditClient.loanAuditInnerSubmit(any(), anyBoolean())).thenReturn(auditReq);
        when(cutLineLoanAuditClient.loanAuditInnerResult(any(), any())).thenReturn(LeLoanAuditResp.of(LoanAuditStatusEnum.PASS.name(), "审核通过", null));
        when(bizFlowBizPojoGetter.lendCard(any(), any())).thenReturn(Optional.of(LendApplyTestUtil.getCardBo()));
        when(esignService.doProductCreditContractBlock(any(ProductContractCreatedReq.class))).thenReturn(true);
        when(configs.getFunGraySwitchNew()).thenReturn(grayConfig);
        when(loanAuditClient.loanAuditSubmitV2(any(), any(), any(), any(), anyBoolean())).thenReturn(LendApplyTestUtil.getLeLoanAuditResp(LoanAuditStatusEnum.PASS));
        when(lendBizCacheProxyService.safetyUserInfoFromPersonas(any(), any(), any())).thenReturn(LendApplyTestUtil.getUserInfo(uid));
        when(lendApplyCutLineAuditCommonService.buildInnerLoanAuditReq(any(), any(), any(), any(), any())).thenReturn(new LoanAuditReq());
        when(lendApplyCutLineAuditCommonService.resolveLoanAuditStatus(any(), any(), any())).thenReturn(LoanAuditStatusEnum.PASS);
        when(lendApplyCutLineAuditCommonService.resolveFundAuditResult(any())).thenReturn(LeLoanAuditResp.of(LoanAuditResp.builder().build()));
        when(loanAuditClient.loanAuditResult(any())).thenReturn(LoanAuditStatusEnum.PASS);
        when(functions.isOverTime(any())).thenReturn(true);
        when(bizDecisionDoLendPerformer.separateFactsForOutput(any(), any())).thenReturn(new HashMap<>());
        when(outputDockingDoLendResolver.resolve(any())).thenReturn(null);
        when(iLendHoldService.pushHoldV2Process(any(), any())).thenReturn(LendHoldResult.pushHold);
        when(lendLimitUtil.acquireToken(any())).thenReturn(true);
        when(limitService.saveOrUpdateRateLimiterAndAcquire(any())).thenReturn(true);
        when(lendApplyPredicateService.simplePredicate(any(), any())).thenReturn(LendApplyPredicateOutputBuilder.buildPredicateOutputForPass());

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
        when(bankGatewayProxyService.queryTradeStatus(any())).thenReturn(LendApplyTestUtil.queryTradeStatusCutLine());
        when(bankGatewayProxyService.loanRepayPlanNotify(any())).thenReturn(true);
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
        lendApplyCommitContext.getLendApplyBo().setCutLineMode(CutLineModeEnum.CUT_LINE_FOCUS_LOAN_MIX_MODE.name());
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

        // 8. 风控审核提交
        process = doProcess(processContext, bfLendApplyLendAuditThirdPartySubmitModule);
        assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));
        // 8. 风控审核结果处理
        process = doProcess(processContext, bfLendApplyLendAuditThirdPartyResultModule);
        assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));

    }

}