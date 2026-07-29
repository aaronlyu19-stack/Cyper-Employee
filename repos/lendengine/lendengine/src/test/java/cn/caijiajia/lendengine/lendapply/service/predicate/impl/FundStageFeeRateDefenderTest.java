package cn.caijiajia.lendengine.lendapply.service.predicate.impl;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.field.PeriodAmountMapping;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.lend.FundBasicConfigModule;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.lend.LendSparklingModule;
import cn.caijiajia.lendengine.base.BaseMockTest;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.constant.LEFunSwitchCode;
import cn.caijiajia.lendengine.common.util.LEGraySwitchUtil;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.configuration.EquityConf;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.CommonLendApplyPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateOutput;
import cn.caijiajia.lendengine.rpcservice.fundconfig.FundConfigService;
import cn.caijiajia.lendengine.util.MonitorV2ExceptionUtils;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.util.Collections;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

/**
 * FundStageFeeRateDefender 单元测试
 * 覆盖场景：
 * 1. 灰度关闭 - 权益资金包仍使用原有 maxInterestRate
 * 2. 灰度开启 + 非权益 - 使用原有 maxInterestRate
 * 3. 灰度开启 + 权益 + customerRateCap 非空 - 使用 customerRateCap
 * 4. 灰度开启 + 权益 + customerRateCap 为空 + equityRate 兜底 - 使用 equityRate
 * 5. 灰度开启 + 权益 + customerRateCap 为空 + equityRate 也为空 - 降级使用 maxInterestRate
 * 6. 边界值 - 等于上限应通过
 *
 * @author AI Assistant
 * @date 2026/03/27
 */
public class FundStageFeeRateDefenderTest extends BaseMockTest {

    @InjectMocks
    private FundStageFeeRateDefender fundStageFeeRateDefender;

    @Mock
    private FundConfigService fundConfigService;

    @Mock
    private Configs configs;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    /**
     * 场景1：灰度关闭 + 权益资金包 + 利率在 maxInterestRate 范围内 → 走原逻辑，通过
     * 灰度关闭时即使 supportBenefits=true，也不替换利率上限
     * actualRate=25.00, maxInterestRate=35.99 → 25.00 < 35.99 → 通过
     */
    @Test
    public void testVerify_GrayOff_EquityFund_ShouldUseOriginalMaxRate() {
        SimpleLendApplyPredicateInput input = buildInput("BANK_A", "ASSET_001", 6, "25.00", "UID_001");
        FundConfigLendConfig lendConfig = buildLendConfig(true, new BigDecimal("23.99"),
                new BigDecimal("10.00"), new BigDecimal("35.99"), 6);
        when(fundConfigService.getLendConfig("BANK_A", "ASSET_001")).thenReturn(lendConfig);

        try (MockedStatic<LEGraySwitchUtil> mockedGray = mockStatic(LEGraySwitchUtil.class)) {
            mockedGray.when(() -> LEGraySwitchUtil.isSwitchOn(
                eq(LEFunSwitchCode.EQUITY_FUND_STAGE_FEE_RATE_GRAY),
                anyString(),
                any()
            )).thenReturn(false);

            SimpleLendApplyPredicateOutput output = fundStageFeeRateDefender.verify(input);

            assertNotNull(output);
            assertTrue(output.isValid());
        }
    }

    /**
     * 场景2：灰度开启 + 非权益资金包 + 利率在范围内 → 校验通过（不受权益逻辑影响）
     */
    @Test
    public void testVerify_GrayOn_NonEquityFund_RateInRange_ShouldPass() {
        SimpleLendApplyPredicateInput input = buildInput("BANK_A", "ASSET_001", 6, "20.00", "UID_001");
        FundConfigLendConfig lendConfig = buildLendConfig(false, null,
                new BigDecimal("10.00"), new BigDecimal("35.99"), 6);
        when(fundConfigService.getLendConfig("BANK_A", "ASSET_001")).thenReturn(lendConfig);

        try (MockedStatic<LEGraySwitchUtil> mockedGray = mockStatic(LEGraySwitchUtil.class)) {
            mockedGray.when(() -> LEGraySwitchUtil.isSwitchOn(
                eq(LEFunSwitchCode.EQUITY_FUND_STAGE_FEE_RATE_GRAY),
                anyString(),
                any()
            )).thenReturn(true);

            SimpleLendApplyPredicateOutput output = fundStageFeeRateDefender.verify(input);

            assertNotNull(output);
            assertTrue(output.isValid());
        }
    }

