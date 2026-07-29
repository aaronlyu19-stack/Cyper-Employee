package cn.caijiajia.channelcore.difference.yqg.service.repay;

import cn.caijiajia.channelcore.difference.yqg.entity.repay.YqgRepayPlanResponse;
import cn.caijiajia.channelcore.difference.yqg.service.lend.YqgLendResultService;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayPlanRequest;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * YqgRepayPlanConvertServiceImpl 单元测试类
 * 测试方法：convertToDto
 *
 * @author sampan
 * @date 2025-10-30
 */
public class YqgRepayPlanConvertServiceImplTest {

    @InjectMocks
    private YqgRepayPlanConvertServiceImpl yqgRepayPlanConvertService;

    @Mock
    private YqgLendResultService yqgLendResultService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        // 初始化HttpReqContextLocal
        HttpReqContextLocal.creation();
    }

    /**
     * 测试用例 TC001: 正常流程 - 账单已结清（PAY_OFF状态）
     */
    @Test
    public void testConvertToDto_WhenBillStatusIsPayOff_ThenUseOriginalAmounts() {
        // Given
        OrderInfoResp orderInfoResp = createMockOrderInfoResp(StagePlanStatus.PAY_OFF.name());
        YqgRepayPlanResponse yqgRepayPlanResponse = createMockYqgRepayPlanResponse();
        RepayPlanRequest request = new RepayPlanRequest();

        HttpReqContextLocal.getArgs().put("serviceData", orderInfoResp);

        when(yqgLendResultService.convertBillStatus(StagePlanStatus.PAY_OFF.name(), "M0"))
                .thenReturn(1);

        // When
        Object resp = JSON.parseObject(JSON.toJSONString(yqgRepayPlanResponse));
        YqgRepayPlanResponse result = (YqgRepayPlanResponse) yqgRepayPlanConvertService.convertToDto(null, resp, request);

        // Then
        assertNotNull(result);
        assertNotNull(result.getDetailPlans());
        assertEquals(1, result.getDetailPlans().size());

        YqgRepayPlanResponse.StagePlan stagePlan = result.getDetailPlans().get(0);
        assertEquals(Integer.valueOf(1), stagePlan.getBillStatus());
        assertEquals(Integer.valueOf(600), stagePlan.getOtherFee()); // 100 + 200 + 300
        assertEquals(Integer.valueOf(550), stagePlan.getPaidOtherFee()); // 100 + 200 + 300 - 10 - 20 - 20

        // 验证remark使用原始金额（不是剩余金额）
        assertTrue(stagePlan.getRemark().contains("本金100.00元"));
        assertTrue(stagePlan.getRemark().contains("利息200.00元"));
        assertTrue(stagePlan.getRemark().contains("服务费300.00元"));
        assertTrue(stagePlan.getRemark().contains("罚息400.00元"));
        assertTrue(stagePlan.getRemark().contains("债务管理费3.00元"));
        assertTrue(stagePlan.getRemark().contains("其他费用3.00元")); // 100 + 200

        verify(yqgLendResultService, times(1)).convertBillStatus(StagePlanStatus.PAY_OFF.name(), "M0");
    }

    /**
     * 测试用例 TC002: 正常流程 - 账单未结清（LENDING状态）
     */
    @Test
    public void testConvertToDto_WhenBillStatusIsLending_ThenUseLeftAmounts() {
        // Given
        OrderInfoResp orderInfoResp = createMockOrderInfoResp(StagePlanStatus.LENDING.name());
        YqgRepayPlanResponse yqgRepayPlanResponse = createMockYqgRepayPlanResponse();
        RepayPlanRequest request = new RepayPlanRequest();

        HttpReqContextLocal.getArgs().put("serviceData", orderInfoResp);

        when(yqgLendResultService.convertBillStatus(StagePlanStatus.LENDING.name(), "M0"))
                .thenReturn(2);

        // When
        Object resp = JSON.parseObject(JSON.toJSONString(yqgRepayPlanResponse));
        YqgRepayPlanResponse result = (YqgRepayPlanResponse) yqgRepayPlanConvertService.convertToDto(null, resp, request);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getDetailPlans().size());

        YqgRepayPlanResponse.StagePlan stagePlan = result.getDetailPlans().get(0);
        assertEquals(Integer.valueOf(2), stagePlan.getBillStatus());
        assertEquals(Integer.valueOf(600), stagePlan.getOtherFee()); // 100 + 200 + 300
        assertEquals(Integer.valueOf(550), stagePlan.getPaidOtherFee()); // 100 + 200 + 300 - 10 - 20 - 20

        // 验证remark使用剩余金额（leftXxx字段）
        assertTrue(stagePlan.getRemark().contains("本金50.00元"));
        assertTrue(stagePlan.getRemark().contains("利息100.00元"));
        assertTrue(stagePlan.getRemark().contains("服务费150.00元"));
        assertTrue(stagePlan.getRemark().contains("罚息200.00元"));
        assertTrue(stagePlan.getRemark().contains("债务管理费0.20元"));
        assertTrue(stagePlan.getRemark().contains("其他费用0.30元")); // 10 + 20

        verify(yqgLendResultService, times(1)).convertBillStatus(StagePlanStatus.LENDING.name(), "M0");
    }

    /**
     * 测试用例 TC003: AMC费用为null的情况
     */
    @Test
    public void testConvertToDto_WhenAmcFeeIsNull_ThenDefaultToZero() {
        // Given
        OrderInfoResp orderInfoResp = createMockOrderInfoResp(StagePlanStatus.LENDING.name());
        orderInfoResp.getPlans().get(0).setAmcFee(null);
        orderInfoResp.getPlans().get(0).setLeftAmcFee(null);
        YqgRepayPlanResponse yqgRepayPlanResponse = createMockYqgRepayPlanResponse();
        RepayPlanRequest request = new RepayPlanRequest();

        HttpReqContextLocal.getArgs().put("serviceData", orderInfoResp);

        when(yqgLendResultService.convertBillStatus(anyString(), anyString()))
                .thenReturn(2);

        // When
        Object resp = JSON.parseObject(JSON.toJSONString(yqgRepayPlanResponse));
        YqgRepayPlanResponse result = (YqgRepayPlanResponse) yqgRepayPlanConvertService.convertToDto(null, resp, request);

        // Then
        YqgRepayPlanResponse.StagePlan stagePlan = result.getDetailPlans().get(0);
        assertEquals(Integer.valueOf(300), stagePlan.getOtherFee()); // 100 + 200 + 0 (null转为0)
        assertEquals(Integer.valueOf(270), stagePlan.getPaidOtherFee()); // 100 + 200 + 0 - 10 - 20 - 0

        assertTrue(stagePlan.getRemark().contains("债务管理费0.00元"));
    }

    /**
     * 测试用例 TC004: 多个账单周期匹配
     */
    @Test
    public void testConvertToDto_WithMultipleStagePlans_ThenAllMatched() {
        // Given
        OrderInfoResp orderInfoResp = createMockOrderInfoRespWithMultiplePlans();
        YqgRepayPlanResponse yqgRepayPlanResponse = createMockYqgRepayPlanResponseWithMultiplePlans();
        RepayPlanRequest request = new RepayPlanRequest();

        HttpReqContextLocal.getArgs().put("serviceData", orderInfoResp);

        when(yqgLendResultService.convertBillStatus(anyString(), anyString()))
                .thenReturn(2);

        // When
        Object resp = JSON.parseObject(JSON.toJSONString(yqgRepayPlanResponse));
        YqgRepayPlanResponse result = (YqgRepayPlanResponse) yqgRepayPlanConvertService.convertToDto(null, resp, request);

        // Then
        assertNotNull(result);
        assertEquals(3, result.getDetailPlans().size());

        // 验证第一期
        YqgRepayPlanResponse.StagePlan plan1 = result.getDetailPlans().get(0);
        assertEquals(Integer.valueOf(1), plan1.getPeriodNo());
        assertEquals(Integer.valueOf(2), plan1.getBillStatus());
        assertNotNull(plan1.getRemark());

        // 验证第二期
        YqgRepayPlanResponse.StagePlan plan2 = result.getDetailPlans().get(1);
        assertEquals(Integer.valueOf(2), plan2.getPeriodNo());
        assertEquals(Integer.valueOf(2), plan2.getBillStatus());
        assertNotNull(plan2.getRemark());

        // 验证第三期
        YqgRepayPlanResponse.StagePlan plan3 = result.getDetailPlans().get(2);
        assertEquals(Integer.valueOf(3), plan3.getPeriodNo());
        assertEquals(Integer.valueOf(2), plan3.getBillStatus());
        assertNotNull(plan3.getRemark());

        verify(yqgLendResultService, times(3)).convertBillStatus(anyString(), anyString());
    }

    /**
     * 测试用例 TC005: 期数不匹配的情况
     */
    @Test
    public void testConvertToDto_WhenPeriodNoNotMatch_ThenSkipProcessing() {
        // Given
        OrderInfoResp orderInfoResp = createMockOrderInfoResp(StagePlanStatus.LENDING.name());
        orderInfoResp.getPlans().get(0).setStageNo(999); // 设置一个不匹配的期数

        YqgRepayPlanResponse yqgRepayPlanResponse = createMockYqgRepayPlanResponse();
        RepayPlanRequest request = new RepayPlanRequest();

        HttpReqContextLocal.getArgs().put("serviceData", orderInfoResp);

        // When
        Object resp = JSON.parseObject(JSON.toJSONString(yqgRepayPlanResponse));
        YqgRepayPlanResponse result = (YqgRepayPlanResponse) yqgRepayPlanConvertService.convertToDto(null, resp, request);

        // Then
        YqgRepayPlanResponse.StagePlan stagePlan = result.getDetailPlans().get(0);
        // 期数不匹配时，不会调用convertBillStatus和设置字段
        assertNull(stagePlan.getBillStatus());
        assertNull(stagePlan.getOtherFee());
        assertNull(stagePlan.getRemark());

        verify(yqgLendResultService, never()).convertBillStatus(anyString(), anyString());
    }

    /**
     * 测试用例 TC006: 验证otherFee和paidOtherFee的计算逻辑
     */
    @Test
    public void testConvertToDto_VerifyOtherFeeCalculation() {
        // Given
        OrderInfoResp orderInfoResp = createMockOrderInfoResp(StagePlanStatus.LENDING.name());
        OrderPlanResp plan = orderInfoResp.getPlans().get(0);
        plan.setLateFee(500);
        plan.setPrepaymentFee(600);
        plan.setAmcFee(700);
        plan.setLeftLateFee(50);
        plan.setLeftPrepaymentFee(60);
        plan.setLeftAmcFee(70);

        YqgRepayPlanResponse yqgRepayPlanResponse = createMockYqgRepayPlanResponse();
        RepayPlanRequest request = new RepayPlanRequest();

        HttpReqContextLocal.getArgs().put("serviceData", orderInfoResp);

        when(yqgLendResultService.convertBillStatus(anyString(), anyString()))
                .thenReturn(2);

        // When
        Object resp = JSON.parseObject(JSON.toJSONString(yqgRepayPlanResponse));
        YqgRepayPlanResponse result = (YqgRepayPlanResponse) yqgRepayPlanConvertService.convertToDto(null, resp, request);

        // Then
        YqgRepayPlanResponse.StagePlan stagePlan = result.getDetailPlans().get(0);

        // otherFee = lateFee + prepaymentFee + amcFee = 500 + 600 + 700 = 1800
        assertEquals(Integer.valueOf(1800), stagePlan.getOtherFee());

        // paidOtherFee = (lateFee + prepaymentFee + amcFee) - (leftLateFee + leftPrepaymentFee + leftAmcFee)
        //              = 1800 - (50 + 60 + 70) = 1620
        assertEquals(Integer.valueOf(1620), stagePlan.getPaidOtherFee());
    }

    /**
     * 测试用例 TC007: 空列表的情况
     */
    @Test
    public void testConvertToDto_WithEmptyPlans_ThenNoException() {
        // Given
        OrderInfoResp orderInfoResp = new OrderInfoResp();
        orderInfoResp.setPlans(new ArrayList<>());

        YqgRepayPlanResponse yqgRepayPlanResponse = new YqgRepayPlanResponse();
        yqgRepayPlanResponse.setDetailPlans(new ArrayList<>());
        RepayPlanRequest request = new RepayPlanRequest();

        HttpReqContextLocal.getArgs().put("serviceData", orderInfoResp);

        // When
        Object resp = JSON.parseObject(JSON.toJSONString(yqgRepayPlanResponse));
        YqgRepayPlanResponse result = (YqgRepayPlanResponse) yqgRepayPlanConvertService.convertToDto(null, resp, request);

        // Then - 不应该抛出异常
        assertNotNull(result);
        assertEquals(0, result.getDetailPlans().size());
        verify(yqgLendResultService, never()).convertBillStatus(anyString(), anyString());
    }

    /**
     * 辅助方法：创建 Mock 的 OrderInfoResp（单个计划）
     */
    private OrderInfoResp createMockOrderInfoResp(String lendStatus) {
        OrderInfoResp orderInfoResp = new OrderInfoResp();
        List<OrderPlanResp> plans = new ArrayList<>();

        OrderPlanResp plan = new OrderPlanResp();
        plan.setStageNo(1);
        plan.setLendStatus(lendStatus);
        plan.setExceedStatus("M0");
        plan.setPrincipal(10000);
        plan.setFee(20000);
        plan.setWarrantyFee(30000);
        plan.setInterest(40000);
        plan.setLateFee(100);
        plan.setPrepaymentFee(200);
        plan.setAmcFee(300);
        plan.setLeftPrincipal(5000);
        plan.setLeftFee(10000);
        plan.setLeftWarrantyFee(15000);
        plan.setLeftInterest(20000);
        plan.setLeftLateFee(10);
        plan.setLeftPrepaymentFee(20);
        plan.setLeftAmcFee(20);

        plans.add(plan);
        orderInfoResp.setPlans(plans);
        return orderInfoResp;
    }

    /**
     * 辅助方法：创建 Mock 的 OrderInfoResp（多个计划）
     */
    private OrderInfoResp createMockOrderInfoRespWithMultiplePlans() {
        OrderInfoResp orderInfoResp = new OrderInfoResp();
        List<OrderPlanResp> plans = new ArrayList<>();

        for (int i = 1; i <= 3; i++) {
            OrderPlanResp plan = new OrderPlanResp();
            plan.setStageNo(i);
            plan.setLendStatus(StagePlanStatus.LENDING.name());
            plan.setExceedStatus("M0");
            plan.setPrincipal(10000 * i);
            plan.setFee(20000 * i);
            plan.setWarrantyFee(30000 * i);
            plan.setInterest(40000 * i);
            plan.setLateFee(100 * i);
            plan.setPrepaymentFee(200 * i);
            plan.setAmcFee(300 * i);
            plan.setLeftPrincipal(5000 * i);
            plan.setLeftFee(10000 * i);
            plan.setLeftWarrantyFee(15000 * i);
            plan.setLeftInterest(20000 * i);
            plan.setLeftLateFee(10 * i);
            plan.setLeftPrepaymentFee(20 * i);
            plan.setLeftAmcFee(20 * i);
            plans.add(plan);
        }

        orderInfoResp.setPlans(plans);
        return orderInfoResp;
    }

    /**
     * 辅助方法：创建 Mock 的 YqgRepayPlanResponse（单个计划）
     */
    private YqgRepayPlanResponse createMockYqgRepayPlanResponse() {
        YqgRepayPlanResponse response = new YqgRepayPlanResponse();
        List<YqgRepayPlanResponse.StagePlan> detailPlans = new ArrayList<>();

        YqgRepayPlanResponse.StagePlan stagePlan = new YqgRepayPlanResponse.StagePlan();
        stagePlan.setPeriodNo(1);

        detailPlans.add(stagePlan);
        response.setDetailPlans(detailPlans);
        return response;
    }

    /**
     * 辅助方法：创建 Mock 的 YqgRepayPlanResponse（多个计划）
     */
    private YqgRepayPlanResponse createMockYqgRepayPlanResponseWithMultiplePlans() {
        YqgRepayPlanResponse response = new YqgRepayPlanResponse();
        List<YqgRepayPlanResponse.StagePlan> detailPlans = new ArrayList<>();

        for (int i = 1; i <= 3; i++) {
            YqgRepayPlanResponse.StagePlan stagePlan = new YqgRepayPlanResponse.StagePlan();
            stagePlan.setPeriodNo(i);
            detailPlans.add(stagePlan);
        }

        response.setDetailPlans(detailPlans);
        return response;
    }
}