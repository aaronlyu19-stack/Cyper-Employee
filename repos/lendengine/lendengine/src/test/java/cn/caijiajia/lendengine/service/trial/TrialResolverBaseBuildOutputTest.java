package cn.caijiajia.lendengine.service.trial;

import cn.caijiajia.feecalculator.common.resp.calc.CalcPlanIrrResp;
import cn.caijiajia.lendengine.base.BaseMockTest;
import cn.caijiajia.lendengine.client.delegator.FeeCalculatorDelegator;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.rpcservice.pricing.LoanCorePricingProxyService;
import cn.caijiajia.lendengine.service.impl.function.LendFunctionService;
import cn.caijiajia.lendengine.service.impl.trial.resolver.HeavyTrialV2Resolver;
import cn.caijiajia.lendengine.service.loantrial.dto.resp.LeLoanTrialResp;
import cn.caijiajia.lendengine.service.loantrial.dto.resp.TrialStagePlanForTrialResp;
import cn.caijiajia.lendengine.service.trial.resolver.TrialInput;
import cn.caijiajia.lendengine.service.trial.resolver.TrialOutput;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

/**
 * TrialResolverBase.buildTrialOutput 方法单元测试
 * 测试重构后的 buildTrialOutput 及其7个辅助方法
 *
 * @author Claude Code
 * @date 2025-11-10
 */
public class TrialResolverBaseBuildOutputTest extends BaseMockTest {

    @InjectMocks
    private HeavyTrialV2Resolver resolver;

    @Mock
    private LoanCorePricingProxyService pricingProxyService;

    @Mock
    private LendFunctionService lendFunctionService;

    @Mock
    private FeeCalculatorDelegator feeCalculatorDelegator;

    private static final BigDecimal TWENTY_FOUR_FEE_RATE = new BigDecimal("0.2399");

    @Before
    public void setUp() {
        // Mock pricingProxyService - 返回默认的风险定价
        when(pricingProxyService.safetyFetchRiskPricing(anyString(), anyString(), anyInt(), anyString()))
                .thenReturn("0.24");

        // Mock lendFunctionService - 返回24试算利率
        when(lendFunctionService.getTwentyFourFeeRate(anyString(), anyString(), anyString()))
                .thenReturn(TWENTY_FOUR_FEE_RATE);

        // Mock feeCalculatorDelegator - 返回年化利率计算结果
        CalcPlanIrrResp calcPlanIrrResp = new CalcPlanIrrResp();
        calcPlanIrrResp.setNameAnnualFeeRate(new BigDecimal("0.24"));
        calcPlanIrrResp.setRealAnnualFeeRate(new BigDecimal("0.24"));
        when(feeCalculatorDelegator.calcPlanIRR(any())).thenReturn(calcPlanIrrResp);
    }

    // ==================== buildTrialOutput 集成测试 ====================

    /**
     * 测试: 24%限制生效时应该使用23.99%利率
     */
    @Test
    public void buildTrialOutput_ShouldUse24Rate_WhenGrayEnabledAndEquityNotUsed() {
        // Given
        TrialInput input = createTestInput();
        input.setTwentyFourTrialGray(true);
        input.setHasUsedEquity(false);

        LeLoanTrialResp loanTrialResp = createLoanTrialResp();
        loanTrialResp.setAnnualFeeRate(new BigDecimal("0.36")); // 36%原始利率
        loanTrialResp.setActualAnnualFeeRate(new BigDecimal("0.36"));

        // When
        TrialOutput output = invokePrivateMethod("buildTrialOutput", input, loanTrialResp, null);

        // Then
        assertNotNull("输出不应该为null", output);
        assertEquals("应该使用24%限制利率23.99%",
                new BigDecimal("0.2399"), output.getActualAnnualFeeRate());
        assertEquals("客户展示利率应该是23.99%",
                new BigDecimal("0.2399"), output.getCustomerIRRPreposition());
        assertEquals("应该保存原始利率36%",
                new BigDecimal("0.36"), output.getTsOriginalRealAnnualFeeRate());
        assertTrue("应该设置24试算灰度标识", output.getTwentyFourTrialGray());
        assertEquals("应该设置24试算利率",
                new BigDecimal("0.2399"), output.getTwentyFourTrialRate());
    }

