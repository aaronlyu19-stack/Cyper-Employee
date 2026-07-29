package cn.caijiajia.lendengine.service.impl.trial.resolver;

import cn.caijiajia.coupon.common.constants.CouponType;
import cn.caijiajia.coupon.common.domain.vo.CouponVo;
import cn.caijiajia.feecalculator.common.resp.calc.CalcPlanIrrResp;
import cn.caijiajia.lendengine.bo.StagePlanDom;
import cn.caijiajia.lendengine.client.delegator.CouponRpc;
import cn.caijiajia.lendengine.client.delegator.FeeCalculatorDelegator;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.service.loantrial.dto.resp.LeLoanTrialResp;
import cn.caijiajia.lendengine.service.loantrial.dto.resp.TrialStagePlanForTrialResp;
import cn.caijiajia.lendengine.service.trial.resolver.TrialInput;
import cn.caijiajia.lendengine.service.trial.resolver.TrialOutput;
import cn.caijiajia.productconfig.common.bo.Coupon;
import cn.caijiajia.productconfig.common.constant.CouponTypeEnum;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * TrialResolverBase 单元测试
 *
 * <p>测试 TrialResolverBase 基类的核心方法:</p>
 * <ul>
 *   <li>getCouponLoanReq - 优惠券查询与转换</li>
 *   <li>setAnnualYearRate - 年化利率计算</li>
 *   <li>calIRRPreposition - IRR预处理</li>
 *   <li>buildTrialOutput - 试算输出构建</li>
 * </ul>
 *
 * <h3>测试覆盖场景:</h3>
 * <ul>
 *   <li>优惠券查询成功/失败场景</li>
 *   <li>优惠券ID为空场景</li>
 *   <li>年化利率计算(普通/24利率灰度)</li>
 *   <li>IRR数值预处理(>1 和 <1)</li>
 *   <li>试算输出构建完整性</li>
 * </ul>
 *
 * <h3>代码对齐:</h3>
 * <ul>
 *   <li>对齐 TrialResolverBase.getCouponLoanReq (145-158行)</li>
 *   <li>对齐 TrialResolverBase.setAnnualYearRate (194-226行)</li>
 *   <li>对齐 TrialResolverBase.calIRRPreposition (234-245行)</li>
 *   <li>对齐 TrialResolverBase.buildTrialOutput (256-310行)</li>
 * </ul>
 *
 * @author Claude (单元测试优化)
 */
@RunWith(MockitoJUnitRunner.class)
public class TrialResolverBaseTest {

    /**
     * 测试用的具体Resolver实现
     */
    private TestTrialResolver testTrialResolver;

    @Mock
    private CouponRpc couponRpc;

    @Mock
    private FeeCalculatorDelegator feeCalculatorDelegator;

    @Mock
    private Configs configs;

    @Mock
    private cn.caijiajia.lendengine.service.impl.function.LendFunctionService lendFunctionService;

    private TrialInput testTrialInput;
    private LeLoanTrialResp mockLeLoanTrialResp;

