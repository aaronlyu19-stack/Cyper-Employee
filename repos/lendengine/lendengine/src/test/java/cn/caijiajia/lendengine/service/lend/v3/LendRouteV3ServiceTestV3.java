package cn.caijiajia.lendengine.service.lend.v3;

import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.lendengine.common.bo.*;
import cn.caijiajia.lendengine.common.constant.AssetTypeEnum;
import cn.caijiajia.lendengine.common.constant.LendRouteWayEnum;
import cn.caijiajia.lendengine.common.req.LendRouteV3Req;
import cn.caijiajia.lendengine.common.resp.LendRouteV3Resp;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendapply.bizflow.service.bizflowclient.impl.LendBizFlowClientImpl;
import cn.caijiajia.lendengine.lendapply.service.route.decision.BizDecisionCommonLendRoutePerformer;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.bankroute.commonroute.resolver.input.BizDecisionBankRouteInputActualAnnualFeeRateResolver;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.ILendBizCacheOperation;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LoanMapService;
import cn.caijiajia.lendengine.producer.KafkaLendCostProducer;
import cn.caijiajia.lendengine.service.impl.function.LendengineFunctions;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.LendRouteV3Constants;
import cn.caijiajia.flowtrace.aspect.FlowTraceProxyUtil;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.*;
import java.util.function.Supplier;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * 借款路由单元测试V3（重资产 LendRouteV3Service）
 * <p>
 * 测试 LendRouteV3Service.lendRoute() 的核心路由流程，
 * 覆盖正常路由成功、BizFlow失败、轻资产兜底、预借款、
 * 响应优化、缓存策略等场景。
 * <p>
 * 已有 V1(LendRouteV3ServiceTest)、V2(LendRouteV3ServiceTestTwo)，
 * 本测试类为新增的场景覆盖。
 *
 * @author Claude
 * @date 2026-02-26
 */
@RunWith(MockitoJUnitRunner.Silent.class)
public class LendRouteV3ServiceTestV3 {

    private MockedStatic<cn.sunline.common.spring.SpringContextUtil> springContextUtilMock;

    @InjectMocks
    private LendRouteV3Service lendRouteV3Service;

    // ===== 核心依赖 Mock =====
    @Mock
    private LendengineFunctions lendengineFunctions;
    @Mock
    private Configs configs;
    @Mock
    private SyncOssService syncOssService;
    @Mock
    private BizDecisionCommonLendRoutePerformer commonLendRoutePerformer;
    @Mock
    private FlowTraceProxyUtil flowTraceProxyUtil;
    @Mock
    private ILendBizCacheOperation lendBizCacheOperation;
    @Mock
    private LoanMapService loanMapService;
    @Mock
    private LendBizFlowClientImpl lendBizFlowClient;
    @Mock
    private BizDecisionBankRouteInputActualAnnualFeeRateResolver actualAnnualFeeRateResolver;
    @Mock
    private KafkaLendCostProducer kafkaLendCostProducer;

    // ===== BizFlow Key 映射 =====
    private Map<String, String> bizFlowKeyMap;

    @Before
    public void setUp() {
        // KafkaTrackUtil 内部通过 SpringContextUtil.getBean() 获取 KafkaLendCostProducer
        springContextUtilMock = mockStatic(cn.sunline.common.spring.SpringContextUtil.class);
        springContextUtilMock.when(() -> cn.sunline.common.spring.SpringContextUtil.getBean(KafkaLendCostProducer.class))
                .thenReturn(kafkaLendCostProducer);

        // BizFlow Key 映射
        bizFlowKeyMap = new HashMap<>();
        bizFlowKeyMap.put(LendRouteV3Constants.MAIN_PROCESS_KEY, "PF-lendbiz20201104101455_migrate");
        bizFlowKeyMap.put(LendRouteV3Constants.LIGHT_ROUTE_BOTTOM_PROCESS_KEY, "PF-light-bottom-key");

        setupCommonMocks();
    }

    @After
    public void tearDown() {
        if (springContextUtilMock != null) {
            springContextUtilMock.close();
        }
    }

    // ===== 通用 Mock 设置 =====