    /**
     * 测试: 24%限制不生效时应该使用原始利率
     */
    @Test
    public void buildTrialOutput_ShouldUseOriginalRate_WhenGrayDisabled() {
        // Given
        TrialInput input = createTestInput();
        input.setTwentyFourTrialGray(false);
        input.setHasUsedEquity(false);

        LeLoanTrialResp loanTrialResp = createLoanTrialResp();
        loanTrialResp.setAnnualFeeRate(new BigDecimal("0.36"));
        loanTrialResp.setActualAnnualFeeRate(new BigDecimal("0.36"));

        // When
        TrialOutput output = invokePrivateMethod("buildTrialOutput", input, loanTrialResp, null);

        // Then
        assertNotNull("输出不应该为null", output);
        assertEquals("应该使用原始利率36%",
                new BigDecimal("0.36"), output.getActualAnnualFeeRate());
        assertEquals("客户展示利率应该是原始36%",
                new BigDecimal("0.36"), output.getCustomerIRRPreposition());
        assertFalse("不应该设置24试算灰度标识", output.getTwentyFourTrialGray());
    }

    /**
     * 测试: 已使用权益时应该使用原始利率
     */
    @Test
    public void buildTrialOutput_ShouldUseOriginalRate_WhenEquityUsed() {
        // Given
        TrialInput input = createTestInput();
        input.setTwentyFourTrialGray(true);
        input.setHasUsedEquity(true);

        LeLoanTrialResp loanTrialResp = createLoanTrialResp();
        loanTrialResp.setAnnualFeeRate(new BigDecimal("0.18")); // 18%权益利率
        loanTrialResp.setActualAnnualFeeRate(new BigDecimal("0.18"));

        // When
        TrialOutput output = invokePrivateMethod("buildTrialOutput", input, loanTrialResp, null);

        // Then
        assertNotNull("输出不应该为null", output);
        assertEquals("应该使用权益利率18%",
                new BigDecimal("0.18"), output.getActualAnnualFeeRate());
        assertEquals("客户展示利率应该是权益18%",
                new BigDecimal("0.18"), output.getCustomerIRRPreposition());
    }

    /**
     * 测试: 基础金额字段应该正确设置
     */
    @Test
    public void buildTrialOutput_ShouldSetBasicAmounts_Correctly() {
        // Given
        TrialInput input = createTestInput();
        input.setRewardAmount(500);

        LeLoanTrialResp loanTrialResp = createLoanTrialResp();
        loanTrialResp.setApplyPrincipal(10000);
        loanTrialResp.setReducePrincipal(200);
        loanTrialResp.setDiscountAmount(300);

        // When
        TrialOutput output = invokePrivateMethod("buildTrialOutput", input, loanTrialResp, null);

        // Then
        assertEquals("奖励金额应该正确设置", Integer.valueOf(500), output.getRewardAmount());
        assertEquals("申请本金应该正确设置", Integer.valueOf(10000), output.getApplyPrincipal());
        assertEquals("减免本金应该正确设置", Integer.valueOf(200), output.getReducePrincipal());
        assertEquals("优惠金额应该正确设置", Integer.valueOf(300), output.getDiscountAmount());
    }

