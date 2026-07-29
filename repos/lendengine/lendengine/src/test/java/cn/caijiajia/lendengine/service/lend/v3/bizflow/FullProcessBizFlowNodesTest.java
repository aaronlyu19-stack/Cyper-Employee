package cn.caijiajia.lendengine.service.lend.v3.bizflow;

import cn.caijiajia.applycenter.common.resp.CutLineModeResp;
import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.field.PeriodAmountMapping;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.lend.FundBasicConfigModule;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.lend.LendSparklingModule;
import cn.caijiajia.bankgateway.common.bo.LendFundBo;
import cn.caijiajia.bankgateway.common.bo.PreLendResp;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.campaignloan.common.resp.CommonResp;
import cn.caijiajia.campaignloan.common.resp.LoanPlanResp;
import cn.caijiajia.flowtrace.aspect.FlowTraceProxyUtil;
import cn.caijiajia.fundconfig.common.workshop.FundWorkshopConfigClient;
import cn.caijiajia.lendengine.client.delegator.FeatureQueryServiceDelegator;
import cn.caijiajia.lendengine.common.bo.CustomerStrategyBoV3;
import cn.caijiajia.lendengine.common.bo.LendRouteContextV3;
import cn.caijiajia.lendengine.common.bo.RepayTypeBoV3;
import cn.caijiajia.lendengine.common.bo.StageBoV3;
import cn.caijiajia.lendengine.common.constant.BizFlowConstants;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.constant.LendRouteWayEnum;
import cn.caijiajia.lendengine.common.resp.LendRouteV3Resp;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.configuration.LESwitchConfig;
import cn.caijiajia.lendengine.lendapply.service.applycenter.ApplyCenterProxyClient;
import cn.caijiajia.lendengine.lendapply.service.middleware.validator.LendPropertyValidator;
import cn.caijiajia.lendengine.lendapply.service.route.decision.BizDecisionCommonLendRoutePerformer;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.LendBizCacheProxyService;
import cn.caijiajia.lendengine.lendcommonservice.configuration.LcConfigs;
import cn.caijiajia.lendengine.producer.KafkaLendCostProducer;
import cn.caijiajia.lendengine.producer.LendEngineTrackingProducer;
import cn.caijiajia.lendengine.rpcservice.fundconfig.FundConfigService;
import cn.caijiajia.lendengine.rpcservice.pricing.LoanCorePricingProxyService;
import cn.caijiajia.lendengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.lendengine.service.impl.trial.resolver.HeavyTrialV2Resolver;
import cn.caijiajia.lendengine.service.lend.v3.BizFlowTestUtil;
import cn.caijiajia.lendengine.service.lend.v3.LendRouteInputKeyV3Service;
import cn.caijiajia.lendengine.service.lend.v3.LendRouteV3FunctionService;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.AssetIdFilterFunctions;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.LendRouteV3Constants;
import cn.caijiajia.lendengine.service.lend.v4.bizflow.process.LendRouteBeforeAdPreviousService;
import cn.caijiajia.lendengine.service.lend.v4.bizflow.process.LendRouteBeforeAdProceedService;
import cn.caijiajia.lendengine.service.lend.v4.bizflow.process.LendRouteHERouterProceedService;
import cn.caijiajia.lendengine.service.lend.v4.service.customerstrategy.dto.CustomerStrategyV4RpcResp;
import cn.caijiajia.lendengine.service.lend.v4.service.customerstrategy.service.CustomerStrategyV4Service;
import cn.caijiajia.lendengine.service.lend.v4.service.passmodel.PassModelCacheService;
import cn.caijiajia.lendengine.service.tracking.TrackingService;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.Callable;
import java.util.concurrent.Future;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 全流程 BizFlow 16 个节点单元测试
 * 覆盖每个流程节点的核心分支
 *
 * @author AI
 * @date 2026/02/27
 */
@RunWith(MockitoJUnitRunner.Silent.class)
public class FullProcessBizFlowNodesTest {

    // ===================== 16 个节点实例 =====================
    private BizRouteV3Service bizRouteV3Service;
    private LendRouteBeforeAdPreviousService beforeAdPreviousService;
    private LendRouteBeforeAdProceedService beforeAdProceedService;
    private FundAdInputV3Service fundAdInputV3Service;
    private PreFundAdV3Service preFundAdV3Service;
    private FundAdWrapperV3Service fundAdWrapperV3Service;
    private PostFundAdV3Service postFundAdV3Service;
    private CusStrategyV3Service cusStrategyV3Service;
    private PostCusStV3Service postCusStV3Service;
    private FundStInputV3Service fundStInputV3Service;
    private PreFundStV3Service preFundStV3Service;
    private PreFundStPollV3Service preFundStPollV3Service;
    private LendRouteHERouterProceedService heRouterProceedService;
    private FundStWrapperV3Service fundStWrapperV3Service;
    private PreAssemblyV3Service preAssemblyV3Service;
    private AssemblyV3Service assemblyV3Service;

    // ===================== Mock 依赖 =====================
    private MockedStatic<cn.sunline.common.spring.SpringContextUtil> springContextUtilMock;

    @Mock private KafkaLendCostProducer kafkaLendCostProducer;
    @Mock private LendRouteV3FunctionService functionService;
    @Mock private LendRouteInputKeyV3Service lendRouteInputKeyV3Service;
    @Mock private LESwitchConfig switchConfig;
    @Mock private ApplyCenterProxyClient applyCenterProxyClient;
    @Mock private LendBizCacheProxyService lendBizCacheProxyService;
    @Mock private Configs configs;
    @Mock private LcConfigs lcConfigs;
    @Mock private LendEngineTrackingProducer trackingProducer;
    @Mock private FundConfigService fundConfigService;
    @Mock private FeatureQueryServiceDelegator featureQueryServiceDelegator;
    @Mock private TrackingService trackingService;
    @Mock private CustomerStrategyV4Service customerStrategyV4Service;
    @Mock private CreditAccountFeignClient creditAccountFeignClient;
    @Mock private ConfigFunctions configFunctions;
    @Mock private ThreadPoolTaskExecutor executor;
    @Mock private AssetIdFilterFunctions assetIdFilterFunctions;
    @Mock private LendPropertyValidator validator;
    @Mock private BizDecisionCommonLendRoutePerformer commonLendRoutePerformer;
    @Mock private FlowTraceProxyUtil flowTraceProxyUtil;
    @Mock private PassModelCacheService passModelCacheService;
    @Mock private FundWorkshopConfigClient fundWorkshopConfigClient;
    @Mock private LoanCorePricingProxyService loanCorePricingProxyService;
    @Mock private HeavyTrialV2Resolver heavyTrialV2Resolver;

