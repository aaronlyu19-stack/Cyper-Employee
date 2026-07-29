package cn.caijiajia.lendengine.service.coupon;

import cn.caijiajia.coupon.common.constants.CouponStatus;
import cn.caijiajia.coupon.common.constants.CouponType;
import cn.caijiajia.lendengine.base.BaseMockTest;
import cn.caijiajia.lendengine.common.bo.CouponInfoBo;
import cn.caijiajia.lendengine.common.bo.UseConditionsBo;
import cn.caijiajia.lendengine.common.constant.CouponConstants;
import cn.caijiajia.lendengine.common.constant.UseCouponBusinessTypeEnum;
import cn.caijiajia.lendengine.common.req.CouponFilterReq;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.rpcservice.pricing.LoanCorePricingProxyService;
import cn.caijiajia.lendengine.service.coupon.check.SpecialCouponTypesFilterServiceImpl;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.math.BigDecimal;

import static org.mockito.Mockito.*;

public class SpecialCouponTypesFilterServiceImplTest extends BaseMockTest {

    @InjectMocks
    private SpecialCouponTypesFilterServiceImpl specialCouponTypesFilterService;

    @Mock
    private LoanCorePricingProxyService loanCorePricingProxyService;

    @Mock
    private UniversalHandleService universalHandleService;

    @Mock
    private Configs configs;


    /**
     * 构造 CouponFilterReq 对象
     */
    private CouponFilterReq buildCouponFilterReq(String bizType, Integer transAmount, Integer transStage) {
        return CouponFilterReq.builder()
                .uid("111111")
                .bizType(bizType)
                .transAmount(transAmount)
                .transStage(transStage)
                .productCd("PROD_CD_001")
                .hasUsedEquity(false)
                .build();
    }

    /**
     * 构造 CouponInfoBo 对象
     */
    private CouponInfoBo buildCouponInfoBo(String type) {
        return CouponInfoBo.builder()
                .type(type)
                .name("Test Coupon")
                .status(CouponStatus.ACTIVATED)
                .build();
    }

    /**
     * 构造 UseConditionsBo 对象
     */
    private UseConditionsBo buildUseConditionsBo(String fixedRate, Double discountRatioLimitValue, BigDecimal fixedFeerate, BigDecimal feerateDiscountLimit) {
        return UseConditionsBo.builder()
                .fixedRate(fixedRate)
                .discountRatioLimitValue(discountRatioLimitValue)
                .fixedFeerate(fixedFeerate)
                .feerateDiscountLimit(feerateDiscountLimit)
                .build();
    }

    @Test
    public void test_FIXED_RATE_COUPON_Success() {
        // Arrange
        CouponFilterReq req = buildCouponFilterReq("CASH", 10000, 12);
        CouponInfoBo couponInfoBo = buildCouponInfoBo(CouponType.FIXED_RATE_COUPON.name());
        UseConditionsBo useConditionsBo = buildUseConditionsBo("12.00%", null, null, null);

        when(configs.getFixedRatMax()).thenReturn(10.0);
        when(loanCorePricingProxyService.safetyFetchAnnualFeeRate(any(), any(), anyInt(), any(), anyBoolean(), anyString(), anyString(), anyString()))
                .thenReturn("15.0");

        // Act
        Boolean result = specialCouponTypesFilterService.couponUseCheck(req, useConditionsBo, couponInfoBo);

        // Assert
        Assert.assertTrue(result);
        Assert.assertNull(couponInfoBo.getDisableCode());
        Assert.assertNull(couponInfoBo.getDisableMsg());
    }

    @Test
    public void test_FIXED_RATE_COUPON_FetchAnnualFeeRateFailed() {
        // Arrange
        CouponFilterReq req = buildCouponFilterReq("CASH", 10000, 12);
        CouponInfoBo couponInfoBo = buildCouponInfoBo(CouponType.FIXED_RATE_COUPON.name());
        UseConditionsBo useConditionsBo = buildUseConditionsBo("12.00%", null, null, null);

        when(loanCorePricingProxyService.safetyFetchAnnualFeeRate(any(), any(), anyInt(), any(), anyBoolean(), anyString(), anyString(), anyString()))
                .thenReturn(null); // 模拟获取失败

        // Act
        Boolean result = specialCouponTypesFilterService.couponUseCheck(req, useConditionsBo, couponInfoBo);

        // Assert
        Assert.assertFalse(result);
        Assert.assertEquals(CouponConstants.COUPON_DISABLED_CUSTOM_RATE_CODE, couponInfoBo.getDisableCode());
        Assert.assertEquals(CouponConstants.COUPON_DISABLED_CUSTOM_RATE_MSG, couponInfoBo.getDisableMsg());
    }