    /**
     * 测试: IRR相关字段应该正确计算
     */
    @Test
    public void buildTrialOutput_ShouldCalculateIRRFields_Correctly() {
        // Given
        TrialInput input = createTestInput();
        input.setTwentyFourTrialGray(true);
        input.setHasUsedEquity(false);

        LeLoanTrialResp loanTrialResp = createLoanTrialResp();
        loanTrialResp.setActualAnnualFeeRate(new BigDecimal("0.36"));
        loanTrialResp.setCapitalIRR(new BigDecimal("0.12"));
        loanTrialResp.setIrrByDay(new BigDecimal("0.0008"));
        loanTrialResp.setLendDays(365);

        // When
        TrialOutput output = invokePrivateMethod("buildTrialOutput", input, loanTrialResp, null);

        // Then
        // 借款利率IRR应该基于实际年化利率(23.99%)计算
        assertNotNull("借款利率IRR不应该为null", output.getLendRateIRR());
        assertEquals("借款利率IRR Preposition应该是23.99%",
                new BigDecimal("0.2399"), output.getLendRateIRRPreposition());

        // 资金成本IRR
        assertNotNull("资金成本IRR不应该为null", output.getCapitalIRRPreposition());

        // 日IRR
        assertNotNull("日IRR不应该为null", output.getIrrByDay());
        assertEquals("借款天数应该正确设置", Integer.valueOf(365), output.getLendDays());
    }

    /**
     * 测试: 客户展示利率应该正确计算(百分比和小数形式)
     */
    @Test
    public void buildTrialOutput_ShouldCalculateCustomerRates_Correctly() {
        // Given
        TrialInput input = createTestInput();
        input.setTwentyFourTrialGray(true);
        input.setHasUsedEquity(false);

        LeLoanTrialResp loanTrialResp = createLoanTrialResp();
        loanTrialResp.setAnnualFeeRate(new BigDecimal("0.36"));

        // When
        TrialOutput output = invokePrivateMethod("buildTrialOutput", input, loanTrialResp, null);

        // Then
        // 客户IRR应该是23.99的百分比形式
        assertNotNull("客户IRR不应该为null", output.getCustomerIRR());
        assertEquals("客户IRR Preposition应该是23.99%",
                new BigDecimal("0.2399"), output.getCustomerIRRPreposition());
    }

    /**
     * 测试: 费用汇总应该正确设置
     */
    @Test
    public void buildTrialOutput_ShouldSetFeeSummary_Correctly() {
        // Given
        TrialInput input = createTestInput();

        LeLoanTrialResp loanTrialResp = createLoanTrialResp();
        loanTrialResp.setTotalWarrantyFee(100);
        loanTrialResp.setTotalAmcFee(200);
        loanTrialResp.setTotalInterest(1000);
        loanTrialResp.setTotalExtraFee(500); // 超过24%部分的额外费用

        // 设置stagePlan中的warrantyFee,因为aggTotal()会从stagePlans重新计算总担保费
        TrialStagePlanForTrialResp plan = loanTrialResp.getTrialStagePlanForTrialRespList().get(0);
        plan.setWarrantyFee(100); // aggTotal()会累加所有stagePlan的warrantyFee

        // When
        TrialOutput output = invokePrivateMethod("buildTrialOutput", input, loanTrialResp, null);

        // Then
        assertEquals("担保费应该正确设置", Integer.valueOf(100), output.getTotalWarrantyFee());
        assertEquals("AMC费用应该正确设置", Integer.valueOf(200), output.getTotalAmc());
        assertEquals("利息应该正确设置", Integer.valueOf(1000), output.getTotalInterest());
        assertEquals("额外费用应该正确设置", Integer.valueOf(500), output.getTotalExtraFee());
    }

    /**
     * 测试: AMC费用为null时应该转换为0
     */
    @Test
    public void buildTrialOutput_ShouldConvertNullAmcFeeToZero() {
        // Given
        TrialInput input = createTestInput();

        LeLoanTrialResp loanTrialResp = createLoanTrialResp();
        loanTrialResp.setTotalAmcFee(null);

        // When
        TrialOutput output = invokePrivateMethod("buildTrialOutput", input, loanTrialResp, null);

        // Then
        assertEquals("AMC费用为null时应该转换为0", Integer.valueOf(0), output.getTotalAmc());
    }

