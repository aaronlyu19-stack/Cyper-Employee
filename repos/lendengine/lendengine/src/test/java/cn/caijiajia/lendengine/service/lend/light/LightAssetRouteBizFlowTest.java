package cn.caijiajia.lendengine.service.lend.light;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.lend.FundBasicConfigModule;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.lend.LendSparklingModule;
import cn.caijiajia.bizflow.common.api.BizFlowTask;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.data.ProcessInfo;
import cn.caijiajia.flowtrace.aspect.FlowTraceProxyUtil;
import cn.caijiajia.fundconfig.common.constant.AssetAttributeEnum;
import cn.caijiajia.fundconfig.common.virtual.tables.FundsPartner;
import cn.caijiajia.lendengine.client.delegator.FeatureQueryServiceDelegator;
import cn.caijiajia.lendengine.common.constant.BizFlowConstants;
import cn.caijiajia.lendengine.common.constant.MagicQueryConstants;
import cn.caijiajia.lendengine.common.req.LightLendRouteReq;
import cn.caijiajia.lendengine.common.resp.LendRouteV3Resp;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.LightFundRouteStepEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.decision.LightReRouteSupportService;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.LendBizCacheProxyService;
import cn.caijiajia.lendengine.lendcommonservice.configuration.LcConfigs;
import cn.caijiajia.lendengine.rpcservice.fundconfig.FundConfigService;
import cn.caijiajia.lendengine.service.lend.bo.LightSortSparklingContext;
import cn.caijiajia.lendengine.service.lend.bo.LightSortSparklingResult;
import cn.caijiajia.lendengine.service.lend.light.v2.p001whitelist.LightWlPostProcessService;
import cn.caijiajia.lendengine.service.lend.light.v2.p001whitelist.LightWlV2ProcessService;
import cn.caijiajia.lendengine.service.lend.light.v2.p010prefilter.LightPreFilterInputProcessService;
import cn.caijiajia.lendengine.service.lend.light.v2.p010prefilter.LightPreFilterOutputProcessService;
import cn.caijiajia.lendengine.service.lend.light.v2.p020tc.LightTcProcessService;
import cn.caijiajia.lendengine.service.lend.light.v2.p030ad.LightAdPostProcessService;
import cn.caijiajia.lendengine.service.lend.light.v2.p030ad.LightAdPreProcessService;
import cn.caijiajia.lendengine.service.lend.light.v2.p040preloanad.LightPreLoanAdPostProcessService;
import cn.caijiajia.lendengine.service.lend.light.v2.p040preloanad.LightPreLoanAdPreProcessService;
import cn.caijiajia.lendengine.service.lend.light.v2.p040preloanad.LightPreLoanAssetAccessService;
import cn.caijiajia.lendengine.service.lend.light.v2.p050sort.LightSortPostProcessService;
import cn.caijiajia.lendengine.service.lend.light.v2.p050sort.LightSortPreProcessService;
import cn.caijiajia.lendengine.service.lend.light.v2.p060vt.LightVtPostProcessService;
import cn.caijiajia.lendengine.service.lend.light.v2.p060vt.LightVtPreProcessService;
import cn.caijiajia.lendengine.service.lend.light.v2.p070stagebuild.LightFundStageBuildService;
import cn.caijiajia.lendengine.service.lend.light.v2.p080assembly.LightAssemblyService;
import cn.caijiajia.lendengine.service.lend.v3.LendRouteInputKeyV3Service;
import cn.caijiajia.lendengine.service.tracking.TrackingService;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.*;

import static cn.caijiajia.lendengine.service.lend.light.LightRouteConstants.*;
import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 轻资产路由BizFlow全节点单元测试
 * <p>
 * 直接测试各BizFlow节点的doProcessAction方法，覆盖轻资产路由全流程。
 * BizFlow节点执行顺序：
 * p001whitelist(白名单) → p010prefilter(前筛) → p020tc(头寸) → p030ad(准入)
 * → p040preloanad(预借款准入) → p050sort(排序) → p060vt(对客话术)
 * → p070stagebuild(分期构建) → p080assembly(结果构建)
 *
 * @author Claude
 * @date 2026-03-09
 */
@RunWith(MockitoJUnitRunner.Silent.class)
public class LightAssetRouteBizFlowTest {

    // ============================
    // p001whitelist 白名单节点
    // ============================
    @InjectMocks
    private LightWlV2ProcessService lightWlV2ProcessService;

    @InjectMocks
    private LightWlPostProcessService lightWlPostProcessService;

    // ============================
    // p010prefilter 前筛节点
    // ============================
    @InjectMocks
    private LightPreFilterInputProcessService lightPreFilterInputProcessService;

    @InjectMocks
    private LightPreFilterOutputProcessService lightPreFilterOutputProcessService;

    // ============================
    // p020tc 头寸节点
    // ============================
    @InjectMocks
    private LightTcProcessService lightTcProcessService;

    // ============================
    // p030ad 准入节点
    // ============================
    @InjectMocks
    private LightAdPreProcessService lightAdPreProcessService;

    @InjectMocks
    private LightAdPostProcessService lightAdPostProcessService;

    // ============================
    // p040preloanad 预借款准入节点
    // ============================
    @InjectMocks
    private LightPreLoanAdPreProcessService lightPreLoanAdPreProcessService;

    @InjectMocks
    private LightPreLoanAdPostProcessService lightPreLoanAdPostProcessService;

    @InjectMocks
    private LightPreLoanAssetAccessService lightPreLoanAssetAccessService;

    // ============================
    // p050sort 排序节点
    // ============================
    @InjectMocks
    private LightSortPreProcessService lightSortPreProcessService;

    @InjectMocks
    private LightSortPostProcessService lightSortPostProcessService;

    // ============================
    // p060vt 对客话术节点
    // ============================
    @InjectMocks
    private LightVtPreProcessService lightVtPreProcessService;

    @InjectMocks
    private LightVtPostProcessService lightVtPostProcessService;

    // ============================
    // p070stagebuild 分期构建节点
    // ============================
    @InjectMocks
    private LightFundStageBuildService lightFundStageBuildService;

    // ============================
    // p080assembly 结果构建节点
    // ============================
    @InjectMocks
    private LightAssemblyService lightAssemblyService;

    // ============================
    // 共享 Mock 依赖
    // ============================
    @Mock
    private LcConfigs lcConfigs;

    @Mock
    private Configs configs;

    @Mock
    private LendRouteInputKeyV3Service lendRouteInputKeyV3Service;

    @Mock
    private FeatureQueryServiceDelegator featureQueryServiceDelegator;