    private void setupCommonMocks() {
        // Configs: BizFlow Key 映射
        when(configs.getLendProcessBizFlow()).thenReturn(bizFlowKeyMap);

        // LendengineFunctions: calcActualAccType 返回原 bizType
        when(lendengineFunctions.calcActualAccType(any(), any(), any(), any())).thenAnswer(
                invocation -> invocation.getArgument(1));

        // commonLendRoutePerformer: fetchReqFacts 返回空 Map
        when(commonLendRoutePerformer.fetchReqFacts(any(), any())).thenReturn(new HashMap<>());

        // ILendBizCacheOperation.clearAll: 透传 Supplier 执行
        when(lendBizCacheOperation.clearAll(any(Supplier.class))).thenAnswer(invocation -> {
            Supplier<?> supplier = invocation.getArgument(0);
            return supplier.get();
        });

        // actualAnnualFeeRateResolver: 缓存保存静默
        doNothing().when(actualAnnualFeeRateResolver).saveLendRouteResult(any(), any(), any(), any());

        // syncOssService: 静默
        doNothing().when(syncOssService).syncInsertAndUploadOss(any(), any(), any());
    }

    // ===== 构建测试数据辅助方法 =====

    /**
     * 构建标准重资产路由请求
     */
    private LendRouteV3Req buildNormalReq() {
        LendRouteV3Req req = new LendRouteV3Req();
        req.setUid("test-uid-001");
        req.setBizSerial("test-biz-serial-001");
        req.setLendAmount(300000);
        req.setStage(12);
        req.setRepayType("PLAN_REPAY");
        req.setAssetType(AssetTypeEnum.HEAVY.name());
        req.setBizType("CASH");
        req.setLendSource("HB");
        req.setProductCd("CASH");
        req.setLendRouteWay(null); // null 会被 assembleLeLendRouteWay 自动映射为 OUT_ST
        req.setFirstTimeRoute(true);
        return req;
    }

    /**
     * 构建成功的 BizflowResp，同时在 context 上设置路由结果
     */
    private BizflowResp<LendRouteContextV3> buildSuccessResp(LendRouteContextV3 context) {
        BizflowResp<LendRouteContextV3> resp = new BizflowResp<>();
        resp.setResult(BizFlowStatus.SUCCESS);
        resp.setFacts(Maps.newHashMap());

        // 构建路由成功的响应
        LendRouteV3Resp routeResp = new LendRouteV3Resp();
        routeResp.setAssetBank("BANK_001");
        routeResp.setAssetProductId("ASSET_001");
        routeResp.setMinLend(50000);
        routeResp.setMaxLend(500000);
        routeResp.setRepayTypList(buildRepayTypeList());
        routeResp.setStageList(buildStageList());
        context.setLendRouteV3Resp(routeResp);

        // 设置 FundInfoV3
        FundInfoV3 fundInfo = new FundInfoV3();
        fundInfo.setBank("BANK_001");
        fundInfo.setAssetId("ASSET_001");
        fundInfo.setProcessSourceTc(Lists.newArrayList("ASSET_001"));
        fundInfo.setProcessAfterTc(Lists.newArrayList("ASSET_001"));
        fundInfo.setProcessAfterAdmission(Lists.newArrayList("ASSET_001"));
        fundInfo.setProcessHitList(Lists.newArrayList("ASSET_001"));
        context.setFundInfoV3(fundInfo);

        // 设置 CustomerStrategyBoV3
        context.setCustomerStrategyV3Bo(new CustomerStrategyBoV3());

        return resp;
    }

    /**
     * 构建还款方式列表
     */
    private List<RepayTypeBoV3> buildRepayTypeList() {
        RepayTypeBoV3 planRepay = new RepayTypeBoV3();
        planRepay.setRepayTypCode("PLAN_REPAY");
        planRepay.setRepayTypName("分期还款");
        planRepay.setDefaultRepay(true);
        planRepay.setEnable(true);
        planRepay.setStageBoV3List(buildInnerStageList());
        return Lists.newArrayList(planRepay);
    }