    @Test
    public void test_FIXED_RATE_COUPON_ParseFixedRateFailed() {
        // Arrange
        CouponFilterReq req = buildCouponFilterReq("CASH", 10000, 12);
        CouponInfoBo couponInfoBo = buildCouponInfoBo(CouponType.FIXED_RATE_COUPON.name());
        UseConditionsBo useConditionsBo = buildUseConditionsBo("invalid_rate", null, null, null);

        when(loanCorePricingProxyService.safetyFetchAnnualFeeRate(any(), any(), anyInt(), any(), anyBoolean(), anyString(), anyString(), anyString()))
                .thenReturn("15.0");

        // Act
        Boolean result = specialCouponTypesFilterService.couponUseCheck(req, useConditionsBo, couponInfoBo);

        // Assert
        Assert.assertFalse(result);
        Assert.assertEquals(CouponConstants.COUPON_DISABLED_CUSTOM_RATE_CODE, couponInfoBo.getDisableCode());
        Assert.assertEquals(CouponConstants.COUPON_DISABLED_CUSTOM_RATE_MSG, couponInfoBo.getDisableMsg());
    }

    @Test
    public void test_FIXED_RATE_COUPON_FixRateLessThanFixedRatMax() {
        // Arrange
        CouponFilterReq req = buildCouponFilterReq("CASH", 10000, 12);
        CouponInfoBo couponInfoBo = buildCouponInfoBo(CouponType.FIXED_RATE_COUPON.name());
        UseConditionsBo useConditionsBo = buildUseConditionsBo("9.00%", null, null, null);

        when(configs.getFixedRatMax()).thenReturn(10.0);
        when(loanCorePricingProxyService.safetyFetchAnnualFeeRate(any(), any(), anyInt(), any(), anyBoolean(), anyString(), anyString(), anyString()))
                .thenReturn("15.0");

        // Act
        Boolean result = specialCouponTypesFilterService.couponUseCheck(req, useConditionsBo, couponInfoBo);

        // Assert
        Assert.assertFalse(result);
        Assert.assertEquals(CouponConstants.COUPON_DISABLED_CUSTOM_RATE_CODE, couponInfoBo.getDisableCode());
        Assert.assertEquals(CouponConstants.COUPON_DISABLED_CUSTOM_RATE_MSG, couponInfoBo.getDisableMsg());
    }

    @Test
    public void test_INTEREST_DISCOUNT_COUPON_Success() {
        // Arrange
        CouponFilterReq req = buildCouponFilterReq("CASH", 10000, 12);
        CouponInfoBo couponInfoBo = buildCouponInfoBo(CouponType.INTEREST_DISCOUNT_COUPON.name());
        UseConditionsBo useConditionsBo = buildUseConditionsBo(null, null, null, null);
        useConditionsBo.setDiscountRatio("67.89%");

        when(configs.getFixedRatMax()).thenReturn(10.0);
        when(loanCorePricingProxyService.safetyFetchAnnualFeeRate(any(), any(), anyInt(), any(), anyBoolean(), anyString(), anyString(), anyString()))
                .thenReturn("15.0");

        // Act
        Boolean result = specialCouponTypesFilterService.couponUseCheck(req, useConditionsBo, couponInfoBo);

        // Assert
        Assert.assertFalse(result);
        Assert.assertNotNull(couponInfoBo.getDisableCode());
        Assert.assertNotNull(couponInfoBo.getDisableMsg());
    }

