package cn.caijiajia.lendengine.service.lend.v4.service;

import cn.caijiajia.flowtrace.aspect.FlowTraceProxyUtil;
import cn.caijiajia.lendengine.bo.UserLimitAccount;
import cn.caijiajia.lendengine.client.delegator.FeatureQueryServiceDelegator;
import cn.caijiajia.lendengine.common.bo.StageBoV3;
import cn.caijiajia.lendengine.common.constant.AssetTypeEnum;
import cn.caijiajia.lendengine.common.constant.LendRiskBlockType;
import cn.caijiajia.lendengine.common.constant.LendSourceCode;
import cn.caijiajia.lendengine.common.resp.LendRouteV3Resp;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.configuration.LendRouteV4Config;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.lendengine.lendapply.service.middleware.validator.LendPropertyValidator;
import cn.caijiajia.lendengine.lendapply.service.product.ProductConfigProvider;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.ILendBizCacheOperation;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.LendBizCacheProxyService;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LoanMapService;
import cn.caijiajia.lendengine.lendcommonservice.service.common.SwitchConfigService;
import cn.caijiajia.lendengine.lendcommonservice.service.featurehub.FeatureHubService;
import cn.caijiajia.lendengine.producer.KafkaLendCostProducer;
import cn.caijiajia.lendengine.service.availablelimit.IAvailableLimitService;
import cn.caijiajia.lendengine.service.equity.EquityService;
import cn.caijiajia.lendengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.lendengine.service.lend.light.LightLendRouteService;
import cn.caijiajia.lendengine.service.lend.v3.LendRouteV3Service;
import cn.caijiajia.lendengine.service.lend.v4.dto.bo.LendRiskBlockOutputForLendMatch;
import cn.caijiajia.lendengine.service.lend.v4.dto.input.LendMatchV2Input;
import cn.caijiajia.lendengine.service.lend.v4.dto.output.LendMatchV2Output;
import cn.caijiajia.lendengine.service.lend.v4.service.customerstrategy.service.CustomerStrategyV4Service;
import cn.caijiajia.lendengine.service.lend.v4.service.probizblock.ProductBizBlockV4Service;
import cn.caijiajia.lendengine.service.lend.v4.service.riskbizblock.RiskBizBlockV4Service;
import cn.caijiajia.lendengine.service.lendplan.LendPlanOptimizationManage;
import cn.caijiajia.lendengine.service.repository.lendexecutionitem.LendExecutionItemV4Repository;
import cn.caijiajia.lendengine.service.tracking.TrackingService;
import cn.caijiajia.redis.client.DistributedLock;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.ArrayList;
import java.util.Arrays;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * 借款撮合单元测试（轻资产-API_LIGHT/TT_CASH 产品）
 * <p>
 * 测试 LendMatchV2Service.doLendMatchV2() 的轻资产流程分支（lightProcessV2），
 * 覆盖正常撮合路由、无轻资产账户预借款、风险阻断、账户不存在拒绝预借款、
 * 路由返回预借款标识、路由失败等场景。
 * <p>
 * 轻资产与重资产的核心区别：
 * - 额度来源：TC额度账户（非重资产额度账户）
 * - 路由服务：LightLendRouteService（BizFlow驱动）
 * - 不执行借款方案撮合（CustomerStrategyV4Service），方案由路由直接返回
 * - 不执行异步路由
 *
 * @author Claude
 * @date 2026-03-09
 */
@RunWith(MockitoJUnitRunner.Silent.class)
public class LendMatchV2ServiceLightAssetTest {

    private MockedStatic<cn.sunline.common.spring.SpringContextUtil> springContextUtilMock;

    @InjectMocks
    private LendMatchV2Service lendMatchV2Service;