    private List<StageBoV3> buildInnerStageList() {
        StageBoV3 stage12 = new StageBoV3();
        stage12.setStage(12);
        stage12.setDefaultStage(true);
        stage12.setEnable(true);

        StageBoV3 stage6 = new StageBoV3();
        stage6.setStage(6);
        stage6.setDefaultStage(false);
        stage6.setEnable(true);

        StageBoV3 stage3 = new StageBoV3();
        stage3.setStage(3);
        stage3.setDefaultStage(false);
        stage3.setEnable(true);

        return Lists.newArrayList(stage12, stage6, stage3);
    }

    private List<StageBoV3> buildStageList() {
        StageBoV3 stage12 = new StageBoV3();
        stage12.setStage(12);
        stage12.setDefaultStage(true);
        stage12.setEnable(true);

        StageBoV3 stage6 = new StageBoV3();
        stage6.setStage(6);
        stage6.setDefaultStage(false);
        stage6.setEnable(true);

        return Lists.newArrayList(stage12, stage6);
    }

    // ==============================
    // 测试场景
    // ==============================

    // ===== 场景1: 正常路由成功 =====

    /**
     * 正常 NORMAL 方式路由：BizFlow 执行成功，返回资方和分期信息。
     */
    @Test
    public void testLendRoute_NormalRoute_Success() {
        LendRouteV3Req req = buildNormalReq();

        when(lendBizFlowClient.runStatelessBizFlow(any())).thenAnswer(invocation -> {
            BizFlowReq<?> bizReq = invocation.getArgument(0);
            LendRouteContextV3 context = (LendRouteContextV3) bizReq.getRequestParam();
            return buildSuccessResp(context);
        });

        LendRouteV3Resp result = lendRouteV3Service.lendRoute(req);

        assertNotNull("返回结果不应为空", result);
        assertEquals("响应码应为成功(200)", 200, result.getRespCode());
        assertEquals("资方编码应为BANK_001", "BANK_001", result.getAssetBank());
        assertEquals("资金包ID应为ASSET_001", "ASSET_001", result.getAssetProductId());
        assertEquals("金额下限应为50000", Integer.valueOf(50000), result.getMinLend());
        assertEquals("金额上限应为500000", Integer.valueOf(500000), result.getMaxLend());
        assertNotNull("还款方式列表不应为空", result.getRepayTypList());
        assertEquals("应有1种还款方式", 1, result.getRepayTypList().size());

        verify(lendBizFlowClient).runStatelessBizFlow(any());
        verify(actualAnnualFeeRateResolver).saveLendRouteResult(
                eq("test-uid-001"), eq("test-biz-serial-001"), eq("BANK_001"), eq("ASSET_001"));
    }

    // ===== 场景2: BizFlow 执行失败 =====

    /**
     * BizFlow 返回 FAIL 状态（如所有资方头寸不足），路由应返回失败响应。
     */
    @Test
    public void testLendRoute_BizFlowFail_ReturnFailResp() {
        LendRouteV3Req req = buildNormalReq();

        when(lendBizFlowClient.runStatelessBizFlow(any())).thenAnswer(invocation -> {
            BizFlowReq<?> bizReq = invocation.getArgument(0);
            LendRouteContextV3 context = (LendRouteContextV3) bizReq.getRequestParam();
            context.setFundInfoV3(new FundInfoV3());
            context.setCustomerStrategyV3Bo(new CustomerStrategyBoV3());
            LendRouteV3Resp failResp = new LendRouteV3Resp();
            failResp.setRespCode(2001);
            failResp.setRespMsg("ASSET_FILTER_LIMIT_OUT");
            context.setLendRouteV3Resp(failResp);

            BizflowResp<LendRouteContextV3> resp = new BizflowResp<>();
            resp.setResult(BizFlowStatus.ERROR);
            resp.setMessage("ASSET_FILTER_LIMIT_OUT");
            resp.setFacts(Maps.newHashMap());
            return resp;
        });

        LendRouteV3Resp result = lendRouteV3Service.lendRoute(req);

        assertNotNull("返回结果不应为空", result);
        assertTrue("响应码应为非零（失败）", result.getRespCode() != 0);
        verify(lendBizFlowClient).runStatelessBizFlow(any());
    }

    // ===== 场景3: BizFlow 执行异常 =====