    /**
     * 场景3：灰度开启 + 非权益资金包 + 利率超出范围 → 应拦截
     * actualRate=40.00, maxInterestRate=35.99 → 40.00 > 35.99 → 拦截
     */
    @Test
    public void testVerify_GrayOn_NonEquityFund_RateExceedsMax_ShouldBlock() {
        SimpleLendApplyPredicateInput input = buildInput("BANK_A", "ASSET_001", 6, "40.00", "UID_001");
        FundConfigLendConfig lendConfig = buildLendConfig(false, null,
                new BigDecimal("10.00"), new BigDecimal("35.99"), 6);
        when(fundConfigService.getLendConfig("BANK_A", "ASSET_001")).thenReturn(lendConfig);

        try (MockedStatic<LEGraySwitchUtil> mockedGray = mockStatic(LEGraySwitchUtil.class);
             MockedStatic<MonitorV2ExceptionUtils> exceptionMock = mockStatic(MonitorV2ExceptionUtils.class)) {
            mockedGray.when(() -> LEGraySwitchUtil.isSwitchOn(
                eq(LEFunSwitchCode.EQUITY_FUND_STAGE_FEE_RATE_GRAY),
                anyString(),
                any()
            )).thenReturn(true);

            fundStageFeeRateDefender.verify(input);

            exceptionMock.verify(() ->
                    MonitorV2ExceptionUtils.throwException(ErrorRspCode.FUND_STAGE_FEE_LIMIT));
        }
    }

    /**
     * 场景4：灰度开启 + 权益 + customerRateCap 非空 + 利率在 customerRateCap 范围内 → 通过
     * actualRate=20.00, customerRateCap=23.99 → 20.00 < 23.99 → 通过
     */
    @Test
    public void testVerify_GrayOn_EquityFund_WithCustomerRateCap_RateInRange_ShouldPass() {
        SimpleLendApplyPredicateInput input = buildInput("BANK_A", "ASSET_001", 6, "20.00", "UID_001");
        FundConfigLendConfig lendConfig = buildLendConfig(true, new BigDecimal("23.99"),
                new BigDecimal("10.00"), new BigDecimal("35.99"), 6);
        when(fundConfigService.getLendConfig("BANK_A", "ASSET_001")).thenReturn(lendConfig);

        try (MockedStatic<LEGraySwitchUtil> mockedGray = mockStatic(LEGraySwitchUtil.class)) {
            mockedGray.when(() -> LEGraySwitchUtil.isSwitchOn(
                eq(LEFunSwitchCode.EQUITY_FUND_STAGE_FEE_RATE_GRAY),
                anyString(),
                any()
            )).thenReturn(true);

            SimpleLendApplyPredicateOutput output = fundStageFeeRateDefender.verify(input);

            assertNotNull(output);
            assertTrue(output.isValid());
        }
    }

    /**
     * 场景5（核心场景）：灰度开启 + 权益 + customerRateCap 非空 + 利率超过 cap 但未超 max → 应拦截
     * actualRate=25.00, customerRateCap=23.99, maxInterestRate=35.99
     * 25.00 < 35.99 但 25.00 > 23.99，新逻辑应用 customerRateCap 校验 → 拦截
     */
    @Test
    public void testVerify_GrayOn_EquityFund_WithCustomerRateCap_RateExceedsCap_ShouldBlock() {
        SimpleLendApplyPredicateInput input = buildInput("BANK_A", "ASSET_001", 6, "25.00", "UID_001");
        FundConfigLendConfig lendConfig = buildLendConfig(true, new BigDecimal("23.99"),
                new BigDecimal("10.00"), new BigDecimal("35.99"), 6);
        when(fundConfigService.getLendConfig("BANK_A", "ASSET_001")).thenReturn(lendConfig);

        try (MockedStatic<LEGraySwitchUtil> mockedGray = mockStatic(LEGraySwitchUtil.class);
             MockedStatic<MonitorV2ExceptionUtils> exceptionMock = mockStatic(MonitorV2ExceptionUtils.class)) {
            mockedGray.when(() -> LEGraySwitchUtil.isSwitchOn(
                eq(LEFunSwitchCode.EQUITY_FUND_STAGE_FEE_RATE_GRAY),
                anyString(),
                any()
            )).thenReturn(true);

            fundStageFeeRateDefender.verify(input);

            exceptionMock.verify(() ->
                    MonitorV2ExceptionUtils.throwException(ErrorRspCode.FUND_STAGE_FEE_LIMIT));
        }
    }