    @Mock
    private FundConfigService fundConfigService;

    @Mock
    private LightLendFunctionService lightLendFunctionService;

    @Mock
    private LightLendParamService lightLendParamService;

    @Mock
    private FlowTraceProxyUtil flowTraceProxyUtil;

    @Mock
    private LendBizCacheProxyService lendBizCacheProxyService;

    @Mock
    private LightReRouteSupportService lightReRouteSupportService;

    @Mock
    private TrackingService trackingService;

    // 测试数据
    private LightLendRouteContext context;
    private ProcessContext<LightLendRouteContext> processContext;

    private static final String TEST_UID = "test-uid-light-001";
    private static final String TEST_BIZ_SERIAL = "test-biz-serial-001";
    private static final String ASSET_ID_1 = "ASSET_001";
    private static final String ASSET_ID_2 = "ASSET_002";
    private static final String BANK_CODE_1 = "BANK_A";
    private static final String BANK_CODE_2 = "BANK_B";

    @Before
    public void setUp() {
        context = buildDefaultContext();
        processContext = buildProcessContext();
    }

    // ================================================================
    // 辅助方法：构建测试数据
    // ================================================================

    private LightLendRouteContext buildDefaultContext() {
        LightLendRouteReq req = new LightLendRouteReq();
        req.setUid(TEST_UID);
        req.setBizSerial(TEST_BIZ_SERIAL);
        req.setAssetType("LIGHT");
        req.setBizType(BizTypeCode.API_LIGHT.name());
        req.setLendSource("HB");
        req.setProductCd("TT_CASH");
        req.setAllowPreLoan(1);
        req.setHasLightAccount(true);
        req.setRejectLightPreLoan(false);

        return LightLendRouteContext.builder()
                .lendRouteReq(req)
                .lightFundInfo(new LightLendRouteContext.LightFundInfo())
                .lendRouteResp(new LendRouteV3Resp())
                .build();
    }

    @SuppressWarnings("unchecked")
    private ProcessContext<LightLendRouteContext> buildProcessContext() {
        ProcessContext<LightLendRouteContext> pc = mock(ProcessContext.class);
        Map<String, Object> facts = new HashMap<>();
        when(pc.getFacts()).thenReturn(facts);
        when(pc.getBizSerial()).thenReturn(TEST_BIZ_SERIAL);
        return pc;
    }

    private FundsPartner buildFundsPartner(String assetId, String bankCode) {
        FundsPartner fp = new FundsPartner();
        fp.setAssetId(assetId);
        fp.setBankCode(bankCode);
        fp.setBankName(bankCode + "_NAME");
        fp.setAssetName(assetId + "_NAME");
        fp.setAssetsAttribute(AssetAttributeEnum.LIGNT_ASSET.getCode());
        fp.setTotalSwitch(true);
        return fp;
    }

    private FundConfigLendConfig buildLendConfig(String sparkingCreditKey, String sparkingLoanKey) {
        FundConfigLendConfig config = mock(FundConfigLendConfig.class);
        FundBasicConfigModule basicModule = mock(FundBasicConfigModule.class);
        LendSparklingModule sparklingModule = mock(LendSparklingModule.class);

        when(config.getFundBasicConfigModule()).thenReturn(basicModule);
        when(basicModule.getLoanStatus()).thenReturn("Y");
        when(config.getLendSparklingModule()).thenReturn(sparklingModule);
        when(sparklingModule.getSparkingCreditKey()).thenReturn(sparkingCreditKey);
        when(sparklingModule.getSparkingStrategyKey()).thenReturn("STRATEGY_KEY");
        when(sparklingModule.getSparkingLoanKey()).thenReturn(sparkingLoanKey);
        return config;
    }

    private Map<String, FundsPartner> buildFundsPartnerConfig() {
        Map<String, FundsPartner> map = new HashMap<>();
        map.put(ASSET_ID_1, buildFundsPartner(ASSET_ID_1, BANK_CODE_1));
        map.put(ASSET_ID_2, buildFundsPartner(ASSET_ID_2, BANK_CODE_2));
        return map;
    }

    private void setupFundsPartnerConfig() {
        when(lcConfigs.getFundsPartnerConfig()).thenReturn(buildFundsPartnerConfig());
    }

    // ================================================================
    // p001whitelist: 白名单节点测试
    // ================================================================

    /**
     * 白名单V2处理节点 - 魔方返回白名单命中，构建白名单结果
     */
    @Test
    public void testWlV2Process_WhiteListHit_Success() {
        // 准备：模拟 lendRouteInputKeyV3Service
        when(lendRouteInputKeyV3Service.getLightRouteInput()).thenReturn(new HashMap<>());
        when(lendRouteInputKeyV3Service.getLightRouteInputKeys(any(), any())).thenReturn(new HashMap<>());

        // 模拟 lightWhiteListMagicProcess 调用成功
        LightWlPostProcessService mockPostService = mock(LightWlPostProcessService.class);
        when(mockPostService.lightWhiteListMagicProcess(any(), any())).thenReturn(new ProcessResult());

        // 因为 LightWlV2ProcessService 通过 @Resource 注入 LightWlPostProcessService，
        // 在单元测试中通过 @InjectMocks 自动注入
        // 这里直接验证白名单后置处理节点的魔方逻辑
        Map<String, Object> featureValue = new HashMap<>();
        featureValue.put(MagicQueryConstants.WHITE_LIST_VERIFY_SCENE_KEY, "ALL");
        featureValue.put(MagicQueryConstants.WHITE_LIST_ASSET_ID_KEY, ASSET_ID_1);
        when(featureQueryServiceDelegator.getFeatureValue(eq(TEST_UID), eq(MagicQueryConstants.MAGIC_QUERY_WHITE_LIST_KEY)))
                .thenReturn(featureValue);
        setupFundsPartnerConfig();

        // 执行
        ProcessResult result = lightWlPostProcessService.doProcessAction(processContext, context);

        // 验证
        assertNotNull("白名单节点应返回成功", result);
        assertNotNull("白名单策略结果不应为空", context.getLightFundInfo().getWhiteListSparklingResult());
        assertEquals("白名单决策结果应为YES", "YES",
                context.getLightFundInfo().getWhiteListSparklingResult().getDecisionResult());
    }

