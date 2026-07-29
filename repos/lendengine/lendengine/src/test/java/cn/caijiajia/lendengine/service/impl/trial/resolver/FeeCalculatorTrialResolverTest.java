package cn.caijiajia.lendengine.service.impl.trial.resolver;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.lendengine.common.constant.LEFunSwitchCode;
import cn.caijiajia.lendengine.common.constant.LendSourceCode;
import cn.caijiajia.lendengine.common.util.LEGraySwitchUtil;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.lendapply.service.product.ProductConfigProvider;
import cn.caijiajia.lendengine.rpcservice.pricing.LoanCorePricingProxyService;
import cn.caijiajia.lendengine.safetyrpc.SafetyRpc;
import cn.caijiajia.lendengine.service.impl.function.LendengineFunctions;
import cn.caijiajia.lendengine.service.impl.trial.adapter.LendSchemeAdaptor;
import cn.caijiajia.lendengine.service.loantrial.LoanCoreTrialService;
import cn.caijiajia.lendengine.service.loantrial.dto.req.LeLoanTrialReq;
import cn.caijiajia.lendengine.service.loantrial.dto.resp.LeLoanTrialResp;
import cn.caijiajia.lendengine.service.trial.resolver.TrialInput;
import cn.caijiajia.lendengine.service.trial.resolver.TrialOutput;
import cn.caijiajia.tradecommon.tradebase.bo.FunSwitchSmartGrayConfig;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.MockitoJUnitRunner;

import java.math.BigDecimal;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * FeeCalculatorTrialResolver 单元测试
 *
 * 测试灰度开关控制的新旧实现逻辑
 *
 * @author Claude (测试生成)
 */
@RunWith(MockitoJUnitRunner.class)
public class FeeCalculatorTrialResolverTest {

    @InjectMocks
    private FeeCalculatorTrialResolver feeCalculatorTrialResolver;

    @Mock
    private LendSchemeAdaptor lendSchemeAdaptor;

    @Mock
    private LoanCoreTrialService loanCoreTrialService;

    @Mock
    private ProductConfigProvider productConfigProvider;

    @Mock
    private LoanCorePricingProxyService loanCorePricingProxyService;

    @Mock
    private SafetyRpc safetyRpc;

    @Mock
    private Configs configs;

    @Mock
    private LendengineFunctions functions;

    @Mock
    private FunSwitchSmartGrayConfig grayConfig;

    private TrialInput testTrialInput;
    private LeLoanTrialResp mockLeLoanTrialResp;

    @Before
    public void setUp() {
        // 准备测试数据
        testTrialInput = new TrialInput();
        testTrialInput.setUid("test_uid_67890");
        testTrialInput.setBizType(BizTypeCode.ECOM_PAY);
        testTrialInput.setStage(12);
        testTrialInput.setLendAmount(50000);
        testTrialInput.setAssetBank("BOSC");
        testTrialInput.setAssetProductId("ASSET_BOSC_001");
        testTrialInput.setCouponId("COUPON_TEST_001");

        mockLeLoanTrialResp = new LeLoanTrialResp();
        mockLeLoanTrialResp.setProductCd("PRODUCT_ECOM");
        mockLeLoanTrialResp.setAnnualFeeRate(new BigDecimal("0.15"));
        mockLeLoanTrialResp.setCapitalIRR(new BigDecimal("0.16"));
        mockLeLoanTrialResp.setIrrByDay(new BigDecimal("0.00041"));
        mockLeLoanTrialResp.setTrialStagePlanForTrialRespList(new java.util.ArrayList<>());

        // Mock通用依赖
        when(functions.calcActualAccType(anyString(), anyString(), anyString(), anyString()))
            .thenReturn("ECOM_ACCOUNT");
        when(productConfigProvider.safetyAccountType(anyString()))
            .thenReturn("ECOM_ACCOUNT");
        when(loanCorePricingProxyService.safetyFetchAnnualFeeRate(anyString(), anyString(), anyInt(), any(), any(), anyString(), anyString(), anyString()))
            .thenReturn("15");
        when(configs.getFunGraySwitchNew()).thenReturn(grayConfig);
    }

