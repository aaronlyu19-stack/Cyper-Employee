package cn.caijiajia.lendengine.service.impl.trial.adapter;

import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.lendapply.service.product.ProductConfigProvider;
import cn.caijiajia.lendengine.rpcservice.pricing.LoanCorePricingProxyService;
import cn.caijiajia.lendengine.safetyrpc.SafetyRpc;
import cn.caijiajia.lendengine.service.loantrial.LoanCoreTrialService;
import cn.caijiajia.lendengine.service.loantrial.dto.req.LeLoanTrialReq;
import cn.caijiajia.lendengine.service.loantrial.dto.resp.LeLoanTrialResp;
import cn.caijiajia.lendengine.service.trial.resolver.TrialInput;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.math.BigDecimal;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * LendSchemeAdaptor 单元测试
 * <p>
 * 测试职责:
 * 1. 验证 TrialInput 到 LeLoanTrialReq 的参数转换
 * 2. 验证优惠券查询逻辑
 * 3. 验证核心试算服务调用
 *
 * @author Claude (优化重构)
 */
@RunWith(MockitoJUnitRunner.class)
public class LendSchemeAdaptorTest {

    @InjectMocks
    private LendSchemeAdaptor lendSchemeAdaptor;

    @Mock
    private ProductConfigProvider productConfigProvider;

    @Mock
    private LoanCoreTrialService loanCoreTrialService;

    @Mock
    private LoanCorePricingProxyService loanCorePricingProxyService;

    @Mock
    private SafetyRpc safetyRpc;

    @Mock
    private Configs configs;

    // 标准测试数据
    private static final String TEST_UID = "test_uid_12345";
    private static final String TEST_COUPON_ID = "COUPON_001";
    private static final String TEST_BANK = "BANK_TEST";
    private static final String TEST_ASSET_PRODUCT_ID = "ASSET_001";
    private static final String TEST_PRODUCT_CD = "PRODUCT_TEST";
    private static final String TEST_ACCOUNT_TYPE = "ACCOUNT_TYPE_TEST";
    private static final String TEST_ANNUAL_FEE_RATE = "0.12";
    private static final int TEST_STAGE = 12;
    private static final int TEST_LEND_AMOUNT = 100000;

    @Before
    public void setUp() {
        // 配置通用 Mock 行为
        setupCommonMocks();
    }

    /**
     * 测试场景1: 正常试算流程 - 有优惠券
     */
    @Test
    public void testLoanTrialV2_WithCoupon_Success() {
        // Given
        TrialInput input = buildTrialInput(TEST_COUPON_ID);
        LeLoanTrialResp expectedResp = buildMockTrialResp();
        when(safetyRpc.getCoupon(TEST_COUPON_ID)).thenReturn(buildMockLeCoupon());
        when(loanCoreTrialService.trial(any(LeLoanTrialReq.class))).thenReturn(expectedResp);

        // When
        LeLoanTrialResp result = lendSchemeAdaptor.loanTrialV2(input);

        // Then
        assertNotNull("返回结果不应为null", result);
        assertEquals("ProductCd应该匹配", TEST_PRODUCT_CD, result.getProductCd());
        verify(safetyRpc, times(1)).getCoupon(TEST_COUPON_ID);
        verify(loanCoreTrialService, times(1)).trial(any(LeLoanTrialReq.class));
    }

    /**
     * 测试场景2: 正常试算流程 - 无优惠券(couponId为null)
     */
    @Test
    public void testLoanTrialV2_WithoutCoupon_Success() {
        // Given
        TrialInput input = buildTrialInput(null);
        LeLoanTrialResp expectedResp = buildMockTrialResp();
        // 被测代码会调用 getCoupon(null),需要Mock返回null(抛出异常)
        when(safetyRpc.getCoupon(null))
            .thenThrow(new cn.caijiajia.framework.exceptions.CjjServerException());
        when(loanCoreTrialService.trial(any(LeLoanTrialReq.class))).thenReturn(expectedResp);

        // When
        LeLoanTrialResp result = lendSchemeAdaptor.loanTrialV2(input);

        // Then
        assertNotNull("返回结果不应为null", result);
        // 被测代码会调用getCoupon(null),只是catch了异常
        verify(safetyRpc, times(1)).getCoupon(null);
        verify(loanCoreTrialService, times(1)).trial(any(LeLoanTrialReq.class));
    }

    /**
     * 测试场景3: 优惠券查询失败,应继续试算
     */
    @Test
    public void testLoanTrialV2_CouponQueryFailed_ContinueTrial() {
        // Given
        TrialInput input = buildTrialInput(TEST_COUPON_ID);
        LeLoanTrialResp expectedResp = buildMockTrialResp();
        when(safetyRpc.getCoupon(TEST_COUPON_ID))
            .thenThrow(new RuntimeException("Coupon service unavailable"));
        when(loanCoreTrialService.trial(any(LeLoanTrialReq.class))).thenReturn(expectedResp);

        // When
        LeLoanTrialResp result = lendSchemeAdaptor.loanTrialV2(input);

        // Then
        assertNotNull("优惠券查询失败时,返回结果不应为null", result);
        verify(loanCoreTrialService, times(1)).trial(any(LeLoanTrialReq.class));
    }

