package cn.caijiajia.lendengine.service.lend.v4.service;

import cn.caijiajia.flowtrace.aspect.FlowTraceProxyUtil;
import cn.caijiajia.lendengine.bo.UserLimitAccount;
import cn.caijiajia.lendengine.client.delegator.FeatureQueryServiceDelegator;
import cn.caijiajia.lendengine.common.constant.AssetTypeEnum;
import cn.caijiajia.lendengine.common.constant.LendRiskBlockType;
import cn.caijiajia.lendengine.common.constant.LendSourceCode;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.configuration.LendRouteV4Config;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.lendengine.constant.UserAccTypeCode;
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
import cn.caijiajia.lendengine.service.lend.v4.service.customerstrategy.dto.CustomerStrategyV4Resp;
import cn.caijiajia.lendengine.service.lend.v4.service.customerstrategy.service.CustomerStrategyV4Service;
import cn.caijiajia.lendengine.service.lend.v4.service.probizblock.ProductBizBlockV4Service;
import cn.caijiajia.lendengine.service.lend.v4.service.riskbizblock.RiskBizBlockV4Service;
import cn.caijiajia.lendengine.service.lendplan.LendPlanOptimizationManage;
import cn.caijiajia.lendengine.service.repository.lendexecutionitem.LendExecutionItemV4Repository;
import cn.caijiajia.lendengine.service.tracking.TrackingService;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSON;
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
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 借款撮合单元测试V3（重资产-CASH产品）
 * <p>
 * 测试 LendMatchV2Service.doLendMatchV2() 的重资产流程分支，
 * 覆盖正常撮合、额度不足、无可用分期、风险阻断、预借款、外部服务异常等场景。
 *
 * @author Claude
 * @date 2026-02-26
 */
@RunWith(MockitoJUnitRunner.Silent.class)
public class LendMatchV2ServiceTestV3 {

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
    private LendMatchV2Input normalInput;
    private UserLimitAccount normalLimitAccount;
    private CustomerStrategyV4Resp normalStrategyResp;
    private LendRiskBlockOutputForLendMatch passRiskBlock;
    private LendRouteV4Config lendRouteV4Config;

    @Before
    public void setUp() {
        // KafkaTrackUtil 内部通过 SpringContextUtil.getBean() 获取 KafkaLendCostProducer，
        // 静态方法需要 Mock，否则会因为 Spring 容器未初始化而 NPE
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
        // 正常重资产借款输入
        normalInput = buildHeavyAssetInput(LendTypeCode.LOAN);

        // 正常额度账户：可用额度 5000 元
        normalLimitAccount = new UserLimitAccount();
        normalLimitAccount.setAvailableLimit(500000);
        normalLimitAccount.setCustomerAvailableLimit(500000);
        normalLimitAccount.setActualAccountType("CASH");

        // 正常借款方案响应：包含分期还款（3/6/12期），最小额500元，最大额5000元
        String strategyJson = "{\"maxLend\":500000,\"minLend\":50000," +
                "\"repayTypeList\":[{\"repayTypCode\":\"PLAN_REPAY\",\"repayTypName\":\"分期还款\"," +
                "\"defaultRepay\":true,\"enable\":true,\"priority\":1," +
                "\"stageBoV3List\":[" +
                "{\"stage\":12,\"max\":500000,\"min\":50000,\"defaultStage\":true,\"enable\":true,\"priority\":1,\"cornerMark\":\"推荐\"}," +
                "{\"stage\":6,\"max\":500000,\"min\":50000,\"defaultStage\":false,\"enable\":true,\"priority\":2}," +
                "{\"stage\":3,\"max\":500000,\"min\":50000,\"defaultStage\":false,\"enable\":true,\"priority\":3}" +
                "]}]," +
                "\"resultStatus\":\"SUCCESS\"}";
        normalStrategyResp = JSON.parseObject(strategyJson, CustomerStrategyV4Resp.class);

        // 风险阻断：默认通过
        passRiskBlock = new LendRiskBlockOutputForLendMatch();
        passRiskBlock.setRiskBlockType(LendRiskBlockType.PASS);
        passRiskBlock.setExecutionItemV2List(new ArrayList<>());

        // 路由配置
        lendRouteV4Config = new LendRouteV4Config();
        lendRouteV4Config.defaultIfEmpty();
    }