    @Before
    public void setUp() {
        // 创建测试Resolver实例
        testTrialResolver = new TestTrialResolver();
        testTrialResolver.couponRpc = couponRpc;
        testTrialResolver.feeCalculatorDelegator = feeCalculatorDelegator;
        testTrialResolver.configs = configs;
        testTrialResolver.lendFunctionService = lendFunctionService;

        // 准备测试输入数据
        testTrialInput = new TrialInput();
        testTrialInput.setUid("test_uid_888");
        testTrialInput.setBizType(BizTypeCode.CASH);
        testTrialInput.setStage(12);
        testTrialInput.setLendAmount(100000);
        testTrialInput.setAssetBank("CMB");
        testTrialInput.setAssetProductId("ASSET_CMB_001");
        testTrialInput.setCouponId("COUPON_001");
        testTrialInput.setBizSerial("BIZ_SERIAL_001");
        testTrialInput.setRewardAmount(500);

        // 准备Mock试算返回数据
        mockLeLoanTrialResp = new LeLoanTrialResp();
        mockLeLoanTrialResp.setProductCd("PRODUCT_CASH");
        mockLeLoanTrialResp.setApplyPrincipal(100000);
        mockLeLoanTrialResp.setReducePrincipal(0);
        mockLeLoanTrialResp.setDiscountAmount(500);
        mockLeLoanTrialResp.setAnnualFeeRate(new BigDecimal("0.18"));
        mockLeLoanTrialResp.setActualAnnualFeeRate(new BigDecimal("0.18"));
        mockLeLoanTrialResp.setCapitalIRR(new BigDecimal("0.19"));
        mockLeLoanTrialResp.setIrrByDay(new BigDecimal("0.00052"));
        mockLeLoanTrialResp.setTotalCutInterestRates(300);
        mockLeLoanTrialResp.setTotalWarrantyFee(600);
        mockLeLoanTrialResp.setTotalAmcFee(200);
        mockLeLoanTrialResp.setTotalInterest(5400);
        mockLeLoanTrialResp.setLendDays(365);
        mockLeLoanTrialResp.setTotalExtraFee(100);
        mockLeLoanTrialResp.setTrialStagePlanForTrialRespList(buildMockTrialStagePlans(12));

        // Mock 24利率默认返回
        when(lendFunctionService.getTwentyFourFeeRate(anyString(), anyString(), anyString()))
            .thenReturn(new BigDecimal("0.2399"));
    }

    // ==================== getCouponLoanReq 测试用例 ====================

    /**
     * 测试 getCouponLoanReq - 优惠券查询成功
     *
     * <p><b>测试场景:</b></p>
     * <ul>
     *   <li>couponId 非空</li>
     *   <li>优惠券服务返回正常数据</li>
     * </ul>
     *
     * <p><b>预期结果:</b></p>
     * <ul>
     *   <li>调用 couponRpc.getCouponDetails</li>
     *   <li>返回构建好的 Coupon 对象</li>
     *   <li>Coupon 字段映射正确</li>
     * </ul>
     *
     * <p><b>代码对齐:</b> TrialResolverBase.getCouponLoanReq 145-158行</p>
     */
    @Test
    public void testGetCouponLoanReq_Success() {
        // Given: Mock优惠券查询成功
        CouponVo mockCouponVo = new CouponVo();
        mockCouponVo.setCouponId("COUPON_001");
        mockCouponVo.setType(CouponType.INTEREST.name());
        mockCouponVo.setValue(100);
        mockCouponVo.setUseConditions("满1000可用");

        when(couponRpc.getCouponDetails(eq("COUPON_001"))).thenReturn(mockCouponVo);

        // When: 调用 getCouponLoanReq
        Coupon result = testTrialResolver.getCouponLoanReq(testTrialInput);

        // Then: 验证结果
        assertNotNull("应该返回 Coupon 对象", result);
        assertEquals("couponId应该匹配", "COUPON_001", result.getCouponId());
        assertEquals("couponType应该匹配", CouponTypeEnum.INTEREST, result.getCouponTypeEnum());
        assertEquals("value应该匹配", 100, result.getValue());
        assertEquals("useConditions应该匹配", "满1000可用", result.getUseConditions());

        // 验证调用次数
        verify(couponRpc, times(1)).getCouponDetails(eq("COUPON_001"));
    }

    /**
     * 测试 getCouponLoanReq - 优惠券ID为空
     *
     * <p><b>测试场景:</b> couponId 为 null</p>
     * <p><b>预期结果:</b></p>
     * <ul>
     *   <li>不调用 couponRpc.getCouponDetails</li>
     *   <li>返回 null</li>
     * </ul>
     *
     * <p><b>代码对齐:</b> TrialResolverBase.getCouponLoanReq 147行</p>
     */
    @Test
    public void testGetCouponLoanReq_CouponIdNull_ShouldReturnNull() {
        // Given: couponId为空
        testTrialInput.setCouponId(null);

        // When: 调用 getCouponLoanReq
        Coupon result = testTrialResolver.getCouponLoanReq(testTrialInput);

        // Then: 验证结果
        assertNull("couponId为空时应该返回null", result);

        // 验证没有调用优惠券查询
        verify(couponRpc, never()).getCouponDetails(anyString());
    }