    /**
     * 场景6：灰度开启 + 权益 + customerRateCap 为空 + equityRate 兜底 + 利率超过 equityRate → 应拦截
     * customerRateCap=null, equityRate=23.99, actualRate=25.00 → 25.00 > 23.99 → 拦截
     */
    @Test
    public void testVerify_GrayOn_EquityFund_NullCap_FallbackEquityRate_RateExceeds_ShouldBlock() {
        SimpleLendApplyPredicateInput input = buildInput("BANK_A", "ASSET_001", 6, "25.00", "UID_001");
        FundConfigLendConfig lendConfig = buildLendConfig(true, null,
                new BigDecimal("10.00"), new BigDecimal("35.99"), 6);
        when(fundConfigService.getLendConfig("BANK_A", "ASSET_001")).thenReturn(lendConfig);

        EquityConf equityConf = new EquityConf();
        equityConf.setEquityRate("23.99");
        when(configs.getEquityHoldConf()).thenReturn(equityConf);

        try (MockedStatic<LEGraySwitchUtil> mockedGray = mockStatic(LEGraySwitchUtil.class);
             MockedStatic<MonitorV2ExceptionUtils> exceptionMock = mockStatic(MonitorV2ExceptionUtils.class)) {
            mockedGray.when(() -> LEGraySwitchUtil.isSwitchOn(
                eq(LEFunSwitchCode.EQUITY_FUND_STAGE_FEE_RATE_GRAY),
                anyString(),
                any()
            )).thenReturn(true);

            fundStageFeeRateDefender.verify(input);

            exceptionMock.verify(() ->
                    MonitorV2ExceptionUtils.throwException(ErrorRspCode.FUND_STAGE_FEE_LIMIT));
        }
    }

    /**
     * 场景7：灰度开启 + 权益 + customerRateCap 为空 + equityRate 兜底 + 利率在范围内 → 通过
     * customerRateCap=null, equityRate=23.99, actualRate=20.00 → 20.00 < 23.99 → 通过
     */
    @Test
    public void testVerify_GrayOn_EquityFund_NullCap_FallbackEquityRate_RateInRange_ShouldPass() {
        SimpleLendApplyPredicateInput input = buildInput("BANK_A", "ASSET_001", 6, "20.00", "UID_001");
        FundConfigLendConfig lendConfig = buildLendConfig(true, null,
                new BigDecimal("10.00"), new BigDecimal("35.99"), 6);
        when(fundConfigService.getLendConfig("BANK_A", "ASSET_001")).thenReturn(lendConfig);

        EquityConf equityConf = new EquityConf();
        equityConf.setEquityRate("23.99");
        when(configs.getEquityHoldConf()).thenReturn(equityConf);

        try (MockedStatic<LEGraySwitchUtil> mockedGray = mockStatic(LEGraySwitchUtil.class)) {
            mockedGray.when(() -> LEGraySwitchUtil.isSwitchOn(
                eq(LEFunSwitchCode.EQUITY_FUND_STAGE_FEE_RATE_GRAY),
                anyString(),
                any()
            )).thenReturn(true);

            SimpleLendApplyPredicateOutput output = fundStageFeeRateDefender.verify(input);

            assertNotNull(output);
            assertTrue(output.isValid());
        }
    }

    /**
     * 场景8：灰度开启 + 权益 + customerRateCap 为空 + equityRate 也为空 → 降级使用 maxInterestRate
     * customerRateCap=null, equityRate=null, actualRate=30.00, max=35.99 → 30.00 < 35.99 → 通过
     */
    @Test
    public void testVerify_GrayOn_EquityFund_NullCap_NullEquityRate_FallbackMax_ShouldPass() {
        SimpleLendApplyPredicateInput input = buildInput("BANK_A", "ASSET_001", 6, "30.00", "UID_001");
        FundConfigLendConfig lendConfig = buildLendConfig(true, null,
                new BigDecimal("10.00"), new BigDecimal("35.99"), 6);
        when(fundConfigService.getLendConfig("BANK_A", "ASSET_001")).thenReturn(lendConfig);

        EquityConf equityConf = new EquityConf();
        // equityRate 默认为 null
        when(configs.getEquityHoldConf()).thenReturn(equityConf);

        try (MockedStatic<LEGraySwitchUtil> mockedGray = mockStatic(LEGraySwitchUtil.class)) {
            mockedGray.when(() -> LEGraySwitchUtil.isSwitchOn(
                eq(LEFunSwitchCode.EQUITY_FUND_STAGE_FEE_RATE_GRAY),
                anyString(),
                any()
            )).thenReturn(true);

            SimpleLendApplyPredicateOutput output = fundStageFeeRateDefender.verify(input);

            assertNotNull(output);
            assertTrue(output.isValid());
        }
    }

