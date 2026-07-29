package cn.caijiajia.lendengine.service.coupon;

import cn.caijiajia.assemblingengine.common.bo.pf.PFProductGroupItem;
import cn.caijiajia.assemblingengine.common.bo.pf.PFProductItem;
import cn.caijiajia.assemblingengine.common.bo.pf.PFProductSubItem;
import cn.caijiajia.assemblingengine.configclient.client.AssetAccountClient;
import cn.caijiajia.coupon.common.domain.vo.CouponVo;
import cn.caijiajia.coupon.feignclient.CouponFeignClient;
import cn.caijiajia.feecalculator.common.v2.req.loan.LoanTrialReq;
import cn.caijiajia.feecalculator.common.v2.resp.loan.LoanTrialResp;
import cn.caijiajia.feecalculator.rpc.feign.LoanTrialFeignClient;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.fundconfig.common.constant.AssetAttributeEnum;
import cn.caijiajia.fundconfig.common.util.FundsPartnerServiceUtil;
import cn.caijiajia.lendengine.base.BaseMockTest;
import cn.caijiajia.lendengine.bo.ProductInfo;
import cn.caijiajia.lendengine.common.bo.CouponInfoBo;
import cn.caijiajia.lendengine.common.req.CouponFilterReq;
import cn.caijiajia.lendengine.constant.LendengineConstants;
import cn.caijiajia.lendengine.rpcservice.pricing.LoanCorePricingProxyService;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.pricing.common.req.UserPricingGetReq;
import cn.caijiajia.pricing.common.vo.StagePricingBo;
import cn.caijiajia.pricing.common.vo.UserLevelPricingBo;
import cn.caijiajia.pricing.feignclient.PricingFeignClient;
import cn.caijiajia.productconfig.common.constant.CouponTypeEnum;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * AccountService 单元测试
 * 
 * @author 张能华
 * @date 2025/11/26
 */
public class AccountServiceTest extends BaseMockTest {

    @InjectMocks
    private AccountService accountService;

    @Mock
    private CouponFeignClient couponFeignClient;

    @Mock
    private LoanTrialFeignClient loanTrialFeignClient;

    @Mock
    private AssetAccountClient assetAccountClient;

    @Mock
    private PricingFeignClient pricingFeignClient;

    @Mock
    private FundsPartnerServiceUtil fundsPartnerServiceUtil;

    @Mock
    private LoanCorePricingProxyService loanCorePricingProxyService;

    private static final String TEST_UID = "test_uid_123456";
    private static final String TEST_BUSINESS_TYPE = "CASH";
    private static final String TEST_PRODUCT_CD = "CASH_001";
    private static final String TEST_ASSET_BANK = "test_bank";
    private static final String TEST_COUPON_ID = "coupon_001";
    private static final Integer TEST_TRANS_STAGE = 12;
    private static final Integer TEST_TRANS_AMOUNT = 10000;

    @Before
    public void setUp() {
        // 清理 ThreadLocal
        ParameterThreadLocal.clear();
    }

    // ==================== loanTrial 测试 ====================

    /**
     * 测试场景1: 贷款试算成功
     */
    @Test
    public void testLoanTrial_Success() {
        // Given
        CouponInfoBo couponInfoBo = new CouponInfoBo();
        couponInfoBo.setCouponId(TEST_COUPON_ID);

        CouponFilterReq couponFilterReq = buildCouponFilterReq();

        // Mock 产品工厂
        mockProductFactory();

        // Mock 定价查询
        mockPricingQuery();

        // Mock 优惠券查询
        mockCouponQuery();

        // Mock 试算接口
        LoanTrialResp expectedResp = new LoanTrialResp();
        expectedResp.setDiscountAmount(100);
        when(loanTrialFeignClient.getLoanTrial(any(LoanTrialReq.class))).thenReturn(expectedResp);

        // When
        LoanTrialResp result = accountService.loanTrial(couponInfoBo, couponFilterReq);

        // Then
        Assert.assertNotNull("结果不应为空", result);
        verify(loanTrialFeignClient, times(1)).getLoanTrial(any(LoanTrialReq.class));
    }

    /**
     * 测试场景2: 使用权益时的贷款试算
     */
    @Test
    public void testLoanTrial_WithEquity() {
        // Given
        CouponInfoBo couponInfoBo = new CouponInfoBo();
        CouponFilterReq couponFilterReq = buildCouponFilterReq();
        couponFilterReq.setHasUsedEquity(true);

        // Mock 产品工厂
        mockProductFactory();

        // Mock 权益利率
        when(loanCorePricingProxyService.safetyFetchAnnualFeeRate(
                anyString(), anyString(), anyInt(), anyString(), anyBoolean(), anyString(), anyString()
                , anyString())).thenReturn("35.99");

        // Mock 试算接口
        LoanTrialResp expectedResp = new LoanTrialResp();
        when(loanTrialFeignClient.getLoanTrial(any(LoanTrialReq.class))).thenReturn(expectedResp);

        // When
        LoanTrialResp result = accountService.loanTrial(couponInfoBo, couponFilterReq);

        // Then
        Assert.assertNotNull("结果不应为空", result);
        verify(loanCorePricingProxyService, times(1)).safetyFetchAnnualFeeRate(
                anyString(), anyString(), anyInt(), anyString(), anyBoolean(), anyString(), anyString()
                , anyString());
    }