    @Test
    public void test_INTEREST_RATE_DISCOUNT_Success() {
        // Arrange
        CouponFilterReq req = buildCouponFilterReq("CASH", 10000, 12);
        CouponInfoBo couponInfoBo = buildCouponInfoBo(CouponType.INTEREST_RATE_DISCOUNT.name());
        UseConditionsBo useConditionsBo = buildUseConditionsBo(null, 12.0, null, null);

        when(loanCorePricingProxyService.safetyFetchAnnualFeeRate(any(), any(), anyInt(), any(), anyBoolean(), anyString(), anyString(), anyString()))
                .thenReturn("15.0");

        // Act
        Boolean result = specialCouponTypesFilterService.couponUseCheck(req, useConditionsBo, couponInfoBo);

        // Assert
        Assert.assertTrue(result);
        Assert.assertNull(couponInfoBo.getDisableCode());
        Assert.assertNull(couponInfoBo.getDisableMsg());
    }

    @Test
    public void test_YHQ_FEERATE_WithFlashPay() {
        // Arrange
        CouponFilterReq req = buildCouponFilterReq(UseCouponBusinessTypeEnum.FLASH_PAY.name(), 10000, 12);
        CouponInfoBo couponInfoBo = buildCouponInfoBo(CouponType.YHQ_FEERATE.name());
        UseConditionsBo useConditionsBo = buildUseConditionsBo(null, null, new BigDecimal("10.0"), null);

        when(universalHandleService.getUserPricing(any(), any(), any(), anyInt())).thenReturn(12.0);

        // Act
        Boolean result = specialCouponTypesFilterService.couponUseCheck(req, useConditionsBo, couponInfoBo);

        // Assert
        Assert.assertTrue(result);
        Assert.assertNull(couponInfoBo.getDisableCode());
        Assert.assertNull(couponInfoBo.getDisableMsg());
    }

    @Test
    public void test_YHQ_FEERATE_WithOtherBizType() {
        // Arrange
        CouponFilterReq req = buildCouponFilterReq("OTHER_BIZ", 10000, 12);
        CouponInfoBo couponInfoBo = buildCouponInfoBo(CouponType.YHQ_FEERATE.name());
        UseConditionsBo useConditionsBo = buildUseConditionsBo(null, null, new BigDecimal("10.0"), null);

        when(loanCorePricingProxyService.safetyFetchAnnualFeeRate(any(), any(), anyInt(), any(), anyBoolean(), anyString(), anyString(), anyString()))
                .thenReturn("15.0");

        // Act
        Boolean result = specialCouponTypesFilterService.couponUseCheck(req, useConditionsBo, couponInfoBo);

        // Assert
        Assert.assertTrue(result);
        Assert.assertNull(couponInfoBo.getDisableCode());
        Assert.assertNull(couponInfoBo.getDisableMsg());
    }

    @Test
    public void test_YHQ_FEERATE_WithFeerateDiscountLimit() {
        // Arrange
        CouponFilterReq req = buildCouponFilterReq("OTHER_BIZ", 10000, 12);
        CouponInfoBo couponInfoBo = buildCouponInfoBo(CouponType.YHQ_FEERATE.name());
        UseConditionsBo useConditionsBo = buildUseConditionsBo(null, null, null, new BigDecimal("10.0"));

        when(loanCorePricingProxyService.safetyFetchAnnualFeeRate(any(), any(), anyInt(), any(), anyBoolean(), anyString(), anyString(), anyString()))
                .thenReturn("15.0");

        // Act
        Boolean result = specialCouponTypesFilterService.couponUseCheck(req, useConditionsBo, couponInfoBo);

        // Assert
        Assert.assertTrue(result);
        Assert.assertNull(couponInfoBo.getDisableCode());
        Assert.assertNull(couponInfoBo.getDisableMsg());
    }

    @Test
    public void test_OtherCouponType_ReturnsTrue() {
        // Arrange
        CouponFilterReq req = buildCouponFilterReq("CASH", 10000, 12);
        CouponInfoBo couponInfoBo = buildCouponInfoBo("OTHER_TYPE");
        UseConditionsBo useConditionsBo = buildUseConditionsBo(null, null, null, null);

        // Act
        Boolean result = specialCouponTypesFilterService.couponUseCheck(req, useConditionsBo, couponInfoBo);

        // Assert
        Assert.assertTrue(result);
        Assert.assertNull(couponInfoBo.getDisableCode());
        Assert.assertNull(couponInfoBo.getDisableMsg());
    }
}