    /**
     * 测试: 还款计划应该正确转换
     */
    @Test
    public void buildTrialOutput_ShouldConvertStagePlans_Correctly() {
        // Given
        TrialInput input = createTestInput();
        input.setTwentyFourTrialGray(true);

        LeLoanTrialResp loanTrialResp = createLoanTrialResp();
        List<TrialStagePlanForTrialResp> stagePlanList = new ArrayList<>();

        TrialStagePlanForTrialResp plan1 = new TrialStagePlanForTrialResp();
        plan1.setStageNo(1);
        plan1.setPrincipal(5000);
        plan1.setInterest(200);
        plan1.setOriginalInterest(200);
        plan1.setTotalAmount(5200);
        stagePlanList.add(plan1);

        TrialStagePlanForTrialResp plan2 = new TrialStagePlanForTrialResp();
        plan2.setStageNo(2);
        plan2.setPrincipal(5000);
        plan2.setInterest(100);
        plan2.setOriginalInterest(100);
        plan2.setTotalAmount(5100);
        stagePlanList.add(plan2);

        loanTrialResp.setTrialStagePlanForTrialRespList(stagePlanList);

        // When
        TrialOutput output = invokePrivateMethod("buildTrialOutput", input, loanTrialResp, null);

        // Then
        assertNotNull("还款计划不应该为null", output.getStagePlans());
        assertEquals("还款计划数量应该正确", 2, output.getStagePlans().size());
    }

    /**
     * 测试: 权益息差试算结果应该正确组装
     */
    @Test
    public void buildTrialOutput_ShouldAssembleFeeDiff_WhenFeeDiffRespProvided() {
        // Given
        TrialInput input = createTestInput();

        LeLoanTrialResp loanTrialResp = createLoanTrialResp();

        // 设置loanTrialResp的还款计划,确保有完整字段用于计算息差
        TrialStagePlanForTrialResp loanPlan = loanTrialResp.getTrialStagePlanForTrialRespList().get(0);
        loanPlan.setStageNo(1);
        loanPlan.setInterest(200); // 原始利息
        loanPlan.setOriginalInterest(200);
        loanPlan.setTotalAmount(10200); // 总还款额
        loanPlan.setOriginalTotalAmount(10200); // 原始总还款额,用于计算息差

        LeLoanTrialResp feeDiffTrialResp = createLoanTrialResp();

        // 设置息差试算结果
        List<TrialStagePlanForTrialResp> feeDiffPlanList = new ArrayList<>();
        TrialStagePlanForTrialResp feeDiffPlan = new TrialStagePlanForTrialResp();
        feeDiffPlan.setStageNo(1);
        feeDiffPlan.setInterest(150); // 息差后的利息更低
        feeDiffPlan.setOriginalInterest(150);
        feeDiffPlan.setTotalAmount(10150); // 息差后总还款额更低
        feeDiffPlan.setOriginalTotalAmount(10150); // 原始总还款额,用于计算息差
        feeDiffPlanList.add(feeDiffPlan);
        feeDiffTrialResp.setTrialStagePlanForTrialRespList(feeDiffPlanList);

        // When
        TrialOutput output = invokePrivateMethod("buildTrialOutput", input, loanTrialResp, feeDiffTrialResp);

        // Then
        assertNotNull("输出不应该为null", output);
        // 权益息差金额应该被设置(200-150=50)
        assertNotNull("应该计算权益息差", output.getTotalCutEquityInterestFee());
        assertTrue("权益息差应该大于0", output.getTotalCutEquityInterestFee() > 0);
    }

    /**
     * 测试: 权益息差试算结果为null时不应该报错
     */
    @Test
    public void buildTrialOutput_ShouldHandleNullFeeDiffResp_Gracefully() {
        // Given
        TrialInput input = createTestInput();
        LeLoanTrialResp loanTrialResp = createLoanTrialResp();

        // When
        TrialOutput output = invokePrivateMethod("buildTrialOutput", input, loanTrialResp, null);

        // Then
        assertNotNull("输出不应该为null", output);
        // 不应该抛出异常,权益息差为null是正常情况
    }