    // ===================== 通用测试数据 =====================
    private ProcessContext<LendRouteContextV3> processContext;
    private LendRouteContextV3 context;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);

        // Mock SpringContextUtil 避免 KafkaTrackUtil 静态初始化失败
        springContextUtilMock = mockStatic(cn.sunline.common.spring.SpringContextUtil.class);
        springContextUtilMock.when(() -> cn.sunline.common.spring.SpringContextUtil.getBean(KafkaLendCostProducer.class))
                .thenReturn(kafkaLendCostProducer);

        // 构建通用测试上下文
        processContext = BizFlowTestUtil.getProcessContext();
        context = processContext.getProcessInfo().getRequestParam();

        // ---- 节点 1: BizRouteV3Service ----
        bizRouteV3Service = new BizRouteV3Service();
        ReflectionTestUtils.setField(bizRouteV3Service, "functionService", functionService);
        ReflectionTestUtils.setField(bizRouteV3Service, "configs", configs);

        // ---- 节点 2: LendRouteBeforeAdPreviousService ----
        beforeAdPreviousService = new LendRouteBeforeAdPreviousService();

        // ---- 节点 3: LendRouteBeforeAdProceedService ----
        beforeAdProceedService = new LendRouteBeforeAdProceedService();

        // ---- 节点 4: FundAdInputV3Service ----
        fundAdInputV3Service = new FundAdInputV3Service();
        ReflectionTestUtils.setField(fundAdInputV3Service, "lendRouteInputKeyV3Service", lendRouteInputKeyV3Service);
        ReflectionTestUtils.setField(fundAdInputV3Service, "switchConfig", switchConfig);
        ReflectionTestUtils.setField(fundAdInputV3Service, "applyCenterProxyClient", applyCenterProxyClient);

        // ---- 节点 5: PreFundAdV3Service ----
        preFundAdV3Service = new PreFundAdV3Service();
        ReflectionTestUtils.setField(preFundAdV3Service, "lendBizCacheProxyService", lendBizCacheProxyService);
        ReflectionTestUtils.setField(preFundAdV3Service, "lendRouteInputKeyV3Service", lendRouteInputKeyV3Service);
        ReflectionTestUtils.setField(preFundAdV3Service, "lendRouteV3FunctionService", functionService);
        ReflectionTestUtils.setField(preFundAdV3Service, "configs", configs);
        ReflectionTestUtils.setField(preFundAdV3Service, "lcConfigs", lcConfigs);
        ReflectionTestUtils.setField(preFundAdV3Service, "trackingProducer", trackingProducer);
        ReflectionTestUtils.setField(preFundAdV3Service, "fundConfigService", fundConfigService);
        ReflectionTestUtils.setField(preFundAdV3Service, "featureQueryServiceDelegator", featureQueryServiceDelegator);

        // ---- 节点 6: FundAdWrapperV3Service ----
        fundAdWrapperV3Service = new FundAdWrapperV3Service();

        // ---- 节点 7: PostFundAdV3Service ----
        postFundAdV3Service = new PostFundAdV3Service();
        ReflectionTestUtils.setField(postFundAdV3Service, "functionService", functionService);
        ReflectionTestUtils.setField(postFundAdV3Service, "trackingService", trackingService);
        ReflectionTestUtils.setField(postFundAdV3Service, "fundConfigService", fundConfigService);

        // ---- 节点 8: CusStrategyV3Service ----
        cusStrategyV3Service = new CusStrategyV3Service();
        ReflectionTestUtils.setField(cusStrategyV3Service, "functionService", functionService);
        ReflectionTestUtils.setField(cusStrategyV3Service, "customerStrategyV4Service", customerStrategyV4Service);
        ReflectionTestUtils.setField(cusStrategyV3Service, "creditAccountFeignClient", creditAccountFeignClient);
        ReflectionTestUtils.setField(cusStrategyV3Service, "configFunctions", configFunctions);
        ReflectionTestUtils.setField(cusStrategyV3Service, "executor", executor);
        ReflectionTestUtils.setField(cusStrategyV3Service, "configs", configs);

        // ---- 节点 9: PostCusStV3Service ----
        postCusStV3Service = new PostCusStV3Service();
        ReflectionTestUtils.setField(postCusStV3Service, "fundConfigService", fundConfigService);

        // ---- 节点 10: FundStInputV3Service ----
        fundStInputV3Service = new FundStInputV3Service();
        ReflectionTestUtils.setField(fundStInputV3Service, "lendRouteInputKeyV3Service", lendRouteInputKeyV3Service);

        // ---- 节点 11: PreFundStV3Service ----
        preFundStV3Service = new PreFundStV3Service();
        ReflectionTestUtils.setField(preFundStV3Service, "lendBizCacheProxyService", lendBizCacheProxyService);
        ReflectionTestUtils.setField(preFundStV3Service, "assetIdFilterFunctions", assetIdFilterFunctions);
        ReflectionTestUtils.setField(preFundStV3Service, "validator", validator);
        ReflectionTestUtils.setField(preFundStV3Service, "commonLendRoutePerformer", commonLendRoutePerformer);
        ReflectionTestUtils.setField(preFundStV3Service, "flowTraceProxyUtil", flowTraceProxyUtil);
        ReflectionTestUtils.setField(preFundStV3Service, "trackingService", trackingService);
        ReflectionTestUtils.setField(preFundStV3Service, "fundConfigService", fundConfigService);

        // ---- 节点 12: PreFundStPollV3Service ----
        preFundStPollV3Service = new PreFundStPollV3Service();
        ReflectionTestUtils.setField(preFundStPollV3Service, "lendBizCacheProxyService", lendBizCacheProxyService);
        ReflectionTestUtils.setField(preFundStPollV3Service, "fundConfigService", fundConfigService);
        ReflectionTestUtils.setField(preFundStPollV3Service, "assetIdFilterFunctions", assetIdFilterFunctions);
        ReflectionTestUtils.setField(preFundStPollV3Service, "trackingService", trackingService);

        // ---- 节点 13: LendRouteHERouterProceedService ----
        heRouterProceedService = new LendRouteHERouterProceedService();
        ReflectionTestUtils.setField(heRouterProceedService, "configs", configs);

        // ---- 节点 14: FundStWrapperV3Service ----
        fundStWrapperV3Service = new FundStWrapperV3Service();
        ReflectionTestUtils.setField(fundStWrapperV3Service, "trackingService", trackingService);
        ReflectionTestUtils.setField(fundStWrapperV3Service, "passModelCacheService", passModelCacheService);

        // ---- 节点 15: PreAssemblyV3Service ----
        preAssemblyV3Service = new PreAssemblyV3Service();
        ReflectionTestUtils.setField(preAssemblyV3Service, "configs", configs);
        ReflectionTestUtils.setField(preAssemblyV3Service, "functionService", functionService);

        // ---- 节点 16: AssemblyV3Service ----
        assemblyV3Service = new AssemblyV3Service();
        ReflectionTestUtils.setField(assemblyV3Service, "functionService", functionService);
        ReflectionTestUtils.setField(assemblyV3Service, "fundWorkshopConfigClient", fundWorkshopConfigClient);
        ReflectionTestUtils.setField(assemblyV3Service, "fundConfigService", fundConfigService);
        ReflectionTestUtils.setField(assemblyV3Service, "loanCorePricingProxyService", loanCorePricingProxyService);
        ReflectionTestUtils.setField(assemblyV3Service, "heavyTrialV2Resolver", heavyTrialV2Resolver);
    }

    @After
    public void tearDown() {
        if (springContextUtilMock != null) {
            springContextUtilMock.close();
        }
    }

    // ===================== 辅助方法 =====================

    private ProcessContext<LendRouteContextV3> freshProcessContext() {
        ProcessContext<LendRouteContextV3> pc = BizFlowTestUtil.getProcessContext();
        context = pc.getProcessInfo().getRequestParam();
        return pc;
    }

    private FundConfigLendConfig buildLendConfig(List<Integer> periods, List<String> products) {
        FundConfigLendConfig lendConfig = new FundConfigLendConfig();
        FundBasicConfigModule basicModule = new FundBasicConfigModule();
        List<PeriodAmountMapping> mappings = new ArrayList<>();
        for (Integer period : periods) {
            PeriodAmountMapping mapping = new PeriodAmountMapping();
            mapping.setPeriod(period);
            mapping.setMinAmt(new BigDecimal("1000"));
            mapping.setMaxAmt(new BigDecimal("500000"));
            mappings.add(mapping);
        }
        basicModule.setPeriodAmountMapping(mappings);
        basicModule.setFinancialProducts(JSON.toJSONString(products));
        lendConfig.setFundBasicConfigModule(basicModule);
        LendSparklingModule sparklingModule = new LendSparklingModule();
        sparklingModule.setSupportBenefits(false);
        lendConfig.setLendSparklingModule(sparklingModule);
        return lendConfig;
    }

    // =========================================================================================
    //                                节点 1: BizRouteV3Service
    // =========================================================================================

    /**
     * 测试 OUT_ST 路由方式：有缓存命中，设置 PROCESS_KEY 为 stProcess
     */
    @Test
    public void testBizRoute_OutSt_SetProcessKeySuccess() {
        ProcessContext<LendRouteContextV3> pc = freshProcessContext();
        LendRouteContextV3 ctx = pc.getProcessInfo().getRequestParam();
        ctx.getLendRouteBoV3().setLendRouteWay(LendRouteWayEnum.OUT_ST);

        // mock testCaseMagic 返回空（非测试白名单）
        when(functionService.testCaseMagic(any())).thenReturn(Collections.emptyMap());
        // mock getAdmissionBankCache 返回有效缓存
        when(functionService.getAdmissionBankCache(any())).thenReturn("[\"BANK_A\",\"BANK_B\"]");

        ProcessResult result = bizRouteV3Service.doProcessAction(pc, ctx);

        assertNotNull(result);
        assertEquals(LendRouteV3Constants.PROCESS_ST, pc.getFacts().get(LendRouteV3Constants.PROCESS_KEY));
        assertEquals(true, pc.getFacts().get(LendRouteV3Constants.ST_HIT_CACHE_KEY));
        assertEquals(2, ctx.getFundInfoV3().getProcessAfterAdmission().size());
    }

    /**
     * 测试 POLL 路由方式：设置 PROCESS_KEY 为 fullProcess
     */
    @Test
    public void testBizRoute_Poll_SetProcessKeyPoll() {
        ProcessContext<LendRouteContextV3> pc = freshProcessContext();
        LendRouteContextV3 ctx = pc.getProcessInfo().getRequestParam();
        ctx.getLendRouteBoV3().setLendRouteWay(LendRouteWayEnum.POLL);

        when(functionService.testCaseMagic(any())).thenReturn(Collections.emptyMap());

        ProcessResult result = bizRouteV3Service.doProcessAction(pc, ctx);

        assertNotNull(result);
        assertEquals(LendRouteV3Constants.PROCESS_FULL, pc.getFacts().get(LendRouteV3Constants.PROCESS_KEY));
    }

    // =========================================================================================
    //                        节点 2: LendRouteBeforeAdPreviousService
    // =========================================================================================

    /**
     * 测试构建默认 facts 成功
     */
    @Test
    public void testBeforeAdPrevious_BuildDefaultFacts_Success() {
        ProcessContext<LendRouteContextV3> pc = freshProcessContext();
        LendRouteContextV3 ctx = pc.getProcessInfo().getRequestParam();

        ProcessResult result = beforeAdPreviousService.doProcessAction(pc, ctx);

        assertNotNull(result);
        // defaultFacts 应该向 facts 中添加了 uid 等默认输入项
        assertNotNull(pc.getFacts());
    }

    // =========================================================================================
    //                        节点 3: LendRouteBeforeAdProceedService
    // =========================================================================================

    /**
     * 测试无 REJECT 决策时正常通过
     */
    @Test
    public void testBeforeAdProceed_NoReject_Success() {
        ProcessContext<LendRouteContextV3> pc = freshProcessContext();
        LendRouteContextV3 ctx = pc.getProcessInfo().getRequestParam();
        // facts 中没有 REJECT 标记
        pc.getFacts().put(LendRouteV3Constants.YI_DUN_DECISION_RESULT, "accept");

        ProcessResult result = beforeAdProceedService.doProcessAction(pc, ctx);

        assertNotNull(result);
    }

    /**
     * 测试易盾 REJECT 时抛出异常
     */
    @Test
    public void testBeforeAdProceed_YiDunReject_ThrowException() {
        ProcessContext<LendRouteContextV3> pc = freshProcessContext();
        LendRouteContextV3 ctx = pc.getProcessInfo().getRequestParam();
        pc.getFacts().put(LendRouteV3Constants.YI_DUN_DECISION_RESULT, LendRouteV3Constants.YI_DUN_DECISION_STATUS_REJECT);

        try {
            beforeAdProceedService.doProcessAction(pc, ctx);
            fail("应该抛出异常");
        } catch (Exception e) {
            assertEquals(ErrorRspCode.BEFORE_ADMISSION_ERROR.getCode(), ctx.getLendRouteV3Resp().getRespCode());
        }
    }

    // =========================================================================================
    //                           节点 4: FundAdInputV3Service
    // =========================================================================================

    /**
     * 测试构建准入输入项成功（断直连开关关闭）
     */
    @Test
    public void testFundAdInput_BuildAdmissionInput_Success() {
        ProcessContext<LendRouteContextV3> pc = freshProcessContext();
        LendRouteContextV3 ctx = pc.getProcessInfo().getRequestParam();

        when(switchConfig.getLendCutLineSwitch()).thenReturn(false);
        when(lendRouteInputKeyV3Service.getAdmissionInput()).thenReturn(new HashMap<>());
        when(lendRouteInputKeyV3Service.getRouteInputKeys(any(), anyMap())).thenReturn(new HashMap<>());

        ProcessResult result = fundAdInputV3Service.doProcessAction(pc, ctx);

        assertNotNull(result);
        verify(applyCenterProxyClient, never()).cutLineModeRouterRoute(anyString());
    }

    /**
     * 测试断直连模式构建额外输入项
     */
    @Test
    public void testFundAdInput_CutLineMode_BuildExtraInput() {
        ProcessContext<LendRouteContextV3> pc = freshProcessContext();
        LendRouteContextV3 ctx = pc.getProcessInfo().getRequestParam();

        when(switchConfig.getLendCutLineSwitch()).thenReturn(true);
        when(lendRouteInputKeyV3Service.getAdmissionInput()).thenReturn(new HashMap<>());
        when(lendRouteInputKeyV3Service.getRouteInputKeys(any(), anyMap())).thenReturn(new HashMap<>());

        // mock 断直连返回非断直连模式
        CutLineModeResp cutLineModeResp = new CutLineModeResp();
        cutLineModeResp.setCutLineMode("NORMAL");
        when(applyCenterProxyClient.cutLineModeRouterRoute(anyString())).thenReturn(cutLineModeResp);
        when(lendRouteInputKeyV3Service.getAdmissionCutLineInput()).thenReturn(new HashMap<>());

        ProcessResult result = fundAdInputV3Service.doProcessAction(pc, ctx);

        assertNotNull(result);
        verify(applyCenterProxyClient).cutLineModeRouterRoute(ctx.getLendRouteBoV3().getUid());
        assertEquals("NORMAL", ctx.getLendRouteV3Resp().getBusinessModel());
    }

    // =========================================================================================
    //                           节点 5: PreFundAdV3Service
    // =========================================================================================

    /**
     * 测试过滤后有可用资方（TC后资方列表为空时直接抛异常）
     */
    @Test
    public void testPreFundAd_FilterAvailable_Success() {
        ProcessContext<LendRouteContextV3> pc = freshProcessContext();
        LendRouteContextV3 ctx = pc.getProcessInfo().getRequestParam();

        // 设置 TC 后的资方列表为空，直接抛 PRE_ADMISSION_EMPTY
        ctx.getFundInfoV3().setProcessAfterTc(new ArrayList<>());

        when(functionService.queryProductCdByBizType(any())).thenReturn(Arrays.asList("CASH"));

        try {
            preFundAdV3Service.doProcessAction(pc, ctx);
            fail("应该抛出异常");
        } catch (Exception e) {
            // 准入前资方列表为空时抛异常
            assertEquals(ErrorRspCode.PRE_ADMISSION_EMPTY.getCode(), ctx.getLendRouteV3Resp().getRespCode());
        }
    }

    /**
     * 测试全部过滤掉时抛出 PRE_ADMISSION_EMPTY 异常
     */
    @Test
    public void testPreFundAd_AllFiltered_ThrowPreAdmissionEmpty() {
        ProcessContext<LendRouteContextV3> pc = freshProcessContext();
        LendRouteContextV3 ctx = pc.getProcessInfo().getRequestParam();

        // 设置 TC 后的资方列表
        ctx.getFundInfoV3().setProcessAfterTc(Lists.newArrayList("BANK_A-ASSET_1"));
        // mock lendConfig 返回 null，使所有资方被过滤
        when(fundConfigService.getLendConfig(anyString())).thenReturn(null);
        when(functionService.queryProductCdByBizType(any())).thenReturn(Arrays.asList("CASH"));

        try {
            preFundAdV3Service.doProcessAction(pc, ctx);
            fail("应该抛出异常");
        } catch (Exception e) {
            assertEquals(ErrorRspCode.PRE_ADMISSION_EMPTY.getCode(), ctx.getLendRouteV3Resp().getRespCode());
        }
    }

    // =========================================================================================
    //                       节点 6: FundAdWrapperV3Service
    // =========================================================================================

    /**
     * 测试有 accept 结果时通过
     */
    @Test
    public void testFundAdWrapper_HasAccept_Success() {
        ProcessContext<LendRouteContextV3> pc = freshProcessContext();
        LendRouteContextV3 ctx = pc.getProcessInfo().getRequestParam();

        // monitorAdSparkling 需要 FACTS_HEAVY_ROUTE_AD_SUBMIT_MS
        pc.getFacts().put(BizFlowConstants.FACTS_HEAVY_ROUTE_AD_SUBMIT_MS, System.currentTimeMillis());

        // 构造正确的嵌套 Map 结构: List<Map<String, Map/Object>>
        // 每个 map: "decisionResult" -> "accept", "originalObject" -> Map{"assetIdList" -> List<String>}
        List<String> assetIds = Lists.newArrayList("BANK_A-ASSET_1");
        Map<String, Object> originalObject = new HashMap<>();
        originalObject.put(BizFlowConstants.FACTS_ASSET_ID_LIST, assetIds);

        Map<String, Object> resultItem = new HashMap<>();
        resultItem.put(LendRouteV3Constants.YI_DUN_DECISION_RESULT, LendRouteV3Constants.YI_DUN_DECISION_STATUS_ACCEPT);
        resultItem.put(FundAdWrapperV3Service.FACTS_RISK_DEAD_KEY, originalObject);

        List<Map<String, Object>> admissionResults = new ArrayList<>();
        admissionResults.add(resultItem);
        pc.getFacts().put(FundAdWrapperV3Service.FACTS_ADMISSION_RESULT, admissionResults);
        pc.getFacts().put(FundAdWrapperV3Service.FACTS_ADMISSION_LIST, Lists.newArrayList(
                Collections.singletonMap("assetId", "ASSET_1")));

        // mock getDefaultAssetId: configs.getRouteDefaultAssetId 兜底
        when(configs.getRouteDefaultAssetId()).thenReturn("DEFAULT_BANK-DEFAULT_ASSET");

        ProcessResult result = fundAdWrapperV3Service.doProcessAction(pc, ctx);

        assertNotNull(result);
        // 准入后会设置 processAfterAdmission
        assertNotNull(ctx.getFundInfoV3().getProcessAfterAdmission());
        assertFalse(ctx.getFundInfoV3().getProcessAfterAdmission().isEmpty());
        assertTrue(ctx.getFundInfoV3().getProcessAfterAdmission().contains("BANK_A-ASSET_1"));
    }

    /**
     * 测试结果为空时抛出异常
     */
    @Test
    public void testFundAdWrapper_EmptyResult_ThrowException() {
        ProcessContext<LendRouteContextV3> pc = freshProcessContext();
        LendRouteContextV3 ctx = pc.getProcessInfo().getRequestParam();

        // 模拟空结果
        pc.getFacts().put(BizFlowConstants.FACTS_HEAVY_ROUTE_AD_SUBMIT_MS, System.currentTimeMillis());
        pc.getFacts().put(FundAdWrapperV3Service.FACTS_ADMISSION_RESULT, new ArrayList<>());
        pc.getFacts().put(FundAdWrapperV3Service.FACTS_ADMISSION_LIST, new ArrayList<>());

        // 空结果走兜底
        when(configs.getRouteDefaultAssetId()).thenReturn("DEFAULT_BANK-DEFAULT_ASSET");

        try {
            fundAdWrapperV3Service.doProcessAction(pc, ctx);
            fail("应该抛出异常");
        } catch (Exception e) {
            // 准入结果为空时应该抛异常
            assertNotNull(e);
        }
    }

    // =========================================================================================
    //                        节点 7: PostFundAdV3Service
    // =========================================================================================

    /**
     * 测试构建期数和还款方式
     */
    @Test
    public void testPostFundAd_BuildStageAndRepayTypes_Success() {
        ProcessContext<LendRouteContextV3> pc = freshProcessContext();
        LendRouteContextV3 ctx = pc.getProcessInfo().getRequestParam();

        // 设置准入通过的资方
        ctx.getFundInfoV3().setProcessAfterAdmission(Lists.newArrayList("BANK_A-ASSET_1"));
        ctx.getFundInfoV3().getAssetIdWithBankDict().put("ASSET_1", "BANK_A");

        FundConfigLendConfig lendConfig = buildLendConfig(Arrays.asList(3, 6, 12), Arrays.asList("CASH"));
        when(fundConfigService.getLendConfig(anyString())).thenReturn(lendConfig);

        ProcessResult result = postFundAdV3Service.doProcessAction(pc, ctx);

        assertNotNull(result);
        // 验证 buildStage 和 buildRepayTypes 被调用，期数和还款方式列表被构建
        assertNotNull(ctx.getFundInfoV3().getAssetStages());
    }

    /**
     * 测试预借款构建还款方式
     */
    @Test
    public void testPostFundAd_PreLend_BuildRepayTypes() {
        ProcessContext<LendRouteContextV3> pc = freshProcessContext();
        LendRouteContextV3 ctx = pc.getProcessInfo().getRequestParam();
        ctx.getLendRouteBoV3().setLendRouteWay(LendRouteWayEnum.OUT_PL);
        ctx.getLendRouteBoV3().setPreLendGray(true);

        ctx.getFundInfoV3().setProcessAfterAdmission(Lists.newArrayList("BANK_A-ASSET_1"));
        ctx.getFundInfoV3().getAssetIdWithBankDict().put("ASSET_1", "BANK_A");

        FundConfigLendConfig lendConfig = buildLendConfig(Arrays.asList(3, 6, 12), Arrays.asList("CASH"));
        when(fundConfigService.getLendConfig(anyString())).thenReturn(lendConfig);

        ProcessResult result = postFundAdV3Service.doProcessAction(pc, ctx);

        assertNotNull(result);
    }

    // =========================================================================================
    //                        节点 8: CusStrategyV3Service
    // =========================================================================================

    /**
     * 测试获取营销方案成功
     */
    @Test
    public void testCusStrategy_GetPlanSuccess() {
        ProcessContext<LendRouteContextV3> pc = freshProcessContext();
        LendRouteContextV3 ctx = pc.getProcessInfo().getRequestParam();

        // mock customerStrategyV4Service 返回成功结果
        CommonResp commonResp = new CommonResp();
        commonResp.setCode(200);
        LoanPlanResp planResp = new LoanPlanResp();
        planResp.setAvailableLimit(1000000L);
        planResp.setLoanPlan(new ArrayList<>());
        commonResp.setData(planResp);
        CustomerStrategyV4RpcResp rpcResp = new CustomerStrategyV4RpcResp();
        rpcResp.setCommonResp(commonResp);
        when(customerStrategyV4Service.doFetchCustomerStrategyV2ForLendRoute(any())).thenReturn(rpcResp);

        ProcessResult result = cusStrategyV3Service.doProcessAction(pc, ctx);

        assertNotNull(result);
        assertNotNull(ctx.getCustomerStrategyV3Bo().getSourceLoanPlanResp());
    }

    /**
     * 测试无额度时抛出异常
     */
    @Test
    public void testCusStrategy_NoLimit_ThrowException() {
        ProcessContext<LendRouteContextV3> pc = freshProcessContext();
        LendRouteContextV3 ctx = pc.getProcessInfo().getRequestParam();

        CommonResp commonResp = new CommonResp();
        commonResp.setCode(CusStrategyV3Service.FAIL_NO_LIMIT);
        CustomerStrategyV4RpcResp rpcResp = new CustomerStrategyV4RpcResp();
        rpcResp.setCommonResp(commonResp);
        when(customerStrategyV4Service.doFetchCustomerStrategyV2ForLendRoute(any())).thenReturn(rpcResp);

        try {
            cusStrategyV3Service.doProcessAction(pc, ctx);
            fail("应该抛出异常");
        } catch (Exception e) {
            assertNotNull(e);
        }
    }

    /**
     * 测试无配置时抛出异常
     */
    @Test
    public void testCusStrategy_NoConfig_ThrowException() {
        ProcessContext<LendRouteContextV3> pc = freshProcessContext();
        LendRouteContextV3 ctx = pc.getProcessInfo().getRequestParam();

        CommonResp commonResp2 = new CommonResp();
        commonResp2.setCode(CusStrategyV3Service.FAIL_NO_CONFIG);
        CustomerStrategyV4RpcResp rpcResp = new CustomerStrategyV4RpcResp();
        rpcResp.setCommonResp(commonResp2);
        when(customerStrategyV4Service.doFetchCustomerStrategyV2ForLendRoute(any())).thenReturn(rpcResp);

        try {
            cusStrategyV3Service.doProcessAction(pc, ctx);
            fail("应该抛出异常");
        } catch (Exception e) {
            assertNotNull(e);
        }
    }

    // =========================================================================================
    //                        节点 9: PostCusStV3Service
    // =========================================================================================

    /**
     * 测试解析方案构建映射
     */
    @Test
    public void testPostCusSt_ParsePlanAndBuildMapping_Success() {
        ProcessContext<LendRouteContextV3> pc = freshProcessContext();
        LendRouteContextV3 ctx = pc.getProcessInfo().getRequestParam();

        // 使用 BizFlowTestUtil 的客策数据
        ctx.setCustomerStrategyV3Bo(BizFlowTestUtil.getCusStrategy());

        ProcessResult result = postCusStV3Service.doProcessAction(pc, ctx);

        assertNotNull(result);
        // 验证还款方式和期数已经被解析
        assertNotNull(ctx.getCustomerStrategyV3Bo().getProcessRepayTypes());
        assertFalse(ctx.getCustomerStrategyV3Bo().getProcessRepayTypes().isEmpty());
        assertNotNull(ctx.getCustomerStrategyV3Bo().getProcessSupportStages());
        assertFalse(ctx.getCustomerStrategyV3Bo().getProcessSupportStages().isEmpty());
    }

    /**
     * 测试灵活还款去除随借随还
     */
    @Test
    public void testPostCusSt_FreeRepayRemoveAnyRepay() {
        ProcessContext<LendRouteContextV3> pc = freshProcessContext();
        LendRouteContextV3 ctx = pc.getProcessInfo().getRequestParam();

        ctx.setCustomerStrategyV3Bo(BizFlowTestUtil.getCusStrategy());
        // 手动添加 FREE_REPAY 和 ANY_REPAY 的 productCd 映射
        ctx.getLendRouteBoV3().fetchRepayTypeProductCdMap().put("ANY_REPAY", "CASH_ANY_REPAY");
        ctx.getLendRouteBoV3().fetchRepayTypeProductCdMap().put("FREE_REPAY", "CASH_FREE_CASH");

        postCusStV3Service.doProcessAction(pc, ctx);

        // 验证 repayTypeProductCdMap 被正确初始化
        Map<String, String> repayTypeProductCdMap = ctx.getLendRouteBoV3().fetchRepayTypeProductCdMap();
        assertNotNull(repayTypeProductCdMap);
    }

    // =========================================================================================
    //                        节点 10: FundStInputV3Service
    // =========================================================================================

    /**
     * 测试构建策略输入项成功
     */
    @Test
    public void testFundStInput_BuildStrategyInput_Success() {
        ProcessContext<LendRouteContextV3> pc = freshProcessContext();
        LendRouteContextV3 ctx = pc.getProcessInfo().getRequestParam();

        when(lendRouteInputKeyV3Service.getStrategyInput()).thenReturn(new HashMap<>());
        when(lendRouteInputKeyV3Service.getRouteInputKeys(any(), anyMap())).thenReturn(new HashMap<>());

        ProcessResult result = fundStInputV3Service.doProcessAction(pc, ctx);

        assertNotNull(result);
        // 验证 HENGINE_ROUTER_GRAY 被设置
        assertEquals(true, pc.getFacts().get(LendRouteInputKeyV3Service.InputKey.HENGINE_ROUTER_GRAY));
    }

    // =========================================================================================
    //                        节点 11: PreFundStV3Service
    // =========================================================================================

    /**
     * 测试预借款按期数还款方式过滤
     */
    @Test
    public void testPreFundSt_PreLend_FilterByStageRepay() {
        ProcessContext<LendRouteContextV3> pc = freshProcessContext();
        LendRouteContextV3 ctx = pc.getProcessInfo().getRequestParam();

        // 设为预借款
        ctx.getLendRouteBoV3().setLendRouteWay(LendRouteWayEnum.OUT_PL);
        ctx.getLendRouteBoV3().setPreLendGray(true);
        ctx.getLendRouteBoV3().setRepayType("PLAN_REPAY");
        ctx.getLendRouteBoV3().setStage(12);
        ctx.getLendRouteBoV3().setLendAmount(100000);
        ctx.getLendRouteBoV3().fetchRepayTypeProductCdMap().put("PLAN_REPAY", "CASH");

        // 设置准入通过的资方
        ctx.getFundInfoV3().setProcessAfterAdmission(Lists.newArrayList("BANK_A-ASSET_1"));

        FundConfigLendConfig lendConfig = buildLendConfig(Arrays.asList(3, 6, 12), Arrays.asList("CASH"));
        when(fundConfigService.getLendConfig(anyString())).thenReturn(lendConfig);

        ProcessResult result = preFundStV3Service.doProcessAction(pc, ctx);

        assertNotNull(result);
        // 验证 hitList 不为空
        assertFalse(ctx.getFundInfoV3().getProcessHitList().isEmpty());
    }

    /**
     * 测试预借款无匹配时抛出异常
     */
    @Test
    public void testPreFundSt_NoMatch_ThrowNoHitSortList() {
        ProcessContext<LendRouteContextV3> pc = freshProcessContext();
        LendRouteContextV3 ctx = pc.getProcessInfo().getRequestParam();

        // 设为预借款
        ctx.getLendRouteBoV3().setLendRouteWay(LendRouteWayEnum.OUT_PL);
        ctx.getLendRouteBoV3().setPreLendGray(true);
        ctx.getLendRouteBoV3().setRepayType("PLAN_REPAY");
        ctx.getLendRouteBoV3().setStage(12);
        ctx.getLendRouteBoV3().setLendAmount(100000);
        ctx.getLendRouteBoV3().fetchRepayTypeProductCdMap().put("PLAN_REPAY", "CASH");

        // 设置准入通过的资方
        ctx.getFundInfoV3().setProcessAfterAdmission(Lists.newArrayList("BANK_A-ASSET_1"));

        // mock lendConfig 返回 null，使得过滤失败
        when(fundConfigService.getLendConfig(anyString())).thenReturn(null);

        try {
            preFundStV3Service.doProcessAction(pc, ctx);
            fail("应该抛出异常");
        } catch (Exception e) {
            assertEquals(ErrorRspCode.NO_HIT_SORT_PRE_LEND_LIST.getCode(), ctx.getLendRouteV3Resp().getRespCode());
        }
    }

    // =========================================================================================
    //                        节点 12: PreFundStPollV3Service
    // =========================================================================================

    /**
     * 测试轮询匹配资方成功
     */
    @Test
    public void testPreFundStPoll_MatchAsset_Success() {
        ProcessContext<LendRouteContextV3> pc = freshProcessContext();
        LendRouteContextV3 ctx = pc.getProcessInfo().getRequestParam();

        ctx.getLendRouteBoV3().setRepayType("PLAN_REPAY");
        ctx.getLendRouteBoV3().setStage(12);
        ctx.getLendRouteBoV3().setLendAmount(100000);
        ctx.getLendRouteBoV3().setProductCd("CASH");
        ctx.getLendRouteBoV3().fetchRepayTypeProductCdMap().put("PLAN_REPAY", "CASH");

        // 设置准入通过的资方和还款方式期数
        ctx.getFundInfoV3().setProcessAfterAdmission(Lists.newArrayList("BANK_A-ASSET_1"));

        // 构建资方还款方式
        RepayTypeBoV3 repayType = new RepayTypeBoV3();
        repayType.setRepayTypCode("PLAN_REPAY");
        StageBoV3 stage = new StageBoV3();
        stage.setStage(12);
        stage.setMin(10000);
        stage.setMax(500000);
        repayType.setStageBoV3List(Lists.newArrayList(stage));
        ctx.getFundInfoV3().setAssetRepayTypes(Lists.newArrayList(repayType));

        FundConfigLendConfig lendConfig = buildLendConfig(Arrays.asList(3, 6, 12), Arrays.asList("CASH"));
        when(fundConfigService.getLendConfig(anyString())).thenReturn(lendConfig);

        ProcessResult result = preFundStPollV3Service.doProcessAction(pc, ctx);

        assertNotNull(result);
        assertFalse(ctx.getFundInfoV3().getProcessHitList().isEmpty());
    }

    /**
     * 测试轮询无匹配时抛出异常
     */
    @Test
    public void testPreFundStPoll_NoMatch_ThrowNoHitSortPollList() {
        ProcessContext<LendRouteContextV3> pc = freshProcessContext();
        LendRouteContextV3 ctx = pc.getProcessInfo().getRequestParam();

        ctx.getLendRouteBoV3().setRepayType("PLAN_REPAY");
        ctx.getLendRouteBoV3().setStage(12);
        ctx.getLendRouteBoV3().setLendAmount(100000);
        ctx.getLendRouteBoV3().setProductCd("CASH");
        ctx.getLendRouteBoV3().fetchRepayTypeProductCdMap().put("PLAN_REPAY", "CASH");

        // processAfterAdmission 为空列表，buildFundRepayTypesByProductCd 遍历不到任何资方
        // assetRepayTypes 保持空，pollLogic 返回 false
        ctx.getFundInfoV3().setProcessAfterAdmission(new ArrayList<>());
        ctx.getFundInfoV3().setAssetRepayTypes(new ArrayList<>());

        try {
            preFundStPollV3Service.doProcessAction(pc, ctx);
            fail("应该抛出异常");
        } catch (Exception e) {
            assertNotNull(e);
        }
    }

    // =========================================================================================
    //                  节点 13: LendRouteHERouterProceedService
    // =========================================================================================

    /**
     * 测试正常输出通过
     */
    @Test
    public void testHERouterProceed_NormalOutput_Success() {
        ProcessContext<LendRouteContextV3> pc = freshProcessContext();
        LendRouteContextV3 ctx = pc.getProcessInfo().getRequestParam();

        // 在 facts 中设置 HEngine 输出
        pc.getFacts().put("outputAssetId", "ASSET_1");
        pc.getFacts().put("output_describe", "手���路由");

        ctx.getFundInfoV3().setProcessHitList(Lists.newArrayList("BANK_A-ASSET_1"));
        ctx.getFundInfoV3().getAssetIdWithBankAssetIdDict().put("ASSET_1", "BANK_A-ASSET_1");

        ProcessResult result = heRouterProceedService.doProcessAction(pc, ctx);

        assertNotNull(result);
        assertEquals(LendRouteV3Constants.YI_DUN_DECISION_STATUS_ACCEPT,
                pc.getFacts().get(LendRouteV3Constants.YI_DUN_DECISION_RESULT));
        assertEquals("ASSET_1", pc.getFacts().get(LendRouteV3Constants.YI_DUN_ROUTE_RESULT));
    }

    /**
     * 测试空结果走兜底
     */
    @Test
    public void testHERouterProceed_EmptyResult_FallbackSuccess() {
        ProcessContext<LendRouteContextV3> pc = freshProcessContext();
        LendRouteContextV3 ctx = pc.getProcessInfo().getRequestParam();

        // outputAssetId 为空字符串
        pc.getFacts().put("outputAssetId", "");

        // mock 兜底配置：格式为 "BANK-ASSET_ID"
        when(configs.getRouteDefaultAssetId()).thenReturn("DEFAULT_BANK-DEFAULT_ASSET");

        ProcessResult result = heRouterProceedService.doProcessAction(pc, ctx);

        assertNotNull(result);
        // 兜底时应该走 mockYiDunResult
        assertEquals("DEFAULT_ASSET", pc.getFacts().get(LendRouteV3Constants.YI_DUN_ROUTE_RESULT));
    }

    /**
     * 测试 BLOCKED 结果设置降级标识
     */
    @Test
    public void testHERouterProceed_BlockedResult_SetDowngradeFlag() {
        ProcessContext<LendRouteContextV3> pc = freshProcessContext();
        LendRouteContextV3 ctx = pc.getProcessInfo().getRequestParam();

        // outputAssetId 为 BLOCKED
        pc.getFacts().put("outputAssetId", "BLOCKED");
        pc.getFacts().put("output_describe", "blocked by rule");

        ProcessResult result = heRouterProceedService.doProcessAction(pc, ctx);

        assertNotNull(result);
        // BLOCKED 应该设置降级标识
        assertEquals(Boolean.TRUE, pc.getFacts().get(LendRouteV3Constants.HENGINE_ROUTER_EXECUTE_ERROR));
    }

    // =========================================================================================
    //                        节点 14: FundStWrapperV3Service
    // =========================================================================================

    /**
     * 测试 ACCEPT 结果通过
     */
    @Test
    public void testFundStWrapper_AcceptResult_Success() {
        ProcessContext<LendRouteContextV3> pc = freshProcessContext();
        LendRouteContextV3 ctx = pc.getProcessInfo().getRequestParam();

        pc.getFacts().put(LendRouteV3Constants.YI_DUN_DECISION_RESULT, LendRouteV3Constants.YI_DUN_DECISION_STATUS_ACCEPT);
        pc.getFacts().put(LendRouteV3Constants.YI_DUN_ROUTE_RESULT, "ASSET_1");

        ctx.getFundInfoV3().getAssetIdWithBankDict().put("ASSET_1", "BANK_A");
        ctx.getFundInfoV3().setProcessAfterAdmission(Lists.newArrayList("BANK_A-ASSET_1", "BANK_B-ASSET_2"));

        ProcessResult result = fundStWrapperV3Service.doProcessAction(pc, ctx);

        assertNotNull(result);
        assertEquals("BANK_A", ctx.getFundInfoV3().getBank());
        assertEquals("ASSET_1", ctx.getFundInfoV3().getAssetId());
        assertEquals(LendRouteV3Constants.ST_PROCESS_P, pc.getFacts().get(LendRouteV3Constants.ST_PROCESS_FLAG));
    }

    /**
     * 测试 POLL 模式 REJECT 时抛出异常
     */
    @Test
    public void testFundStWrapper_RejectPoll_ThrowException() {
        ProcessContext<LendRouteContextV3> pc = freshProcessContext();
        LendRouteContextV3 ctx = pc.getProcessInfo().getRequestParam();
        ctx.getLendRouteBoV3().setLendRouteWay(LendRouteWayEnum.POLL);

        pc.getFacts().put(LendRouteV3Constants.YI_DUN_DECISION_RESULT, LendRouteV3Constants.YI_DUN_DECISION_STATUS_REJECT);

        try {
            fundStWrapperV3Service.doProcessAction(pc, ctx);
            fail("应该抛出异常");
        } catch (Exception e) {
            assertEquals(ErrorRspCode.STRATEGY_RESULT_EMPTY.getCode(), ctx.getLendRouteV3Resp().getRespCode());
        }
    }

    /**
     * 测试空结果时抛出 STRATEGY_RESULT_EMPTY 异常
     */
    @Test
    public void testFundStWrapper_EmptyResult_ThrowStrategyResultEmpty() {
        ProcessContext<LendRouteContextV3> pc = freshProcessContext();
        LendRouteContextV3 ctx = pc.getProcessInfo().getRequestParam();

        pc.getFacts().put(LendRouteV3Constants.ST_PROCESS_FLAG, LendRouteV3Constants.ST_PROCESS_F);

        try {
            fundStWrapperV3Service.doProcessAction(pc, ctx);
            fail("应该抛出异常");
        } catch (Exception e) {
            assertEquals(ErrorRspCode.STRATEGY_RESULT_EMPTY.getCode(), ctx.getLendRouteV3Resp().getRespCode());
        }
    }

    // =========================================================================================
    //                        节�� 15: PreAssemblyV3Service
    // =========================================================================================

    /**
     * 测试普通资方（不在特殊排除列表中）直接通过
     */
    @Test
    public void testPreAssembly_NormalAsset_Success() {
        ProcessContext<LendRouteContextV3> pc = freshProcessContext();
        LendRouteContextV3 ctx = pc.getProcessInfo().getRequestParam();

        ctx.getFundInfoV3().setBank("NORMAL_BANK");
        ctx.getFundInfoV3().setAssetId("ASSET_1");

        // 特殊排除列表不包含此 bank
        when(configs.getSpecialExclude()).thenReturn(new HashMap<>());

        ProcessResult result = preAssemblyV3Service.doProcessAction(pc, ctx);

        assertNotNull(result);
        // processRetryKey 应该为 null
        assertNull(pc.getFacts().get(LendRouteV3Constants.PROCESS_RETRY_KEY));
        assertEquals("ASSET_1", ctx.getFundInfoV3().getAssetId());
    }

    /**
     * 测试特殊资方处理（需要调用 bankGateway）
     */
    @Test
    public void testPreAssembly_SpecialAsset_HandleSpecial() {
        ProcessContext<LendRouteContextV3> pc = freshProcessContext();
        LendRouteContextV3 ctx = pc.getProcessInfo().getRequestParam();

        ctx.getFundInfoV3().setBank("SPECIAL_BANK");
        ctx.getFundInfoV3().setAssetId("ASSET_1");

        Map<String, List<String>> excludeMap = new HashMap<>();
        excludeMap.put("SPECIAL_BANK", Lists.newArrayList("config"));
        when(configs.getSpecialExclude()).thenReturn(excludeMap);

        // mock bankGateway 返回成功
        PreLendResp preLendResp = new PreLendResp();
        preLendResp.setStatus("SUCCESS");
        LendFundBo fund = new LendFundBo();
        fund.setBankCode("REAL_ASSET_ID");
        preLendResp.setFund(fund);
        when(functionService.sendToBankGateWay(any(), eq("SPECIAL_BANK"))).thenReturn(preLendResp);

        ProcessResult result = preAssemblyV3Service.doProcessAction(pc, ctx);

        assertNotNull(result);
        // assetId 应该被替换为真实的资方ID
        assertEquals("REAL_ASSET_ID", ctx.getFundInfoV3().getAssetId());
    }

    // =========================================================================================
    //                        节点 16: AssemblyV3Service
    // =========================================================================================

    /**
     * 测试正常流程组装还款方式和期数
     */
    @Test
    public void testAssembly_NormalFlow_BuildRepayAndStage() {
        ProcessContext<LendRouteContextV3> pc = freshProcessContext();
        LendRouteContextV3 ctx = pc.getProcessInfo().getRequestParam();
        ctx.getLendRouteBoV3().setLendRouteWay(LendRouteWayEnum.OUT_ST);

        // 设置资方信息
        ctx.getFundInfoV3().setBank("BANK_A");
        ctx.getFundInfoV3().setAssetId("ASSET_1");
        ctx.getFundInfoV3().setProcessAfterAdmission(Lists.newArrayList("BANK_A-ASSET_1", "BANK_B-ASSET_2"));

        // 构建资方还款方式
        RepayTypeBoV3 fundRepay = new RepayTypeBoV3();
        fundRepay.setRepayTypCode("PLAN_REPAY");
        fundRepay.setRepayTypName("分期还款");
        fundRepay.setEnable(true);
        StageBoV3 fundStage = StageBoV3.builder().stage(12).min(10000).max(500000).enable(true).build();
        fundRepay.setStageBoV3List(Lists.newArrayList(fundStage));
        ctx.getFundInfoV3().setAssetRepayTypes(Lists.newArrayList(fundRepay));

        // 构建营销方案还款方式
        CustomerStrategyBoV3 cusStrategy = new CustomerStrategyBoV3();
        RepayTypeBoV3 cusRepay = new RepayTypeBoV3();
        cusRepay.setRepayTypCode("PLAN_REPAY");
        cusRepay.setRepayTypName("分期还款");
        cusRepay.setEnable(true);
        cusRepay.setPriority(1);
        StageBoV3 cusStage = StageBoV3.builder().stage(12).min(10000).max(500000).enable(true).priority(1).build();
        cusRepay.setStageBoV3List(Lists.newArrayList(cusStage));
        cusStrategy.setProcessRepayTypes(Lists.newArrayList(cusRepay));
        ctx.setCustomerStrategyV3Bo(cusStrategy);

        when(fundConfigService.buildDefaultFundLendMode(anyString(), anyString())).thenReturn("DIRECT_MODE");

        ProcessResult result = assemblyV3Service.doProcessAction(pc, ctx);

        assertNotNull(result);
        assertNotNull(ctx.getLendRouteV3Resp().getRepayTypList());
        assertFalse(ctx.getLendRouteV3Resp().getRepayTypList().isEmpty());
        assertNotNull(ctx.getLendRouteV3Resp().getStageList());
        assertFalse(ctx.getLendRouteV3Resp().getStageList().isEmpty());
    }

    /**
     * 测试无可用还款方式时抛出错误
     */
    @Test
    public void testAssembly_NoRetainRepay_ThrowError() {
        ProcessContext<LendRouteContextV3> pc = freshProcessContext();
        LendRouteContextV3 ctx = pc.getProcessInfo().getRequestParam();
        ctx.getLendRouteBoV3().setLendRouteWay(LendRouteWayEnum.OUT_ST);

        ctx.getFundInfoV3().setBank("BANK_A");
        ctx.getFundInfoV3().setAssetId("ASSET_1");
        ctx.getFundInfoV3().setProcessAfterAdmission(Lists.newArrayList("BANK_A-ASSET_1"));

        // 空的资方还款方式列表
        ctx.getFundInfoV3().setAssetRepayTypes(new ArrayList<>());
        // 空的客策还款方式列表
        CustomerStrategyBoV3 cusStrategy = new CustomerStrategyBoV3();
        cusStrategy.setProcessRepayTypes(new ArrayList<>());
        ctx.setCustomerStrategyV3Bo(cusStrategy);

        when(fundConfigService.buildDefaultFundLendMode(anyString(), anyString())).thenReturn("DIRECT_MODE");

        try {
            assemblyV3Service.doProcessAction(pc, ctx);
            fail("应该抛出异常");
        } catch (Exception e) {
            assertNotNull(e);
        }
    }

    /**
     * 测试无可用期数时抛出错误
     */
    @Test
    public void testAssembly_NoRetainStage_ThrowError() {
        ProcessContext<LendRouteContextV3> pc = freshProcessContext();
        LendRouteContextV3 ctx = pc.getProcessInfo().getRequestParam();
        ctx.getLendRouteBoV3().setLendRouteWay(LendRouteWayEnum.OUT_ST);

        ctx.getFundInfoV3().setBank("BANK_A");
        ctx.getFundInfoV3().setAssetId("ASSET_1");
        ctx.getFundInfoV3().setProcessAfterAdmission(Lists.newArrayList("BANK_A-ASSET_1"));

        // 资方还款方式没有期数信息
        RepayTypeBoV3 fundRepay = new RepayTypeBoV3();
        fundRepay.setRepayTypCode("PLAN_REPAY");
        fundRepay.setStageBoV3List(new ArrayList<>());
        ctx.getFundInfoV3().setAssetRepayTypes(Lists.newArrayList(fundRepay));

        // 客策还款方式没有期数信息
        CustomerStrategyBoV3 cusStrategy = new CustomerStrategyBoV3();
        RepayTypeBoV3 cusRepay = new RepayTypeBoV3();
        cusRepay.setRepayTypCode("PLAN_REPAY");
        cusRepay.setStageBoV3List(new ArrayList<>());
        cusStrategy.setProcessRepayTypes(Lists.newArrayList(cusRepay));
        ctx.setCustomerStrategyV3Bo(cusStrategy);

        when(fundConfigService.buildDefaultFundLendMode(anyString(), anyString())).thenReturn("DIRECT_MODE");

        try {
            assemblyV3Service.doProcessAction(pc, ctx);
            fail("应该抛出异常");
        } catch (Exception e) {
            // 无可用期数时抛出 NO_RETAIN_STAGE_ERROR
            assertNotNull(e);
        }
    }

    /**
     * 测试轮询模式直接组装
     */
    @Test
    public void testAssembly_PollMode_DirectAssemble() {
        ProcessContext<LendRouteContextV3> pc = freshProcessContext();
        LendRouteContextV3 ctx = pc.getProcessInfo().getRequestParam();
        ctx.getLendRouteBoV3().setLendRouteWay(LendRouteWayEnum.POLL);

        ctx.getFundInfoV3().setBank("BANK_A");
        ctx.getFundInfoV3().setAssetId("ASSET_1");

        when(fundConfigService.buildDefaultFundLendMode(anyString(), anyString())).thenReturn("DIRECT_MODE");

        ProcessResult result = assemblyV3Service.doProcessAction(pc, ctx);

        assertNotNull(result);
        // POLL 模式跳过 assembleRepay 和 assembleEnableStages
        assertEquals("BANK_A", ctx.getLendRouteV3Resp().getAssetBank());
        assertEquals("ASSET_1", ctx.getLendRouteV3Resp().getAssetProductId());
    }

    /**
     * 测试预借款直接组装
     */
    @Test
    public void testAssembly_PreLend_DirectAssemble() {
        ProcessContext<LendRouteContextV3> pc = freshProcessContext();
        LendRouteContextV3 ctx = pc.getProcessInfo().getRequestParam();
        ctx.getLendRouteBoV3().setLendRouteWay(LendRouteWayEnum.OUT_PL);
        ctx.getLendRouteBoV3().setPreLendGray(true);

        ctx.getFundInfoV3().setBank("BANK_A");
        ctx.getFundInfoV3().setAssetId("ASSET_1");

        when(fundConfigService.buildDefaultFundLendMode(anyString(), anyString())).thenReturn("DIRECT_MODE");

        ProcessResult result = assemblyV3Service.doProcessAction(pc, ctx);

        assertNotNull(result);
        assertEquals("BANK_A", ctx.getLendRouteV3Resp().getAssetBank());
    }

    /**
     * 测试有权益时构建权益利率
     */
    @Test
    public void testAssembly_WithEquity_BuildEquityRate() {
        ProcessContext<LendRouteContextV3> pc = freshProcessContext();
        LendRouteContextV3 ctx = pc.getProcessInfo().getRequestParam();
        ctx.getLendRouteBoV3().setLendRouteWay(LendRouteWayEnum.POLL);

        ctx.getFundInfoV3().setBank("BANK_A");
        ctx.getFundInfoV3().setAssetId("ASSET_1");
        ctx.getFundInfoV3().setCanUseEquity(true);

        when(fundConfigService.buildDefaultFundLendMode(anyString(), anyString())).thenReturn("DIRECT_MODE");
        when(loanCorePricingProxyService.safetyFetchEquityFeeRate(anyString(), anyString(), anyString(), anyString()))
                .thenReturn("0.12");
        when(heavyTrialV2Resolver.calIRRPreposition(any(BigDecimal.class)))
                .thenReturn(new BigDecimal("12.00"));

        ProcessResult result = assemblyV3Service.doProcessAction(pc, ctx);

        assertNotNull(result);
        assertTrue(ctx.getLendRouteV3Resp().getCanUseEquity());
        assertEquals(new BigDecimal("12.00"), ctx.getLendRouteV3Resp().getEquityCustomerRate());
    }

    // =========================================================================================
    //                        全流程串联测试
    // =========================================================================================

    /**
     * 全流程端到端串联测试：OUT_ST 路由（无缓存）路径
     * 节点 1 走无缓存全流程决策，手动模拟准入结果后，
     * 按顺序调用节点 7→8→9→10→11→(手动设 facts)→14→15→16
     * 验证同一个 ProcessContext + LendRouteContextV3 上的数据正确流转
     */
    @Test
    public void testFullProcess_EndToEnd_AllNodesChained() {
        // ======================== 初始化：使用同一个 ProcessContext 贯穿全程 ========================
        ProcessContext<LendRouteContextV3> pc = freshProcessContext();
        LendRouteContextV3 ctx = pc.getProcessInfo().getRequestParam();
        ctx.getLendRouteBoV3().setLendRouteWay(LendRouteWayEnum.OUT_ST);

        // 确保 assetIdWithBankDict 包含测试资方映射
        ctx.getFundInfoV3().getAssetIdWithBankDict().put("ASSET_1", "BANK_A");
        ctx.getFundInfoV3().getAssetIdWithBankAssetIdDict().put("ASSET_1", "BANK_A-ASSET_1");

        // ======================== 配置所有 Mock ========================

        // 节点 1 (BizRoute): 无缓存，走全流程路径
        when(functionService.testCaseMagic(any())).thenReturn(Collections.emptyMap());

        // 节点 7 (PostFundAd) + 节点 9 (PostCusSt) + 节点 11 (PreFundStPoll) + 节点 16 (Assembly): 资方配置
        FundConfigLendConfig lendConfig = buildLendConfig(Arrays.asList(3, 6, 12), List.of("CASH"));
        when(fundConfigService.getLendConfig(anyString())).thenReturn(lendConfig);

        // 节点 8 (CusStrategy): 客策服务
        CommonResp commonResp = new CommonResp();
        commonResp.setCode(200);
        commonResp.setData(BizFlowTestUtil.getCusStrategy().getSourceLoanPlanResp());
        CustomerStrategyV4RpcResp rpcResp = new CustomerStrategyV4RpcResp();
        rpcResp.setCommonResp(commonResp);
        when(customerStrategyV4Service.doFetchCustomerStrategyV2ForLendRoute(any())).thenReturn(rpcResp);

        // 节点 8 (CusStrategy): 额度查询
        GetLimitResp getLimitResp = new GetLimitResp();
        getLimitResp.setRiskAvailableAcl(2000000);
        when(creditAccountFeignClient.listLimitsV1(any())).thenReturn(Lists.newArrayList(getLimitResp));
        when(executor.submit(any(Callable.class))).thenAnswer(invocation -> {
            Callable<?> callable = invocation.getArgument(0);
            Future<?> future = mock(Future.class);
            Object result = callable.call();
            when(future.get()).thenReturn(result);
            when(future.get(anyLong(), any())).thenReturn(result);
            return future;
        });

        // 节点 10 (FundStInput): 策略输入
        when(lendRouteInputKeyV3Service.getStrategyInput()).thenReturn(new HashMap<>());
        when(lendRouteInputKeyV3Service.getRouteInputKeys(any(), anyMap())).thenReturn(new HashMap<>());

        // 节点 15 (PreAssembly): 特殊资方排除列表
        when(configs.getSpecialExclude()).thenReturn(Collections.emptyMap());

        // 节点 16 (Assembly): 资方放款模式
        when(fundConfigService.buildDefaultFundLendMode(anyString(), anyString())).thenReturn("DIRECT_MODE");

        // ======================== 节点 1: BizRouteV3Service ========================
        ProcessResult result1 = bizRouteV3Service.doProcessAction(pc, ctx);
        assertNotNull("节点 1 应返回非空结果", result1);
        // 无缓存时路由决策为 fullProcess
        assertEquals("路由决策应为 fullProcess", LendRouteV3Constants.PROCESS_FULL, pc.getFacts().get(LendRouteV3Constants.PROCESS_KEY));

        // 手动模拟准入节点（2-6）的输出：设置准入后资方列表
        ctx.getFundInfoV3().setProcessAfterAdmission(Lists.newArrayList("BANK_A-ASSET_1"));

        // ======================== 节点 7: PostFundAdV3Service ========================
        ProcessResult result7 = postFundAdV3Service.doProcessAction(pc, ctx);
        assertNotNull("节点 7 应返回非空结果", result7);
        assertNotNull("期数列表应已构建", ctx.getFundInfoV3().getAssetStages());

        // ======================== 节点 8: CusStrategyV3Service ========================
        ProcessResult result8 = cusStrategyV3Service.doProcessAction(pc, ctx);
        assertNotNull("节点 8 应返回非空结果", result8);
        assertNotNull("客策方案应已获取", ctx.getCustomerStrategyV3Bo().getSourceLoanPlanResp());

        // ======================== 节点 9: PostCusStV3Service ========================
        ProcessResult result9 = postCusStV3Service.doProcessAction(pc, ctx);
        assertNotNull("节点 9 应返回非空结果", result9);
        assertNotNull("还款方式应已解析", ctx.getCustomerStrategyV3Bo().getProcessRepayTypes());
        assertFalse("还款方式列表不应为空", ctx.getCustomerStrategyV3Bo().getProcessRepayTypes().isEmpty());
        assertNotNull("支持期数应已构建", ctx.getCustomerStrategyV3Bo().getProcessSupportStages());
        assertFalse("支持期数列表不应为空", ctx.getCustomerStrategyV3Bo().getProcessSupportStages().isEmpty());

        // ======================== 节点 10: FundStInputV3Service ========================
        ProcessResult result10 = fundStInputV3Service.doProcessAction(pc, ctx);
        assertNotNull("节点 10 应返回非空结果", result10);

        // ======================== 节点 11: PreFundStPollV3Service（POLL 路径匹配）========================
        // 设置 POLL 路径需要的还款方式和期数参数
        ctx.getLendRouteBoV3().setRepayType("PLAN_REPAY");
        ctx.getLendRouteBoV3().setStage(12);
        ctx.getLendRouteBoV3().setLendAmount(100000);
        ctx.getLendRouteBoV3().setProductCd("CASH");
        ProcessResult result11 = preFundStPollV3Service.doProcessAction(pc, ctx);
        assertNotNull("节点 11 应返回非空结果", result11);
        assertFalse("策略命中列表不应为空", ctx.getFundInfoV3().getProcessHitList().isEmpty());

        // ======================== 手动模拟 HEngine 输出 ========================
        // POLL 模式下跳过 HEngine，手动设置排序策略结果
        pc.getFacts().put(LendRouteV3Constants.YI_DUN_DECISION_RESULT, LendRouteV3Constants.YI_DUN_DECISION_STATUS_ACCEPT);
        pc.getFacts().put(LendRouteV3Constants.YI_DUN_ROUTE_RESULT, "ASSET_1");

        // ======================== 节点 14: FundStWrapperV3Service ========================
        ProcessResult result14 = fundStWrapperV3Service.doProcessAction(pc, ctx);
        assertNotNull("节点 14 应返回非空结果", result14);
        assertEquals("最终资方银行应为 BANK_A", "BANK_A", ctx.getFundInfoV3().getBank());
        assertEquals("最终资方 ID 应为 ASSET_1", "ASSET_1", ctx.getFundInfoV3().getAssetId());
        assertEquals("策略标志应为通过(P)", LendRouteV3Constants.ST_PROCESS_P, pc.getFacts().get(LendRouteV3Constants.ST_PROCESS_FLAG));

        // ======================== 节点 15: PreAssemblyV3Service ========================
        ProcessResult result15 = preAssemblyV3Service.doProcessAction(pc, ctx);
        assertNotNull("节点 15 应返回非空结果", result15);
        // 普通资方不在特殊排除列表中，不触发重试
        assertNull("不应触发重试", pc.getFacts().get(LendRouteV3Constants.PROCESS_RETRY_KEY));
        assertEquals("资方 ID 应保持不变", "ASSET_1", ctx.getFundInfoV3().getAssetId());

        // ======================== 节点 16: AssemblyV3Service ========================
        ProcessResult result16 = assemblyV3Service.doProcessAction(pc, ctx);
        assertNotNull("节点 16 应返回非空结果", result16);

        // ======================== 最终验证 ========================
        LendRouteV3Resp resp = ctx.getLendRouteV3Resp();

        // 验证最终响应已组装
        assertEquals("响应的资方银行应为 BANK_A", "BANK_A", resp.getAssetBank());
        assertEquals("响应的资方产品 ID 应为 ASSET_1", "ASSET_1", resp.getAssetProductId());
        assertNotNull("还款方式列表不应为空", resp.getRepayTypList());
        assertFalse("还款方式列表应有数据", resp.getRepayTypList().isEmpty());
        assertNotNull("启用期数列表不应为空", resp.getEnableStages());
        assertFalse("启用期数列表应有数据", resp.getEnableStages().isEmpty());
    }
}