    // ===== 核心依赖 Mock =====
    @Mock
    private ProductConfigProvider productConfigProvider;
    @Mock
    private LendRouteV3Service lendRouteV3Service;
    @Mock
    private LendBizCacheProxyService lendBizCacheProxyService;
    @Mock
    private LendPropertyValidator validator;
    @Mock
    private ConfigFunctions configFunctions;
    @Mock
    private RiskBizBlockV4Service riskBizBlockV4Service;
    @Mock
    private CustomerStrategyV4Service customerStrategyV4Service;
    @Mock
    private LendExecutionItemV4Repository lendExecutionItemV4Repository;
    @Mock
    private ProductBizBlockV4Service productBizBlockV4Service;
    @Mock
    private LendBizBlockService lendBizBlockService;
    @Mock
    private Configs configs;
    @Mock
    private EquityService equityService;
    @Mock
    private LendPlanOptimizationManage lendPlanOptimizationManage;
    @Mock
    private DistributedLock distributedLock;
    @Mock
    private ThreadPoolTaskExecutor routerExecutor;
    @Mock
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;
    @Mock
    private ILendBizCacheOperation lendBizCacheOperation;
    @Mock
    private LoanMapService loanMapService;
    @Mock
    private KafkaLendCostProducer kafkaLendCostProducer;
    @Mock
    private IAvailableLimitService availableLimitService;
    @Mock
    private FeatureHubService featureHubService;
    @Mock
    private FeatureQueryServiceDelegator featureQueryServiceDelegator;
    @Mock
    private SwitchConfigService switchConfigService;
    @Mock
    private TrackingService trackingService;
    @Mock
    private LightLendRouteService lightLendRouteService;
    @Mock
    private FlowTraceProxyUtil flowTraceProxyUtil;

    // ===== 测试数据 =====
    private LendMatchV2Input normalLightInput;
    private UserLimitAccount normalLightLimitAccount;
    private LendRiskBlockOutputForLendMatch passRiskBlock;
    private LendRouteV3Resp successRouteResp;
    private LendRouteV4Config lendRouteV4Config;

    @Before
    public void setUp() {
        // KafkaTrackUtil 内部通过 SpringContextUtil.getBean() 获取 KafkaLendCostProducer
        springContextUtilMock = mockStatic(cn.sunline.common.spring.SpringContextUtil.class);
        springContextUtilMock.when(() -> cn.sunline.common.spring.SpringContextUtil.getBean(KafkaLendCostProducer.class))
                .thenReturn(kafkaLendCostProducer);

        initTestData();
        setupCommonMocks();
    }

    @After
    public void tearDown() {
        if (springContextUtilMock != null) {
            springContextUtilMock.close();
        }
    }

    // ===== 测试数据初始化 =====

    private void initTestData() {
        // 轻资产借款输入
        normalLightInput = buildLightAssetInput();

        // TC 额度账户：可用额度 5000 元（50 万分）
        normalLightLimitAccount = new UserLimitAccount();
        normalLightLimitAccount.setAvailableLimit(500000);
        normalLightLimitAccount.setCustomerAvailableLimit(500000);
        normalLightLimitAccount.setActualAccountType("TT_CASH");

        // 风险阻断：默认通过
        passRiskBlock = new LendRiskBlockOutputForLendMatch();
        passRiskBlock.setRiskBlockType(LendRiskBlockType.PASS);
        passRiskBlock.setExecutionItemV2List(new ArrayList<>());

        // 成功路由响应
        successRouteResp = buildSuccessRouteResp();

        // 路由配置
        lendRouteV4Config = new LendRouteV4Config();
        lendRouteV4Config.defaultIfEmpty();
    }

    /**
     * 构建轻资产借款撮合输入参数
     */
    private LendMatchV2Input buildLightAssetInput() {
        LendMatchV2Input input = new LendMatchV2Input();
        input.setUid("test-uid-light-001");
        input.setBizSerial("test-biz-serial-light-001");
        input.setAssetType(AssetTypeEnum.LIGHT);
        input.setBizType(BizTypeCode.API_LIGHT);
        input.setLendSource(LendSourceCode.HB.name());
        input.setLendType(LendTypeCode.LOAN);
        input.setCustomerLimitSupport(false);
        input.setVersion("v2");
        input.setProductCd("TT_CASH");
        return input;
    }

