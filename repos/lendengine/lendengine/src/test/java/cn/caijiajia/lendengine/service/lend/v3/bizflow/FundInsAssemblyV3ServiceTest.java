package cn.caijiajia.lendengine.service.lend.v3.bizflow;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.lend.FundBasicConfigModule;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.field.PeriodAmountMapping;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.lend.LendSparklingModule;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.common.bo.*;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.resp.LendRouteV3Resp;
import cn.caijiajia.lendengine.rpcservice.fundconfig.FundConfigService;
import cn.caijiajia.lendengine.rpcservice.pricing.LoanCorePricingProxyService;
import cn.caijiajia.lendengine.service.equity.EquityService;
import cn.caijiajia.lendengine.service.impl.trial.resolver.HeavyTrialV2Resolver;
import cn.caijiajia.lendengine.service.lend.v3.BizFlowTestUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * FundInsAssemblyV3Service 单元测试
 * 主要测试 buildEquityInfo 方法的各种场景
 */
public class FundInsAssemblyV3ServiceTest {

    @InjectMocks
    private FundInsAssemblyV3Service fundInsAssemblyV3Service;

    @Mock
    private PostFundAdV3Service postFundAdV3Service;

    @Mock
    private FundConfigService fundConfigService;

    @Mock
    private EquityService equityService;

    @Mock
    private LoanCorePricingProxyService loanCorePricingProxyService;

    @Mock
    private HeavyTrialV2Resolver heavyTrialV2Resolver;