    /**
     * 测试 getCouponLoanReq - 优惠券ID为空字符串
     *
     * <p><b>测试场景:</b> couponId 为 ""</p>
     * <p><b>预期结果:</b></p>
     * <ul>
     *   <li>不调用 couponRpc.getCouponDetails</li>
     *   <li>返回 null</li>
     * </ul>
     *
     * <p><b>代码对齐:</b> TrialResolverBase.getCouponLoanReq 147行 (StringUtils.isNotBlank)</p>
     */
    @Test
    public void testGetCouponLoanReq_CouponIdBlank_ShouldReturnNull() {
        // Given: couponId为空字符串
        testTrialInput.setCouponId("");

        // When: 调用 getCouponLoanReq
        Coupon result = testTrialResolver.getCouponLoanReq(testTrialInput);

        // Then: 验证结果
        assertNull("couponId为空字符串时应该返回null", result);
        verify(couponRpc, never()).getCouponDetails(anyString());
    }

    /**
     * 测试 getCouponLoanReq - 优惠券服务返回null
     *
     * <p><b>测试场景:</b></p>
     * <ul>
     *   <li>couponId 非空</li>
     *   <li>couponRpc.getCouponDetails 返回 null (优惠券不存在或已失效)</li>
     * </ul>
     *
     * <p><b>预期结果:</b> 返回 null</p>
     * <p><b>代码对齐:</b> TrialResolverBase.getCouponLoanReq 149行</p>
     */
    @Test
    public void testGetCouponLoanReq_CouponNotFound_ShouldReturnNull() {
        // Given: 优惠券服务返回null
        when(couponRpc.getCouponDetails(eq("COUPON_001"))).thenReturn(null);

        // When: 调用 getCouponLoanReq
        Coupon result = testTrialResolver.getCouponLoanReq(testTrialInput);

        // Then: 验证结果
        assertNull("优惠券不存在时应该返回null", result);
        verify(couponRpc, times(1)).getCouponDetails(eq("COUPON_001"));
    }

    // ==================== setAnnualYearRate 测试用例 ====================

    /**
     * 测试 setAnnualYearRate - 普通场景(非24利率灰度)
     *
     * <p><b>测试场景:</b></p>
     * <ul>
     *   <li>stagePlans 非空</li>
     *   <li>twentyFourTrialGray = false</li>
     *   <li>feeCalculator 返回正常年化利率</li>
     * </ul>
     *
     * <p><b>预期结果:</b></p>
     * <ul>
     *   <li>调用 feeCalculatorDelegator.calcPlanIRR</li>
     *   <li>设置 output.nameAnnualFeeRate 和 output.realAnnualFeeRate</li>
     * </ul>
     *
     * <p><b>代码对齐:</b> TrialResolverBase.setAnnualYearRate 154-187行</p>
     */
    @Test
    public void testSetAnnualYearRate_Normal_Success() {
        // Given: 准备分期计划
        List<StagePlanDom> stagePlans = buildMockStagePlanDoms(12, false);
        TrialOutput output = new TrialOutput();
        TrialInput input = new TrialInput();
        input.setUid("test_uid");
        input.setAssetBank("CMB");
        input.setAssetProductId("PRODUCT_001");
        input.setTwentyFourTrialGray(false);

        // Mock feeCalculator返回
        CalcPlanIrrResp mockIrrResp = new CalcPlanIrrResp();
        mockIrrResp.setNameAnnualFeeRate(new BigDecimal("0.20"));
        mockIrrResp.setRealAnnualFeeRate(new BigDecimal("0.18"));

        when(feeCalculatorDelegator.calcPlanIRR(anyList())).thenReturn(mockIrrResp);

        // When: 调用 setAnnualYearRate
        testTrialResolver.setAnnualYearRate(stagePlans, output, input);

        // Then: 验证结果
        assertNotNull("nameAnnualFeeRate应该被设置", output.getNameAnnualFeeRate());
        assertNotNull("realAnnualFeeRate应该被设置", output.getRealAnnualFeeRate());
        assertEquals("nameAnnualFeeRate应该匹配", new BigDecimal("0.20"), output.getNameAnnualFeeRate());
        assertEquals("realAnnualFeeRate应该匹配", new BigDecimal("0.18"), output.getRealAnnualFeeRate());

        // 验证调用
        verify(feeCalculatorDelegator, times(1)).calcPlanIRR(anyList());
    }