    /**
     * 测试: 24%限制下的完整业务场景
     */
    @Test
    public void buildTrialOutput_CompleteScenario_With24RateLimit() {
        // Given - 模拟完整的24%限制场景
        TrialInput input = createTestInput();
        input.setTwentyFourTrialGray(true);
        input.setHasUsedEquity(false);
        input.setRewardAmount(1000);

        LeLoanTrialResp loanTrialResp = createLoanTrialResp();
        loanTrialResp.setAnnualFeeRate(new BigDecimal("0.36")); // 36%原始利率
        loanTrialResp.setActualAnnualFeeRate(new BigDecimal("0.36"));
        loanTrialResp.setApplyPrincipal(100000);
        loanTrialResp.setReducePrincipal(0);
        loanTrialResp.setDiscountAmount(500);
        loanTrialResp.setTotalWarrantyFee(300);
        loanTrialResp.setTotalAmcFee(0);
        loanTrialResp.setTotalInterest(8000);
        loanTrialResp.setTotalExtraFee(3000); // 超过24%部分
        loanTrialResp.setTotalCutInterestRates(200);
        loanTrialResp.setCapitalIRR(new BigDecimal("0.12"));
        loanTrialResp.setIrrByDay(new BigDecimal("0.001"));
        loanTrialResp.setLendDays(360);

        // 设置stagePlan中的warrantyFee,因为aggTotal()会从stagePlans重新计算总担保费
        TrialStagePlanForTrialResp plan = loanTrialResp.getTrialStagePlanForTrialRespList().get(0);
        plan.setWarrantyFee(300); // aggTotal()会累加所有stagePlan的warrantyFee

        // When
        TrialOutput output = invokePrivateMethod("buildTrialOutput", input, loanTrialResp, null);

        // Then - 验证所有关键字段
        assertNotNull("输出不应该为null", output);

        // 1. 24%限制相关
        assertTrue("应该启用24试算灰度", output.getTwentyFourTrialGray());
        assertEquals("应该设置24试算利率", new BigDecimal("0.2399"), output.getTwentyFourTrialRate());
        assertEquals("实际年化利率应该是23.99%", new BigDecimal("0.2399"), output.getActualAnnualFeeRate());
        assertEquals("客户展示利率应该是23.99%", new BigDecimal("0.2399"), output.getCustomerIRRPreposition());
        assertEquals("应该保存原始36%利率", new BigDecimal("0.36"), output.getTsOriginalRealAnnualFeeRate());

        // 2. 基础金额
        assertEquals("奖励金额", Integer.valueOf(1000), output.getRewardAmount());
        assertEquals("申请本金", Integer.valueOf(100000), output.getApplyPrincipal());
        assertEquals("优惠金额", Integer.valueOf(500), output.getDiscountAmount());

        // 3. 费用汇总
        assertEquals("担保费", Integer.valueOf(300), output.getTotalWarrantyFee());
        assertEquals("AMC费用", Integer.valueOf(0), output.getTotalAmc());
        assertEquals("利息", Integer.valueOf(8000), output.getTotalInterest());
        assertEquals("额外费用", Integer.valueOf(3000), output.getTotalExtraFee());
        assertEquals("优惠利息金额", Integer.valueOf(200), output.getTotalCutInterestAmount());

        // 4. IRR指标
        assertNotNull("借款利率IRR", output.getLendRateIRR());
        assertEquals("借款利率IRR Preposition", new BigDecimal("0.2399"), output.getLendRateIRRPreposition());
        assertNotNull("资金成本IRR", output.getCapitalIRRPreposition());
        assertNotNull("日IRR", output.getIrrByDay());
        assertEquals("借款天数", Integer.valueOf(360), output.getLendDays());
    }