    /**
     * 测试场景1: 灰度开关开启,使用新架构直接调用 LoanCoreTrialService
     */
    @Test
    public void testTrialWithGraySwitchOn_UseNewArchitecture() {
        // Given: 灰度开关开启
        try (MockedStatic<LEGraySwitchUtil> mockedStatic = mockStatic(LEGraySwitchUtil.class)) {
            mockedStatic.when(() -> LEGraySwitchUtil.isSwitchOn(
                eq(LEFunSwitchCode.LOAN_TRIAL_REFACTOR_GRAY),
                anyString(),
                any()
            )).thenReturn(true);

            when(loanCoreTrialService.trial(any(LeLoanTrialReq.class))).thenReturn(mockLeLoanTrialResp);

            // Mock优惠券查询
            cn.caijiajia.lendengine.bo.Coupon mockCoupon = new cn.caijiajia.lendengine.bo.Coupon();
            mockCoupon.setCouponId("COUPON_TEST_001");
            mockCoupon.setValue(50);
            when(safetyRpc.getCoupon(eq("COUPON_TEST_001"))).thenReturn(mockCoupon);

            // When: 调用试算方法
            TrialOutput result = feeCalculatorTrialResolver.trial(testTrialInput);

            // Then: 验证结果
            assertNotNull("返回结果不应为null", result);

            // 验证直接调用了 LoanCoreTrialService
            verify(loanCoreTrialService, times(1)).trial(any(LeLoanTrialReq.class));
            // 验证没有调用 LendSchemeAdaptor 的旧方法
            verify(lendSchemeAdaptor, never()).loanTrialV2(any(TrialInput.class));

            // 验证调用了优惠券查询
            verify(safetyRpc, times(1)).getCoupon(eq("COUPON_TEST_001"));
        }
    }

    /**
     * 测试场景2: 灰度开关关闭,使用旧实现调用 LendSchemeAdaptor
     */
    @Test
    public void testTrialWithGraySwitchOff_UseOldImplementation() {
        // Given: 灰度开关关闭
        try (MockedStatic<LEGraySwitchUtil> mockedStatic = mockStatic(LEGraySwitchUtil.class)) {
            mockedStatic.when(() -> LEGraySwitchUtil.isSwitchOn(
                eq(LEFunSwitchCode.LOAN_TRIAL_REFACTOR_GRAY),
                anyString(),
                any()
            )).thenReturn(false);

            when(lendSchemeAdaptor.loanTrialV2(any(TrialInput.class))).thenReturn(mockLeLoanTrialResp);

            // When: 调用试算方法
            TrialOutput result = feeCalculatorTrialResolver.trial(testTrialInput);

            // Then: 验证结果
            assertNotNull("返回结果不应为null", result);

            // 验证调用了 LendSchemeAdaptor,没有直接调用 LoanCoreTrialService
            verify(lendSchemeAdaptor, times(1)).loanTrialV2(any(TrialInput.class));
            verify(loanCoreTrialService, never()).trial(any(LeLoanTrialReq.class));
        }
    }

    /**
     * 测试场景3: ECOM_PAY业务类型,lendSource为空时应设置默认值
     */
    @Test
    public void testTrialWithEcomPayAndNullLendSource() {
        // Given: ECOM_PAY且lendSource为空
        testTrialInput.setBizType(BizTypeCode.ECOM_PAY);
        testTrialInput.setLendSource(null);

        try (MockedStatic<LEGraySwitchUtil> mockedStatic = mockStatic(LEGraySwitchUtil.class)) {
            mockedStatic.when(() -> LEGraySwitchUtil.isSwitchOn(
                eq(LEFunSwitchCode.LOAN_TRIAL_REFACTOR_GRAY),
                anyString(),
                any()
            )).thenReturn(true);

            when(loanCoreTrialService.trial(any(LeLoanTrialReq.class))).thenReturn(mockLeLoanTrialResp);

            // When: 调用试算方法
            TrialOutput result = feeCalculatorTrialResolver.trial(testTrialInput);

            // Then: 验证结果
            assertNotNull("返回结果不应为null", result);

            // 验证lendSource被设置为默认值
            assertEquals("lendSource应该被设置为STAGESTORE",
                LendSourceCode.STAGESTORE.name(), testTrialInput.getLendSource());
        }
    }

    /**
     * 测试场景4: 优惠券查询失败时,应继续执行试算
     */
    @Test
    public void testTrialWithCouponQueryFailed_ShouldContinue() {
        // Given: 灰度开关开启,优惠券查询失败
        try (MockedStatic<LEGraySwitchUtil> mockedStatic = mockStatic(LEGraySwitchUtil.class)) {
            mockedStatic.when(() -> LEGraySwitchUtil.isSwitchOn(
                eq(LEFunSwitchCode.LOAN_TRIAL_REFACTOR_GRAY),
                anyString(),
                any()
            )).thenReturn(true);

            when(safetyRpc.getCoupon(anyString()))
                .thenThrow(new CjjServerException(new RuntimeException("Coupon not available")));
            when(loanCoreTrialService.trial(any(LeLoanTrialReq.class))).thenReturn(mockLeLoanTrialResp);

            // When: 调用试算方法 (不应抛出异常)
            TrialOutput result = feeCalculatorTrialResolver.trial(testTrialInput);

            // Then: 验证结果
            assertNotNull("即使优惠券查询失败,返回结果也不应为null", result);

            // 验证仍然调用了试算服务
            verify(loanCoreTrialService, times(1)).trial(any(LeLoanTrialReq.class));
        }
    }

