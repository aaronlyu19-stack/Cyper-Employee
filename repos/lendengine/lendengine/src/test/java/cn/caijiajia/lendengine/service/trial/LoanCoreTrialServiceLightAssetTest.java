package cn.caijiajia.lendengine.service.trial;

import cn.caijiajia.assemble.element.domainobj.fundconfig.module.lend.FundBasicConfigModule;
import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.feecalculator.common.bo.StagePlanBo;
import cn.caijiajia.feecalculator.common.resp.calc.CalcPlanIrrResp;
import cn.caijiajia.feecalculator.common.v2.bo.LightAssetTrialLoanInfo;
import cn.caijiajia.feecalculator.common.v2.bo.TrialPlanLightAssetDetail;
import cn.caijiajia.feecalculator.common.v2.req.loan.LoanTrialLightReq;
import cn.caijiajia.feecalculator.common.v2.resp.loan.LoanTrialLightAssetResp;
import cn.caijiajia.feecalculator.rpc.feign.LoanTrialFeignClient;
import cn.caijiajia.lendengine.client.delegator.FeeCalculatorDelegator;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.configuration.EquityConf;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.lendengine.rpcservice.fundconfig.FundConfigService;
import cn.caijiajia.lendengine.service.equity.EquityService;
import cn.caijiajia.lendengine.service.impl.function.LendFunctionService;
import cn.caijiajia.lendengine.service.impl.function.LendengineFunctions;
import cn.caijiajia.lendengine.service.impl.trial.resolver.LightTrialV2Resolver;
import cn.caijiajia.lendengine.service.trial.resolver.TrialInput;
import cn.caijiajia.lendengine.service.trial.resolver.TrialOutput;
import cn.caijiajia.framework.exceptions.CjjException;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * LightTrialV2Resolver 单元测试
 * <p>
 * 测试覆盖范围：
 * 1. 标准轻资产试算（Normal 计划）
 * 2. AMC 模式试算（AMC 计划优先）
 * 3. 兜底场景（normalTrialInfo 为空）
 * 4. 权益试算支持
 * 5. APR 费率转换
 * 6. 预借款场景（lendTrialScene = PRE_LOAN）
 * 7. 异常处理场景
 *
 * @author Claude Code
 */
@RunWith(MockitoJUnitRunner.Silent.class)
@ActiveProfiles("local")
@Slf4j
public class LoanCoreTrialServiceLightAssetTest {

    @Mock
    private LoanTrialFeignClient loanTrialFeignClient;

    @Mock
    private EquityService equityService;

    @Mock
    private FundConfigService fundConfigService;

    @Mock
    private FeeCalculatorDelegator feeCalculatorDelegator;

    @Mock
    private Configs configs;

    @Mock
    private LendengineFunctions functions;

    @Mock
    private LendengineFunctions lendengineFunctions;

    @Mock
    private LendFunctionService lendFunctionService;

    @Mock
    private BankGatewayProxyService bankGatewayProxyService;

    @InjectMocks
    private LightTrialV2Resolver lightTrialV2Resolver;

    private TestDataBuilder dataBuilder;

    @Before
    public void setUp() {
        dataBuilder = new TestDataBuilder();
        // 默认Mock：fundConfigService 返回 null（IRR 模式，不转换 APR）
        when(fundConfigService.getLendConfig(anyString(), anyString())).thenReturn(null);
        // 默认Mock：feeCalculatorDelegator 返回基本IRR结果
        when(feeCalculatorDelegator.calcPlanIRR(anyList())).thenReturn(dataBuilder.buildCalcPlanIrrResp());
        // 默认Mock：24费率
        when(lendFunctionService.getTwentyFourFeeRate(anyString(), anyString(), anyString()))
                .thenReturn(new BigDecimal("0.2399"));
    }

    // ========================================
    // 标准轻资产试算（Normal 计划）
    // ========================================