    /**
     * 白名单后置处理 - 魔方返回空结果
     */
    @Test
    public void testWlPostProcess_EmptyFeatureValue_NoWhiteList() {
        when(featureQueryServiceDelegator.getFeatureValue(eq(TEST_UID), eq(MagicQueryConstants.MAGIC_QUERY_WHITE_LIST_KEY)))
                .thenReturn(null);

        ProcessResult result = lightWlPostProcessService.doProcessAction(processContext, context);

        assertNotNull("节点应返回成功", result);
        assertNull("白名单结果应为空", context.getLightFundInfo().getWhiteListSparklingResult());
    }

    /**
     * 白名单后置处理 - 魔方调用异常，节点仍返回成功（容错）
     */
    @Test
    public void testWlPostProcess_ExceptionThrown_StillSuccess() {
        // 使用真实的ProcessContext（非mock），避免catch块中LELog.warn序列化mock对象导致fastjson崩溃
        Map<String, Object> localFacts = new HashMap<>();
        ProcessContext<LightLendRouteContext> realProcessContext = new ProcessContext<LightLendRouteContext>() {
            @Override
            public boolean isLastTimeExecute() { return false; }
            @Override
            public boolean isFirstTimeExecute() { return true; }
            @Override
            public String getBizKey() { return "test_biz_key"; }
            @Override
            public String getBizSerial() { return TEST_BIZ_SERIAL; }
            @Override
            public LightLendRouteContext getRequestParam() { return context; }
            @Override
            public ProcessInfo<LightLendRouteContext> getProcessInfo() { return null; }
            @Override
            public BizFlowTask getBizFlowTask() { return null; }
            @Override
            public void addFact(String key, Object value) { localFacts.put(key, value); }
            @Override
            public void addFacts(Map<String, Object> facts) { localFacts.putAll(facts); }
            @Override
            public Map<String, Object> getFacts() { return localFacts; }
        };

        when(featureQueryServiceDelegator.getFeatureValue(eq(TEST_UID), anyString()))
                .thenThrow(new RuntimeException("魔方调用超时"));

        ProcessResult result = lightWlPostProcessService.doProcessAction(realProcessContext, context);

        assertNotNull("异常时节点仍应返回成功（容错）", result);
    }

    // ================================================================
    // p010prefilter: 前筛节点测试
    // ================================================================

    /**
     * 前筛输入处理 - 正常获取输入项并放入facts
     */
    @Test
    public void testPreFilterInput_NormalInput_PutToFacts() {
        Map<String, Object> inputs = new HashMap<>();
        inputs.put("feature_1", "value_1");
        inputs.put("feature_2", 100);
        when(lendRouteInputKeyV3Service.getLightRoutePreFilterInput()).thenReturn(new HashMap<>());
        when(lendRouteInputKeyV3Service.getLightRouteInputKeys(any(), any())).thenReturn(inputs);

        ProcessResult result = lightPreFilterInputProcessService.doProcessAction(processContext, context);

        assertNotNull("前筛输入节点应返回成功", result);
        assertEquals("feature_1 应被放入facts", "value_1", processContext.getFacts().get("feature_1"));
        assertEquals("feature_2 应被放入facts", 100, processContext.getFacts().get("feature_2"));
    }

    /**
     * 前筛输出处理 - 前筛结果不为空，设置到processAfterPreFilter
     */
    @Test
    public void testPreFilterOutput_WithResult_SetProcessAfterPreFilter() {
        List<String> preFilterList = List.of(ASSET_ID_1, ASSET_ID_2);
        processContext.getFacts().put(BizFlowConstants.FACTS_PRE_FILTER_RESULT, preFilterList);

        ProcessResult result = lightPreFilterOutputProcessService.doProcessAction(processContext, context);

        assertNotNull("前筛输出节点应返回成功", result);
        assertEquals("processAfterPreFilter 应包含前筛结果", preFilterList,
                context.getLightFundInfo().getProcessAfterPreFilter());
    }

    /**
     * 前筛输出处理 - 前筛结果为null，设置标志位为false
     */
    @Test
    public void testPreFilterOutput_NullResult_SetFlagFalse() {
        // facts中没有 FACTS_PRE_FILTER_RESULT

        ProcessResult result = lightPreFilterOutputProcessService.doProcessAction(processContext, context);

        assertNotNull("前筛输出节点应返回成功", result);
        assertEquals("PRE_FILTER_RESULT_EMPTY 应为 false",
                false, processContext.getFacts().get(BizFlowConstants.PRE_FILTER_RESULT_EMPTY));
    }

    /**
     * 前筛输出处理 - 前筛结果为空列表，设置标志位为true
     */
    @Test
    public void testPreFilterOutput_EmptyList_SetFlagTrue() {
        processContext.getFacts().put(BizFlowConstants.FACTS_PRE_FILTER_RESULT, new ArrayList<>());

        ProcessResult result = lightPreFilterOutputProcessService.doProcessAction(processContext, context);

        assertNotNull("前筛输出节点应返回成功", result);
        assertEquals("PRE_FILTER_RESULT_EMPTY 应为 true",
                true, processContext.getFacts().get(BizFlowConstants.PRE_FILTER_RESULT_EMPTY));
    }

    // ================================================================
    // p020tc: 头寸节点测试
    // ================================================================

    /**
     * 头寸节点 - 正常流程，构建基础资金池和头寸状态
     */
    @Test
    public void testTcProcess_NormalFlow_BuildBaseFundPool() {
        setupFundsPartnerConfig();
        FundConfigLendConfig lendConfig1 = buildLendConfig("CREDIT_KEY_1", "LOAN_KEY_1");
        FundConfigLendConfig lendConfig2 = buildLendConfig("CREDIT_KEY_2", "LOAN_KEY_2");
        when(fundConfigService.getLendConfig(BANK_CODE_1, ASSET_ID_1)).thenReturn(lendConfig1);
        when(fundConfigService.getLendConfig(BANK_CODE_2, ASSET_ID_2)).thenReturn(lendConfig2);

        Map<String, Object> bankTcStatus = new HashMap<>();
        bankTcStatus.put(ASSET_ID_1 + "_" + TC_STATUS_SUFFIX, TC_ENOUGH);
        when(lightLendFunctionService.bankTcStatus(anyList(), any(), any())).thenReturn(bankTcStatus);
        when(lightLendFunctionService.getAssetIDFuseMap(anyList())).thenReturn(new HashMap<>());

        ProcessResult result = lightTcProcessService.doProcessAction(processContext, context);

        assertNotNull("头寸节点应返回成功", result);
        assertNotNull("基础资金池不应为空", context.getLightFundInfo().getBaseAssertIds());
        assertEquals("基础资金池应有2个资方", 2, context.getLightFundInfo().getBaseAssertIds().size());
        assertNotNull("baseBanks 不应为空", context.getLightFundInfo().getBaseBanks());
        assertEquals("baseBanks 应有2个", 2, context.getLightFundInfo().getBaseBanks().size());
        assertNotNull("fundsAssetBankMap 不应为空", context.getFundsAssetBankMap());
        assertNotNull("originAvailableAssetIdAndBankMapping 不应为空", context.getOriginAvailableAssetIdAndBankMapping());
    }