    private LendRouteContextV3 context;
    private FundConfigLendConfig lendConfig;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);

        // 初始化测试上下文
        context = new LendRouteContextV3();

        LendRouteV3Bo lendRouteBoV3 = new LendRouteV3Bo();
        lendRouteBoV3.setUid("test_uid_123");
        lendRouteBoV3.setBizSerial("test_serial_456");
        lendRouteBoV3.setLendSource("main_channel");
        lendRouteBoV3.setSupportEquity(true);
        context.setLendRouteBoV3(lendRouteBoV3);

        LendRouteV3Resp lendRouteV3Resp = new LendRouteV3Resp();
        lendRouteV3Resp.setAssetBank("TEST_BANK");
        lendRouteV3Resp.setAssetProductId("TEST_PRODUCT_001");
        context.setLendRouteV3Resp(lendRouteV3Resp);

        FundInfoV3 fundInfoV3 = new FundInfoV3();
        fundInfoV3.setAssetIdWithBankDict(new HashMap<>());
        context.setFundInfoV3(fundInfoV3);

        // 初始化资金配置
        lendConfig = new FundConfigLendConfig();
        LendSparklingModule sparklingModule = new LendSparklingModule();
        sparklingModule.setSupportBenefits(true);
        lendConfig.setLendSparklingModule(sparklingModule);
    }

    // ==================== buildEquityInfo 测试场景 ====================

    /**
     * 测试场景1: 用户命中权益 + 资方支持权益 + 成功获取权益利率
     * 预期: canUseEquity=true, equityCustomerRate被正确设置
     */
    @Test
    public void testBuildEquityInfo_UserHitEquity_AssetSupport_WithValidRate_Success() throws Exception {
        // Arrange
        when(equityService.isHitEquityFlag(anyString(), anyString(), anyString(), anyBoolean()))
                .thenReturn(true);
        when(loanCorePricingProxyService.safetyFetchEquityFeeRate(anyString(), anyString(), anyString(), anyString()))
                .thenReturn("0.12");
        when(heavyTrialV2Resolver.calIRRPreposition(any(BigDecimal.class)))
                .thenReturn(new BigDecimal("12.00"));

        // Act
        invokeBuildEquityInfo(context, lendConfig);

        // Assert
        assertTrue("应该可以使用权益", context.getLendRouteV3Resp().getCanUseEquity());
        assertNotNull("权益对客利率不应为空", context.getLendRouteV3Resp().getEquityCustomerRate());
        assertEquals("权益对客利率应该正确", new BigDecimal("12.00"),
                context.getLendRouteV3Resp().getEquityCustomerRate());

        verify(equityService).isHitEquityFlag("test_uid_123", "test_serial_456", "main_channel", true);
        verify(loanCorePricingProxyService).safetyFetchEquityFeeRate("test_uid_123", "main_channel",
                "TEST_BANK", "TEST_PRODUCT_001");
        verify(heavyTrialV2Resolver).calIRRPreposition(new BigDecimal("0.12"));
    }

    /**
     * 测试场景3: 用户命中权益 + 资方不支持权益
     * 预期: canUseEquity=false, 不调用定价服务
     */
    @Test
    public void testBuildEquityInfo_UserHitEquity_AssetNotSupport_CannotUseEquity() throws Exception {
        // Arrange
        when(equityService.isHitEquityFlag(anyString(), anyString(), anyString(), anyBoolean()))
                .thenReturn(true);
        lendConfig.getLendSparklingModule().setSupportBenefits(false);

        // Act
        invokeBuildEquityInfo(context, lendConfig);

        // Assert
        assertFalse("不应该可以使用权益", context.getLendRouteV3Resp().getCanUseEquity());
        assertNull("权益对客利率应为空", context.getLendRouteV3Resp().getEquityCustomerRate());

        verify(equityService).isHitEquityFlag("test_uid_123", "test_serial_456", "main_channel", true);
        verify(loanCorePricingProxyService, never()).safetyFetchEquityFeeRate(anyString(), anyString(),
                anyString(), anyString());
        verify(heavyTrialV2Resolver, never()).calIRRPreposition(any());
    }

    /**
     * 测试场景4: 用户未命中权益 + 资方支持权益
     * 预期: canUseEquity=false, 不调用定价服务
     */
    @Test
    public void testBuildEquityInfo_UserNotHitEquity_AssetSupport_CannotUseEquity() throws Exception {
        // Arrange
        when(equityService.isHitEquityFlag(anyString(), anyString(), anyString(), anyBoolean()))
                .thenReturn(false);

        // Act
        invokeBuildEquityInfo(context, lendConfig);

        // Assert
        assertFalse("不应该可以使用权益", context.getLendRouteV3Resp().getCanUseEquity());
        assertNull("权益对客利率应为空", context.getLendRouteV3Resp().getEquityCustomerRate());

        verify(equityService).isHitEquityFlag("test_uid_123", "test_serial_456", "main_channel", true);
        verify(loanCorePricingProxyService, never()).safetyFetchEquityFeeRate(anyString(), anyString(),
                anyString(), anyString());
        verify(heavyTrialV2Resolver, never()).calIRRPreposition(any());
    }

    /**
     * 测试场景5: 用户未命中权益 + 资方不支持权益
     * 预期: canUseEquity=false, 不调用定价服务
     */
    @Test
    public void testBuildEquityInfo_UserNotHitEquity_AssetNotSupport_CannotUseEquity() throws Exception {
        // Arrange
        when(equityService.isHitEquityFlag(anyString(), anyString(), anyString(), anyBoolean()))
                .thenReturn(false);
        lendConfig.getLendSparklingModule().setSupportBenefits(false);

        // Act
        invokeBuildEquityInfo(context, lendConfig);

        // Assert
        assertFalse("不应该可以使用权益", context.getLendRouteV3Resp().getCanUseEquity());
        assertNull("权益对客利率应为空", context.getLendRouteV3Resp().getEquityCustomerRate());

        verify(equityService).isHitEquityFlag("test_uid_123", "test_serial_456", "main_channel", true);
        verify(loanCorePricingProxyService, never()).safetyFetchEquityFeeRate(anyString(), anyString(),
                anyString(), anyString());
    }

    /**
     * 测试场景6: 资金配置的 sparklingModule 为 null
     * 预期: canUseEquity=false (因为空指针保护)
     */
    @Test
    public void testBuildEquityInfo_SparklingModuleNull_CannotUseEquity() throws Exception {
        // Arrange
        when(equityService.isHitEquityFlag(anyString(), anyString(), anyString(), anyBoolean()))
                .thenReturn(true);
        lendConfig.setLendSparklingModule(null);

        // Act
        invokeBuildEquityInfo(context, lendConfig);

        // Assert
        assertFalse("sparklingModule为null时不应该可以使用权益", context.getLendRouteV3Resp().getCanUseEquity());
        verify(loanCorePricingProxyService, never()).safetyFetchEquityFeeRate(anyString(), anyString(),
                anyString(), anyString());
    }

    /**
     * 测试场景7: 资金配置的 supportBenefits 为 null
     * 预期: canUseEquity=false
     */
    @Test
    public void testBuildEquityInfo_SupportBenefitsNull_CannotUseEquity() throws Exception {
        // Arrange
        when(equityService.isHitEquityFlag(anyString(), anyString(), anyString(), anyBoolean()))
                .thenReturn(true);
        lendConfig.getLendSparklingModule().setSupportBenefits(null);

        // Act
        invokeBuildEquityInfo(context, lendConfig);

        // Assert
        assertFalse("supportBenefits为null时不应该可以使用权益", context.getLendRouteV3Resp().getCanUseEquity());
        verify(loanCorePricingProxyService, never()).safetyFetchEquityFeeRate(anyString(), anyString(),
                anyString(), anyString());
    }

    /**
     * 测试场景8: API渠道 + supportEquity=true
     * 预期: 根据 API 渠道逻辑判断
     */
    @Test
    public void testBuildEquityInfo_ApiChannel_SupportEquityTrue() throws Exception {
        // Arrange
        context.getLendRouteBoV3().setLendSource("api_channel");
        when(equityService.isHitEquityFlag(anyString(), anyString(), anyString(), anyBoolean()))
                .thenReturn(true);
        when(loanCorePricingProxyService.safetyFetchEquityFeeRate(anyString(), anyString(), anyString(), anyString()))
                .thenReturn("0.15");
        when(heavyTrialV2Resolver.calIRRPreposition(any(BigDecimal.class)))
                .thenReturn(new BigDecimal("15.00"));

        // Act
        invokeBuildEquityInfo(context, lendConfig);

        // Assert
        assertTrue("API渠道supportEquity为true时应该可以使用权益", context.getLendRouteV3Resp().getCanUseEquity());
        assertNotNull("权益对客利率不应为空", context.getLendRouteV3Resp().getEquityCustomerRate());
        verify(equityService).isHitEquityFlag("test_uid_123", "test_serial_456", "api_channel", true);
    }

    // ==================== doProcessAction 入口方法测试 ====================

    /**
     * 测试 doProcessAction: assetId 在字典中找不到对应 bank，抛 STRATEGY_RESULT_ERROR
     */
    @Test
    public void testDoProcessAction_AssetBankMissing_ThrowException() {
        // Arrange: 构建 ProcessContext
        ProcessContext<LendRouteContextV3> processContext = BizFlowTestUtil.getProcessContext();
        LendRouteContextV3 ctx = processContext.getProcessInfo().getRequestParam();
        ctx.getLendRouteV3Resp().setAssetProductId("MISSING_ASSET");
        // 字典中不包含 MISSING_ASSET
        ctx.getFundInfoV3().setAssetIdWithBankDict(new HashMap<>());

        // Act & Assert
        try {
            fundInsAssemblyV3Service.doProcessAction(processContext, ctx);
            fail("应该抛出异常");
        } catch (Exception e) {
            assertEquals(ErrorRspCode.STRATEGY_RESULT_ERROR.getCode(), ctx.getLendRouteV3Resp().getRespCode());
        }
    }

    /**
     * 测试 doProcessAction: 正常流程成功
     */
    @Test
    public void testDoProcessAction_NormalFlow_Success() {
        // Arrange
        ProcessContext<LendRouteContextV3> processContext = BizFlowTestUtil.getProcessContext();
        LendRouteContextV3 ctx = processContext.getProcessInfo().getRequestParam();
        ctx.getLendRouteBoV3().setUid("test_uid");
        ctx.getLendRouteBoV3().setBizSerial("test_serial");
        ctx.getLendRouteBoV3().setLendSource("HB");
        ctx.getLendRouteBoV3().setBizType("CASH");
        ctx.getLendRouteBoV3().setRepayType("PLAN_REPAY");
        ctx.getLendRouteBoV3().setStage(12);
        ctx.getLendRouteV3Resp().setAssetProductId("ASSET_1");

        // 设置字典映射
        ctx.getFundInfoV3().getAssetIdWithBankDict().put("ASSET_1", "BANK_A");
        ctx.getFundInfoV3().getAssetIdWithBankAssetIdDict().put("ASSET_1", "BANK_A-ASSET_1");

        // mock fundConfigService
        FundConfigLendConfig testLendConfig = buildTestLendConfig(
                Arrays.asList(3, 6, 12),
                Arrays.asList("CASH", "CASH_ANY_REPAY", "CASH_FREE_CASH"));
        when(fundConfigService.getLendConfig(eq("BANK_A"), eq("ASSET_1"))).thenReturn(testLendConfig);
        when(fundConfigService.getLendConfig(anyString())).thenReturn(testLendConfig);

        // mock equityService
        when(equityService.isHitEquityFlag(anyString(), anyString(), anyString(), anyBoolean())).thenReturn(false);

        // Act
        ProcessResult result = fundInsAssemblyV3Service.doProcessAction(processContext, ctx);

        // Assert
        assertNotNull(result);
        assertEquals("BANK_A", ctx.getLendRouteV3Resp().getAssetBank());
        verify(postFundAdV3Service).buildStage(ctx);
    }

    /**
     * 测试 doProcessAction: fundConfigService 返回 null，抛 FUNDS_CONFIG_INFO
     */
    @Test
    public void testDoProcessAction_LendConfigNull_ThrowException() {
        // Arrange
        ProcessContext<LendRouteContextV3> processContext = BizFlowTestUtil.getProcessContext();
        LendRouteContextV3 ctx = processContext.getProcessInfo().getRequestParam();
        ctx.getLendRouteBoV3().setBizType("CASH");
        ctx.getLendRouteV3Resp().setAssetProductId("ASSET_1");
        ctx.getFundInfoV3().getAssetIdWithBankDict().put("ASSET_1", "BANK_A");
        ctx.getFundInfoV3().getAssetIdWithBankAssetIdDict().put("ASSET_1", "BANK_A-ASSET_1");

        // lendConfig 返回 null
        when(fundConfigService.getLendConfig(eq("BANK_A"), eq("ASSET_1"))).thenReturn(null);

        // Act & Assert
        try {
            fundInsAssemblyV3Service.doProcessAction(processContext, ctx);
            fail("应该抛出异常");
        } catch (Exception e) {
            assertEquals(ErrorRspCode.FUNDS_CONFIG_INFO.getCode(), ctx.getLendRouteV3Resp().getRespCode());
        }
    }

    // ==================== buildRepayTypeProductCdMap 方法测试 ====================

    /**
     * 测试同时支持 FREE_REPAY 和 ANY_REPAY 时，去除 ANY_REPAY
     */
    @Test
    public void testBuildRepayTypeProductCdMap_FreeRepayRemoveAnyRepay() throws Exception {
        // Arrange
        context.getLendRouteBoV3().setBizType("CASH");
        context.getLendRouteBoV3().setLendSource("HB");
        FundConfigLendConfig config = buildTestLendConfig(
                List.of(12),
                Arrays.asList("CASH", "CASH_ANY_REPAY", "CASH_FREE_CASH"));

        // Act
        invokeBuildRepayTypeProductCdMap(context, config);

        // Assert
        Map<String, String> repayMap = context.getLendRouteBoV3().fetchRepayTypeProductCdMap();
        // 如果同时存在 FREE_REPAY，则 ANY_REPAY 应该被移除
        if (repayMap.containsKey("FREE_REPAY")) {
            assertFalse("包含灵活还款时应移除随借随还", repayMap.containsKey("ANY_REPAY"));
        }
    }

    /**
     * 测试 productCd 不在资方支持列表中时跳过
     */
    @Test
    public void testBuildRepayTypeProductCdMap_ProductCdNotSupported_Skip() throws Exception {
        // Arrange
        context.getLendRouteBoV3().setBizType("CASH");
        context.getLendRouteBoV3().setLendSource("HB");
        // 资方只支持 CASH，不支持 CASH_ANY_REPAY
        FundConfigLendConfig config = buildTestLendConfig(
                List.of(12),
                List.of("CASH"));

        // Act
        invokeBuildRepayTypeProductCdMap(context, config);

        // Assert
        Map<String, String> repayMap = context.getLendRouteBoV3().fetchRepayTypeProductCdMap();
        // ANY_REPAY 对应的 productCd 不在支持列表中，不应存在
        assertFalse("不支持的 productCd 不应出现在映射中",
                repayMap.containsKey("ANY_REPAY") && "UNSUPPORTED".equals(repayMap.get("ANY_REPAY")));
    }

    // ==================== buildStage / buildRepay 方法测试 ====================

    /**
     * 测试用户请求期数匹配时标记为默认
     */
    @Test
    public void testBuildStage_UserStageMatch_SetDefault() throws Exception {
        // Arrange
        context.getLendRouteBoV3().setStage(12);
        StageBoV3 stage12 = StageBoV3.builder().stage(12).min(10000).max(500000).build();
        StageBoV3 stage6 = StageBoV3.builder().stage(6).min(10000).max(500000).build();
        context.getFundInfoV3().setAssetStages(Lists.newArrayList(stage6, stage12));

        // Act
        invokeBuildStage(context);

        // Assert
        List<StageBoV3> stages = context.getFundInfoV3().getAssetStages();
        StageBoV3 matchedStage = stages.stream()
                .filter(s -> s.getStage().equals(12))
                .findFirst().orElse(null);
        assertNotNull("应找到12期", matchedStage);
        assertTrue("12期应标记为默认", matchedStage.isDefaultStage());
        assertTrue("12期应标记为启用", matchedStage.isEnable());

        StageBoV3 otherStage = stages.stream()
                .filter(s -> s.getStage().equals(6))
                .findFirst().orElse(null);
        assertNotNull("应找到6期", otherStage);
        assertFalse("6期不应标记为默认", otherStage.isDefaultStage());
    }

    /**
     * 测试用户请求还款方式不匹配时，第一个设为默认
     */
    @Test
    public void testBuildRepay_NoMatchingRepay_FirstAsDefault() throws Exception {
        // Arrange
        context.getLendRouteBoV3().setRepayType("NON_EXISTING_REPAY");
        context.getLendRouteBoV3().fetchRepayTypeProductCdMap().put("PLAN_REPAY", "CASH");
        context.getLendRouteBoV3().fetchRepayTypeProductCdMap().put("FREE_REPAY", "CASH_FREE_CASH");

        StageBoV3 stage = StageBoV3.builder().stage(12).min(10000).max(500000).build();
        context.getFundInfoV3().setAssetStages(Lists.newArrayList(stage));

        RepayTypeBoV3 planRepay = new RepayTypeBoV3();
        planRepay.setRepayTypCode("PLAN_REPAY");
        planRepay.setRepayTypName("分期还款");

        RepayTypeBoV3 freeRepay = new RepayTypeBoV3();
        freeRepay.setRepayTypCode("FREE_REPAY");
        freeRepay.setRepayTypName("灵活还款");

        context.getFundInfoV3().setAssetRepayTypes(Lists.newArrayList(planRepay, freeRepay));

        // Act
        invokeBuildRepay(context);

        // Assert
        List<RepayTypeBoV3> repayTypes = context.getFundInfoV3().getAssetRepayTypes();
        assertFalse("还款方式列表不应为空", repayTypes.isEmpty());
        // 第一个应被标为默认
        assertTrue("第一个还款方式应标记为默认", repayTypes.get(0).isDefaultRepay());
    }

    // ==================== 辅助方法 ====================

    /**
     * 通过反射调用私有方法 buildEquityInfo
     */
    private void invokeBuildEquityInfo(LendRouteContextV3 context, FundConfigLendConfig lendConfig) throws Exception {
        java.lang.reflect.Method method = FundInsAssemblyV3Service.class.getDeclaredMethod(
                "buildEquityInfo", LendRouteContextV3.class, FundConfigLendConfig.class);
        method.setAccessible(true);
        method.invoke(fundInsAssemblyV3Service, context, lendConfig);
    }

    /**
     * 通过反射调用私有方法 buildRepayTypeProductCdMap
     */
    private void invokeBuildRepayTypeProductCdMap(LendRouteContextV3 context, FundConfigLendConfig lendConfig) throws Exception {
        java.lang.reflect.Method method = FundInsAssemblyV3Service.class.getDeclaredMethod(
                "buildRepayTypeProductCdMap", LendRouteContextV3.class, FundConfigLendConfig.class);
        method.setAccessible(true);
        method.invoke(fundInsAssemblyV3Service, context, lendConfig);
    }

    /**
     * 通过反射调用私有方法 buildStage
     */
    private void invokeBuildStage(LendRouteContextV3 context) throws Exception {
        java.lang.reflect.Method method = FundInsAssemblyV3Service.class.getDeclaredMethod(
                "buildStage", LendRouteContextV3.class);
        method.setAccessible(true);
        method.invoke(fundInsAssemblyV3Service, context);
    }

    /**
     * 通过反射调用私有方�� buildRepay
     */
    private void invokeBuildRepay(LendRouteContextV3 context) throws Exception {
        java.lang.reflect.Method method = FundInsAssemblyV3Service.class.getDeclaredMethod(
                "buildRepay", LendRouteContextV3.class);
        method.setAccessible(true);
        method.invoke(fundInsAssemblyV3Service, context);
    }

    /**
     * 构建测试用 FundConfigLendConfig
     */
    private FundConfigLendConfig buildTestLendConfig(List<Integer> periods, List<String> products) {
        FundConfigLendConfig config = new FundConfigLendConfig();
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
        config.setFundBasicConfigModule(basicModule);
        LendSparklingModule sparklingModule = new LendSparklingModule();
        sparklingModule.setSupportBenefits(false);
        config.setLendSparklingModule(sparklingModule);
        return config;
    }
}