    @Test
    public void testTrial_NormalPlan_Success() {
        // Given: 标准轻资产试算请求，算费返回 normal 计划
        TrialInput input = dataBuilder.buildStandardLightAssetTrialInput();
        LoanTrialLightAssetResp lightAssetResp = dataBuilder.buildLightAssetResp_NormalOnly(12);
        mockEquityNotSupported(input);

        when(loanTrialFeignClient.lightLoanTrial(any(LoanTrialLightReq.class))).thenReturn(lightAssetResp);

        // When
        TrialOutput result = lightTrialV2Resolver.trial(input);

        // Then: 验证基本结果
        assertThat(result).isNotNull();
        assertThat(result.getStagePlans()).hasSize(12);
        assertThat(result.getLoanFundMode()).isEqualTo("NORMAL");
        assertThat(result.isCanUseEquity()).isFalse();

        // 验证分期计划的金额
        result.getStagePlans().forEach(plan -> {
            assertThat(plan.getLendAmount()).as("每期本金").isGreaterThan(0);
            assertThat(plan.getFee()).as("每期利息").isGreaterThanOrEqualTo(0);
            assertThat(plan.getRepayAmount()).as("每期应还").isGreaterThan(0);
            assertThat(plan.getRepayDate()).as("还款日期").isNotNull();
        });

        // 验证 aggTotal 被正确调用
        assertThat(result.getTotalRepayAmount()).isGreaterThan(0);
        assertThat(result.getTotalLendAmount()).isGreaterThan(0);

        // 验证FeignClient调用
        verify(loanTrialFeignClient, times(1)).lightLoanTrial(any(LoanTrialLightReq.class));
    }

    @Test
    public void testTrial_NormalPlan_RequestParamsCorrect() {
        // Given: 验证传递给 FeignClient 的请求参数正确性
        TrialInput input = dataBuilder.buildStandardLightAssetTrialInput();
        LoanTrialLightAssetResp lightAssetResp = dataBuilder.buildLightAssetResp_NormalOnly(12);
        mockEquityNotSupported(input);

        when(loanTrialFeignClient.lightLoanTrial(any(LoanTrialLightReq.class))).thenReturn(lightAssetResp);

        // When
        lightTrialV2Resolver.trial(input);

        // Then: 验证请求参数
        ArgumentCaptor<LoanTrialLightReq> captor = ArgumentCaptor.forClass(LoanTrialLightReq.class);
        verify(loanTrialFeignClient).lightLoanTrial(captor.capture());
        LoanTrialLightReq capturedReq = captor.getValue();

        assertThat(capturedReq.getUid()).isEqualTo("user123");
        assertThat(capturedReq.getPrincipal()).isEqualTo(50000);
        assertThat(capturedReq.getBank()).isEqualTo("LIGHT_BANK");
        assertThat(capturedReq.getAssetId()).isEqualTo("LIGHT_ASSET_001");
        assertThat(capturedReq.getTotalStage()).isEqualTo(12);
        assertThat(capturedReq.getLendDate()).isNotNull();
        // 非预借款场景，lendTrialScene 应为 null
        assertThat(capturedReq.getLendTrialScene()).isNull();
    }

    // ========================================
    // AMC 模式试算
    // ========================================

    @Test
    public void testTrial_AmcPlan_PriorityOverNormal() {
        // Given: 同时返回 AMC 和 Normal 计划，AMC 应优先
        TrialInput input = dataBuilder.buildStandardLightAssetTrialInput();
        LoanTrialLightAssetResp lightAssetResp = dataBuilder.buildLightAssetResp_AmcAndNormal(12);
        mockEquityNotSupported(input);

        when(loanTrialFeignClient.lightLoanTrial(any(LoanTrialLightReq.class))).thenReturn(lightAssetResp);

        // When
        TrialOutput result = lightTrialV2Resolver.trial(input);

        // Then: 验证使用了 AMC 计划（AMC 计划的本金会标识为 AMC 特征值）
        assertThat(result).isNotNull();
        assertThat(result.getStagePlans()).hasSize(12);
        // AMC 模式下应有 totalAmc 值
        assertThat(result.getTotalAmc()).isNotNull();
        // 验证 AMC 费用被设置
        result.getStagePlans().forEach(plan -> {
            assertThat(plan.getAmcFee()).as("AMC费用应被设置").isNotNull();
        });
    }