    // ==================== getAnnualFeeRate 测试 ====================

    /**
     * 测试场景3: 获取年化费率成功
     */
    @Test
    public void testGetAnnualFeeRate_Success() {
        // Given
        CouponFilterReq input = buildCouponFilterReq();

        // Mock 定价查询
        mockPricingQuery();

        // When
        Double result = accountService.getAnnualFeeRate(input);

        // Then
        Assert.assertNotNull("结果不应为空", result);
        Assert.assertEquals("年化费率应该正确(乘以100)", 3599.0, result, 0.01);
    }

    /**
     * 测试场景4: 定价列表为空返回null
     */
    @Test
    public void testGetAnnualFeeRate_EmptyList() {
        // Given
        CouponFilterReq input = buildCouponFilterReq();

        when(pricingFeignClient.queryUserLevelPricing(any(UserPricingGetReq.class)))
                .thenReturn(Collections.emptyList());

        // When
        Double result = accountService.getAnnualFeeRate(input);

        // Then
        Assert.assertNull("结果应为null", result);
    }

    /**
     * 测试场景5: 不匹配期数时返回第一个费率
     */
    @Test
    public void testGetAnnualFeeRate_NoMatchingStage() {
        // Given
        CouponFilterReq input = buildCouponFilterReq();
        input.setTransStage(24); // 不存在的期数

        // Mock 定价查询
        mockPricingQuery();

        // When
        Double result = accountService.getAnnualFeeRate(input);

        // Then
        Assert.assertNotNull("结果不应为空", result);
        Assert.assertEquals("应该返回第一个费率", 3599.0, result, 0.01);
    }

    // ==================== getProductInfo 测试 ====================

    /**
     * 测试场景6: 获取产品信息成功
     */
    @Test
    public void testGetProductInfo_Success() {
        // Given
        CouponFilterReq couponFilterReq = buildCouponFilterReq();

        // Mock 产品工厂
        mockProductFactory();

        // When
        ProductInfo result = accountService.getProductInfo(couponFilterReq);

        // Then
        Assert.assertNotNull("结果不应为空", result);
        Assert.assertEquals("产品编码应该正确", TEST_PRODUCT_CD, result.getProductCd());
        Assert.assertEquals("子产品编码应该正确", "product_sub_001", result.getProductSubCd());
        Assert.assertEquals("产品组编码应该正确", "product_group_001", result.getProductGroupCd());
    }

    /**
     * 测试场景7: 产品组不存在时抛出异常
     */
    @Test(expected = CjjClientException.class)
    public void testGetProductInfo_ProductGroupNotExist() {
        // Given
        CouponFilterReq couponFilterReq = buildCouponFilterReq();
        when(assetAccountClient.queryProductGroupCd(TEST_BUSINESS_TYPE)).thenReturn(null);

        // When - 应该抛出异常
        accountService.getProductInfo(couponFilterReq);
    }

    /**
     * 测试场景8: 等额本息还款方式
     */
    @Test
    public void testGetProductInfo_EqualRepayment() {
        // Given
        CouponFilterReq couponFilterReq = buildCouponFilterReq();
        couponFilterReq.setProductCd(null);
        couponFilterReq.setRepaymentWayType(LendengineConstants.REPAYMENT_WAY_TYPE);

        // Mock 产品工厂
        PFProductGroupItem groupItem = new PFProductGroupItem();
        groupItem.setProductGroupCd("product_group_001");
        when(assetAccountClient.queryProductGroupCd(TEST_BUSINESS_TYPE)).thenReturn(groupItem);

        List<PFProductItem> productItems = new ArrayList<>();
        PFProductItem productItem = new PFProductItem();
        productItem.setProductCd("CASH_002");
        productItems.add(productItem);
        when(assetAccountClient.queryProductCd(TEST_BUSINESS_TYPE)).thenReturn(productItems);

        PFProductSubItem subItem = new PFProductSubItem();
        subItem.setProductSubCd("product_sub_002");
        when(assetAccountClient.querySubProduct(eq("CASH_002"), eq(TEST_TRANS_STAGE), isNull(), isNull()))
                .thenReturn(subItem);

        // When
        ProductInfo result = accountService.getProductInfo(couponFilterReq);

        // Then
        Assert.assertNotNull("结果不应为空", result);
        Assert.assertEquals("应该使用查询到的 productCd", "CASH_002", result.getProductCd());
    }

