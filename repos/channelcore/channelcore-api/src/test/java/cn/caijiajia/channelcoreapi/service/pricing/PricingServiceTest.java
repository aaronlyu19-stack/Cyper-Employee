package cn.caijiajia.channelcoreapi.service.pricing;

import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditLimitResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcoreapi.config.LendConfig;
import cn.caijiajia.channelcoreapi.constants.pricing.FeeType;
import cn.caijiajia.channelcoreapi.domain.pricing.StagePricingBO;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.util.NumberUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

/**
 * PricingService 单元测试类
 */
class PricingServiceTest {

    @InjectMocks
    private PricingService pricingService;

    @Mock
    private ChannelConfigService channelConfigService;

    private AutoCloseable closeable;

    @BeforeEach
    void setUp() {
        closeable = MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void tearDown() throws Exception {
        closeable.close();
    }

    /**
     * 测试用例 TC001: stagePricingBOList 为空
     */
    @Test
    void testMergeChannelPricing_WhenStagePricingBOListIsEmpty_ShouldDoNothing() {
        // Given
        String channel = "testChannel";
        List<StagePricingBO> stagePricingBOList = new ArrayList<>();

        // When
        pricingService.mergeChannelPricing(channel, stagePricingBOList);

        // Then
        verify(channelConfigService, never()).getLendConfig(anyString());
    }

    /**
     * 测试用例 TC002: stagePricingBOList 不为空，但渠道定价上限为空
     */
    @Test
    void testMergeChannelPricing_WhenChannelPricingUpperIsNull_ShouldDoNothing() {
        // Given
        String channel = "testChannel";
        List<StagePricingBO> stagePricingBOList = new ArrayList<>();
        stagePricingBOList.add(new StagePricingBO().setFeeType(FeeType.ANNUAL_FEE_RATE.getCode()).setFeeValue(new BigDecimal("10.00")));

        LendConfig lendConfig = new LendConfig();
        lendConfig.setChannelPricingUpper(null); // 渠道定价上限为空

        when(channelConfigService.getLendConfig(channel)).thenReturn(lendConfig);

        // When
        pricingService.mergeChannelPricing(channel, stagePricingBOList);

        // Then
        verify(channelConfigService, times(1)).getLendConfig(channel);
        // 验证 feeValue 没有被修改
        assertEquals(new BigDecimal("10.00"), stagePricingBOList.get(0).getFeeValue());
    }

    /**
     * 测试用例 TC003: stagePricingBOList 包含 annualFeeRate 类型
     */
    @Test
    void testMergeChannelPricing_WhenFeeTypeIsAnnualFeeRate_ShouldUpdateFeeValue() {
        // Given
        String channel = "testChannel";
        List<StagePricingBO> stagePricingBOList = new ArrayList<>();
        stagePricingBOList.add(new StagePricingBO().setFeeType(FeeType.ANNUAL_FEE_RATE.getCode()).setFeeValue(new BigDecimal("15.00")));

        LendConfig lendConfig = new LendConfig();
        lendConfig.setChannelPricingUpper("12.00"); // 渠道定价上限为 12.00%

        when(channelConfigService.getLendConfig(channel)).thenReturn(lendConfig);

        // When
        pricingService.mergeChannelPricing(channel, stagePricingBOList);

        // Then
        verify(channelConfigService, times(1)).getLendConfig(channel);
        // 验证 feeValue 被更新为 min(15.00, 12.00) = 12.00
        assertEquals(new BigDecimal("0.120000"), stagePricingBOList.get(0).getFeeValue());
    }

    /**
     * 测试用例 TC004: stagePricingBOList 包含 feeRate 类型
     */
    @Test
    void testMergeChannelPricing_WhenFeeTypeIsFeeRate_ShouldUpdateFeeValue() {
        // Given
        String channel = "testChannel";
        List<StagePricingBO> stagePricingBOList = new ArrayList<>();
        stagePricingBOList.add(new StagePricingBO().setFeeType(FeeType.FEE_RATE.getCode()).setFeeValue(new BigDecimal("1.50")));

        LendConfig lendConfig = new LendConfig();
        lendConfig.setChannelPricingUpper("12.00"); // 渠道定价上限为 12.00%

        when(channelConfigService.getLendConfig(channel)).thenReturn(lendConfig);

        // When
        pricingService.mergeChannelPricing(channel, stagePricingBOList);

        // Then
        verify(channelConfigService, times(1)).getLendConfig(channel);
        // 验证 feeValue 被更新为 min(1.50, 12.00 / 12) = min(1.50, 1.00) = 1.00
        assertEquals(new BigDecimal("0.010000"), stagePricingBOList.get(0).getFeeValue());
    }

    /**
     * 测试用例 TC005: stagePricingBOList 包含多种类型
     */
    @Test
    void testMergeChannelPricing_WhenMultipleFeeTypes_ShouldUpdateFeeValuesCorrectly() {
        // Given
        String channel = "testChannel";
        List<StagePricingBO> stagePricingBOList = new ArrayList<>();
        stagePricingBOList.add(new StagePricingBO().setFeeType(FeeType.ANNUAL_FEE_RATE.getCode()).setFeeValue(new BigDecimal("15.00")));
        stagePricingBOList.add(new StagePricingBO().setFeeType(FeeType.FEE_RATE.getCode()).setFeeValue(new BigDecimal("1.50")));

        LendConfig lendConfig = new LendConfig();
        lendConfig.setChannelPricingUpper("12.00"); // 渠道定价上限为 12.00%

        when(channelConfigService.getLendConfig(channel)).thenReturn(lendConfig);

        // When
        pricingService.mergeChannelPricing(channel, stagePricingBOList);

        // Then
        verify(channelConfigService, times(1)).getLendConfig(channel);
        // 验证 annualFeeRate 的 feeValue 被更新为 min(15.00, 12.00) = 12.00
        assertEquals(new BigDecimal("0.120000"), stagePricingBOList.get(0).getFeeValue());
        // 验证 feeRate 的 feeValue 被更新为 min(1.50, 1.00) = 1.00
        assertEquals(new BigDecimal("0.010000"), stagePricingBOList.get(1).getFeeValue());
    }

    /**
     * 测试用例 TC001: feeRateList 为空
     * 预期结果：不调用 getLendConfig 方法
     */
    @Test
    void testMergeQueryCreditChannelPricing_WhenFeeRateListIsEmpty_ShouldDoNothing() {
        // Given
        String channel = "testChannel";
        List<QueryCreditResponse.FeeRateInfo> feeRateList = new ArrayList<>();

        // When
        pricingService.mergeQueryCreditChannelPricing(channel, feeRateList);

        // Then
        verify(channelConfigService, never()).getLendConfig(anyString());
    }

    /**
     * 测试用例 TC002: feeRateList 不为空，但渠道定价上限为空
     * 预期结果：不修改 feeRateList 中的数据
     */
    @Test
    void testMergeQueryCreditChannelPricing_WhenChannelPricingUpperIsNull_ShouldNotModifyFeeRates() {
        // Given
        String channel = "testChannel";
        List<QueryCreditResponse.FeeRateInfo> feeRateList = new ArrayList<>();
        QueryCreditResponse.FeeRateInfo feeRateInfo = new QueryCreditResponse.FeeRateInfo();
        feeRateInfo.setAnnualFeeRate(0.15f);
        feeRateInfo.setFeeRate(0.012f);
        feeRateInfo.setDayFeeRate(0.0004f);
        feeRateList.add(feeRateInfo);

        LendConfig lendConfig = new LendConfig();
        lendConfig.setChannelPricingUpper(null); // 渠道定价上限为空

        when(channelConfigService.getLendConfig(channel)).thenReturn(lendConfig);

        // When
        pricingService.mergeQueryCreditChannelPricing(channel, feeRateList);

        // Then
        verify(channelConfigService, times(1)).getLendConfig(channel);
        assertEquals(0.15f, feeRateInfo.getAnnualFeeRate());
        assertEquals(0.012f, feeRateInfo.getFeeRate());
        assertEquals(0.0004f, feeRateInfo.getDayFeeRate());
    }

    /**
     * 测试用例 TC003: 正常情况 - 年化利率高于渠道定价上限
     * 预期结果：年化利率被限制为渠道定价上限
     */
    @Test
    void testMergeQueryCreditChannelPricing_WhenAnnualFeeRateExceedsLimit_ShouldBeLimited() {
        // Given
        String channel = "testChannel";
        List<QueryCreditResponse.FeeRateInfo> feeRateList = new ArrayList<>();
        QueryCreditResponse.FeeRateInfo feeRateInfo = new QueryCreditResponse.FeeRateInfo();
        feeRateInfo.setAnnualFeeRate(0.15f); // 15%
        feeRateInfo.setFeeRate(0.012f);      // 1.2%
        feeRateInfo.setDayFeeRate(0.0004f);  // 0.04%
        feeRateList.add(feeRateInfo);

        LendConfig lendConfig = new LendConfig();
        lendConfig.setChannelPricingUpper("12.00"); // 12%

        when(channelConfigService.getLendConfig(channel)).thenReturn(lendConfig);

        // When
        pricingService.mergeQueryCreditChannelPricing(channel, feeRateList);

        // Then
        verify(channelConfigService, times(1)).getLendConfig(channel);
        assertEquals(0.12f, feeRateInfo.getAnnualFeeRate()); // 被限制为 12%
        assertEquals(0.01f, feeRateInfo.getFeeRate());       // 12% / 12 = 1%
        assertEquals(0.000333f, feeRateInfo.getDayFeeRate(), 0.000001); // 12% / 360 ≈ 0.0333%
    }

    /**
     * 测试用例 TC004: 正常情况 - 年化利率低于渠道定价上限
     * 预期结果：年化利率保持不变
     */
    @Test
    void testMergeQueryCreditChannelPricing_WhenAnnualFeeRateBelowLimit_ShouldRemainUnchanged() {
        // Given
        String channel = "testChannel";
        List<QueryCreditResponse.FeeRateInfo> feeRateList = new ArrayList<>();
        QueryCreditResponse.FeeRateInfo feeRateInfo = new QueryCreditResponse.FeeRateInfo();
        feeRateInfo.setAnnualFeeRate(0.10f); // 10%
        feeRateInfo.setFeeRate(0.008f);      // 0.8%
        feeRateInfo.setDayFeeRate(0.000274f);// 0.0274%
        feeRateList.add(feeRateInfo);

        LendConfig lendConfig = new LendConfig();
        lendConfig.setChannelPricingUpper("12.00"); // 12%

        when(channelConfigService.getLendConfig(channel)).thenReturn(lendConfig);

        // When
        pricingService.mergeQueryCreditChannelPricing(channel, feeRateList);

        // Then
        verify(channelConfigService, times(1)).getLendConfig(channel);
        assertEquals(0.10f, feeRateInfo.getAnnualFeeRate()); // 保持 10%
        assertEquals(0.008f, feeRateInfo.getFeeRate());      // 保持 0.8%
        assertEquals(0.000274f, feeRateInfo.getDayFeeRate(), 0.000001); // 保持 0.0274%
    }

    /**
     * 测试用例 TC005: 多个 FeeRateInfo 对象
     * 预期结果：所有对象都被正确处理
     */
    @Test
    void testMergeQueryCreditChannelPricing_WithMultipleFeeRateInfos_ShouldProcessAll() {
        // Given
        String channel = "testChannel";
        List<QueryCreditResponse.FeeRateInfo> feeRateList = new ArrayList<>();
        QueryCreditResponse.FeeRateInfo feeRateInfo1 = new QueryCreditResponse.FeeRateInfo();
        feeRateInfo1.setAnnualFeeRate(0.15f);
        feeRateInfo1.setFeeRate(0.012f);
        feeRateInfo1.setDayFeeRate(0.0004f);
        feeRateList.add(feeRateInfo1);

        QueryCreditResponse.FeeRateInfo feeRateInfo2 = new QueryCreditResponse.FeeRateInfo();
        feeRateInfo2.setAnnualFeeRate(0.08f);
        feeRateInfo2.setFeeRate(0.006f);
        feeRateInfo2.setDayFeeRate(0.0002f);
        feeRateList.add(feeRateInfo2);

        LendConfig lendConfig = new LendConfig();
        lendConfig.setChannelPricingUpper("10.00"); // 10%

        when(channelConfigService.getLendConfig(channel)).thenReturn(lendConfig);

        // When
        pricingService.mergeQueryCreditChannelPricing(channel, feeRateList);

        // Then
        verify(channelConfigService, times(1)).getLendConfig(channel);
        // 第一个对象被限制
        assertEquals(0.10f, feeRateInfo1.getAnnualFeeRate());
        assertEquals(0.008333f, feeRateInfo1.getFeeRate(), 0.000001);
        assertEquals(0.000278f, feeRateInfo1.getDayFeeRate(), 0.000001);
        // 第二个对象保持不变
        assertEquals(0.08f, feeRateInfo2.getAnnualFeeRate());
        assertEquals(0.006f, feeRateInfo2.getFeeRate());
        assertEquals(0.0002f, feeRateInfo2.getDayFeeRate());
    }

    /**
     * 测试用例 TC001: feeRateRespList 为空
     * 预期结果：不调用 getLendConfig 方法
     */
    @Test
    void testMergeCreditLimitChannelPricing_WhenFeeRateRespListIsEmpty_ShouldDoNothing() {
        // Given
        String channel = "testChannel";
        List<CreditLimitResponse.FeeRateResp> feeRateRespList = new ArrayList<>();

        // When
        pricingService.mergeCreditLimitChannelPricing(channel, feeRateRespList);

        // Then
        verify(channelConfigService, never()).getLendConfig(anyString());
    }

    /**
     * 测试用例 TC002: feeRateRespList 不为空，但渠道定价上限为空
     * 预期结果：不修改 feeRateRespList 中的值
     */
    @Test
    void testMergeCreditLimitChannelPricing_WhenChannelPricingUpperIsNull_ShouldDoNothing() {
        // Given
        String channel = "testChannel";
        List<CreditLimitResponse.FeeRateResp> feeRateRespList = new ArrayList<>();
        CreditLimitResponse.FeeRateResp feeRateResp = new CreditLimitResponse.FeeRateResp();
        feeRateResp.setAnnualFeeRate(0.15f);
        feeRateResp.setFeeRate(0.0125f);
        feeRateRespList.add(feeRateResp);

        LendConfig lendConfig = new LendConfig();
        lendConfig.setChannelPricingUpper(null); // 渠道定价上限为空

        when(channelConfigService.getLendConfig(channel)).thenReturn(lendConfig);

        // When
        pricingService.mergeCreditLimitChannelPricing(channel, feeRateRespList);

        // Then
        verify(channelConfigService, times(1)).getLendConfig(channel);
        // 验证 feeRateRespList 中的值没有被修改
        assertEquals(0.15f, feeRateRespList.get(0).getAnnualFeeRate());
        assertEquals(0.0125f, feeRateRespList.get(0).getFeeRate());
    }

    /**
     * 测试用例 TC003: feeRateRespList 不为空，渠道定价上限不为空，且用户真实年化利率大于渠道定价上限
     * 预期结果：annualFeeRate 被设置为渠道定价上限，feeRate 被设置为渠道定价上限 / 12
     */
    @Test
    void testMergeCreditLimitChannelPricing_WhenChannelPricingUpperExistsAndUserRateIsHigher_ShouldUpdateFeeRateResp() {
        // Given
        String channel = "testChannel";
        List<CreditLimitResponse.FeeRateResp> feeRateRespList = new ArrayList<>();
        CreditLimitResponse.FeeRateResp feeRateResp = new CreditLimitResponse.FeeRateResp();
        feeRateResp.setAnnualFeeRate(0.15f); // 用户真实年化利率 15%
        feeRateResp.setFeeRate(0.0125f);     // 用户真实月利率 1.25%
        feeRateRespList.add(feeRateResp);

        LendConfig lendConfig = new LendConfig();
        lendConfig.setChannelPricingUpper("12.00"); // 渠道定价上限 12%

        when(channelConfigService.getLendConfig(channel)).thenReturn(lendConfig);

        // When
        pricingService.mergeCreditLimitChannelPricing(channel, feeRateRespList);

        // Then
        verify(channelConfigService, times(1)).getLendConfig(channel);
        // 验证 annualFeeRate 被更新为 min(15%, 12%) = 12%
        assertEquals(0.12f, feeRateRespList.get(0).getAnnualFeeRate());
        // 验证 feeRate 被更新为 min(1.25%, 12% / 12) = 1%
        assertEquals(0.01f, feeRateRespList.get(0).getFeeRate());
    }

    /**
     * 测试用例 TC004: feeRateRespList 不为空，渠道定价上限不为空，且用户真实年化利率小于渠道定价上限
     * 预期结果：annualFeeRate 和 feeRate 不被修改
     */
    @Test
    void testMergeCreditLimitChannelPricing_WhenChannelPricingUpperExistsAndUserRateIsLower_ShouldNotUpdateFeeRateResp() {
        // Given
        String channel = "testChannel";
        List<CreditLimitResponse.FeeRateResp> feeRateRespList = new ArrayList<>();
        CreditLimitResponse.FeeRateResp feeRateResp = new CreditLimitResponse.FeeRateResp();
        feeRateResp.setAnnualFeeRate(0.10f); // 用户真实年化利率 10%
        feeRateResp.setFeeRate(0.0083f);     // 用户真实月利率 0.83%
        feeRateRespList.add(feeRateResp);

        LendConfig lendConfig = new LendConfig();
        lendConfig.setChannelPricingUpper("12.00"); // 渠道定价上限 12%

        when(channelConfigService.getLendConfig(channel)).thenReturn(lendConfig);

        // When
        pricingService.mergeCreditLimitChannelPricing(channel, feeRateRespList);

        // Then
        verify(channelConfigService, times(1)).getLendConfig(channel);
        // 验证 annualFeeRate 没有被修改
        assertEquals(0.10f, feeRateRespList.get(0).getAnnualFeeRate());
        // 验证 feeRate 没有被修改
        assertEquals(0.0083f, feeRateRespList.get(0).getFeeRate());
    }
}