    /**
     * 测试场景4: 验证请求参数转换的完整性
     */
    @Test
    public void testGetLeLoanTrialReq_ParameterMapping_Complete() {
        // Given
        TrialInput input = buildTrialInput(TEST_COUPON_ID);
        cn.caijiajia.lendengine.bo.Coupon mockCoupon = buildMockLeCoupon();
        when(safetyRpc.getCoupon(TEST_COUPON_ID)).thenReturn(mockCoupon);

        // When
        LeLoanTrialReq result = lendSchemeAdaptor.getLeLoanTrialReq(input);

        // Then - 验证所有关键字段都被正确设置
        assertEquals("uid应该匹配", TEST_UID, result.getUid());
        assertEquals("totalStage应该匹配", Integer.valueOf(TEST_STAGE), result.getTotalStage());
        assertEquals("principal应该匹配", Integer.valueOf(TEST_LEND_AMOUNT), result.getPrincipal());
        assertEquals("accountType应该匹配", TEST_ACCOUNT_TYPE, result.getAccountType());
        assertEquals("productCd应该匹配", TEST_PRODUCT_CD, result.getProductCd());
        assertEquals("bank应该匹配", TEST_BANK, result.getBank());
        assertEquals("assetId应该匹配", TEST_ASSET_PRODUCT_ID, result.getAssetId());
        assertNotNull("lendDate不应为null", result.getLendDate());
        assertNotNull("annualFeeRate不应为null", result.getAnnualFeeRate());
        assertNotNull("coupon不应为null", result.getCoupon());
        assertNotNull("flowScene不应为null", result.getFlowScene());
    }

    /**
     * 测试场景5: 验证年化费率的转换 (除以100)
     */
    @Test
    public void testGetLeLoanTrialReq_AnnualFeeRateConversion_Correct() {
        // Given
        TrialInput input = buildTrialInput(null);
        ArgumentCaptor<LeLoanTrialReq> captor = ArgumentCaptor.forClass(LeLoanTrialReq.class);
        when(loanCoreTrialService.trial(captor.capture())).thenReturn(buildMockTrialResp());

        // When
        lendSchemeAdaptor.loanTrialV2(input);

        // Then
        LeLoanTrialReq capturedReq = captor.getValue();
        // "0.12" -> 除以100 -> "0.0012"
        assertEquals("年化费率应该除以100", "0.0012", capturedReq.getAnnualFeeRate());
    }

    /**
     * 测试场景6: 空字符串优惠券ID的处理
     */
    @Test
    public void testLoanTrialV2_EmptyCouponId_QueryWithEmptyString() {
        // Given
        TrialInput input = buildTrialInput("");
        // 被测代码会调用 getCoupon(""),需要Mock
        when(safetyRpc.getCoupon(""))
            .thenThrow(new cn.caijiajia.framework.exceptions.CjjServerException());
        when(loanCoreTrialService.trial(any(LeLoanTrialReq.class))).thenReturn(buildMockTrialResp());

        // When
        lendSchemeAdaptor.loanTrialV2(input);

        // Then - 被测代码会调用getCoupon(""),只是catch了异常
        verify(safetyRpc, times(1)).getCoupon("");
    }

    // ========== 测试数据构建方法 (应用 DRY 原则) ==========

    /**
     * 构建标准 TrialInput 对象
     */
    private TrialInput buildTrialInput(String couponId) {
        TrialInput input = new TrialInput();
        input.setUid(TEST_UID);
        input.setBizType(BizTypeCode.CASH);
        input.setStage(TEST_STAGE);
        input.setLendAmount(TEST_LEND_AMOUNT);
        input.setAssetBank(TEST_BANK);
        input.setAssetProductId(TEST_ASSET_PRODUCT_ID);
        input.setCouponId(couponId);
        // 设置productCd,让BizTypeToProductCdConverter.calcProductCd直接返回它
        input.setProductCd(TEST_PRODUCT_CD);
        return input;
    }

    /**
     * 构建 Mock 的 LeLoanTrialResp
     */
    private LeLoanTrialResp buildMockTrialResp() {
        LeLoanTrialResp resp = new LeLoanTrialResp();
        resp.setProductCd(TEST_PRODUCT_CD);
        resp.setAnnualFeeRate(new BigDecimal("0.12"));
        resp.setCapitalIRR(new BigDecimal("0.13"));
        return resp;
    }

    /**
     * 构建 Mock 的优惠券对象
     */
    private cn.caijiajia.lendengine.bo.Coupon buildMockLeCoupon() {
        cn.caijiajia.lendengine.bo.Coupon coupon = new cn.caijiajia.lendengine.bo.Coupon();
        coupon.setCouponId(TEST_COUPON_ID);
        coupon.setValue(100);
        return coupon;
    }

    /**
     * 配置通用的 Mock 行为 (应用 DRY 原则)
     */
    private void setupCommonMocks() {
        when(productConfigProvider.safetyAccountType(anyString())).thenReturn(TEST_ACCOUNT_TYPE);
        when(loanCorePricingProxyService.safetyFetchAnnualFeeRate(
            anyString(), anyString(), anyInt(), any(), any(), anyString(), any()
                , any())).thenReturn(TEST_ANNUAL_FEE_RATE);
    }
}