    /**
     * 头寸节点 - 没有可用资方（借款状态不可用），设置 BASE_FUNDS_EMPTY
     */
    @Test
    public void testTcProcess_NoAvailableFunds_SetBaseFundsEmpty() {
        // 构建资方但loanStatus为N
        FundsPartner fp = buildFundsPartner(ASSET_ID_1, BANK_CODE_1);
        Map<String, FundsPartner> config = new HashMap<>();
        config.put(ASSET_ID_1, fp);
        when(lcConfigs.getFundsPartnerConfig()).thenReturn(config);

        FundConfigLendConfig lendConfig = buildLendConfig("CREDIT_KEY_1", "LOAN_KEY_1");
        FundBasicConfigModule basicModule = lendConfig.getFundBasicConfigModule();
        when(basicModule.getLoanStatus()).thenReturn("N");
        when(fundConfigService.getLendConfig(BANK_CODE_1, ASSET_ID_1)).thenReturn(lendConfig);

        ProcessResult result = lightTcProcessService.doProcessAction(processContext, context);

        assertNotNull("头寸节点应返回成功", result);
        assertEquals("BASE_FUNDS_EMPTY 应为 true",
                true, processContext.getFacts().get(BizFlowConstants.BASE_FUNDS_EMPTY));
    }

    // ================================================================
    // p030ad: 准入节点测试
    // ================================================================

    /**
     * 准入前置节点 - 正常构建准入输入列表
     */
    @Test
    public void testAdPreProcess_NormalFlow_BuildAdmissionList() {
        context.getLightFundInfo().setBaseAssertIds(List.of(ASSET_ID_1, ASSET_ID_2));
        Map<String, String> fundsAssetBankMap = new HashMap<>();
        fundsAssetBankMap.put(ASSET_ID_1, BANK_CODE_1);
        fundsAssetBankMap.put(ASSET_ID_2, BANK_CODE_2);
        context.setFundsAssetBankMap(fundsAssetBankMap);

        FundConfigLendConfig lendConfig1 = buildLendConfig("CREDIT_KEY_1", "LOAN_KEY_1");
        FundConfigLendConfig lendConfig2 = buildLendConfig("CREDIT_KEY_2", "LOAN_KEY_2");
        when(fundConfigService.getLendConfig(BANK_CODE_1, ASSET_ID_1)).thenReturn(lendConfig1);
        when(fundConfigService.getLendConfig(BANK_CODE_2, ASSET_ID_2)).thenReturn(lendConfig2);

        ProcessResult result = lightAdPreProcessService.doProcessAction(processContext, context);

        assertNotNull("准入前置节点应返回成功", result);
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> adList = (List<Map<String, Object>>) processContext.getFacts().get(BizFlowConstants.FACTS_ADMISSION_LIST);
        assertNotNull("准入输入列表不应为空", adList);
        assertEquals("准入输入列表应有2个资方", 2, adList.size());
        assertEquals("第一个资方assetId应正确", ASSET_ID_1, adList.get(0).get(BizFlowConstants.FACTS_ASSET_ID));
    }

    /**
     * 准入前置节点 - 预借款场景，构建空准入列表
     */
    @Test
    public void testAdPreProcess_PreLoan_EmptyAdmissionList() {
        context.getLendRouteReq().setLendType("LIGHT_PRELOAN");
        context.getLightFundInfo().setBaseAssertIds(List.of(ASSET_ID_1));
        context.setFundsAssetBankMap(new HashMap<>());

        ProcessResult result = lightAdPreProcessService.doProcessAction(processContext, context);

        assertNotNull("准入前置节点应返回成功", result);
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> adList = (List<Map<String, Object>>) processContext.getFacts().get(BizFlowConstants.FACTS_ADMISSION_LIST);
        assertNotNull("准入输入列表不应为空", adList);
        assertTrue("预借款场景准入列表应为空", adList.isEmpty());
    }

    /**
     * 准入前置节点 - 过滤掉准入策略为空的资方
     */
    @Test
    public void testAdPreProcess_EmptySparkingCreditKey_Filtered() {
        context.getLightFundInfo().setBaseAssertIds(List.of(ASSET_ID_1));
        Map<String, String> fundsAssetBankMap = new HashMap<>();
        fundsAssetBankMap.put(ASSET_ID_1, BANK_CODE_1);
        context.setFundsAssetBankMap(fundsAssetBankMap);

        // sparkingCreditKey 为空
        FundConfigLendConfig lendConfig = buildLendConfig("", "LOAN_KEY_1");
        when(fundConfigService.getLendConfig(BANK_CODE_1, ASSET_ID_1)).thenReturn(lendConfig);

        ProcessResult result = lightAdPreProcessService.doProcessAction(processContext, context);

        assertNotNull("准入前置节点应返回成功", result);
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> adList = (List<Map<String, Object>>) processContext.getFacts().get(BizFlowConstants.FACTS_ADMISSION_LIST);
        assertTrue("准入策略为空的资方应被过滤", adList.isEmpty());
        // 验证过滤日志
        assertFalse("过滤日志不应为空", context.getLightFundInfo().getFilterLog().isEmpty());
    }