    /**
     * 构建成功的轻资产路由响应
     */
    private LendRouteV3Resp buildSuccessRouteResp() {
        LendRouteV3Resp resp = new LendRouteV3Resp();
        resp.success();
        resp.setMinLend(50000);
        resp.setMaxLend(500000);
        resp.setAssetBank("TESTBANK");
        resp.setAssetProductId("TESTBANK_TT_12");
        resp.setLoanAllow("1");
        resp.setLightPreLoan(false);

        // 分期方案
        StageBoV3 stage6 = new StageBoV3();
        stage6.setStage(6);
        stage6.setMin(50000);
        stage6.setMax(500000);
        stage6.setEnable(true);

        StageBoV3 stage12 = new StageBoV3();
        stage12.setStage(12);
        stage12.setMin(50000);
        stage12.setMax(500000);
        stage12.setEnable(true);
        stage12.setDefaultStage(true);

        resp.setStageList(Arrays.asList(stage6, stage12));
        return resp;
    }

    private void setupCommonMocks() {
        // 配置中心
        when(configFunctions.lendRouteV4Config()).thenReturn(lendRouteV4Config);
        doNothing().when(validator).validate(any());

        // loanMapService.lightAccount: 代理执行 Supplier，返回 TC 额度账户
        when(loanMapService.lightAccount(any(), any(), any())).thenReturn(normalLightLimitAccount);

        // loanMapService.lightRouteStrategy: 代理执行 Supplier，返回路由结果
        when(loanMapService.lightRouteStrategy(any(), any(), any())).thenReturn(successRouteResp);

        // threadPoolTaskExecutor.execute 同步执行 Runnable（异步缓存预热）
        doAnswer(invocation -> {
            invocation.getArgument(0, Runnable.class).run();
            return null;
        }).when(threadPoolTaskExecutor).execute(any(Runnable.class));

        // 产品补件：默认通过
        LendRiskBlockOutputForLendMatch productBlock = new LendRiskBlockOutputForLendMatch();
        productBlock.setRiskBlockType(LendRiskBlockType.PASS);
        productBlock.setExecutionItemV2List(new ArrayList<>());
        when(productBizBlockV4Service.doProductBlockSupplementForLendMatch(any())).thenReturn(productBlock);

        // 补件合并：返回通过的风险阻断
        when(lendBizBlockService.mergeExcludeAndAssembleBlockOutput(any())).thenReturn(passRiskBlock);

        // 开关配置默认值
        when(switchConfigService.lendMatchLimitSwitch(eq(SwitchConfigService.TT_CHECK_OFFLINE), any())).thenReturn(true);
        when(switchConfigService.lendMatchLimitSwitch(eq(SwitchConfigService.LIMIT_LESS_500), any())).thenReturn(true);
    }

    // ===== 测试场景1: 轻资产撮合路由成功 =====