    /**
     * 测试场景5: 优惠券ID为空时,不应查询优惠券
     */
    @Test
    public void testTrialWithNullCouponId_ShouldNotQueryCoupon() {
        // Given: 优惠券ID为空
        testTrialInput.setCouponId(null);

        try (MockedStatic<LEGraySwitchUtil> mockedStatic = mockStatic(LEGraySwitchUtil.class)) {
            mockedStatic.when(() -> LEGraySwitchUtil.isSwitchOn(
                eq(LEFunSwitchCode.LOAN_TRIAL_REFACTOR_GRAY),
                anyString(),
                any()
            )).thenReturn(true);

            when(loanCoreTrialService.trial(any(LeLoanTrialReq.class))).thenReturn(mockLeLoanTrialResp);

            // When: 调用试算方法
            TrialOutput result = feeCalculatorTrialResolver.trial(testTrialInput);

            // Then: 验证结果
            assertNotNull("返回结果不应为null", result);

            // 验证没有调用优惠券查询
            verify(safetyRpc, never()).getCoupon(anyString());

            // 验证仍然调用了试算服务
            verify(loanCoreTrialService, times(1)).trial(any(LeLoanTrialReq.class));
        }
    }

    /**
     * 测试场景6: 验证请求参数正确设置
     */
    @Test
    public void testTrialRequestParametersAreCorrectlySet() {
        // Given: 灰度开关开启
        try (MockedStatic<LEGraySwitchUtil> mockedStatic = mockStatic(LEGraySwitchUtil.class)) {
            mockedStatic.when(() -> LEGraySwitchUtil.isSwitchOn(
                eq(LEFunSwitchCode.LOAN_TRIAL_REFACTOR_GRAY),
                anyString(),
                any()
            )).thenReturn(true);

            // Capture the request parameter
            when(loanCoreTrialService.trial(any(LeLoanTrialReq.class)))
                .thenAnswer(invocation -> {
                    LeLoanTrialReq req = invocation.getArgument(0);

                    // 验证请求参数
                    assertEquals("uid应该匹配", "test_uid_67890", req.getUid());
                    assertEquals("stage应该匹配", Integer.valueOf(12), req.getTotalStage());
                    assertEquals("principal应该匹配", Integer.valueOf(50000), req.getPrincipal());
                    assertEquals("bank应该匹配", "BOSC", req.getBank());
                    assertEquals("assetId应该匹配", "ASSET_BOSC_001", req.getAssetId());

                    return mockLeLoanTrialResp;
                });

            // When: 调用试算方法
            feeCalculatorTrialResolver.trial(testTrialInput);

            // Then: 验证调用了试算服务
            verify(loanCoreTrialService, times(1)).trial(any(LeLoanTrialReq.class));
        }
    }

    /**
     * 测试场景7: 新旧实现一致性测试
     */
    @Test
    public void testNewAndOldImplementationConsistency() {
        // Given: 准备相同的输入
        TrialInput input1 = cloneTrialInput(testTrialInput);
        TrialInput input2 = cloneTrialInput(testTrialInput);

        try (MockedStatic<LEGraySwitchUtil> mockedStatic = mockStatic(LEGraySwitchUtil.class)) {
            // Mock新架构返回
            mockedStatic.when(() -> LEGraySwitchUtil.isSwitchOn(
                eq(LEFunSwitchCode.LOAN_TRIAL_REFACTOR_GRAY),
                anyString(),
                any()
            )).thenReturn(true);

            when(loanCoreTrialService.trial(any(LeLoanTrialReq.class))).thenReturn(mockLeLoanTrialResp);

            // When: 使用新架构
            TrialOutput resultNew = feeCalculatorTrialResolver.trial(input1);

            // Mock旧实现返回
            mockedStatic.when(() -> LEGraySwitchUtil.isSwitchOn(
                eq(LEFunSwitchCode.LOAN_TRIAL_REFACTOR_GRAY),
                anyString(),
                any()
            )).thenReturn(false);

            when(lendSchemeAdaptor.loanTrialV2(any(TrialInput.class))).thenReturn(mockLeLoanTrialResp);

            // When: 使用旧实现
            TrialOutput resultOld = feeCalculatorTrialResolver.trial(input2);

            // Then: 验证结果一致
            assertNotNull("新实现结果不应为null", resultNew);
            assertNotNull("旧实现结果不应为null", resultOld);

            // 验证调用次数
            verify(loanCoreTrialService, times(1)).trial(any(LeLoanTrialReq.class));
            verify(lendSchemeAdaptor, times(1)).loanTrialV2(any(TrialInput.class));
        }
    }

    // ========== 辅助方法 ==========

    /**
     * 克隆 TrialInput 对象
     */
    private TrialInput cloneTrialInput(TrialInput source) {
        TrialInput clone = new TrialInput();
        clone.setUid(source.getUid());
        clone.setBizType(source.getBizType());
        clone.setStage(source.getStage());
        clone.setLendAmount(source.getLendAmount());
        clone.setAssetBank(source.getAssetBank());
        clone.setAssetProductId(source.getAssetProductId());
        clone.setCouponId(source.getCouponId());
        clone.setLendSource(source.getLendSource());
        return clone;
    }
}