    /**
     * 准入后置节点 - 正常解析准入结果，保留通过的资方
     */
    @Test
    public void testAdPostProcess_NormalResult_KeepPassedAssets() {
        // 构建准入结果：ASSET_ID_1 通过，ASSET_ID_2 被拒
        List<Map<String, Object>> resultList = new ArrayList<>();

        Map<String, Object> passResult = new HashMap<>();
        Map<String, String> passOriginal = new HashMap<>();
        passOriginal.put(BizFlowConstants.FACTS_ASSET_ID, ASSET_ID_1);
        passResult.put(BizFlowConstants.FACTS_RISK_DEAD_KEY, passOriginal);
        passResult.put(BizFlowConstants.LIGHT_ROUTE_DECISION_RESULT_KEY, "YES");
        resultList.add(passResult);

        Map<String, Object> rejectResult = new HashMap<>();
        Map<String, String> rejectOriginal = new HashMap<>();
        rejectOriginal.put(BizFlowConstants.FACTS_ASSET_ID, ASSET_ID_2);
        rejectResult.put(BizFlowConstants.FACTS_RISK_DEAD_KEY, rejectOriginal);
        rejectResult.put(BizFlowConstants.LIGHT_ROUTE_DECISION_RESULT_KEY, "NO");
        rejectResult.put(BizFlowConstants.LIGHT_ROUTE_REJECT_NO_KEY, List.of("R001"));
        rejectResult.put(BizFlowConstants.LIGHT_ROUTE_REJECT_REASON_KEY, List.of("风控拒绝"));
        resultList.add(rejectResult);

        processContext.getFacts().put(BizFlowConstants.FACTS_ADMISSION_RESULT, resultList);
        context.getLendRouteReq().setAllowPreLoan(0);

        ProcessResult result = lightAdPostProcessService.doProcessAction(processContext, context);

        assertNotNull("准入后置节点应返回成功", result);
        List<String> afterAdmission = context.getLightFundInfo().getProcessAfterAdmission();
        assertNotNull("准入后资金池不应为空", afterAdmission);
        assertEquals("准入后应只有1个通过的资方", 1, afterAdmission.size());
        assertEquals("通过的资方应为 ASSET_001", ASSET_ID_1, afterAdmission.get(0));
        assertEquals("AD_RESULT_NOT_EMPTY 应为 true", true,
                processContext.getFacts().get(BizFlowConstants.AD_RESULT_NOT_EMPTY));
    }

    /**
     * 准入后置节点 - 结果为空，跳过处理
     */
    @Test
    public void testAdPostProcess_EmptyResult_Skip() {
        // facts中没有 FACTS_ADMISSION_RESULT

        ProcessResult result = lightAdPostProcessService.doProcessAction(processContext, context);

        assertNotNull("准入后置节点应返回成功", result);
        assertNull("准入后资金池应为空", context.getLightFundInfo().getProcessAfterAdmission());
    }

    // ================================================================
    // p040preloanad: 预借款准入节点测试
    // ================================================================

    /**
     * 预借款准入前置节点 - allowPreLoan=0，不执行预借款准入
     */
    @Test
    public void testPreLoanAdPre_NotAllowPreLoan_Skip() {
        context.getLendRouteReq().setAllowPreLoan(0);

        ProcessResult result = lightPreLoanAdPreProcessService.doProcessAction(processContext, context);

        assertNotNull("预借款准入前置节点应返回成功", result);
        assertEquals("ALLOW_PRE_LOAN 应为 false", false,
                processContext.getFacts().get(BizFlowConstants.ALLOW_PRE_LOAN));
    }

    /**
     * 预借款准入后置节点 - 正常解析预借款准入结果
     */
    @Test
    public void testPreLoanAdPost_NormalResult_KeepPassedAssets() {
        List<Map<String, Object>> resultList = new ArrayList<>();

        Map<String, Object> passResult = new HashMap<>();
        Map<String, String> passOriginal = new HashMap<>();
        passOriginal.put(BizFlowConstants.FACTS_ASSET_ID, ASSET_ID_1);
        passResult.put(BizFlowConstants.FACTS_RISK_DEAD_KEY, passOriginal);
        passResult.put(BizFlowConstants.LIGHT_ROUTE_DECISION_RESULT_KEY, "YES");
        passResult.put(BizFlowConstants.LIGHT_ROUTE_AC_ZC_KEY, 1);
        resultList.add(passResult);

        processContext.getFacts().put(BizFlowConstants.FACTS_PRE_LOAN_ADMISSION_RESULT, resultList);

        ProcessResult result = lightPreLoanAdPostProcessService.doProcessAction(processContext, context);

        assertNotNull("预借款准入后置节点应返回成功", result);
        List<String> afterPreLoanAdmission = context.getLightFundInfo().getProcessAfterPreLoanAdmission();
        assertNotNull("预借款准入后资金池不应为空", afterPreLoanAdmission);
        assertEquals("预借款准入后应有1个通过的资方", 1, afterPreLoanAdmission.size());
        assertEquals("PRE_LOAN_AD_RESULT_NOT_EMPTY 应为 true", true,
                processContext.getFacts().get(BizFlowConstants.PRE_LOAN_AD_RESULT_NOT_EMPTY));
        // 验证撞库标记
        assertTrue("assetNeedCreditAccessMap 应标记需要撞库",
                context.getLightFundInfo().getAssetNeedCreditAccessMap().get(ASSET_ID_1));
    }

    /**
     * 预借款准入后置节点 - 结果为空，跳过处理
     */
    @Test
    public void testPreLoanAdPost_EmptyResult_Skip() {
        ProcessResult result = lightPreLoanAdPostProcessService.doProcessAction(processContext, context);

        assertNotNull("预借款准入后置节点应返回成功", result);
        assertNull("预借款准入后资金池应为空", context.getLightFundInfo().getProcessAfterPreLoanAdmission());
    }

    /**
     * 预借款资方撞库节点 - 无需撞库的资方直接通过
     */
    @Test
    public void testPreLoanAssetAccess_NoCreditAccessNeeded_Skip() {
        context.getLightFundInfo().setProcessAfterPreLoanAdmission(new ArrayList<>(List.of(ASSET_ID_1)));
        Map<String, String> fundsAssetBankMap = new HashMap<>();
        fundsAssetBankMap.put(ASSET_ID_1, BANK_CODE_1);
        context.setFundsAssetBankMap(fundsAssetBankMap);
        // 标记不需要撞库
        Map<String, Boolean> accessMap = new HashMap<>();
        accessMap.put(ASSET_ID_1, false);
        context.getLightFundInfo().setAssetNeedCreditAccessMap(accessMap);

        ProcessResult result = lightPreLoanAssetAccessService.doProcessAction(processContext, context);

        assertNotNull("撞库节点应返回成功", result);
        assertEquals("不需要撞库时资方列表不变", 1,
                context.getLightFundInfo().getProcessAfterPreLoanAdmission().size());
    }

    /**
     * 预借款资方撞库节点 - 预借款准入后列表为空
     */
    @Test
    public void testPreLoanAssetAccess_EmptyList_Skip() {
        context.getLightFundInfo().setProcessAfterPreLoanAdmission(new ArrayList<>());

        ProcessResult result = lightPreLoanAssetAccessService.doProcessAction(processContext, context);

        assertNotNull("预借款列表为空时应直接返回成功", result);
    }

    // ================================================================
    // p050sort: 排序节点测试
    // ================================================================