    /**
     * 场景9：利率低于最小值 → 应拦截（无论是否权益资金包）
     * actualRate=5.00, minInterestRate=10.00 → 5.00 < 10.00 → 拦截
     */
    @Test
    public void testVerify_RateBelowMin_ShouldBlock() {
        SimpleLendApplyPredicateInput input = buildInput("BANK_A", "ASSET_001", 6, "5.00", "UID_001");
        FundConfigLendConfig lendConfig = buildLendConfig(false, null,
                new BigDecimal("10.00"), new BigDecimal("35.99"), 6);
        when(fundConfigService.getLendConfig("BANK_A", "ASSET_001")).thenReturn(lendConfig);

        try (MockedStatic<LEGraySwitchUtil> mockedGray = mockStatic(LEGraySwitchUtil.class);
             MockedStatic<MonitorV2ExceptionUtils> exceptionMock = mockStatic(MonitorV2ExceptionUtils.class)) {
            mockedGray.when(() -> LEGraySwitchUtil.isSwitchOn(
                eq(LEFunSwitchCode.EQUITY_FUND_STAGE_FEE_RATE_GRAY),
                anyString(),
                any()
            )).thenReturn(true);

            fundStageFeeRateDefender.verify(input);

            exceptionMock.verify(() ->
                    MonitorV2ExceptionUtils.throwException(ErrorRspCode.FUND_STAGE_FEE_LIMIT));
        }
    }

    /**
     * 场景10：边界值 - 利率等于 customerRateCap → 应通过（compareTo > 0 才拦截）
     * actualRate=23.99, customerRateCap=23.99 → 23.99 == 23.99 → 通过
     */
    @Test
    public void testVerify_GrayOn_EquityFund_RateEqualsCustomerRateCap_ShouldPass() {
        SimpleLendApplyPredicateInput input = buildInput("BANK_A", "ASSET_001", 6, "23.99", "UID_001");
        FundConfigLendConfig lendConfig = buildLendConfig(true, new BigDecimal("23.99"),
                new BigDecimal("10.00"), new BigDecimal("35.99"), 6);
        when(fundConfigService.getLendConfig("BANK_A", "ASSET_001")).thenReturn(lendConfig);

        try (MockedStatic<LEGraySwitchUtil> mockedGray = mockStatic(LEGraySwitchUtil.class)) {
            mockedGray.when(() -> LEGraySwitchUtil.isSwitchOn(
                eq(LEFunSwitchCode.EQUITY_FUND_STAGE_FEE_RATE_GRAY),
                anyString(),
                any()
            )).thenReturn(true);

            SimpleLendApplyPredicateOutput output = fundStageFeeRateDefender.verify(input);

            assertNotNull(output);
            assertTrue(output.isValid());
        }
    }

    // ========== 辅助方法 ==========

    private SimpleLendApplyPredicateInput buildInput(String bank, String assetId, int stage,
                                                      String actualAnnualFeeRate, String uid) {
        SimpleLendApplyPredicateInput input = new SimpleLendApplyPredicateInput();
        CommonLendApplyPredicateInput commonInput = new CommonLendApplyPredicateInput();
        commonInput.setBank(bank);
        commonInput.setAssetId(assetId);
        commonInput.setStage(stage);
        commonInput.setActualAnnualFeeRate(actualAnnualFeeRate);
        commonInput.setUid(uid);
        input.setCommonInput(commonInput);
        return input;
    }

    private FundConfigLendConfig buildLendConfig(boolean supportBenefits, BigDecimal customerRateCap,
                                                  BigDecimal minInterestRate, BigDecimal maxInterestRate,
                                                  int period) {
        PeriodAmountMapping periodAmountMapping = new PeriodAmountMapping();
        periodAmountMapping.setPeriod(period);
        periodAmountMapping.setMinInterestRate(minInterestRate);
        periodAmountMapping.setMaxInterestRate(maxInterestRate);

        FundBasicConfigModule basicModule = new FundBasicConfigModule();
        basicModule.setPeriodAmountMapping(Collections.singletonList(periodAmountMapping));
        basicModule.setCustomerRateCap(customerRateCap);

        LendSparklingModule sparklingModule = new LendSparklingModule();
        sparklingModule.setSupportBenefits(supportBenefits);

        FundConfigLendConfig lendConfig = new FundConfigLendConfig();
        lendConfig.setFundBasicConfigModule(basicModule);
        lendConfig.setLendSparklingModule(sparklingModule);
        return lendConfig;
    }
}
