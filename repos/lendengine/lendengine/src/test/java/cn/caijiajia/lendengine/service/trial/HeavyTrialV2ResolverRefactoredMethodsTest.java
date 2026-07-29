package cn.caijiajia.lendengine.service.trial;

import cn.caijiajia.lendengine.base.BaseMockTest;
import cn.caijiajia.lendengine.lendcommonservice.configuration.LcConfigs;
import cn.caijiajia.lendengine.service.impl.function.LendFunctionService;
import cn.caijiajia.lendengine.service.impl.trial.resolver.HeavyTrialV2Resolver;
import cn.caijiajia.lendengine.service.loantrial.LoanCoreTrialService;
import cn.caijiajia.lendengine.service.loantrial.dto.resp.LeLoanTrialResp;
import cn.caijiajia.lendengine.service.loantrial.dto.resp.TrialStagePlanForTrialResp;
import cn.caijiajia.lendengine.service.trial.resolver.TrialInput;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * HeavyTrialV2Resolver 重构方法单元测试
 * 测试 twentyFourTrialHand 相关的重构方法
 *
 * @author Claude Code
 * @date 2025-01-10
 */
public class HeavyTrialV2ResolverRefactoredMethodsTest extends BaseMockTest {

    @InjectMocks
    private HeavyTrialV2Resolver resolver;

    @Mock
    private LendFunctionService lendFunctionService;

    @Mock
    private LoanCoreTrialService loanCoreTrialService;

    @Mock
    private LcConfigs configs;

    private static final BigDecimal TWENTY_FOUR_FEE_RATE = new BigDecimal("0.2399");

    // ==================== shouldSkipTwentyFourTrial 测试 ====================

    /**
     * 测试: 还款计划为空时应该跳过
     */
    @Test
    public void shouldSkipWhenStagePlanEmpty() {
        // Given
        TrialInput input = createTestInput();
        LeLoanTrialResp resp = createTestResp();
        resp.setTrialStagePlanForTrialRespList(Collections.emptyList());

        // When
        boolean shouldSkip = invokePrivateMethod("shouldSkipTwentyFourTrial", input, resp);

        // Then
        assertTrue("还款计划为空时应该跳过", shouldSkip);
    }

    /**
     * 测试: 还款计划为null时应该跳过
     */
    @Test
    public void shouldSkipWhenStagePlanNull() {
        // Given
        TrialInput input = createTestInput();
        LeLoanTrialResp resp = createTestResp();
        resp.setTrialStagePlanForTrialRespList(null);

        // When
        boolean shouldSkip = invokePrivateMethod("shouldSkipTwentyFourTrial", input, resp);

        // Then
        assertTrue("还款计划为null时应该跳过", shouldSkip);
    }