    /**
     * 测试 setAnnualYearRate - 24利率灰度场景
     *
     * <p><b>测试场景:</b></p>
     * <ul>
     *   <li>twentyFourTrialGray = true</li>
     *   <li>realAnnualFeeRate > twentyFourFeeRate (0.2399)</li>
     * </ul>
     *
     * <p><b>预期结果:</b></p>
     * <ul>
     *   <li>realAnnualFeeRate 被限制为 0.2399</li>
     * </ul>
     *
     * <p><b>代码对齐:</b> TrialResolverBase.setAnnualYearRate 176-179行</p>
     */
    @Test
    public void testSetAnnualYearRate_TwentyFourGray_ShouldCapAtLimit() {
        // Given: 准备分期计划
        List<StagePlanDom> stagePlans = buildMockStagePlanDoms(12, true);
        TrialOutput output = new TrialOutput();
        TrialInput input = new TrialInput();
        input.setUid("test_uid");
        input.setAssetBank("CMB");
        input.setAssetProductId("PRODUCT_001");
        input.setTwentyFourTrialGray(true);

        // Mock feeCalculator返回 (realAnnualFeeRate > 0.2399)
        CalcPlanIrrResp mockIrrResp = new CalcPlanIrrResp();
        mockIrrResp.setNameAnnualFeeRate(new BigDecimal("0.28"));
        mockIrrResp.setRealAnnualFeeRate(new BigDecimal("0.26"));  // > 0.2399

        when(feeCalculatorDelegator.calcPlanIRR(anyList())).thenReturn(mockIrrResp);

        // When: 调用 setAnnualYearRate (24利率灰度)
        testTrialResolver.setAnnualYearRate(stagePlans, output, input);

        // Then: 验证realAnnualFeeRate被限制为0.2399
        assertEquals("24利率灰度内,realAnnualFeeRate应该被限制",
                     new BigDecimal("0.2399"), output.getRealAnnualFeeRate());
        assertEquals("nameAnnualFeeRate不受限制",
                     new BigDecimal("0.28"), output.getNameAnnualFeeRate());
    }

    /**
     * 测试 setAnnualYearRate - 空列表
     *
     * <p><b>测试场景:</b> stagePlans 为空列表</p>
     * <p><b>预期结果:</b></p>
     * <ul>
     *   <li>不调用 feeCalculatorDelegator</li>
     *   <li>output 不设置年化利率</li>
     * </ul>
     *
     * <p><b>代码对齐:</b> TrialResolverBase.setAnnualYearRate 155行</p>
     */
    @Test
    public void testSetAnnualYearRate_EmptyList_ShouldNotCalculate() {
        // Given: 空分期列表
        List<StagePlanDom> stagePlans = Lists.newArrayList();
        TrialOutput output = new TrialOutput();
        TrialInput input = new TrialInput();
        input.setUid("test_uid");
        input.setAssetBank("CMB");
        input.setAssetProductId("PRODUCT_001");
        input.setTwentyFourTrialGray(false);

        // When: 调用 setAnnualYearRate
        testTrialResolver.setAnnualYearRate(stagePlans, output, input);

        // Then: 验证没有调用feeCalculator
        verify(feeCalculatorDelegator, never()).calcPlanIRR(anyList());
        assertNull("nameAnnualFeeRate应该为null", output.getNameAnnualFeeRate());
        assertNull("realAnnualFeeRate应该为null", output.getRealAnnualFeeRate());
    }