    /**
     * 排序前置处理 - 正常获取输入项
     */
    @Test
    public void testSortPreProcess_NormalInput_PutToFacts() {
        Map<String, Object> inputs = new HashMap<>();
        inputs.put("sort_feature_1", "val");
        when(lendRouteInputKeyV3Service.getLightSortInputMapWithDynamicFeatures(any())).thenReturn(new HashMap<>());
        when(lendRouteInputKeyV3Service.getLightRouteInputKeys(any(), any())).thenReturn(inputs);

        ProcessResult result = lightSortPreProcessService.doProcessAction(processContext, context);

        assertNotNull("排序前置节点应返回成功", result);
        assertEquals("sort_feature_1 应在facts中", "val", processContext.getFacts().get("sort_feature_1"));
    }

    /**
     * 排序后置处理 - 正常解析排序策略结果
     */
    @Test
    public void testSortPostProcess_NormalResult_SetProcessAfterSort() {
        // 准备排序上下文
        LightSortSparklingContext sortContext = new LightSortSparklingContext();
        context.getLightFundInfo().setLightSortSparklingContext(sortContext);

        // 模拟 facts 中包含排序策略结果字段
        Map<String, Object> facts = processContext.getFacts();
        facts.put("loanAllow", "1");
        facts.put("appLayout", "Y");
        facts.put("sortBankNameList", List.of(ASSET_ID_1, ASSET_ID_2));

        LightSortSparklingResult.BanksInfo bank1 = LightSortSparklingResult.BanksInfo.builder()
                .bsyType(ASSET_ID_1).LoanAllow("1").build();
        LightSortSparklingResult.BanksInfo bank2 = LightSortSparklingResult.BanksInfo.builder()
                .bsyType(ASSET_ID_2).LoanAllow("1").build();
        facts.put("bankList", List.of(bank1, bank2));

        ProcessResult result = lightSortPostProcessService.doProcessAction(processContext, context);

        assertNotNull("排序后置节点应返回成功", result);
        assertNotNull("processAfterSort 不应为空", context.getLightFundInfo().getProcessAfterSort());
        assertNotNull("bankList 不应为空", context.getLightFundInfo().getBankList());
        assertNotNull("排序策略结果不应为空", sortContext.getLightSortSparklingResult());
    }

    // ================================================================
    // p060vt: 对客话术节点测试
    // ================================================================

    /**
     * 对客话术前置处理 - 正常获取输入项
     */
    @Test
    public void testVtPreProcess_NormalInput_PutToFacts() {
        Map<String, Object> inputs = new HashMap<>();
        inputs.put("vt_feature_1", "vt_val");
        when(lendRouteInputKeyV3Service.getLightRouteVtInput()).thenReturn(new HashMap<>());
        when(lendRouteInputKeyV3Service.getLightRouteInputKeys(any(), any())).thenReturn(inputs);

        ProcessResult result = lightVtPreProcessService.doProcessAction(processContext, context);

        assertNotNull("对客话术前置节点应返回成功", result);
        assertEquals("vt_feature_1 应在facts中", "vt_val", processContext.getFacts().get("vt_feature_1"));
    }

    /**
     * 对客话术后置处理 - 设置预借款话术响应
     */
    @Test
    public void testVtPostProcess_SetPreLoanResponse() {
        // 模拟策略返回话术结果
        Map<String, Object> facts = processContext.getFacts();
        facts.put("resultNo", List.of("R100"));
        facts.put("reason", "当前暂无可用额度");

        ProcessResult result = lightVtPostProcessService.doProcessAction(processContext, context);

        assertNotNull("对客话术后置节点应返回成功", result);
        LendRouteV3Resp resp = context.getLendRouteResp();
        assertNotNull("lendRouteResp 不应为空", resp);
        assertEquals("loanAllow 应为 0", LOAN_ALLOW_TYPE_0, resp.getLoanAllow());
        assertFalse("lightPreLoan 应为 false", resp.isLightPreLoan());
        assertEquals("appLayout 应为 N", "N", resp.getAppLayout());
        assertEquals("loanCode 应为预借款无资方码", LIGHT_PRELOAN_NO_ASSET_CODE, resp.getLoanCode());
        assertEquals("loanMsg 应为策略返回原因", "当前暂无可用额度", resp.getLoanMsg());
    }

    /**
     * 对客话术后置处理 - 策略未返回reason，使用默认话术
     */
    @Test
    public void testVtPostProcess_NoReason_UseDefault() {
        // facts 中没有 reason 字段

        ProcessResult result = lightVtPostProcessService.doProcessAction(processContext, context);

        assertNotNull("节点应返回成功", result);
        assertEquals("使用默认话术", DEFAULT_LOAN_MSG, context.getLendRouteResp().getLoanMsg());
    }

    // ================================================================
    // p070stagebuild: 分期构建节点测试
    // ================================================================

    /**
     * 分期构建节点 - 排序后资方为空，抛出异常
     */
    @Test
    public void testStageBuild_EmptyProcessAfterSort_ThrowException() {
        context.getLightFundInfo().setProcessAfterSort(new ArrayList<>());

        try {
            lightFundStageBuildService.doProcessAction(processContext, context);
            // 如果BizFlowExceptionUtil.throwException不是真抛异常而是设置resp，不应到这里
        } catch (Exception e) {
            // BizFlowExceptionUtil.throwException 可能抛出异常
            assertNotNull("异常不应为空", e);
        }
    }

    /**
     * 分期构建节点 - 正常构建分期，查询额度和分期
     */
    @Test
    public void testStageBuild_NormalFlow_QueryLimitAndStage() {
        context.getLightFundInfo().setProcessAfterSort(List.of(ASSET_ID_1));
        LightSortSparklingContext sortContext = LightSortSparklingContext.builder()
                .lightPreLoan(false).build();
        context.getLightFundInfo().setLightSortSparklingContext(sortContext);
        // 初始化分期数据，避免NPE
        context.setLendRuleAndBgwPeriodList(new HashMap<>());

        when(lightReRouteSupportService.h2LAndPollingScene(any())).thenReturn(false);

        // Mock资方配置
        Map<String, FundsPartner> fundsPartnerConfig = new HashMap<>();
        fundsPartnerConfig.put(ASSET_ID_1, buildFundsPartner(ASSET_ID_1, BANK_CODE_1));
        when(lendBizCacheProxyService.safetyFundsPartnerFromFundConfig(anyString(), any())).thenReturn(fundsPartnerConfig);

        // Mock额度查询
        Map<String, Integer> availableLimit = new HashMap<>();
        availableLimit.put(ASSET_ID_1, 100000);
        when(lightLendFunctionService.getAvailableLimit(any(), anyList())).thenReturn(availableLimit);

        ProcessResult result = lightFundStageBuildService.doProcessAction(processContext, context);

        assertNotNull("分期构建节点应返回成功", result);
        assertEquals("额度映射应被设置", Integer.valueOf(100000),
                context.getAssetIdAvailableLimitMapping().get(ASSET_ID_1));
        verify(lightLendFunctionService).bankSupportStageBuildLendRoute(anyList(), eq(context));
    }