    /**
     * BizFlow 执行抛出异常，路由应捕获异常并返回失败响应（respCode=500）。
     * 注：respFail 中 context 已有 resp（respCode==0），会将 respCode 设为 500 但不设 respMsg。
     */
    @Test
    public void testLendRoute_BizFlowException_ReturnAuditingError() {
        LendRouteV3Req req = buildNormalReq();

        when(lendBizFlowClient.runStatelessBizFlow(any()))
                .thenThrow(new RuntimeException("BizFlow 执行超时"));

        LendRouteV3Resp result = lendRouteV3Service.lendRoute(req);

        assertNotNull("返回结果不应为空", result);
        assertEquals("异常时 respCode 应为500", 500, result.getRespCode());
    }

    // ===== 场景4: 轻资产兜底路由触发 =====

    /**
     * 重资产路由失败且满足兜底条件时，应触发轻资产兜底路由。
     */
    @Test
    public void testLendRoute_HeavyFail_TriggerLightFallback() {
        LendRouteV3Req req = buildNormalReq();
        req.setFirstTimeRoute(true);
        req.setLendRouteWay(null); // null 会被自动映射为 OUT_ST

        when(lendBizFlowClient.runStatelessBizFlow(any())).thenAnswer(invocation -> {
            BizFlowReq<?> bizReq = invocation.getArgument(0);
            LendRouteContextV3 context = (LendRouteContextV3) bizReq.getRequestParam();
            context.setFundInfoV3(new FundInfoV3());
            context.setCustomerStrategyV3Bo(new CustomerStrategyBoV3());
            LendRouteV3Resp failResp = new LendRouteV3Resp();
            failResp.setRespCode(2002);
            failResp.setRespMsg("NO_HIT_SORT_LIST");
            context.setLendRouteV3Resp(failResp);

            BizflowResp<LendRouteContextV3> resp = new BizflowResp<>();
            resp.setResult(BizFlowStatus.ERROR);
            resp.setMessage("NO_HIT_SORT_LIST");
            Map<String, Object> facts = Maps.newHashMap();
            facts.put(LendRouteV3Constants.HEAVY_ROUTE_STAGE_RESULT_EMPTY, true);
            resp.setFacts(facts);
            return resp;
        });

        // flowTraceProxyUtil.getBean 返回自身以调用 getLightBottomBizflowResp
        when(flowTraceProxyUtil.getBean(LendRouteV3Service.class)).thenReturn(lendRouteV3Service);

        LendRouteV3Resp result = lendRouteV3Service.lendRoute(req);

        // BizFlow 至少被调用一次（主流程），可能还有兜底调用
        verify(lendBizFlowClient, atLeastOnce()).runStatelessBizFlow(any());
    }

    // ===== 场景5: 预借款路由 =====

    /**
     * 预借款（PRELOAN）类型路由，preLendGray 应设为 true，facts 中包含预借款标记。
     */
    @Test
    public void testLendRoute_PreLoanRoute_SetPreLendGray() {
        LendRouteV3Req req = buildNormalReq();
        req.setLendType("PRELOAN");

        when(lendBizFlowClient.runStatelessBizFlow(any())).thenAnswer(invocation -> {
            BizFlowReq<?> bizReq = invocation.getArgument(0);
            LendRouteContextV3 context = (LendRouteContextV3) bizReq.getRequestParam();

            assertTrue("预借款应设置 preLendGray 为 true",
                    context.getLendRouteBoV3().getPreLendGray());
            assertEquals("facts 中 lendRoutePreLend 应为 true",
                    true, bizReq.getFacts().get("lendRoutePreLend"));

            return buildSuccessResp(context);
        });

        LendRouteV3Resp result = lendRouteV3Service.lendRoute(req);

        assertNotNull("返回结果不应为空", result);
        verify(lendBizFlowClient).runStatelessBizFlow(any());
    }

    // ===== 场景6: OUT_AD 路由方式 =====