    /**
     * 用户有TC额度账户，路由成功返回资方和分期方案。
     * 验证：输出包含正确的额度范围和轻资产借款信息。
     */
    @Test
    public void testLightAsset_MatchAndRoute_Success() {
        // 准备：有有效 TC 额度账户
        when(riskBizBlockV4Service.riskBizBlockForLendMatchV2(any(), any()))
                .thenReturn(passRiskBlock);

        // 执行
        LendMatchV2Output output = new LendMatchV2Output();
        output.success();
        LendMatchV2Output result = lendMatchV2Service.doLendMatchV2(normalLightInput, output);

        // 验证返回结果
        assertNotNull("返回结果不应为空", result);
        assertEquals("最小借款额应为50000分", Integer.valueOf(50000), result.getMinLend());
        assertEquals("最大借款额应为500000分", Integer.valueOf(500000), result.getMaxLend());
        assertNotNull("轻资产借款信息不应为空", result.getLightLendInfo());

        // 验证调用链
        verify(loanMapService).lightAccount(any(), any(), any());
        verify(riskBizBlockV4Service).riskBizBlockForLendMatchV2(any(), any());
        verify(loanMapService).lightRouteStrategy(any(), any(), any());

        // 验证轻资产不调用重资产方案撮合
        verify(customerStrategyV4Service, never()).fetchCustomerStrategyV2ForLendMatchV2(any(), any());
        verify(customerStrategyV4Service, never()).checkForCustomerStrategyHeavy(any(), any(), any(), any(), any());
    }

    // ===== 测试场景2: 无轻资产账户 + 允许预借款 =====

    /**
     * 用户无 TC 额度账户，tt_check_offline 开关为 true，rejectLightPreLoan 为 false。
     * hasLightAccount = false，跳过风险阻断检查，路由返回预借款结果。
     */
    @Test
    public void testLightAsset_NoAccount_TtCheckOffline_PreLoan() {
        // 准备：额度账户为空
        when(loanMapService.lightAccount(any(), any(), any())).thenReturn(null);
        when(switchConfigService.lendMatchLimitSwitch(eq(SwitchConfigService.TT_CHECK_OFFLINE), any())).thenReturn(true);
        normalLightInput.setRejectLightPreLoan(false);

        // 路由返回预借款标识
        LendRouteV3Resp preLoanResp = buildSuccessRouteResp();
        preLoanResp.setLightPreLoan(true);
        when(loanMapService.lightRouteStrategy(any(), any(), any())).thenReturn(preLoanResp);

        // 执行
        LendMatchV2Output output = new LendMatchV2Output();
        output.success();
        LendMatchV2Output result = lendMatchV2Service.doLendMatchV2(normalLightInput, output);

        // 验证返回结果
        assertNotNull("返回结果不应为空", result);
        assertEquals("借款类型应为LIGHT_PRELOAN", LendTypeCode.LIGHT_PRELOAN.name(), result.getLendType());
        assertNotNull("轻资产借款信息不应为空", result.getLightLendInfo());

        // 验证无账户时跳过风险阻断检查
        verify(riskBizBlockV4Service, never()).riskBizBlockForLendMatchV2(any(), any());

        // 验证路由仍然被调用
        verify(loanMapService).lightRouteStrategy(any(), any(), any());
    }

    // ===== 测试场景3: 风险阻断 =====

    /**
     * 风控服务返回 BLOCK（被拦截），后续路由不应执行。
     */
    @Test
    public void testLightAsset_RiskBlocked_SkipRoute() {
        // 准备：风控返回阻断
        LendRiskBlockOutputForLendMatch blockResult = new LendRiskBlockOutputForLendMatch();
        blockResult.setRiskBlockType(LendRiskBlockType.BLOCK);
        blockResult.setExecutionItemV2List(new ArrayList<>());
        blockResult.setRbDays(30);

        when(riskBizBlockV4Service.riskBizBlockForLendMatchV2(any(), any()))
                .thenReturn(blockResult);

        // 执行
        LendMatchV2Output output = new LendMatchV2Output();
        output.success();
        LendMatchV2Output result = lendMatchV2Service.doLendMatchV2(normalLightInput, output);

        // 验证返回结果包含阻断信息
        assertNotNull("返回结果不应为空", result);
        assertNotNull("应包含风险阻断信息", result.getLendRiskBlockOutput());
        assertEquals("风险阻断类型应为BLOCK", LendRiskBlockType.BLOCK,
                result.getLendRiskBlockOutput().getRiskBlockType());

        // 验证路由没有执行（因为被风控拦截了）
        verify(loanMapService, never()).lightRouteStrategy(any(), any(), any());
    }