    // ==================== isLightAsset 测试 ====================

    /**
     * 测试场景9: 轻资产判断 - 是轻资产
     */
    @Test
    public void testIsLightAsset_True() {
        // Given
        when(fundsPartnerServiceUtil.getAssetAttributeEnumByBank(TEST_ASSET_BANK))
                .thenReturn(AssetAttributeEnum.LIGNT_ASSET);

        // When
        boolean result = accountService.isLightAsset(TEST_ASSET_BANK);

        // Then
        Assert.assertTrue("应该返回 true", result);
    }

    /**
     * 测试场景10: 轻资产判断 - 不是轻资产
     */
    @Test
    public void testIsLightAsset_False() {
        // Given
        when(fundsPartnerServiceUtil.getAssetAttributeEnumByBank(TEST_ASSET_BANK))
                .thenReturn(AssetAttributeEnum.HEAVY_ASSET);

        // When
        boolean result = accountService.isLightAsset(TEST_ASSET_BANK);

        // Then
        Assert.assertFalse("应该返回 false", result);
    }

    /**
     * 测试场景11: assetBank 为空返回 false
     */
    @Test
    public void testIsLightAsset_BlankAssetBank() {
        // When & Then
        Assert.assertFalse("null 应该返回 false", accountService.isLightAsset(null));
        Assert.assertFalse("空字符串应该返回 false", accountService.isLightAsset(""));
        Assert.assertFalse("空白字符串应该返回 false", accountService.isLightAsset("   "));

        // 验证不会调用工具类
        verify(fundsPartnerServiceUtil, never()).getAssetAttributeEnumByBank(anyString());
    }

    // ==================== 辅助方法 ====================

    /**
     * 构建测试用的 CouponFilterReq
     */
    private CouponFilterReq buildCouponFilterReq() {
        return CouponFilterReq.builder()
                .uid(TEST_UID)
                .businessType(TEST_BUSINESS_TYPE)
                .productCd(TEST_PRODUCT_CD)
                .assetBank(TEST_ASSET_BANK)
                .assetProductId("asset_001")
                .transStage(TEST_TRANS_STAGE)
                .transAmount(TEST_TRANS_AMOUNT)
                .repaymentWayType("EQUAL_PRINCIPAL_AND_INTEREST")
                .loanLifeToken("token_001")
                .hasUsedEquity(false)
                .build();
    }

    /**
     * Mock 产品工厂查询
     */
    private void mockProductFactory() {
        PFProductGroupItem groupItem = new PFProductGroupItem();
        groupItem.setProductGroupCd("product_group_001");
        when(assetAccountClient.queryProductGroupCd(TEST_BUSINESS_TYPE)).thenReturn(groupItem);

        PFProductSubItem subItem = new PFProductSubItem();
        subItem.setProductSubCd("product_sub_001");
        when(assetAccountClient.querySubProduct(anyString(), eq(TEST_TRANS_STAGE), isNull(), isNull()))
                .thenReturn(subItem);
    }

    /**
     * Mock 定价查询
     */
    private void mockPricingQuery() {
        List<UserLevelPricingBo> pricingList = createMockPricingList(35.99);
        when(pricingFeignClient.queryUserLevelPricing(any(UserPricingGetReq.class)))
                .thenReturn(pricingList);
    }

    /**
     * 创建 Mock 定价列表
     */
    private List<UserLevelPricingBo> createMockPricingList(Double feeValue) {
        List<UserLevelPricingBo> list = new ArrayList<>();
        UserLevelPricingBo pricingBo = new UserLevelPricingBo();

        List<StagePricingBo> stagePricingList = new ArrayList<>();
        StagePricingBo stagePricing = new StagePricingBo();
        stagePricing.setFeeType("annualFeeRate");
        stagePricing.setStageNo(String.valueOf(TEST_TRANS_STAGE));
        stagePricing.setFeeValue(feeValue);
        stagePricingList.add(stagePricing);

        pricingBo.setStagePricingBoList(stagePricingList);
        list.add(pricingBo);
        return list;
    }

    /**
     * Mock 优惠券查询
     */
    private void mockCouponQuery() {
        CouponVo couponVo = new CouponVo();
        couponVo.setCouponId(TEST_COUPON_ID);
        couponVo.setType(CouponTypeEnum.INTEREST_DISCOUNT_COUPON.name());
        couponVo.setValue(100);
        couponVo.setUseConditions("满1000可用");
        when(couponFeignClient.getCouponDetails(TEST_COUPON_ID)).thenReturn(couponVo);
    }
}