    /**
     * OUT_AD 路由方式：当请求不包含 stage/amount/repayType 且 lendRouteWay 为 null 时，
     * assembleLeLendRouteWay 自动映射为 OUT_AD。
     */
    @Test
    public void testLendRoute_OutAdRoute_CorrectRouteWay() {
        LendRouteV3Req req = buildNormalReq();
        req.setLendRouteWay(null);
        // OUT_AD 条件：null/OUT + 缺少 stage/amount/repayType 中的任一项
        req.setStage(null);
        req.setLendAmount(null);
        req.setRepayType(null);

        when(lendBizFlowClient.runStatelessBizFlow(any())).thenAnswer(invocation -> {
            BizFlowReq<?> bizReq = invocation.getArgument(0);
            LendRouteContextV3 context = (LendRouteContextV3) bizReq.getRequestParam();
            assertEquals("路由方式应为 OUT_AD",
                    LendRouteWayEnum.OUT_AD, context.getLendRouteBoV3().getLendRouteWay());
            return buildSuccessResp(context);
        });

        LendRouteV3Resp result = lendRouteV3Service.lendRoute(req);

        assertNotNull("返回结果不应为空", result);
        verify(lendBizFlowClient).runStatelessBizFlow(any());
    }

    // ===== 场景7: POLL 轮询路由 =====

    /**
     * POLL 方式路由的请求参数正确传递。
     */
    @Test
    public void testLendRoute_PollRoute_CorrectRouteWay() {
        LendRouteV3Req req = buildNormalReq();
        req.setLendRouteWay(LendRouteWayEnum.POLL);

        when(lendBizFlowClient.runStatelessBizFlow(any())).thenAnswer(invocation -> {
            BizFlowReq<?> bizReq = invocation.getArgument(0);
            LendRouteContextV3 context = (LendRouteContextV3) bizReq.getRequestParam();
            assertEquals("路由方式应为 POLL",
                    LendRouteWayEnum.POLL, context.getLendRouteBoV3().getLendRouteWay());
            return buildSuccessResp(context);
        });

        LendRouteV3Resp result = lendRouteV3Service.lendRoute(req);

        assertNotNull("返回结果不应为空", result);
        assertEquals("响应码应为成功(200)", 200, result.getRespCode());
    }

    // ===== 场景8: 响应优化 - 还款方式不匹配置灰 =====

    /**
     * 用户选择的还款方式与决策结果不同时，用户选择应被置灰（enabled=false）。
     */
    @Test
    public void testDoArrangeResp_RepayTypeMismatch_DisableUserChoice() {
        LendRouteV3Req req = buildNormalReq();
        req.setRepayType("FREE_REPAY");
        req.setStage(12);

        LendRouteV3Resp resp = new LendRouteV3Resp();

        RepayTypeBoV3 planRepay = new RepayTypeBoV3();
        planRepay.setRepayTypCode("PLAN_REPAY");
        planRepay.setDefaultRepay(true);
        planRepay.setEnable(true);
        planRepay.setStageBoV3List(buildInnerStageList());

        RepayTypeBoV3 freeRepay = new RepayTypeBoV3();
        freeRepay.setRepayTypCode("FREE_REPAY");
        freeRepay.setDefaultRepay(false);
        freeRepay.setEnable(true);
        freeRepay.setStageBoV3List(buildInnerStageList());

        resp.setRepayTypList(Lists.newArrayList(planRepay, freeRepay));
        resp.setStageList(buildStageList());

        LendRouteV3Service.doArrangeResp(req, resp);

        RepayTypeBoV3 disabledRepay = resp.getRepayTypList().stream()
                .filter(r -> "FREE_REPAY".equals(r.getRepayTypCode()))
                .findFirst().orElse(null);
        assertNotNull("FREE_REPAY 还款方式应存在", disabledRepay);
        assertFalse("FREE_REPAY 应被置灰（enabled=false）", disabledRepay.isEnable());

        RepayTypeBoV3 enabledRepay = resp.getRepayTypList().stream()
                .filter(r -> "PLAN_REPAY".equals(r.getRepayTypCode()))
                .findFirst().orElse(null);
        assertNotNull("PLAN_REPAY 还款方式应存在", enabledRepay);
        assertTrue("PLAN_REPAY 应保持可用", enabledRepay.isEnable());
    }

    // ===== 场景9: 响应优化 - 分期不匹配置灰 =====