    /**
     * 构建重资产借款撮合输入参数
     *
     * @param lendType 借款类型：LOAN(正式借款) / PRELOAN(预借款)
     */
    private LendMatchV2Input buildHeavyAssetInput(LendTypeCode lendType) {
        LendMatchV2Input input = new LendMatchV2Input();
        input.setUid("test-uid-001");
        input.setBizSerial("test-biz-serial-001");
        input.setAssetType(AssetTypeEnum.HEAVY);
        input.setBizType(BizTypeCode.CASH);
        input.setBizTypeTag("QUICK_LEND");
        input.setLendSource(LendSourceCode.HB.name());
        input.setLendType(lendType);
        input.setUserAccType(UserAccTypeCode.HEAVY_ASSET);
        input.setCustomerLimitSupport(false);
        input.setVersion("v2");
        input.setProductCd("CASH");
        input.setAccountType("CASH");
        return input;
    }

    private void setupCommonMocks() {
        // 配置中心
        when(configFunctions.lendRouteV4Config()).thenReturn(lendRouteV4Config);
        when(productConfigProvider.safetyAccountType(any())).thenReturn("CASH");
        doNothing().when(validator).validate(any());

        // 额度查询：loanMapService.heavyAccount 代理实际的 Supplier 执行
        when(loanMapService.heavyAccount(any(), any(), any())).thenAnswer(invocation ->
                invocation.getArgument(0, java.util.function.Supplier.class).get());

        // routerExecutor.submit 直接同步执行 Callable 并返回已完成的 Future
        when(routerExecutor.submit(any(Callable.class))).thenAnswer(invocation -> {
            Callable<?> callable = invocation.getArgument(0, Callable.class);
            Object result = callable.call();
            return CompletableFuture.completedFuture(result);
        });

        // threadPoolTaskExecutor.execute 同步执行 Runnable（用于异步缓存预热等）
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
    }

    // ===== 测试场景1: 正常撮合成功 =====

    /**
     * 用户有足够额度（5000元）且借款方案匹配成功。
     * 验证：返回正确的额度范围和分期方案列表。
     */
    @Test
    public void testLendMatchV2_NormalScenario_Success() {
        // 准备
        when(lendBizCacheProxyService.safetyUserLimitAccount(any(), any(), any()))
                .thenReturn(normalLimitAccount);
        when(riskBizBlockV4Service.riskBizBlockForLendMatchV2(any(), any()))
                .thenReturn(passRiskBlock);
        when(customerStrategyV4Service.fetchCustomerStrategyV2ForLendMatchV2(any(), any()))
                .thenReturn(normalStrategyResp);
        doNothing().when(customerStrategyV4Service)
                .checkForCustomerStrategyHeavy(any(), any(), any(), any(), any());

        // 执行
        LendMatchV2Output output = new LendMatchV2Output();
        output.success();
        LendMatchV2Output result = lendMatchV2Service.doLendMatchV2(normalInput, output);

        // 验证返回结果
        assertNotNull("返回结果不应为空", result);
        assertTrue("应返回成功状态", result.isSuccess());
        assertEquals("最小借款额应为50000分", Integer.valueOf(50000), result.getMinLend());
        assertEquals("最大借款额应为500000分", Integer.valueOf(500000), result.getMaxLend());
        assertNotNull("还款方式列表不应为空", result.getRepayTypeList());
        assertEquals("应有1种还款方式", 1, result.getRepayTypeList().size());
        assertEquals("还款方式应为PLAN_REPAY", "PLAN_REPAY", result.getRepayTypeList().get(0).getRepayTypCode());
        assertEquals("应有3个分期方案", 3, result.getRepayTypeList().get(0).getStageBoV3List().size());

        // 验证调用链
        verify(lendBizCacheProxyService).safetyUserLimitAccount(any(), any(), any());
        verify(riskBizBlockV4Service).riskBizBlockForLendMatchV2(any(), any());
        verify(customerStrategyV4Service).fetchCustomerStrategyV2ForLendMatchV2(any(), any());
        verify(customerStrategyV4Service).checkForCustomerStrategyHeavy(
                eq(normalInput.getUid()), eq(500000), any(), eq(LendTypeCode.LOAN), eq(500000));
        verify(lendExecutionItemV4Repository).saveRiskExecutionItemForLendMatchV2(any(), any());
    }