    /**
     * 测试 setAnnualYearRate - feeCalculator异常降级
     *
     * <p><b>测试场景:</b> feeCalculatorDelegator.calcPlanIRR 抛出异常</p>
     * <p><b>预期结果:</b></p>
     * <ul>
     *   <li>捕获异常</li>
     *   <li>设置年化利率为 0</li>
     * </ul>
     *
     * <p><b>代码对齐:</b> TrialResolverBase.setAnnualYearRate 180-184行</p>
     */
    @Test
    public void testSetAnnualYearRate_Exception_ShouldSetZero() {
        // Given: feeCalculator抛出异常
        List<StagePlanDom> stagePlans = buildMockStagePlanDoms(6, false);
        TrialOutput output = new TrialOutput();
        TrialInput input = new TrialInput();
        input.setUid("test_uid");
        input.setAssetBank("CMB");
        input.setAssetProductId("PRODUCT_001");
        input.setTwentyFourTrialGray(false);

        when(feeCalculatorDelegator.calcPlanIRR(anyList()))
            .thenThrow(new RuntimeException("FeeCalculator service error"));

        // When: 调用 setAnnualYearRate (不应抛出异常)
        testTrialResolver.setAnnualYearRate(stagePlans, output, input);

        // Then: 验证降级为0
        assertNotNull("nameAnnualFeeRate应该被设置", output.getNameAnnualFeeRate());
        assertNotNull("realAnnualFeeRate应该被设置", output.getRealAnnualFeeRate());
        assertEquals("nameAnnualFeeRate应该为0", new BigDecimal(0), output.getNameAnnualFeeRate());
        assertEquals("realAnnualFeeRate应该为0", new BigDecimal(0), output.getRealAnnualFeeRate());
    }

    // ==================== calIRRPreposition 测试用例 ====================

    /**
     * 测试 calIRRPreposition - IRR > 1 (需要除以100)
     *
     * <p><b>测试场景:</b> IRR = 18.5 (百分比形式)</p>
     * <p><b>预期结果:</b> 返回 0.185 (小数形式)</p>
     * <p><b>代码对齐:</b> TrialResolverBase.calIRRPreposition 239-240行</p>
     */
    @Test
    public void testCalIRRPreposition_GreaterThanOne_ShouldDivide100() {
        // Given: IRR > 1
        BigDecimal irr = new BigDecimal("18.5");

        // When: 调用 calIRRPreposition
        BigDecimal result = testTrialResolver.calIRRPreposition(irr);

        // Then: 验证结果 (18.5 / 100 = 0.185)
        assertNotNull("结果不应为null", result);
        assertEquals("应该除以100", new BigDecimal("0.1850000000"), result);
    }

    /**
     * 测试 calIRRPreposition - IRR <= 1 (不需要除以100)
     *
     * <p><b>测试场景:</b> IRR = 0.185 (已经是小数形式)</p>
     * <p><b>预期结果:</b> 返回 0.185 (保持不变,只做精度处理)</p>
     * <p><b>代码对齐:</b> TrialResolverBase.calIRRPreposition 241-242行</p>
     */
    @Test
    public void testCalIRRPreposition_LessThanOne_ShouldKeepAsIs() {
        // Given: IRR <= 1
        BigDecimal irr = new BigDecimal("0.185");

        // When: 调用 calIRRPreposition
        BigDecimal result = testTrialResolver.calIRRPreposition(irr);

        // Then: 验证结果 (保持不变)
        assertNotNull("结果不应为null", result);
        assertEquals("应该保持不变", new BigDecimal("0.1850000000"), result);
    }

    /**
     * 测试 calIRRPreposition - IRR为null
     *
     * <p><b>测试场景:</b> IRR = null</p>
     * <p><b>预期结果:</b> 返回 null</p>
     * <p><b>代码对齐:</b> TrialResolverBase.calIRRPreposition 235-237行</p>
     */
    @Test
    public void testCalIRRPreposition_Null_ShouldReturnNull() {
        // Given: IRR为null
        BigDecimal irr = null;

        // When: 调用 calIRRPreposition
        BigDecimal result = testTrialResolver.calIRRPreposition(irr);

        // Then: 验证返回null
        assertNull("IRR为null时应该返回null", result);
    }

    /**
     * 测试 calIRRPreposition - IRR = 1 (边界值)
     *
     * <p><b>测试场景:</b> IRR = 1.0 (边界值)</p>
     * <p><b>预期结果:</b> 返回 1.0 (不除以100, compareTo(ONE) = 0)</p>
     * <p><b>代码对齐:</b> TrialResolverBase.calIRRPreposition 239行 (compareTo > 0)</p>
     */
    @Test
    public void testCalIRRPreposition_EqualsOne_ShouldNotDivide() {
        // Given: IRR = 1.0
        BigDecimal irr = BigDecimal.ONE;

        // When: 调用 calIRRPreposition
        BigDecimal result = testTrialResolver.calIRRPreposition(irr);

        // Then: 验证结果 (不除以100, 因为 compareTo(ONE) = 0, 不满足 > 0)
        assertNotNull("结果不应为null", result);
        assertEquals("IRR=1时应该保持不变", new BigDecimal("1.0000000000"), result);
    }