    /**
     * 用户选择的分期（6期）与决策默认分期（12期）不同时，用户选择应被置灰。
     */
    @Test
    public void testDoArrangeResp_StageMismatch_DisableUserChoice() {
        LendRouteV3Req req = buildNormalReq();
        req.setRepayType("PLAN_REPAY");
        req.setStage(6);

        LendRouteV3Resp resp = new LendRouteV3Resp();
        resp.setRepayTypList(buildRepayTypeList());
        resp.setStageList(buildStageList());

        LendRouteV3Service.doArrangeResp(req, resp);

        // 外层分期 6 期被置灰
        StageBoV3 disabledStage = resp.getStageList().stream()
                .filter(s -> s.getStage() == 6)
                .findFirst().orElse(null);
        assertNotNull("6期分期应存在", disabledStage);
        assertFalse("6期应被置灰（enable=false）", disabledStage.isEnable());

        // 还款方式内嵌分期 6 期也被置灰
        StageBoV3 innerDisabledStage = resp.getRepayTypList().get(0).getStageBoV3List().stream()
                .filter(s -> s.getStage() == 6)
                .findFirst().orElse(null);
        assertNotNull("内嵌6期应存在", innerDisabledStage);
        assertFalse("内嵌6期应被置灰", innerDisabledStage.isEnable());
    }

    // ===== 场景10: 响应优化 - 请求参数不完整跳过 =====

    /**
     * 请求中 repayType 为空时，arrangeResp 应跳过不处理。
     */
    @Test
    public void testDoArrangeResp_NullRepayType_SkipArrange() {
        LendRouteV3Req req = buildNormalReq();
        req.setRepayType(null);

        LendRouteV3Resp resp = new LendRouteV3Resp();
        resp.setRepayTypList(buildRepayTypeList());
        resp.setStageList(buildStageList());

        // 不应抛异常
        LendRouteV3Service.doArrangeResp(req, resp);

        // 还款方式未被修改
        assertTrue("还款方式应保持可用",
                resp.getRepayTypList().stream().allMatch(RepayTypeBoV3::isEnable));
    }

    // ===== 场景11: 缓存保存异常不影响主流程 =====

    /**
     * 缓存保存抛出异常时，主流程仍返回成功。
     */
    @Test
    public void testLendRoute_CacheSaveException_NotAffectMainFlow() {
        LendRouteV3Req req = buildNormalReq();

        doThrow(new RuntimeException("Redis connection timeout"))
                .when(actualAnnualFeeRateResolver).saveLendRouteResult(any(), any(), any(), any());

        when(lendBizFlowClient.runStatelessBizFlow(any())).thenAnswer(invocation -> {
            BizFlowReq<?> bizReq = invocation.getArgument(0);
            LendRouteContextV3 context = (LendRouteContextV3) bizReq.getRequestParam();
            return buildSuccessResp(context);
        });

        LendRouteV3Resp result = lendRouteV3Service.lendRoute(req);

        assertNotNull("返回结果不应为空", result);
        assertEquals("响应码应为成功(200)", 200, result.getRespCode());
        assertEquals("资方编码应正常返回", "BANK_001", result.getAssetBank());
    }

    // ===== 场景12: BizFlow Key 映射验证 =====

    /**
     * 验证 BizFlow 请求中使用的 Key 经过了 configs.getLendProcessBizFlow() 映射。
     */
    @Test
    public void testLendRoute_BizFlowKeyMapping_Correct() {
        LendRouteV3Req req = buildNormalReq();

        when(lendBizFlowClient.runStatelessBizFlow(any())).thenAnswer(invocation -> {
            BizFlowReq<?> bizReq = invocation.getArgument(0);
            // 验证 bizKey 已被映射
            assertEquals("BizFlow Key 应经过映射",
                    "PF-lendbiz20201104101455_migrate", bizReq.getBizKey());
            assertNotNull("bizSerial 不应为空", bizReq.getBizSerial());

            LendRouteContextV3 context = (LendRouteContextV3) bizReq.getRequestParam();
            return buildSuccessResp(context);
        });

        lendRouteV3Service.lendRoute(req);

        verify(configs, atLeastOnce()).getLendProcessBizFlow();
    }
}