    // ===== 测试场景2: 额度不足 =====

    /**
     * 用户可用额度（200元）低于方案最小借款额（500元）。
     * checkForCustomerStrategyHeavy 抛出额度不足异常。
     */
    @Test
    public void testLendMatchV2_InsufficientQuota_ThrowException() {
        // 准备：低额度
        UserLimitAccount lowLimitAccount = new UserLimitAccount();
        lowLimitAccount.setAvailableLimit(20000);
        lowLimitAccount.setCustomerAvailableLimit(20000);
        lowLimitAccount.setActualAccountType("CASH");

        when(lendBizCacheProxyService.safetyUserLimitAccount(any(), any(), any()))
                .thenReturn(lowLimitAccount);
        when(riskBizBlockV4Service.riskBizBlockForLendMatchV2(any(), any()))
                .thenReturn(passRiskBlock);
        when(customerStrategyV4Service.fetchCustomerStrategyV2ForLendMatchV2(any(), any()))
                .thenReturn(normalStrategyResp);
        // 额度校验抛出异常
        doThrow(new RuntimeException("USER_AVAILABLE_LESS_THAN_MIN_LOAN_AMOUNT"))
                .when(customerStrategyV4Service)
                .checkForCustomerStrategyHeavy(any(), eq(20000), any(), any(), eq(20000));

        // 执行并验证异常
        LendMatchV2Output output = new LendMatchV2Output();
        output.success();
        try {
            lendMatchV2Service.doLendMatchV2(normalInput, output);
            fail("应抛出额度不足异常");
        } catch (RuntimeException e) {
            assertTrue("异常信息应包含额度不足提示",
                    e.getMessage().contains("USER_AVAILABLE_LESS"));
        }

        // 验证额度校验被调用
        verify(customerStrategyV4Service).checkForCustomerStrategyHeavy(
                any(), eq(20000), any(), any(), eq(20000));
    }

    // ===== 测试场景3: 无可用分期方案 =====

    /**
     * 借款方案获取返回 FAIL_NO_CONFIG（无方案配置）。
     * checkForCustomerStrategyHeavy 抛出无配置异常。
     */
    @Test
    public void testLendMatchV2_NoAvailableStages_ThrowException() {
        // 准备：方案状态为无配置
        CustomerStrategyV4Resp noConfigResp = new CustomerStrategyV4Resp();
        noConfigResp.setResultStatus(CustomerStrategyV4Resp.ResultStatus.FAIL_NO_CONFIG);
        noConfigResp.setRepayTypeList(new ArrayList<>());

        when(lendBizCacheProxyService.safetyUserLimitAccount(any(), any(), any()))
                .thenReturn(normalLimitAccount);
        when(riskBizBlockV4Service.riskBizBlockForLendMatchV2(any(), any()))
                .thenReturn(passRiskBlock);
        when(customerStrategyV4Service.fetchCustomerStrategyV2ForLendMatchV2(any(), any()))
                .thenReturn(noConfigResp);
        // 无配置时抛出异常
        doThrow(new RuntimeException("CUSTOMER_STRATEGY_NO_CONFIG"))
                .when(customerStrategyV4Service)
                .checkForCustomerStrategyHeavy(any(), any(), any(), any(), any());

        // 执行并验证异常
        LendMatchV2Output output = new LendMatchV2Output();
        output.success();
        try {
            lendMatchV2Service.doLendMatchV2(normalInput, output);
            fail("应抛出无方案配置异常");
        } catch (RuntimeException e) {
            assertTrue("异常信息应包含无配置提示",
                    e.getMessage().contains("CUSTOMER_STRATEGY_NO_CONFIG"));
        }

        // 验证方案撮合被调用但额度校验抛异常
        verify(customerStrategyV4Service).fetchCustomerStrategyV2ForLendMatchV2(any(), any());
        verify(customerStrategyV4Service).checkForCustomerStrategyHeavy(any(), any(), any(), any(), any());
    }