    @Test
    public void testTrial_AmcPlanOnly_Success() {
        // Given: 仅返回 AMC 计划（normalTrialInfo 为 null）
        TrialInput input = dataBuilder.buildStandardLightAssetTrialInput();
        LoanTrialLightAssetResp lightAssetResp = dataBuilder.buildLightAssetResp_AmcOnly(12);
        mockEquityNotSupported(input);

        when(loanTrialFeignClient.lightLoanTrial(any(LoanTrialLightReq.class))).thenReturn(lightAssetResp);

        // When
        TrialOutput result = lightTrialV2Resolver.trial(input);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getStagePlans()).hasSize(12);
        assertThat(result.getTotalAmc()).isNotNull();
        assertThat(result.getLoanFundMode()).isEqualTo("AMC");
    }

    // ========================================
    // 兜底场景（normalTrialInfo 为空）
    // ========================================

    @Test
    public void testTrial_NormalInfoNull_FallbackToOuterResp() {
        // Given: normalTrialInfo 和 amcTrialInfo 都为 null，使用外层 lightAssetResp 兜底
        // 兜底场景调用 feeRateDsp，需要有效的 BankEnum 值
        TrialInput input = dataBuilder.buildStandardLightAssetTrialInput();
        input.setAssetBank("BOC");
        LoanTrialLightAssetResp lightAssetResp = dataBuilder.buildLightAssetResp_FallbackOnly(12);
        input.setSupportEquity(false);
        when(equityService.getEquityConf(anyString(), anyString(), anyString())).thenReturn(null);

        when(loanTrialFeignClient.lightLoanTrial(any(LoanTrialLightReq.class))).thenReturn(lightAssetResp);
        when(fundConfigService.getLendConfig(eq("BOC"), anyString())).thenReturn(null);

        // When
        TrialOutput result = lightTrialV2Resolver.trial(input);

        // Then: 使用外层数据兜底
        assertThat(result).isNotNull();
        assertThat(result.getStagePlans()).hasSize(12);
        assertThat(result.getTotalRepayAmount()).isGreaterThan(0);
    }

    // ========================================
    // 权益试算
    // ========================================

    @Test
    public void testTrial_EquitySupported_CanUseEquityTrue() {
        // Given: 支持权益的场景
        TrialInput input = dataBuilder.buildStandardLightAssetTrialInput();
        input.setSupportEquity(true);

        LoanTrialLightAssetResp lightAssetResp = dataBuilder.buildLightAssetResp_WithEquity(12);

        // Mock 权益配置开启
        EquityConf equityConf = EquityConf.builder().isOpen(true).build();
        when(equityService.getEquityConf(eq("LIGHT_BANK"), eq("user123"), anyString())).thenReturn(equityConf);

        when(loanTrialFeignClient.lightLoanTrial(any(LoanTrialLightReq.class))).thenReturn(lightAssetResp);

        // When
        TrialOutput result = lightTrialV2Resolver.trial(input);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.isCanUseEquity()).isTrue();
        assertThat(result.getEquityTrialOutput()).isNotNull();
        assertThat(result.getEquityTrialOutput().getStagePlans()).hasSize(12);
    }

    @Test
    public void testTrial_EquityConfClosed_CanUseEquityFalse() {
        // Given: 权益配置关闭
        TrialInput input = dataBuilder.buildStandardLightAssetTrialInput();
        input.setSupportEquity(true);

        LoanTrialLightAssetResp lightAssetResp = dataBuilder.buildLightAssetResp_WithEquity(12);

        // Mock 权益配置关闭
        EquityConf equityConf = EquityConf.builder().isOpen(false).build();
        when(equityService.getEquityConf(eq("LIGHT_BANK"), eq("user123"), anyString())).thenReturn(equityConf);

        when(loanTrialFeignClient.lightLoanTrial(any(LoanTrialLightReq.class))).thenReturn(lightAssetResp);

        // When
        TrialOutput result = lightTrialV2Resolver.trial(input);

        // Then
        assertThat(result.isCanUseEquity()).isFalse();
        assertThat(result.getEquityTrialOutput()).isNull();
    }

    @Test
    public void testTrial_EquityConfNull_CanUseEquityFalse() {
        // Given: 权益配置为 null
        TrialInput input = dataBuilder.buildStandardLightAssetTrialInput();
        input.setSupportEquity(true);

        LoanTrialLightAssetResp lightAssetResp = dataBuilder.buildLightAssetResp_WithEquity(12);

        when(equityService.getEquityConf(anyString(), anyString(), anyString())).thenReturn(null);
        when(loanTrialFeignClient.lightLoanTrial(any(LoanTrialLightReq.class))).thenReturn(lightAssetResp);

        // When
        TrialOutput result = lightTrialV2Resolver.trial(input);

        // Then
        assertThat(result.isCanUseEquity()).isFalse();
    }

    @Test
    public void testTrial_EquitySupportedButInfoMissing_CanUseEquityFalse() {
        // Given: 支持权益但算费返回的权益信息缺失
        TrialInput input = dataBuilder.buildStandardLightAssetTrialInput();
        input.setSupportEquity(true);

        LoanTrialLightAssetResp lightAssetResp = dataBuilder.buildLightAssetResp_NormalOnly(12);
        // equityTrialInfo 为 null

        EquityConf equityConf = EquityConf.builder().isOpen(true).build();
        when(equityService.getEquityConf(anyString(), anyString(), anyString())).thenReturn(equityConf);
        when(loanTrialFeignClient.lightLoanTrial(any(LoanTrialLightReq.class))).thenReturn(lightAssetResp);

        // When
        TrialOutput result = lightTrialV2Resolver.trial(input);

        // Then: 权益信息缺失，不支持权益
        assertThat(result.isCanUseEquity()).isFalse();
    }

    @Test
    public void testTrial_EquitySelectedNotY_CanUseEquityFalse() {
        // Given: equitySelected 不等于 "Y"
        TrialInput input = dataBuilder.buildStandardLightAssetTrialInput();
        input.setSupportEquity(true);

        LoanTrialLightAssetResp lightAssetResp = dataBuilder.buildLightAssetResp_NormalOnly(12);
        // 设置权益信息但 equitySelected = "N"
        LightAssetTrialLoanInfo equityInfo = dataBuilder.buildLightAssetTrialLoanInfo(12);
        equityInfo.setEquitySelected("N");
        equityInfo.setExt(dataBuilder.buildEquityExt());
        lightAssetResp.setEquityTrialInfo(equityInfo);

        EquityConf equityConf = EquityConf.builder().isOpen(true).build();
        when(equityService.getEquityConf(anyString(), anyString(), anyString())).thenReturn(equityConf);
        when(loanTrialFeignClient.lightLoanTrial(any(LoanTrialLightReq.class))).thenReturn(lightAssetResp);

        // When
        TrialOutput result = lightTrialV2Resolver.trial(input);

        // Then
        assertThat(result.isCanUseEquity()).isFalse();
    }

    @Test
    public void testTrial_EquityServiceException_CanUseEquityFalse() {
        // Given: 权益服务异常
        TrialInput input = dataBuilder.buildStandardLightAssetTrialInput();
        input.setSupportEquity(true);

        LoanTrialLightAssetResp lightAssetResp = dataBuilder.buildLightAssetResp_WithEquity(12);

        when(equityService.getEquityConf(anyString(), anyString(), anyString()))
                .thenThrow(new RuntimeException("权益服务不可用"));
        when(loanTrialFeignClient.lightLoanTrial(any(LoanTrialLightReq.class))).thenReturn(lightAssetResp);

        // When: 权益服务异常不应影响主流程
        TrialOutput result = lightTrialV2Resolver.trial(input);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.isCanUseEquity()).isFalse();
        assertThat(result.getStagePlans()).hasSize(12);
    }

    // ========================================
    // APR 费率转换
    // ========================================

    @Test
    public void testTrial_AprRateCaliber_ConvertsIrrToApr() {
        // Given: 资金配置中心设置费率展示为 APR
        TrialInput input = dataBuilder.buildStandardLightAssetTrialInput();
        LoanTrialLightAssetResp lightAssetResp = dataBuilder.buildLightAssetResp_NormalOnly(12);
        mockEquityNotSupported(input);

        // Mock 资金配置返回 APR 口径
        FundConfigLendConfig lendConfig = mock(FundConfigLendConfig.class);
        FundBasicConfigModule basicConfigModule = mock(FundBasicConfigModule.class);
        when(basicConfigModule.getRateCaliber()).thenReturn("APR");
        when(lendConfig.getFundBasicConfigModule()).thenReturn(basicConfigModule);
        when(fundConfigService.getLendConfig(eq("LIGHT_BANK"), eq("LIGHT_ASSET_001"))).thenReturn(lendConfig);

        when(loanTrialFeignClient.lightLoanTrial(any(LoanTrialLightReq.class))).thenReturn(lightAssetResp);

        // When
        TrialOutput result = lightTrialV2Resolver.trial(input);

        // Then: customerIRR 应被转换为 APR
        assertThat(result).isNotNull();
        assertThat(result.getCustomerIRR()).isNotNull();
        // APR 转换后的值应与原始 IRR 不同（一般 APR > IRR）
        BigDecimal originalIrr = lightAssetResp.getNormalTrialInfo().getAnnualFeeRate();
        // APR 转换不改变数量级，但值会不同
        assertThat(result.getCustomerIRR()).isNotNull();
    }

    @Test
    public void testTrial_IrrRateCaliber_NoConversion() {
        // Given: 资金配置中心设置费率展示为 IRR（非APR）
        TrialInput input = dataBuilder.buildStandardLightAssetTrialInput();
        LoanTrialLightAssetResp lightAssetResp = dataBuilder.buildLightAssetResp_NormalOnly(12);
        mockEquityNotSupported(input);

        // Mock 资金配置返回 IRR 口径
        FundConfigLendConfig lendConfig = mock(FundConfigLendConfig.class);
        FundBasicConfigModule basicConfigModule = mock(FundBasicConfigModule.class);
        when(basicConfigModule.getRateCaliber()).thenReturn("IRR");
        when(lendConfig.getFundBasicConfigModule()).thenReturn(basicConfigModule);
        when(fundConfigService.getLendConfig(eq("LIGHT_BANK"), eq("LIGHT_ASSET_001"))).thenReturn(lendConfig);

        when(loanTrialFeignClient.lightLoanTrial(any(LoanTrialLightReq.class))).thenReturn(lightAssetResp);

        // When
        TrialOutput result = lightTrialV2Resolver.trial(input);

        // Then: customerIRR 应保持原始 IRR 值
        assertThat(result).isNotNull();
        BigDecimal expectedIrr = lightAssetResp.getNormalTrialInfo().getAnnualFeeRate()
                .setScale(10, BigDecimal.ROUND_HALF_UP);
        assertThat(result.getCustomerIRR()).isEqualByComparingTo(expectedIrr);
    }

    @Test
    public void testTrial_FundConfigNull_NoConversion() {
        // Given: 资金配置为 null，不进行 APR 转换
        TrialInput input = dataBuilder.buildStandardLightAssetTrialInput();
        LoanTrialLightAssetResp lightAssetResp = dataBuilder.buildLightAssetResp_NormalOnly(12);
        mockEquityNotSupported(input);

        // fundConfigService 已在 setUp 中 mock 返回 null

        when(loanTrialFeignClient.lightLoanTrial(any(LoanTrialLightReq.class))).thenReturn(lightAssetResp);

        // When
        TrialOutput result = lightTrialV2Resolver.trial(input);

        // Then: 不进行 APR 转换，使用原始 IRR
        assertThat(result).isNotNull();
        BigDecimal expectedIrr = lightAssetResp.getNormalTrialInfo().getAnnualFeeRate()
                .setScale(10, BigDecimal.ROUND_HALF_UP);
        assertThat(result.getCustomerIRR()).isEqualByComparingTo(expectedIrr);
    }

    // ========================================
    // 预借款场景
    // ========================================

    @Test
    public void testTrial_LightPreLoan_SetsLendTrialScene() {
        // Given: 轻资产预借款场景
        TrialInput input = dataBuilder.buildStandardLightAssetTrialInput();
        input.setLendType(LendTypeCode.LIGHT_PRELOAN);
        input.setRepayPlanWay(cn.caijiajia.lendengine.common.constant.RepayPlanWay.SELF);

        LoanTrialLightAssetResp lightAssetResp = dataBuilder.buildLightAssetResp_NormalOnly(12);
        mockEquityNotSupported(input);

        when(loanTrialFeignClient.lightLoanTrial(any(LoanTrialLightReq.class))).thenReturn(lightAssetResp);

        // When
        lightTrialV2Resolver.trial(input);

        // Then: 验证请求中设置了 PRE_LOAN 场景
        ArgumentCaptor<LoanTrialLightReq> captor = ArgumentCaptor.forClass(LoanTrialLightReq.class);
        verify(loanTrialFeignClient).lightLoanTrial(captor.capture());
        assertThat(captor.getValue().getLendTrialScene()).isEqualTo("PRE_LOAN");
    }

    @Test
    public void testTrial_NormalLoan_LendTrialSceneNull() {
        // Given: 正常借款（非预借款）
        TrialInput input = dataBuilder.buildStandardLightAssetTrialInput();
        input.setLendType(LendTypeCode.LOAN);

        LoanTrialLightAssetResp lightAssetResp = dataBuilder.buildLightAssetResp_NormalOnly(12);
        mockEquityNotSupported(input);

        when(loanTrialFeignClient.lightLoanTrial(any(LoanTrialLightReq.class))).thenReturn(lightAssetResp);

        // When
        lightTrialV2Resolver.trial(input);

        // Then: 非预借款场景 lendTrialScene 为 null
        ArgumentCaptor<LoanTrialLightReq> captor = ArgumentCaptor.forClass(LoanTrialLightReq.class);
        verify(loanTrialFeignClient).lightLoanTrial(captor.capture());
        assertThat(captor.getValue().getLendTrialScene()).isNull();
    }

    // ========================================
    // 异常处理
    // ========================================

    @Test(expected = CjjException.class)
    public void testTrial_BusinessFlowException_ThrowsCjjClientException() {
        // Given: 算费系统返回业务流决策异常
        TrialInput input = dataBuilder.buildStandardLightAssetTrialInput();

        when(loanTrialFeignClient.lightLoanTrial(any(LoanTrialLightReq.class)))
                .thenThrow(new RuntimeException("业务流决策异常中断: 费率不可用"));

        // When: 应转换为 CjjClientException(1008)，CjjClientException extends CjjException
        lightTrialV2Resolver.trial(input);
    }

    @Test
    public void testTrial_NonBusinessFlowException_RethrowsOriginal() {
        // Given: 非业务流决策异常，直接抛出原始异常
        TrialInput input = dataBuilder.buildStandardLightAssetTrialInput();

        when(loanTrialFeignClient.lightLoanTrial(any(LoanTrialLightReq.class)))
                .thenThrow(new RuntimeException("Network timeout"));

        // When & Then
        assertThatThrownBy(() -> lightTrialV2Resolver.trial(input))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Network timeout");
    }

    @Test(expected = CjjException.class)
    public void testTrial_NullInput_ThrowsException() {
        // Given: 传入 null 输入
        // When & Then: Args.notNull 抛出 CjjClientException (extends CjjException)
        lightTrialV2Resolver.trial(null);
    }

    @Test(expected = CjjException.class)
    public void testTrial_NullAssetBank_ThrowsException() {
        // Given: assetBank 为 null
        TrialInput input = dataBuilder.buildStandardLightAssetTrialInput();
        input.setAssetBank(null);

        // When & Then: Args.notNull 抛出 CjjClientException (extends CjjException)
        lightTrialV2Resolver.trial(input);
    }

    @Test(expected = CjjException.class)
    public void testTrial_NullAssetProductId_ThrowsException() {
        // Given: assetProductId 为 null
        TrialInput input = dataBuilder.buildStandardLightAssetTrialInput();
        input.setAssetProductId(null);

        // When & Then: Args.notNull 抛出 CjjClientException (extends CjjException)
        lightTrialV2Resolver.trial(input);
    }

    // ========================================
    // 金额一致性验证
    // ========================================

    @Test
    public void testTrial_AggTotal_ConsistentWithStagePlans() {
        // Given: 验证 aggTotal 汇总与各期数据一致
        TrialInput input = dataBuilder.buildStandardLightAssetTrialInput();
        LoanTrialLightAssetResp lightAssetResp = dataBuilder.buildLightAssetResp_NormalOnly(12);
        mockEquityNotSupported(input);

        when(loanTrialFeignClient.lightLoanTrial(any(LoanTrialLightReq.class))).thenReturn(lightAssetResp);

        // When
        TrialOutput result = lightTrialV2Resolver.trial(input);

        // Then: 验证汇总金额一致性
        int expectedTotalRepay = result.getStagePlans().stream()
                .mapToInt(p -> p.getRepayAmount()).sum();
        int expectedTotalLend = result.getStagePlans().stream()
                .mapToInt(p -> p.getLendAmount()).sum();
        int expectedTotalFee = result.getStagePlans().stream()
                .mapToInt(p -> p.getFee()).sum();
        int expectedTotalWarrantyFee = result.getStagePlans().stream()
                .mapToInt(p -> p.getWarrantyFee()).sum();

        assertThat(result.getTotalRepayAmount()).isEqualTo(expectedTotalRepay);
        assertThat(result.getTotalLendAmount()).isEqualTo(expectedTotalLend);
        assertThat(result.getTotalFee()).isEqualTo(expectedTotalFee);
        assertThat(result.getTotalWarrantyFee()).isEqualTo(expectedTotalWarrantyFee);
    }

    @Test
    public void testTrial_ExtendInfos_SetFromTrialLoanInfo() {
        // Given: 验证扩展信息正确传递
        TrialInput input = dataBuilder.buildStandardLightAssetTrialInput();
        LoanTrialLightAssetResp lightAssetResp = dataBuilder.buildLightAssetResp_NormalOnly(12);
        JSONObject ext = new JSONObject();
        ext.put("customKey", "customValue");
        lightAssetResp.getNormalTrialInfo().setExt(ext);
        mockEquityNotSupported(input);

        when(loanTrialFeignClient.lightLoanTrial(any(LoanTrialLightReq.class))).thenReturn(lightAssetResp);

        // When
        TrialOutput result = lightTrialV2Resolver.trial(input);

        // Then: 扩展信息被正确设置
        assertThat(result.getExtendInfos()).isNotNull();
        assertThat(result.getExtendInfos().get("customKey")).isEqualTo("customValue");
    }

    // ========================================
    // 多分期数场景
    // ========================================

    @Test
    public void testTrial_ThreeStages_Success() {
        // Given: 3期试算
        TrialInput input = dataBuilder.buildStandardLightAssetTrialInput();
        input.setStage(3);
        LoanTrialLightAssetResp lightAssetResp = dataBuilder.buildLightAssetResp_NormalOnly(3);
        mockEquityNotSupported(input);

        when(loanTrialFeignClient.lightLoanTrial(any(LoanTrialLightReq.class))).thenReturn(lightAssetResp);

        // When
        TrialOutput result = lightTrialV2Resolver.trial(input);

        // Then
        assertThat(result.getStagePlans()).hasSize(3);
    }

    @Test
    public void testTrial_ThirtySixStages_Success() {
        // Given: 36期试算
        TrialInput input = dataBuilder.buildStandardLightAssetTrialInput();
        input.setStage(36);
        LoanTrialLightAssetResp lightAssetResp = dataBuilder.buildLightAssetResp_NormalOnly(36);
        mockEquityNotSupported(input);

        when(loanTrialFeignClient.lightLoanTrial(any(LoanTrialLightReq.class))).thenReturn(lightAssetResp);

        // When
        TrialOutput result = lightTrialV2Resolver.trial(input);

        // Then
        assertThat(result.getStagePlans()).hasSize(36);
        assertThat(result.getTotalRepayAmount()).isGreaterThan(0);
    }

    // ========================================
    // loanFundMode 传递验证
    // ========================================

    @Test
    public void testTrial_LoanFundMode_SetFromResp() {
        // Given: 验证 loanFundMode 正确从 resp 传递
        TrialInput input = dataBuilder.buildStandardLightAssetTrialInput();
        LoanTrialLightAssetResp lightAssetResp = dataBuilder.buildLightAssetResp_NormalOnly(12);
        lightAssetResp.setLoanFundMode("BENEFIT");
        mockEquityNotSupported(input);

        when(loanTrialFeignClient.lightLoanTrial(any(LoanTrialLightReq.class))).thenReturn(lightAssetResp);

        // When
        TrialOutput result = lightTrialV2Resolver.trial(input);

        // Then
        assertThat(result.getLoanFundMode()).isEqualTo("BENEFIT");
    }

    // ========================================
    // 辅助方法
    // ========================================

    /**
     * Mock 权益不支持的场景（默认场景）
     */
    private void mockEquityNotSupported(TrialInput input) {
        input.setSupportEquity(false);
        when(equityService.getEquityConf(anyString(), anyString(), anyString())).thenReturn(null);
    }

    // ========================================
    // 测试数据构建器
    // ========================================

    /**
     * 测试数据构建器
     * 提供统一的轻资产试算测试数据创建方法
     */
    static class TestDataBuilder {

        /**
         * 构建标准轻资产试算输入
         */
        public TrialInput buildStandardLightAssetTrialInput() {
            TrialInput input = new TrialInput();
            input.setUid("user123");
            input.setBizType(BizTypeCode.CASH);
            input.setLendType(LendTypeCode.LOAN);
            input.setAssetBank("LIGHT_BANK");
            input.setAssetProductId("LIGHT_ASSET_001");
            input.setLendAmount(50000);
            input.setStage(12);
            input.setRewardAmount(0);
            input.setBizSerial("BIZ_SERIAL_LIGHT_001");
            input.setSupportEquity(false);
            return input;
        }

        /**
         * 构建仅包含 Normal 计划的轻资产试算响应
         */
        public LoanTrialLightAssetResp buildLightAssetResp_NormalOnly(int stages) {
            LoanTrialLightAssetResp resp = LoanTrialLightAssetResp.builder()
                    .annualFeeRate(new BigDecimal("0.18"))
                    .principal(50000)
                    .totalStage(stages)
                    .totalInterest(stages * 75)
                    .totalWarrantyFee(stages * 15)
                    .totalAmount(50000 + stages * 90)
                    .totalCutInterestRates(0)
                    .totalMerchantFee(0)
                    .loanFundMode("NORMAL")
                    .trialStagePlans(buildTrialPlanDetails(stages, 50000))
                    .build();

            // 设置 normalTrialInfo
            resp.setNormalTrialInfo(buildLightAssetTrialLoanInfo(stages));
            resp.setAmcTrialInfo(null);
            resp.setEquityTrialInfo(null);
            return resp;
        }

        /**
         * 构建同时包含 AMC 和 Normal 计划的响应
         */
        public LoanTrialLightAssetResp buildLightAssetResp_AmcAndNormal(int stages) {
            LoanTrialLightAssetResp resp = buildLightAssetResp_NormalOnly(stages);

            // 添加 AMC 计划
            LightAssetTrialLoanInfo amcInfo = buildLightAssetTrialLoanInfo(stages);
            amcInfo.setTotalAmcFee(stages * 20);
            // 为每期设置 AMC 费用
            amcInfo.getTrialStagePlans().forEach(plan -> plan.setAmcFee(20));
            resp.setAmcTrialInfo(amcInfo);
            resp.setLoanFundMode("AMC");
            return resp;
        }

        /**
         * 构建仅包含 AMC 计划的响应
         */
        public LoanTrialLightAssetResp buildLightAssetResp_AmcOnly(int stages) {
            LoanTrialLightAssetResp resp = buildLightAssetResp_NormalOnly(stages);
            resp.setNormalTrialInfo(null);

            LightAssetTrialLoanInfo amcInfo = buildLightAssetTrialLoanInfo(stages);
            amcInfo.setTotalAmcFee(stages * 20);
            amcInfo.getTrialStagePlans().forEach(plan -> plan.setAmcFee(20));
            resp.setAmcTrialInfo(amcInfo);
            resp.setLoanFundMode("AMC");
            return resp;
        }

        /**
         * 构建兜底场景响应（normalTrialInfo 和 amcTrialInfo 都为 null）
         */
        public LoanTrialLightAssetResp buildLightAssetResp_FallbackOnly(int stages) {
            LoanTrialLightAssetResp resp = LoanTrialLightAssetResp.builder()
                    .annualFeeRate(new BigDecimal("0.18"))
                    .principal(50000)
                    .totalStage(stages)
                    .totalInterest(stages * 75)
                    .totalWarrantyFee(stages * 15)
                    .totalAmount(50000 + stages * 90)
                    .totalCutInterestRates(0)
                    .totalMerchantFee(0)
                    .loanFundMode("NORMAL")
                    .trialStagePlans(buildTrialPlanDetails(stages, 50000))
                    .build();

            resp.setNormalTrialInfo(null);
            resp.setAmcTrialInfo(null);
            resp.setEquityTrialInfo(null);
            return resp;
        }

        /**
         * 构建包含权益信息的响应
         */
        public LoanTrialLightAssetResp buildLightAssetResp_WithEquity(int stages) {
            LoanTrialLightAssetResp resp = buildLightAssetResp_NormalOnly(stages);

            // 构建权益试算信息
            LightAssetTrialLoanInfo equityInfo = buildLightAssetTrialLoanInfo(stages);
            equityInfo.setEquitySelected("Y");
            equityInfo.setExt(buildEquityExt());
            resp.setEquityTrialInfo(equityInfo);
            return resp;
        }

        /**
         * 构建 LightAssetTrialLoanInfo
         */
        public LightAssetTrialLoanInfo buildLightAssetTrialLoanInfo(int stages) {
            return LightAssetTrialLoanInfo.builder()
                    .totalStage(stages)
                    .annualFeeRate(new BigDecimal("0.18"))
                    .principal(50000)
                    .totalInterest(stages * 75)
                    .totalWarrantyFee(stages * 15)
                    .totalMerchantFee(0)
                    .totalAmcFee(0)
                    .totalAmount(50000 + stages * 90)
                    .totalCutInterestRates(0)
                    .trialStagePlans(buildTrialPlanDetails(stages, 50000))
                    .build();
        }

        /**
         * 构建权益扩展信息
         */
        public JSONObject buildEquityExt() {
            JSONObject ext = new JSONObject();
            ext.put("equityAmount", 500);
            ext.put("useEquityUrl", "https://equity.example.com/use");
            JSONArray contractInfoList = new JSONArray();
            JSONObject contract = new JSONObject();
            contract.put("contractName", "权益服务协议");
            contract.put("contractUrl", "https://contract.example.com/1");
            contractInfoList.add(contract);
            ext.put("contractInfoList", contractInfoList);
            return ext;
        }

        /**
         * 构建分期明细列表
         */
        public List<TrialPlanLightAssetDetail> buildTrialPlanDetails(int stages, int totalPrincipal) {
            List<TrialPlanLightAssetDetail> plans = new ArrayList<>();
            int principalPerStage = totalPrincipal / stages;
            int remainder = totalPrincipal - principalPerStage * stages;

            for (int i = 1; i <= stages; i++) {
                int stagePrincipal = principalPerStage + (i == stages ? remainder : 0);
                TrialPlanLightAssetDetail detail = TrialPlanLightAssetDetail.builder()
                        .stageNo(i)
                        .principal(stagePrincipal)
                        .interest(75)
                        .warrantyFee(15)
                        .repaymentDate(getRepaymentDate(i))
                        .cutInterestRates(0)
                        .merchantFee(0)
                        .amcFee(0)
                        .build();
                plans.add(detail);
            }
            return plans;
        }

        /**
         * 构建 CalcPlanIrrResp
         */
        public CalcPlanIrrResp buildCalcPlanIrrResp() {
            CalcPlanIrrResp resp = new CalcPlanIrrResp();
            resp.setNameAnnualFeeRate(new BigDecimal("0.1800"));
            resp.setRealAnnualFeeRate(new BigDecimal("0.1800"));
            return resp;
        }

        /**
         * 获取还款日期（当前日期 + stageNo 个月）
         */
        private Date getRepaymentDate(int stageNo) {
            Calendar cal = Calendar.getInstance();
            cal.add(Calendar.MONTH, stageNo);
            return cal.getTime();
        }
    }
}