    // ===== 测试场景4: 无账户 + 拒绝预借款 =====

    /**
     * 用户无 TC 额度账户，tt_check_offline 开关为 true，rejectLightPreLoan 为 true。
     * 应抛出 QUERY_ACCOUNT_LIMIT_ERROR 异常。
     */
    @Test
    public void testLightAsset_NoAccount_RejectPreLoan_ThrowException() {
        // 准备：额度账户为空 + 拒绝预借款
        when(loanMapService.lightAccount(any(), any(), any())).thenReturn(null);
        when(switchConfigService.lendMatchLimitSwitch(eq(SwitchConfigService.TT_CHECK_OFFLINE), any())).thenReturn(true);
        normalLightInput.setRejectLightPreLoan(true);

        // 执行并验证异常
        LendMatchV2Output output = new LendMatchV2Output();
        output.success();
        try {
            lendMatchV2Service.doLendMatchV2(normalLightInput, output);
            fail("应抛出无额度账户异常");
        } catch (Exception e) {
            // 验证抛出了异常（CjjException 或包装的 RuntimeException）
            assertNotNull("异常不应为空", e);
        }

        // 验证路由没有执行
        verify(loanMapService, never()).lightRouteStrategy(any(), any(), any());
    }

    // ===== 测试场景5: 路由返回预借款标识 =====

    /**
     * 有轻资产账户，但路由结果标识为预借款。
     * 验证输出的 lendType 被设置为 LIGHT_PRELOAN。
     */
    @Test
    public void testLightAsset_RouteReturnsPreLoan_LendTypeChanged() {
        // 准备：风控通过
        when(riskBizBlockV4Service.riskBizBlockForLendMatchV2(any(), any()))
                .thenReturn(passRiskBlock);

        // 路由返回预借款标识
        LendRouteV3Resp preLoanResp = buildSuccessRouteResp();
        preLoanResp.setLightPreLoan(true);
        when(loanMapService.lightRouteStrategy(any(), any(), any())).thenReturn(preLoanResp);

        // 执行
        LendMatchV2Output output = new LendMatchV2Output();
        output.success();
        LendMatchV2Output result = lendMatchV2Service.doLendMatchV2(normalLightInput, output);

        // 验证借款类型被改为 LIGHT_PRELOAN
        assertNotNull("返回结果不应为空", result);
        assertEquals("借款类型应为LIGHT_PRELOAN", LendTypeCode.LIGHT_PRELOAN.name(), result.getLendType());
        assertNotNull("轻资产借款信息不应为空", result.getLightLendInfo());
    }

    // ===== 测试场景6: 路由服务失败 =====

    /**
     * 轻资产路由服务返回失败响应（respCode != 200）。
     * 验证失败信息正确传递到输出。
     */
    @Test
    public void testLightAsset_RouteFailure_PropagateRespCode() {
        // 准备：风控通过
        when(riskBizBlockV4Service.riskBizBlockForLendMatchV2(any(), any()))
                .thenReturn(passRiskBlock);

        // 路由返回失败
        LendRouteV3Resp failResp = new LendRouteV3Resp();
        failResp.setRespCode(500);
        failResp.setRespMsg("路由无可用资方");
        failResp.setMinLend(0);
        failResp.setMaxLend(0);
        failResp.setLightPreLoan(false);
        when(loanMapService.lightRouteStrategy(any(), any(), any())).thenReturn(failResp);

        // 执行
        LendMatchV2Output output = new LendMatchV2Output();
        output.success();
        LendMatchV2Output result = lendMatchV2Service.doLendMatchV2(normalLightInput, output);

        // 验证失败响应码被传递
        assertNotNull("返回结果不应为空", result);
        assertEquals("响应码应为500", 500, result.getRespCode());
        assertEquals("响应消息应为路由失败信息", "路由无可用资方", result.getRespMsg());
    }
}