    // ===== 测试场景4: 风险阻断 =====

    /**
     * 风控服务返回 BLOCK（被拦截），后续方案撮合和额度校验不应执行。
     */
    @Test
    public void testLendMatchV2_RiskBlocked_SkipSubsequentSteps() {
        // 准备：风控返回阻断
        LendRiskBlockOutputForLendMatch blockResult = new LendRiskBlockOutputForLendMatch();
        blockResult.setRiskBlockType(LendRiskBlockType.BLOCK);
        blockResult.setExecutionItemV2List(new ArrayList<>());
        blockResult.setRbDays(30);

        when(lendBizCacheProxyService.safetyUserLimitAccount(any(), any(), any()))
                .thenReturn(normalLimitAccount);
        when(riskBizBlockV4Service.riskBizBlockForLendMatchV2(any(), any()))
                .thenReturn(blockResult);
        // 合并结果也返回阻断
        when(lendBizBlockService.mergeExcludeAndAssembleBlockOutput(any())).thenReturn(blockResult);

        // 执行
        LendMatchV2Output output = new LendMatchV2Output();
        output.success();
        LendMatchV2Output result = lendMatchV2Service.doLendMatchV2(normalInput, output);

        // 验证返回结果包含阻断信息
        assertNotNull("返回结果不应为空", result);
        assertNotNull("应包含风险阻断信息", result.getLendRiskBlockOutput());
        assertEquals("风险阻断类型应为BLOCK", LendRiskBlockType.BLOCK,
                result.getLendRiskBlockOutput().getRiskBlockType());

        // 验证方案撮合和额度校验没有执行（因为被风控拦截了）
        verify(customerStrategyV4Service, never()).fetchCustomerStrategyV2ForLendMatchV2(any(), any());
        verify(customerStrategyV4Service, never()).checkForCustomerStrategyHeavy(any(), any(), any(), any(), any());
    }

    // ===== 测试场景5: 预借款场景 =====

    /**
     * 预借款（PRELOAN）不查询额度、不执行风险阻断、不做额度校验，
     * 仅获取借款方案。
     */
    @Test
    public void testLendMatchV2_PreLoan_SkipLimitAndRiskCheck() {
        // 准备：预借款输入
        LendMatchV2Input preLoanInput = buildHeavyAssetInput(LendTypeCode.PRELOAN);

        when(customerStrategyV4Service.fetchCustomerStrategyV2ForLendMatchV2(any(), any()))
                .thenReturn(normalStrategyResp);
        doNothing().when(customerStrategyV4Service)
                .checkForCustomerStrategyHeavy(any(), any(), any(), any(), any());

        // 执行
        LendMatchV2Output output = new LendMatchV2Output();
        output.success();
        LendMatchV2Output result = lendMatchV2Service.doLendMatchV2(preLoanInput, output);

        // 验证返回结果
        assertNotNull("返回结果不应为空", result);
        assertNotNull("还款方式列表不应为空", result.getRepayTypeList());

        // 验证预借款不查询额度和风险阻断
        verify(lendBizCacheProxyService, never()).safetyUserLimitAccount(any(), any(), any());
        verify(riskBizBlockV4Service, never()).riskBizBlockForLendMatchV2(any(), any());

        // 验证方案撮合仍然执行
        verify(customerStrategyV4Service).fetchCustomerStrategyV2ForLendMatchV2(any(), any());

        // 验证额度校验被调用（但预借款内部会跳过校验逻辑）
        verify(customerStrategyV4Service).checkForCustomerStrategyHeavy(
                eq(preLoanInput.getUid()), isNull(), any(), eq(LendTypeCode.PRELOAN), isNull());
    }

    // ===== 测试场景6: 额度查询服务异常 =====