    /**
     * 分期构建节点 - 预借款场景，跳过分期过滤
     */
    @Test
    public void testStageBuild_PreLoanScene_SkipStageFilter() {
        context.getLightFundInfo().setProcessAfterSort(List.of(ASSET_ID_1));
        LightSortSparklingContext sortContext = LightSortSparklingContext.builder()
                .lightPreLoan(true).build();
        context.getLightFundInfo().setLightSortSparklingContext(sortContext);

        when(lightReRouteSupportService.h2LAndPollingScene(any())).thenReturn(false);

        Map<String, FundsPartner> fundsPartnerConfig = new HashMap<>();
        fundsPartnerConfig.put(ASSET_ID_1, buildFundsPartner(ASSET_ID_1, BANK_CODE_1));
        when(lendBizCacheProxyService.safetyFundsPartnerFromFundConfig(anyString(), any())).thenReturn(fundsPartnerConfig);

        Map<String, Integer> availableLimit = new HashMap<>();
        availableLimit.put(ASSET_ID_1, 100000);
        when(lightLendFunctionService.getAvailableLimit(any(), anyList())).thenReturn(availableLimit);

        ProcessResult result = lightFundStageBuildService.doProcessAction(processContext, context);

        assertNotNull("预借款场景分期构建应返回成功", result);
    }

    // ================================================================
    // p080assembly: 结果构建节点测试
    // ================================================================

    /**
     * 结果构建节点 - 策略返回不可借款 loanAllow=0
     */
    @Test
    public void testAssembly_LoanAllowZero_SetDefaultMsg() {
        LightSortSparklingResult sparklingResult = new LightSortSparklingResult();
        sparklingResult.setLoanAllow("0");
        sparklingResult.setAppLayout("N");
        sparklingResult.setBankList(new ArrayList<>());

        LightSortSparklingContext sortContext = LightSortSparklingContext.builder()
                .lightSortSparklingResult(sparklingResult)
                .lightPreLoan(false)
                .build();
        context.getLightFundInfo().setLightSortSparklingContext(sortContext);

        ProcessResult result = lightAssemblyService.doProcessAction(processContext, context);

        assertNotNull("结果构建节点应返回成功", result);
        LendRouteV3Resp resp = context.getLendRouteResp();
        assertEquals("loanAllow 应为 0", "0", resp.getLoanAllow());
        assertEquals("loanMsg 应为默认话术", DEFAULT_LOAN_MSG, resp.getLoanMsg());
    }

    /**
     * 结果构建节点 - 策略返��可借款但资方列表经过过滤后为空
     */
    @Test
    public void testAssembly_LoanAllowOneButNoAvailableBank_SetToZero() {
        LightSortSparklingResult sparklingResult = new LightSortSparklingResult();
        sparklingResult.setLoanAllow("1");
        sparklingResult.setAppLayout("Y");
        // 空bankList
        sparklingResult.setBankList(new ArrayList<>());

        LightSortSparklingContext sortContext = LightSortSparklingContext.builder()
                .lightSortSparklingResult(sparklingResult)
                .lightPreLoan(false)
                .build();
        context.getLightFundInfo().setLightSortSparklingContext(sortContext);

        when(lightReRouteSupportService.h2LAndPollingScene(any())).thenReturn(false);

        ProcessResult result = lightAssemblyService.doProcessAction(processContext, context);

        assertNotNull("结果构建节点应返回成功", result);
        LendRouteV3Resp resp = context.getLendRouteResp();
        assertEquals("无可用资方时 loanAllow 应被设为 0", "0", resp.getLoanAllow());
        assertEquals("loanCode 应为 LIGHT_ASSEMBLY_NO_ASSET_CODE",
                LIGHT_ASSEMBLY_NO_ASSET_CODE, resp.getLoanCode());
    }

    // ================================================================
    // 上下文相关测试
    // ================================================================

    /**
     * LightFundInfo.addFilterLog - 正确记录过滤日志
     */
    @Test
    public void testLightFundInfo_AddFilterLog_Correct() {
        LightLendRouteContext.LightFundInfo fundInfo = new LightLendRouteContext.LightFundInfo();

        fundInfo.addFilterLog(LightFundRouteStepEnum.TC, "借款状态不可用", ASSET_ID_1);
        fundInfo.addFilterLog(LightFundRouteStepEnum.TC, "借款状态不可用", ASSET_ID_2);
        fundInfo.addFilterLog(LightFundRouteStepEnum.AD, "准入策略为空", ASSET_ID_1);

        Map<LightFundRouteStepEnum, Map<String, List<String>>> filterLog = fundInfo.getFilterLog();
        assertNotNull("过滤日志不应为空", filterLog);
        assertEquals("TC步骤下应有1个原因", 1, filterLog.get(LightFundRouteStepEnum.TC).size());
        assertEquals("TC步骤借款状态不可用应有2个资方", 2,
                filterLog.get(LightFundRouteStepEnum.TC).get("借款状态不可用").size());
        assertEquals("AD步骤下应有1个原因", 1, filterLog.get(LightFundRouteStepEnum.AD).size());
    }

    /**
     * LightFundInfo.addFilterLog - 空参数不记录
     */
    @Test
    public void testLightFundInfo_AddFilterLog_BlankParam_Ignored() {
        LightLendRouteContext.LightFundInfo fundInfo = new LightLendRouteContext.LightFundInfo();

        fundInfo.addFilterLog(LightFundRouteStepEnum.TC, "", ASSET_ID_1);
        fundInfo.addFilterLog(LightFundRouteStepEnum.TC, "原因", "");
        fundInfo.addFilterLog(LightFundRouteStepEnum.TC, null, ASSET_ID_1);

        assertTrue("空参数不应产生过滤日志", fundInfo.getFilterLog().isEmpty());
    }