    /**
     * 测试: 已使用权益时应该跳过
     */
    @Test
    public void shouldSkipWhenEquityUsed() {
        // Given
        TrialInput input = createTestInput();
        input.setHasUsedEquity(true);
        LeLoanTrialResp resp = createTestRespWithPlan();

        when(lendFunctionService.getTwentyFourTrialGray(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(true);
        when(lendFunctionService.getTwentyFourFeeRate(anyString(), anyString(), anyString()))
                .thenReturn(TWENTY_FOUR_FEE_RATE);

        // When
        boolean shouldSkip = invokePrivateMethod("shouldSkipTwentyFourTrial", input, resp);

        // Then
        assertTrue("已使用权益时应该跳过", shouldSkip);
        assertTrue("应该设置灰度标识", input.isTwentyFourTrialGray());
    }

    /**
     * 测试: 灰度未开启时应该跳过
     */
    @Test
    public void shouldSkipWhenGrayNotEnabled() {
        // Given
        TrialInput input = createTestInput();
        input.setHasUsedEquity(false);
        LeLoanTrialResp resp = createTestRespWithPlan();
        resp.setAnnualFeeRate(new BigDecimal("0.28"));

        when(lendFunctionService.getTwentyFourTrialGray(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(false);
        when(lendFunctionService.getTwentyFourFeeRate(anyString(), anyString(), anyString()))
                .thenReturn(TWENTY_FOUR_FEE_RATE);

        // When
        boolean shouldSkip = invokePrivateMethod("shouldSkipTwentyFourTrial", input, resp);

        // Then
        assertTrue("灰度未开启时应该跳过", shouldSkip);
        assertFalse("应该设置灰度标识为false", input.isTwentyFourTrialGray());
    }

    /**
     * 测试: 定价利率≤23.99%时应该跳过
     */
    @Test
    public void shouldSkipWhenRateLessThanOrEqualTo2399() {
        // Given
        TrialInput input = createTestInput();
        input.setHasUsedEquity(false);
        LeLoanTrialResp resp = createTestRespWithPlan();
        resp.setAnnualFeeRate(new BigDecimal("0.2399"));

        when(lendFunctionService.getTwentyFourTrialGray(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(true);
        when(lendFunctionService.getTwentyFourFeeRate(anyString(), anyString(), anyString()))
                .thenReturn(TWENTY_FOUR_FEE_RATE);

        // When
        boolean shouldSkip = invokePrivateMethod("shouldSkipTwentyFourTrial", input, resp);

        // Then
        assertTrue("定价利率≤23.99%时应该跳过", shouldSkip);
    }

    /**
     * 测试: 定价利率略低于24%时应该跳过
     */
    @Test
    public void shouldSkipWhenRateSlightlyBelow24() {
        // Given
        TrialInput input = createTestInput();
        input.setHasUsedEquity(false);
        LeLoanTrialResp resp = createTestRespWithPlan();
        resp.setAnnualFeeRate(new BigDecimal("0.2398"));

        when(lendFunctionService.getTwentyFourTrialGray(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(true);
        when(lendFunctionService.getTwentyFourFeeRate(anyString(), anyString(), anyString()))
                .thenReturn(TWENTY_FOUR_FEE_RATE);

        // When
        boolean shouldSkip = invokePrivateMethod("shouldSkipTwentyFourTrial", input, resp);

        // Then
        assertTrue("定价利率略低于24%时应该跳过", shouldSkip);
    }

    /**
     * 测试: 所有条件都满足时不应该跳过
     */
    @Test
    public void shouldNotSkipWhenAllConditionsMet() {
        // Given
        TrialInput input = createTestInput();
        input.setHasUsedEquity(false);
        LeLoanTrialResp resp = createTestRespWithPlan();
        resp.setAnnualFeeRate(new BigDecimal("0.28"));

        when(lendFunctionService.getTwentyFourTrialGray(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(true);
        when(lendFunctionService.getTwentyFourFeeRate(anyString(), anyString(), anyString()))
                .thenReturn(TWENTY_FOUR_FEE_RATE);

        // When
        boolean shouldSkip = invokePrivateMethod("shouldSkipTwentyFourTrial", input, resp);

        // Then
        assertFalse("所有条件都满足时不应该跳过", shouldSkip);
        assertTrue("应该设置灰度标识为true", input.isTwentyFourTrialGray());
    }

    // ==================== hasAmcFee 测试 ====================

    /**
     * 测试: AMC费用大于0时应该返回true
     */
    @Test
    public void hasAmcFeeWhenAmcFeeGreaterThanZero() {
        // Given
        LeLoanTrialResp resp = createTestRespWithPlan();
        resp.getTrialStagePlanForTrialRespList().get(0).setOriginalAmcFee(100);

        // When
        boolean hasAmc = invokePrivateMethod("hasAmcFee", resp);

        // Then
        assertTrue("AMC费用大于0时应该返回true", hasAmc);
    }

    /**
     * 测试: AMC费用等于0时应该返回false
     */
    @Test
    public void noAmcFeeWhenAmcFeeIsZero() {
        // Given
        LeLoanTrialResp resp = createTestRespWithPlan();
        resp.getTrialStagePlanForTrialRespList().get(0).setOriginalAmcFee(0);

        // When
        boolean hasAmc = invokePrivateMethod("hasAmcFee", resp);

        // Then
        assertFalse("AMC费用等于0时应该返回false", hasAmc);
    }

    /**
     * 测试: AMC费用为null时应该返回false
     */
    @Test
    public void noAmcFeeWhenAmcFeeIsNull() {
        // Given
        LeLoanTrialResp resp = createTestRespWithPlan();
        resp.getTrialStagePlanForTrialRespList().get(0).setOriginalAmcFee(null);

        // When
        boolean hasAmc = invokePrivateMethod("hasAmcFee", resp);

        // Then
        assertFalse("AMC费用为null时应该返回false", hasAmc);
    }

    /**
     * 测试: 还款计划列表为空时应该返回false (防御性检查)
     */
    @Test
    public void noAmcFeeWhenPlanListIsEmpty() {
        // Given
        LeLoanTrialResp resp = createTestResp();
        resp.setTrialStagePlanForTrialRespList(Collections.emptyList());

        // When
        boolean hasAmc = invokePrivateMethod("hasAmcFee", resp);

        // Then
        assertFalse("还款计划列表为空时应该返回false", hasAmc);
    }

    /**
     * 测试: 还款计划列表为null时应该返回false (防御性检查)
     */
    @Test
    public void noAmcFeeWhenPlanListIsNull() {
        // Given
        LeLoanTrialResp resp = createTestResp();
        resp.setTrialStagePlanForTrialRespList(null);

        // When
        boolean hasAmc = invokePrivateMethod("hasAmcFee", resp);

        // Then
        assertFalse("还款计划列表为null时应该返回false", hasAmc);
    }

    // ==================== handleAmcFeeMapping 测试 ====================

    /**
     * 测试: 应该正确映射AMC费用到额外费用
     */
    @Test
    public void shouldMapAmcFeeToExtraFee() {
        // Given
        LeLoanTrialResp resp = createTestRespWithPlan();
        resp.setTotalAmcFee(300);

        TrialStagePlanForTrialResp plan1 = resp.getTrialStagePlanForTrialRespList().get(0);
        plan1.setAmcFee(100);
        plan1.setOriginalAmcFee(110);
        plan1.setCouponAmcFee(10);

        TrialStagePlanForTrialResp plan2 = createTestPlan();
        plan2.setAmcFee(200);
        plan2.setOriginalAmcFee(220);
        plan2.setCouponAmcFee(20);
        resp.getTrialStagePlanForTrialRespList().add(plan2);

        // When
        LeLoanTrialResp result = invokePrivateMethod("handleAmcFeeMapping", resp);

        // Then
        assertNotNull("返回结果不应该为null", result);
        assertEquals("总额外费用应该等于总AMC费用", Integer.valueOf(300), result.getTotalExtraFee());

        List<TrialStagePlanForTrialResp> planList = result.getTrialStagePlanForTrialRespList();
        assertEquals("第1期额外费用应该等于AMC费用", Integer.valueOf(100), planList.get(0).getExtraFee());
        assertEquals("第1期优惠券额外费用应该正确映射", Integer.valueOf(10), planList.get(0).getCouponExtraFee());
        assertEquals("第2期额外费用应该等于AMC费用", Integer.valueOf(200), planList.get(1).getExtraFee());
        assertEquals("第2期优惠券额外费用应该正确映射", Integer.valueOf(20), planList.get(1).getCouponExtraFee());
    }

    /**
     * 测试: AMC费用映射应该保持原对象不变
     */
    @Test
    public void amcFeeMappingShouldReturnSameObject() {
        // Given
        LeLoanTrialResp resp = createTestRespWithPlan();
        resp.setTotalAmcFee(300);
        resp.getTrialStagePlanForTrialRespList().get(0).setAmcFee(100);

        // When
        LeLoanTrialResp result = invokePrivateMethod("handleAmcFeeMapping", resp);

        // Then
        assertSame("应该返回原对象", resp, result);
    }

    // ==================== handleExtraFeeTrial 测试 ====================

    /**
     * 测试: 额外费用试算成功时应该返回新结果
     */
    @Test
    public void shouldReturnNewTrialRespWhenExtraFeeTrialSuccess() {
        // Given
        TrialInput input = createTestInput();
        LeLoanTrialResp originalResp = createTestRespWithPlan();
        LeLoanTrialResp newResp = createTestRespWithPlan();
        newResp.setTotalExtraFee(500);

        when(lendFunctionService.getTwentyFourFeeRate(anyString(), anyString(), anyString()))
                .thenReturn(TWENTY_FOUR_FEE_RATE);
        when(loanCoreTrialService.extraFeeTrial(any(), anyString(), any())).thenReturn(newResp);

        // When
        LeLoanTrialResp result = invokePrivateMethod("handleExtraFeeTrial", input, originalResp);

        // Then
        assertNotNull("返回结果不应该为null", result);
        assertSame("应该返回新的试算结果", newResp, result);
        assertEquals("应该包含额外费用", Integer.valueOf(500), result.getTotalExtraFee());
        verify(loanCoreTrialService, times(1)).extraFeeTrial(any(), anyString(), any());
    }

    /**
     * 测试: 额外费用试算返回null时应该返回原结果
     */
    @Test
    public void shouldReturnOriginalRespWhenNewRespIsNull() {
        // Given
        TrialInput input = createTestInput();
        LeLoanTrialResp originalResp = createTestRespWithPlan();

        when(lendFunctionService.getTwentyFourFeeRate(anyString(), anyString(), anyString()))
                .thenReturn(TWENTY_FOUR_FEE_RATE);
        when(loanCoreTrialService.extraFeeTrial(any(), anyString(), any())).thenReturn(null);

        // When
        LeLoanTrialResp result = invokePrivateMethod("handleExtraFeeTrial", input, originalResp);

        // Then
        assertNotNull("返回结果不应该为null", result);
        assertSame("应该返回原始结果", originalResp, result);
    }

    /**
     * 测试: 额外费用试算失败时应该返回原结果并记录日志
     */
    @Test
    public void shouldReturnOriginalRespWhenExtraFeeTrialFails() {
        // Given
        TrialInput input = createTestInput();
        LeLoanTrialResp originalResp = createTestRespWithPlan();

        when(lendFunctionService.getTwentyFourFeeRate(anyString(), anyString(), anyString()))
                .thenReturn(TWENTY_FOUR_FEE_RATE);
        when(loanCoreTrialService.extraFeeTrial(any(), anyString(), any()))
                .thenThrow(new RuntimeException("调用失败"));

        // When
        LeLoanTrialResp result = invokePrivateMethod("handleExtraFeeTrial", input, originalResp);

        // Then
        assertNotNull("返回结果不应该为null", result);
        assertSame("应该返回原始结果", originalResp, result);
        verify(loanCoreTrialService, times(1)).extraFeeTrial(any(), anyString(), any());
    }

    // ==================== twentyFourTrialHand 集成测试 ====================

    /**
     * 测试: 还款计划为空时直接返回原结果
     */
    @Test
    public void twentyFourTrialHand_shouldReturnOriginalWhenPlanEmpty() {
        // Given
        TrialInput input = createTestInput();
        LeLoanTrialResp resp = createTestResp();
        resp.setTrialStagePlanForTrialRespList(Collections.emptyList());

        // When
        LeLoanTrialResp result = invokePrivateMethod("twentyFourTrialHand", input, resp);

        // Then
        assertSame("应该返回原始结果", resp, result);
        verify(lendFunctionService, never()).getTwentyFourTrialGray(anyString(), anyString(), anyString(), anyString());
    }

    /**
     * 测试: 有AMC费用时应该调用映射处理
     */
    @Test
    public void twentyFourTrialHand_shouldCallMappingWhenHasAmcFee() {
        // Given
        TrialInput input = createTestInput();
        input.setHasUsedEquity(false);
        LeLoanTrialResp resp = createTestRespWithPlan();
        resp.setAnnualFeeRate(new BigDecimal("0.28"));
        resp.setTotalAmcFee(300);
        resp.getTrialStagePlanForTrialRespList().get(0).setAmcFee(100);
        resp.getTrialStagePlanForTrialRespList().get(0).setOriginalAmcFee(100);

        when(lendFunctionService.getTwentyFourTrialGray(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(true);
        when(lendFunctionService.getTwentyFourFeeRate(anyString(), anyString(), anyString()))
                .thenReturn(TWENTY_FOUR_FEE_RATE);

        // When
        LeLoanTrialResp result = invokePrivateMethod("twentyFourTrialHand", input, resp);

        // Then
        assertNotNull("返回结果不应该为null", result);
        assertEquals("应该设置总额外费用", Integer.valueOf(300), result.getTotalExtraFee());
        assertEquals("第1期应该设置额外费用", Integer.valueOf(100), result.getTrialStagePlanForTrialRespList().get(0).getExtraFee());
        verify(loanCoreTrialService, never()).extraFeeTrial(any(), anyString(), any());
    }

    /**
     * 测试: 无AMC费用时应该调用额外费用试算
     */
    @Test
    public void twentyFourTrialHand_shouldCallExtraTrialWhenNoAmcFee() {
        // Given
        TrialInput input = createTestInput();
        input.setHasUsedEquity(false);
        LeLoanTrialResp originalResp = createTestRespWithPlan();
        originalResp.setAnnualFeeRate(new BigDecimal("0.28"));
        originalResp.getTrialStagePlanForTrialRespList().get(0).setAmcFee(0);
        originalResp.getTrialStagePlanForTrialRespList().get(0).setOriginalAmcFee(0);

        LeLoanTrialResp newResp = createTestRespWithPlan();
        newResp.setTotalExtraFee(400);

        when(lendFunctionService.getTwentyFourTrialGray(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(true);
        when(lendFunctionService.getTwentyFourFeeRate(anyString(), anyString(), anyString()))
                .thenReturn(TWENTY_FOUR_FEE_RATE);
        when(loanCoreTrialService.extraFeeTrial(any(), anyString(), any())).thenReturn(newResp);

        // When
        LeLoanTrialResp result = invokePrivateMethod("twentyFourTrialHand", input, originalResp);

        // Then
        assertNotNull("返回结果不应该为null", result);
        assertSame("应该返回新的试算结果", newResp, result);
        assertEquals("应该包含额外费用", Integer.valueOf(400), result.getTotalExtraFee());
        verify(loanCoreTrialService, times(1)).extraFeeTrial(any(), anyString(), any());
    }

    // ==================== 辅助方法 ====================

    /**
     * 创建测试输入对象
     */
    private TrialInput createTestInput() {
        TrialInput input = new TrialInput();
        input.setUid("test-uid-12345");
        input.setAssetBank("TEST_BANK");
        input.setAssetProductId("TEST_PRODUCT");
        input.setLendSource("HB");
        input.setHasUsedEquity(false);
        return input;
    }

    /**
     * 创建测试响应对象
     */
    private LeLoanTrialResp createTestResp() {
        LeLoanTrialResp resp = new LeLoanTrialResp();
        resp.setAnnualFeeRate(new BigDecimal("0.28"));
        return resp;
    }

    /**
     * 创建带还款计划的测试响应对象
     */
    private LeLoanTrialResp createTestRespWithPlan() {
        LeLoanTrialResp resp = createTestResp();
        List<TrialStagePlanForTrialResp> planList = new ArrayList<>();
        planList.add(createTestPlan());
        resp.setTrialStagePlanForTrialRespList(planList);
        return resp;
    }

    /**
     * 创建测试还款计划
     */
    private TrialStagePlanForTrialResp createTestPlan() {
        TrialStagePlanForTrialResp plan = new TrialStagePlanForTrialResp();
        plan.setStageNo(1);
        plan.setPrincipal(10000);
        plan.setInterest(200);
        plan.setTotalAmount(10200);
        return plan;
    }

    /**
     * 反射调用私有方法
     */
    private <T> T invokePrivateMethod(String methodName, Object... args) {
        try {
            return ReflectionTestUtils.invokeMethod(resolver, methodName, args);
        } catch (Exception e) {
            throw new RuntimeException("反射调用方法失败: " + methodName, e);
        }
    }
}