    // ==================== buildTrialOutput 测试用例 ====================

    /**
     * 测试 buildTrialOutput - 完整场景
     *
     * <p><b>测试场景:</b></p>
     * <ul>
     *   <li>loanTrialResp 包含完整数据</li>
     *   <li>feeDiffTrialResp 为 null (无息差计算)</li>
     * </ul>
     *
     * <p><b>预期结果:</b></p>
     * <ul>
     *   <li>TrialOutput 所有核心字段被正确设置</li>
     *   <li>stagePlans 数量正确</li>
     *   <li>金额、利率字段完整</li>
     * </ul>
     *
     * <p><b>代码对齐:</b> TrialResolverBase.buildTrialOutput 256-310行</p>
     */
    @Test
    public void testBuildTrialOutput_Complete_Success() {
        // Given: 完整的试算返回数据
        LeLoanTrialResp loanTrialResp = mockLeLoanTrialResp;

        // Mock feeCalculator
        CalcPlanIrrResp mockIrrResp = new CalcPlanIrrResp();
        mockIrrResp.setNameAnnualFeeRate(new BigDecimal("0.20"));
        mockIrrResp.setRealAnnualFeeRate(new BigDecimal("0.18"));
        when(feeCalculatorDelegator.calcPlanIRR(anyList())).thenReturn(mockIrrResp);

        // When: 调用 buildTrialOutput
        TrialOutput output = testTrialResolver.buildTrialOutput(testTrialInput, loanTrialResp, null);

        // Then: 验证核心字段
        assertNotNull("output不应为null", output);
        assertNotNull("stagePlans应该被设置", output.getStagePlans());
        assertEquals("stagePlans数量应该正确", 12, output.getStagePlans().size());

        // 验证金额字段
        assertEquals("applyPrincipal应该匹配", Integer.valueOf(100000), output.getApplyPrincipal());
        assertEquals("discountAmount应该匹配", Integer.valueOf(500), output.getDiscountAmount());
        assertEquals("totalCutInterestAmount应该匹配", Integer.valueOf(300), output.getTotalCutInterestAmount());
        assertEquals("totalWarrantyFee应该匹配", Integer.valueOf(600), output.getTotalWarrantyFee());
        assertEquals("totalAmc应该匹配", Integer.valueOf(200), output.getTotalAmc());
        assertEquals("totalInterest应该匹配", Integer.valueOf(5400), output.getTotalInterest());

        // 验证利率字段
        assertNotNull("actualAnnualFeeRate应该被设置", output.getActualAnnualFeeRate());
        assertNotNull("capitalIRRPreposition应该被设置", output.getCapitalIRRPreposition());
        assertNotNull("irrByDay应该被设置", output.getIrrByDay());

        // 验证其他字段
        assertEquals("lendDays应该匹配", Integer.valueOf(365), output.getLendDays());
        assertEquals("totalExtraFee应该匹配", Integer.valueOf(100), output.getTotalExtraFee());
    }