    /**
     * 额度查询 Feign 调用抛出异常，验证异常向上传播。
     */
    @Test
    public void testLendMatchV2_LimitQueryFailure_ThrowException() {
        // 准备：额度查询抛出异常
        when(lendBizCacheProxyService.safetyUserLimitAccount(any(), any(), any()))
                .thenThrow(new RuntimeException("QUERY_ACCOUNT_LIMIT_ERROR"));
        when(riskBizBlockV4Service.riskBizBlockForLendMatchV2(any(), any()))
                .thenReturn(passRiskBlock);

        // 执行
        LendMatchV2Output output = new LendMatchV2Output();
        output.success();
        try {
            lendMatchV2Service.doLendMatchV2(normalInput, output);
            fail("应抛出额度查询异常");
        } catch (RuntimeException e) {
            assertTrue("异常信息应包含额度查询错误",
                    e.getMessage().contains("QUERY_ACCOUNT_LIMIT_ERROR"));
        }

        // 验证额度查询被调用
        verify(lendBizCacheProxyService, atLeastOnce()).safetyUserLimitAccount(any(), any(), any());
    }

    // ===== 测试场景7: 方案撮合服务异常 =====

    /**
     * 借款方案撮合服务（CustomerStrategyV4Service）抛出异常，
     * 验证异常被正确传播。
     */
    @Test
    public void testLendMatchV2_StrategyServiceFailure_ThrowException() {
        // 准备
        when(lendBizCacheProxyService.safetyUserLimitAccount(any(), any(), any()))
                .thenReturn(normalLimitAccount);
        when(riskBizBlockV4Service.riskBizBlockForLendMatchV2(any(), any()))
                .thenReturn(passRiskBlock);
        when(customerStrategyV4Service.fetchCustomerStrategyV2ForLendMatchV2(any(), any()))
                .thenThrow(new RuntimeException("方案撮合服务超时"));

        // 执行
        LendMatchV2Output output = new LendMatchV2Output();
        output.success();
        try {
            lendMatchV2Service.doLendMatchV2(normalInput, output);
            fail("应抛出方案撮合异常");
        } catch (RuntimeException e) {
            assertTrue("异常信息应包含超时提示",
                    e.getMessage().contains("方案撮合服务超时"));
        }

        // 验证额度校验没有执行（因为方案撮合已失败）
        verify(customerStrategyV4Service, never()).checkForCustomerStrategyHeavy(any(), any(), any(), any(), any());
    }

    // ===== 测试场景8: 额度不足且方案返回 FAIL_NO_LIMIT =====

    /**
     * 所有分期方案的最小借款额都超过用户可用额度时，
     * 方案返回 FAIL_NO_LIMIT 状态。
     */
    @Test
    public void testLendMatchV2_AllStagesExceedLimit_FailNoLimit() {
        // 准备：方案返回额度不足
        CustomerStrategyV4Resp noLimitResp = new CustomerStrategyV4Resp();
        noLimitResp.setResultStatus(CustomerStrategyV4Resp.ResultStatus.FAIL_NO_LIMIT);
        noLimitResp.setRepayTypeList(new ArrayList<>());
        noLimitResp.setMinLend(50000);
        noLimitResp.setMaxLend(500000);

        UserLimitAccount lowAccount = new UserLimitAccount();
        lowAccount.setAvailableLimit(10000);
        lowAccount.setCustomerAvailableLimit(10000);
        lowAccount.setActualAccountType("CASH");

        when(lendBizCacheProxyService.safetyUserLimitAccount(any(), any(), any()))
                .thenReturn(lowAccount);
        when(riskBizBlockV4Service.riskBizBlockForLendMatchV2(any(), any()))
                .thenReturn(passRiskBlock);
        when(customerStrategyV4Service.fetchCustomerStrategyV2ForLendMatchV2(any(), any()))
                .thenReturn(noLimitResp);
        doThrow(new RuntimeException("USER_AVAILABLE_LESS_MIN_AMOUNT_NO_LENDING_ORDERS"))
                .when(customerStrategyV4Service)
                .checkForCustomerStrategyHeavy(any(), eq(10000), any(), any(), eq(10000));

        // 执行并验证异常
        LendMatchV2Output output = new LendMatchV2Output();
        output.success();
        try {
            lendMatchV2Service.doLendMatchV2(normalInput, output);
            fail("应抛出额度不足异常");
        } catch (RuntimeException e) {
            assertTrue("异常信息应包含额度不足无在贷提示",
                    e.getMessage().contains("USER_AVAILABLE_LESS_MIN_AMOUNT_NO_LENDING_ORDERS"));
        }
    }
}