    /**
     * 测试: 无24%限制下的完整业务场景
     */
    @Test
    public void buildTrialOutput_CompleteScenario_Without24RateLimit() {
        // Given - 模拟完整的无24%限制场景
        TrialInput input = createTestInput();
        input.setTwentyFourTrialGray(false);
        input.setHasUsedEquity(false);

        LeLoanTrialResp loanTrialResp = createLoanTrialResp();
        loanTrialResp.setAnnualFeeRate(new BigDecimal("0.18")); // 18%利率(低于24%)
        loanTrialResp.setActualAnnualFeeRate(new BigDecimal("0.18"));
        loanTrialResp.setApplyPrincipal(50000);
        loanTrialResp.setTotalInterest(3000);
        loanTrialResp.setTotalExtraFee(0); // 无额外费用

        // When
        TrialOutput output = invokePrivateMethod("buildTrialOutput", input, loanTrialResp, null);

        // Then
        assertNotNull("输出不应该为null", output);
        assertFalse("不应该启用24试算灰度", output.getTwentyFourTrialGray());
        assertEquals("实际年化利率应该是原始18%", new BigDecimal("0.18"), output.getActualAnnualFeeRate());
        assertEquals("客户展示利率应该是原始18%", new BigDecimal("0.18"), output.getCustomerIRRPreposition());
        assertEquals("额外费用应该为0", Integer.valueOf(0), output.getTotalExtraFee());
    }

    // ==================== 辅助方法 ====================

    /**
     * 创建测试输入对象
     */
    private TrialInput createTestInput() {
        TrialInput input = new TrialInput();
        input.setUid("test-uid-67890");
        input.setAssetBank("TEST_BANK");
        input.setAssetProductId("TEST_PRODUCT");
        input.setLendSource("HB");
        input.setProductCd("TEST_PRODUCT_CD");
        input.setBizType(BizTypeCode.CASH);
        input.setProduct("PRODUCT_A");
        input.setStage(12);
        input.setHasUsedEquity(false);
        input.setCanUseEquity(false);
        input.setTwentyFourTrialGray(false);
        input.setRewardAmount(0);
        return input;
    }

    /**
     * 创建借款试算响应对象
     */
    private LeLoanTrialResp createLoanTrialResp() {
        LeLoanTrialResp resp = new LeLoanTrialResp();
        resp.setAnnualFeeRate(new BigDecimal("0.24"));
        resp.setActualAnnualFeeRate(new BigDecimal("0.24"));
        resp.setApplyPrincipal(10000);
        resp.setReducePrincipal(0);
        resp.setDiscountAmount(0);
        resp.setTotalWarrantyFee(0);
        resp.setTotalAmcFee(0);
        resp.setTotalInterest(1000);
        resp.setTotalExtraFee(0);
        resp.setTotalCutInterestRates(0);
        resp.setCapitalIRR(new BigDecimal("0.10"));
        resp.setIrrByDay(new BigDecimal("0.0007"));
        resp.setLendDays(365);
        resp.setProductCd("TEST_PRODUCT_CD");

        // 创建还款计划
        List<TrialStagePlanForTrialResp> stagePlanList = new ArrayList<>();
        TrialStagePlanForTrialResp plan = new TrialStagePlanForTrialResp();
        plan.setStageNo(1);
        plan.setPrincipal(10000);
        plan.setInterest(200);
        plan.setOriginalInterest(200); // 添加原始利息字段
        plan.setTotalAmount(10200);
        plan.setAmcFee(0);
        plan.setCouponAmcFee(0);
        plan.setOriginalExtraFee(0);
        plan.setExtraFee(0);
        plan.setCouponExtraFee(0);
        stagePlanList.add(plan);
        resp.setTrialStagePlanForTrialRespList(stagePlanList);

        return resp;
    }

    /**
     * 反射调用私有方法
     */
    @SuppressWarnings("unchecked")
    private <T> T invokePrivateMethod(String methodName, Object... args) {
        try {
            return ReflectionTestUtils.invokeMethod(resolver, methodName, args);
        } catch (Exception e) {
            throw new RuntimeException("反射调用方法失败: " + methodName, e);
        }
    }
}