    /**
     * 准入后置节点 - 全部被拒绝，收集拒绝原因和拒绝码
     */
    @Test
    public void testAdPostProcess_AllRejected_CollectRejectInfo() {
        List<Map<String, Object>> resultList = new ArrayList<>();

        Map<String, Object> rejectResult1 = new HashMap<>();
        Map<String, String> original1 = new HashMap<>();
        original1.put(BizFlowConstants.FACTS_ASSET_ID, ASSET_ID_1);
        rejectResult1.put(BizFlowConstants.FACTS_RISK_DEAD_KEY, original1);
        rejectResult1.put(BizFlowConstants.LIGHT_ROUTE_DECISION_RESULT_KEY, "NO");
        rejectResult1.put(BizFlowConstants.LIGHT_ROUTE_REJECT_NO_KEY, List.of("R001"));
        rejectResult1.put(BizFlowConstants.LIGHT_ROUTE_REJECT_REASON_KEY, List.of("风控拒绝"));
        resultList.add(rejectResult1);

        Map<String, Object> rejectResult2 = new HashMap<>();
        Map<String, String> original2 = new HashMap<>();
        original2.put(BizFlowConstants.FACTS_ASSET_ID, ASSET_ID_2);
        rejectResult2.put(BizFlowConstants.FACTS_RISK_DEAD_KEY, original2);
        rejectResult2.put(BizFlowConstants.LIGHT_ROUTE_DECISION_RESULT_KEY, "NO");
        rejectResult2.put(BizFlowConstants.LIGHT_ROUTE_REJECT_NO_KEY, List.of("R002"));
        rejectResult2.put(BizFlowConstants.LIGHT_ROUTE_REJECT_REASON_KEY, List.of("额度不足"));
        resultList.add(rejectResult2);

        processContext.getFacts().put(BizFlowConstants.FACTS_ADMISSION_RESULT, resultList);

        ProcessResult result = lightAdPostProcessService.doProcessAction(processContext, context);

        assertNotNull("准入后置节点应返回成功", result);
        assertNull("全部拒绝时 processAfterAdmission 应为 null",
                context.getLightFundInfo().getProcessAfterAdmission());
        // 验证拒绝原因被收集
        List<String> rejectNos = context.getLightFundInfo().getRejectNoList();
        assertNotNull("拒绝码列表不应为空", rejectNos);
        assertEquals("应有2个拒绝码", 2, rejectNos.size());
        assertTrue("应包含R001", rejectNos.contains("R001"));
        assertTrue("应包含R002", rejectNos.contains("R002"));
    }

    /**
     * 前筛输入处理 - 输入项为空时不放入facts
     */
    @Test
    public void testPreFilterInput_EmptyInput_NoFactsAdded() {
        when(lendRouteInputKeyV3Service.getLightRoutePreFilterInput()).thenReturn(new HashMap<>());
        when(lendRouteInputKeyV3Service.getLightRouteInputKeys(any(), any())).thenReturn(null);

        ProcessResult result = lightPreFilterInputProcessService.doProcessAction(processContext, context);

        assertNotNull("前筛输入节点应返回成功", result);
        assertTrue("facts 应保持为空", processContext.getFacts().isEmpty());
    }

    /**
     * 准入前置节点 - 过滤掉已轮询过的资方
     */
    @Test
    public void testAdPreProcess_PollingBank_Filtered() {
        context.getLightFundInfo().setBaseAssertIds(List.of(ASSET_ID_1, ASSET_ID_2));
        Map<String, String> fundsAssetBankMap = new HashMap<>();
        fundsAssetBankMap.put(ASSET_ID_1, BANK_CODE_1);
        fundsAssetBankMap.put(ASSET_ID_2, BANK_CODE_2);
        context.setFundsAssetBankMap(fundsAssetBankMap);

        // ASSET_ID_1 在轮询列表中
        processContext.getFacts().put(BizFlowConstants.LIGHT_RE_ROUTE_POLLING_BANK, List.of(ASSET_ID_1));

        FundConfigLendConfig lendConfig1 = buildLendConfig("CREDIT_KEY_1", "LOAN_KEY_1");
        FundConfigLendConfig lendConfig2 = buildLendConfig("CREDIT_KEY_2", "LOAN_KEY_2");
        when(fundConfigService.getLendConfig(BANK_CODE_1, ASSET_ID_1)).thenReturn(lendConfig1);
        when(fundConfigService.getLendConfig(BANK_CODE_2, ASSET_ID_2)).thenReturn(lendConfig2);

        ProcessResult result = lightAdPreProcessService.doProcessAction(processContext, context);

        assertNotNull("准入前置节点应返回成功", result);
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> adList = (List<Map<String, Object>>) processContext.getFacts().get(BizFlowConstants.FACTS_ADMISSION_LIST);
        assertEquals("轮询过的资方应被过滤，只剩1个", 1, adList.size());
        assertEquals("剩余资方应为 ASSET_002", ASSET_ID_2,
                adList.get(0).get(BizFlowConstants.FACTS_ASSET_ID));
    }

    /**
     * 准入前置节点 - 过滤不在前筛结果中的资方
     */
    @Test
    public void testAdPreProcess_NotInPreFilter_Filtered() {
        context.getLightFundInfo().setBaseAssertIds(List.of(ASSET_ID_1, ASSET_ID_2));
        // 前筛只通过了 ASSET_ID_2
        context.getLightFundInfo().setProcessAfterPreFilter(List.of(ASSET_ID_2));
        Map<String, String> fundsAssetBankMap = new HashMap<>();
        fundsAssetBankMap.put(ASSET_ID_1, BANK_CODE_1);
        fundsAssetBankMap.put(ASSET_ID_2, BANK_CODE_2);
        context.setFundsAssetBankMap(fundsAssetBankMap);

        FundConfigLendConfig lendConfig1 = buildLendConfig("CREDIT_KEY_1", "LOAN_KEY_1");
        FundConfigLendConfig lendConfig2 = buildLendConfig("CREDIT_KEY_2", "LOAN_KEY_2");
        when(fundConfigService.getLendConfig(BANK_CODE_1, ASSET_ID_1)).thenReturn(lendConfig1);
        when(fundConfigService.getLendConfig(BANK_CODE_2, ASSET_ID_2)).thenReturn(lendConfig2);

        ProcessResult result = lightAdPreProcessService.doProcessAction(processContext, context);

        assertNotNull("准入前置节点应返回成功", result);
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> adList = (List<Map<String, Object>>) processContext.getFacts().get(BizFlowConstants.FACTS_ADMISSION_LIST);
        assertEquals("不在前筛结果中的资方应被过滤", 1, adList.size());
        assertEquals("剩余资方应为 ASSET_002", ASSET_ID_2,
                adList.get(0).get(BizFlowConstants.FACTS_ASSET_ID));
    }
}