    /**
     * 测试 buildTrialOutput - 24利率灰度场景
     *
     * <p><b>测试场景:</b></p>
     * <ul>
     *   <li>input.twentyFourTrialGray = true</li>
     *   <li>input.hasUsedEquity = false</li>
     * </ul>
     *
     * <p><b>预期结果:</b></p>
     * <ul>
     *   <li>actualAnnualFeeRate 被设置为 0.2399</li>
     *   <li>twentyFourTrialRate 被设置</li>
     * </ul>
     *
     * <p><b>代码对齐:</b> TrialResolverBase.buildTrialOutput 273-277行</p>
     */
    @Test
    public void testBuildTrialOutput_TwentyFourGray_ShouldSetFixedRate() {
        // Given: 24利率灰度开启
        testTrialInput.setTwentyFourTrialGray(true);
        testTrialInput.setHasUsedEquity(false);

        // Mock feeCalculator
        CalcPlanIrrResp mockIrrResp = new CalcPlanIrrResp();
        mockIrrResp.setNameAnnualFeeRate(new BigDecimal("0.20"));
        mockIrrResp.setRealAnnualFeeRate(new BigDecimal("0.25"));
        when(feeCalculatorDelegator.calcPlanIRR(anyList())).thenReturn(mockIrrResp);

        // When: 调用 buildTrialOutput
        TrialOutput output = testTrialResolver.buildTrialOutput(testTrialInput, mockLeLoanTrialResp, null);

        // Then: 验证actualAnnualFeeRate被固定为0.2399
        assertEquals("24利率灰度内,actualAnnualFeeRate应该为0.2399",
                     new BigDecimal("0.2399"), output.getActualAnnualFeeRate());
        assertEquals("twentyFourTrialGray标志应该为true", Boolean.TRUE, output.getTwentyFourTrialGray());
        assertEquals("twentyFourTrialRate应该被设置",
                     new BigDecimal("0.2399"), output.getTwentyFourTrialRate());
    }

    // ========== 辅助方法 ==========

    /**
     * 构建Mock的试算分期计划
     */
    private List<TrialStagePlanForTrialResp> buildMockTrialStagePlans(int stageCount) {
        List<TrialStagePlanForTrialResp> plans = new ArrayList<>();
        int principalPerStage = 100000 / stageCount;

        for (int i = 1; i <= stageCount; i++) {
            TrialStagePlanForTrialResp plan = new TrialStagePlanForTrialResp();
            plan.setStageNo(i);
            plan.setPrincipal(principalPerStage);
            plan.setInterest(450);
            plan.setOriginalInterest(500);
            plan.setWarrantyFee(50);
            plan.setAmcFee(17);
            plan.setTotalAmount(principalPerStage + 450 + 50);
            plan.setOriginalTotalAmount(principalPerStage + 500 + 50);
            plan.setRepaymentDate(new Date());
            plan.setCouponInterest(50);
            plan.setCutInterestRates(25);
            plans.add(plan);
        }
        return plans;
    }

    /**
     * 构建Mock的StagePlanDom列表
     */
    private List<StagePlanDom> buildMockStagePlanDoms(int stageCount, boolean twentyFourGray) {
        List<StagePlanDom> stagePlans = Lists.newArrayList();
        int principalPerStage = 100000 / stageCount;

        for (int i = 1; i <= stageCount; i++) {
            StagePlanDom plan = StagePlanDom.builder()
                .lendAmount(principalPerStage)
                .fee(450)
                .warrantyFee(50)
                .amcFee(twentyFourGray ? 0 : 17)  // 24灰度内amcFee=0
                .repayAmount(principalPerStage + 450 + 50)
                .repayDate(new Date())
                .repayDateStr("2025.12.01")
                .preferential(50)
                .cutInterestAmount(25)
                .build();
            stagePlans.add(plan);
        }
        return stagePlans;
    }

    // ========== 测试用的具体实现类 ==========

    /**
     * 测试用的TrialResolverBase具体实现
     * 暴露protected/private方法以便测试
     */
    private static class TestTrialResolver extends TrialResolverBase {
        // 暴露依赖以便测试注入
        CouponRpc couponRpc;
        FeeCalculatorDelegator feeCalculatorDelegator;
        Configs configs;
        cn.caijiajia.lendengine.service.impl.function.LendFunctionService lendFunctionService;

        @Override
        public Coupon getCouponLoanReq(TrialInput input) {
            return super.getCouponLoanReq(input);
        }

        @Override
        public void setAnnualYearRate(List<StagePlanDom> list, TrialOutput output, TrialInput input) {
            super.setAnnualYearRate(list, output, input);
        }

        @Override
        public BigDecimal calIRRPreposition(BigDecimal irrBigDecimal) {
            return super.calIRRPreposition(irrBigDecimal);
        }

        @Override
        public TrialOutput buildTrialOutput(TrialInput input, LeLoanTrialResp loanTrialResp, LeLoanTrialResp feeDiffTrialResp) {
            return super.buildTrialOutput(input, loanTrialResp, feeDiffTrialResp);
        }
    }
}
