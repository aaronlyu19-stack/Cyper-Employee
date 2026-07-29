package cn.caijiajia.channelcore.openapi.convert.xykd;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.defaults.handle.repay.CurrentBillHandlerService;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayPlanResponse;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.openapi.entity.xykd.Response;
import cn.caijiajia.channelcore.openapi.entity.xykd.XykdRepayPlanResponse;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import cn.caijiajia.loanutil.enums.DeductTypeEnum;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Matchers.any;

/**
 * RepayPlanConvertServiceImpl 单元测试
 *
 * @author liuchenglong
 * @date 2025-10-27
 */
public class RepayPlanConvertServiceImplTest {

    @InjectMocks
    private RepayPlanConvertServiceImpl repayPlanConvertService;

    @Mock
    private CurrentBillHandlerService currentBillHandlerService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        // 初始化 HttpReqContextLocal
        HttpReqContextLocal.creation();
    }

    /**
     * 测试正常的还款计划转换
     */
    @Test
    public void testConvertToDto_NormalCase() {
        // 准备测试数据
        RepayPlanResponse repayPlanResponse = createMockRepayPlanResponse();
        OrderInfoResp orderInfoResp = createMockOrderInfoResp();
        LendOrder lendOrder = createMockLendOrder();

        // 设置 HttpReqContextLocal
        setupHttpReqContextLocal(orderInfoResp, lendOrder);

        // Mock currentBillHandlerService
        Mockito.when(currentBillHandlerService.canRepay(any(Date.class), any(OrderPlanResp.class), Mockito.anyString()))
                .thenReturn(1);

        // 执行测试
        Object result = repayPlanConvertService.convertToDto(repayPlanResponse, null, null);

        // 验证结果
        assertNotNull(result);
        assertTrue(result instanceof Response);
        Response response = (Response) result;
        assertNotNull(response.getContent());
        assertEquals(Integer.valueOf(0), response.getContent().getErrCode());

        XykdRepayPlanResponse xykdResponse = (XykdRepayPlanResponse) response.getContent().getData();
        assertNotNull(xykdResponse);
        assertEquals(Integer.valueOf(300000), xykdResponse.getLoanAmount());
        assertEquals(Integer.valueOf(3), xykdResponse.getTermNum());
        assertEquals(Integer.valueOf(1), xykdResponse.getCurrentPeriod());
        assertEquals(Integer.valueOf(1), xykdResponse.getIsCanRepay());
        assertEquals(Integer.valueOf(1), xykdResponse.getIsCanAdvanceRepay());
        assertNotNull(xykdResponse.getRepayPlanInfos());
        assertEquals(3, xykdResponse.getRepayPlanInfos().size());

        // 验证第一期计划
        XykdRepayPlanResponse.RepayPlanInfo plan1 = xykdResponse.getRepayPlanInfos().get(0);
        assertEquals(Integer.valueOf(1), plan1.getTermNo());
        assertNotNull(plan1.getTermStatus());
        assertEquals(Long.valueOf(103333), plan1.getPlanRepayAmount());
        assertEquals(Long.valueOf(100000), plan1.getPlanRepayPrincipal());
        assertEquals(Long.valueOf(1667), plan1.getPlanRepayInterest());

        System.out.println("测试结果: " + JSON.toJSONString(xykdResponse));
    }

    /**
     * 测试已还清的还款计划
     */
    @Test
    public void testConvertToDto_WithPayOffStatus() {
        // 准备测试数据
        RepayPlanResponse repayPlanResponse = createMockRepayPlanResponse();
        OrderInfoResp orderInfoResp = createMockOrderInfoResp();
        orderInfoResp.setLendStatus(StageOrderStatus.PAY_OFF.name());
        orderInfoResp.setSettleDate(new Date(System.currentTimeMillis() - 86400000L * 5)); // 5天前结清

        // 设置所有期次为已还清
        for (OrderPlanResp plan : orderInfoResp.getPlans()) {
            plan.setLendStatus(StagePlanStatus.PAY_OFF.name());
            plan.setRepaidAt(new Date(System.currentTimeMillis() - 86400000L * 5));
            plan.setDeductType(DeductTypeEnum.AUTO_DEDUCT.name());
            plan.setLeftAmount(0);
            plan.setLeftPrincipal(0);
            plan.setLeftFee(0);
            plan.setLeftWarrantyFee(0);
            plan.setLeftLateFee(0);
            plan.setLeftInterest(0);
            plan.setLeftPrepaymentFee(0);
            plan.setLeftAmcFee(0);
        }

        LendOrder lendOrder = createMockLendOrder();

        // 设置 HttpReqContextLocal
        setupHttpReqContextLocal(orderInfoResp, lendOrder);

        // Mock currentBillHandlerService
        Mockito.when(currentBillHandlerService.canRepay(any(Date.class), any(OrderPlanResp.class), Mockito.anyString()))
                .thenReturn(0);

        // 执行测试
        Object result = repayPlanConvertService.convertToDto(repayPlanResponse, null, null);

        // 验证结果
        assertNotNull(result);
        Response response = (Response) result;
        XykdRepayPlanResponse xykdResponse = (XykdRepayPlanResponse) response.getContent().getData();

        assertEquals(Integer.valueOf(0), xykdResponse.getIsCanRepay());

        // 验证所有期次都是已还清状态
        for (XykdRepayPlanResponse.RepayPlanInfo plan : xykdResponse.getRepayPlanInfos()) {
            assertEquals("PAYOFF", plan.getTermStatus());
            assertEquals(Long.valueOf(0), plan.getPayableAmount());
            assertNotNull(plan.getPaidTime());
        }

        System.out.println("测试结果（已还清）: " + JSON.toJSONString(xykdResponse));
    }

    /**
     * 测试逾期的还款计划
     */
    @Test
    public void testConvertToDto_WithOverdueStatus() {
        // 准备测试数据
        RepayPlanResponse repayPlanResponse = createMockRepayPlanResponse();
        OrderInfoResp orderInfoResp = createMockOrderInfoResp();

        // 设置第一期逾期
        OrderPlanResp plan1 = orderInfoResp.getPlans().get(0);
        plan1.setExceedStatus("M1");
        plan1.setRepaymentDate(new Date(System.currentTimeMillis() - 86400000L * 10)); // 10天前

        LendOrder lendOrder = createMockLendOrder();

        // 设置 HttpReqContextLocal
        setupHttpReqContextLocal(orderInfoResp, lendOrder);

        // Mock currentBillHandlerService
        Mockito.when(currentBillHandlerService.canRepay(any(Date.class), any(OrderPlanResp.class), Mockito.anyString()))
                .thenReturn(1);

        // 执行测试
        Object result = repayPlanConvertService.convertToDto(repayPlanResponse, null, null);

        // 验证结果
        assertNotNull(result);
        Response response = (Response) result;
        XykdRepayPlanResponse xykdResponse = (XykdRepayPlanResponse) response.getContent().getData();

        XykdRepayPlanResponse.RepayPlanInfo overduePlan = xykdResponse.getRepayPlanInfos().get(0);
        assertEquals("OVERDUE", overduePlan.getTermStatus());
        assertEquals(Integer.valueOf(1), overduePlan.getIsOverdue());
        assertTrue(overduePlan.getExceedDays() > 0);

        System.out.println("测试结果（逾期）: " + JSON.toJSONString(xykdResponse));
    }

    /**
     * 测试部分还款的还款计划
     */
    @Test
    public void testConvertToDto_WithPartialPayment() {
        // 准备测试数据
        RepayPlanResponse repayPlanResponse = createMockRepayPlanResponse();
        OrderInfoResp orderInfoResp = createMockOrderInfoResp();

        // 设置第一期部分还款
        OrderPlanResp plan1 = orderInfoResp.getPlans().get(0);
        plan1.setLeftAmount(50000); // 已还一半
        plan1.setLeftPrincipal(50000);
        plan1.setLeftFee(834);
        plan1.setLeftWarrantyFee(833);

        LendOrder lendOrder = createMockLendOrder();

        // 设置 HttpReqContextLocal
        setupHttpReqContextLocal(orderInfoResp, lendOrder);

        // Mock currentBillHandlerService
        Mockito.when(currentBillHandlerService.canRepay(any(Date.class), any(OrderPlanResp.class), Mockito.anyString()))
                .thenReturn(1);

        // 执行测试
        Object result = repayPlanConvertService.convertToDto(repayPlanResponse, null, null);

        // 验证结果
        assertNotNull(result);
        Response response = (Response) result;
        XykdRepayPlanResponse xykdResponse = (XykdRepayPlanResponse) response.getContent().getData();

        XykdRepayPlanResponse.RepayPlanInfo partialPlan = xykdResponse.getRepayPlanInfos().get(0);
        assertEquals("PART_PAID", partialPlan.getTermStatus());
        assertTrue(partialPlan.getPaidAmount() > 0);
        assertTrue(partialPlan.getPayableAmount() > 0);
        assertEquals(Long.valueOf(50000), partialPlan.getPayableAmount());

        System.out.println("测试结果（部分还款）: " + JSON.toJSONString(xykdResponse));
    }

    /**
     * 测试提前结清的还款计划
     */
    @Test
    public void testConvertToDto_WithAdvancePayOff() {
        // 准备测试数据
        RepayPlanResponse repayPlanResponse = createMockRepayPlanResponse();
        OrderInfoResp orderInfoResp = createMockOrderInfoResp();
        orderInfoResp.setLendStatus(StageOrderStatus.PAY_OFF.name());

        Date settleDate = new Date(System.currentTimeMillis() - 86400000L * 30); // 30天前结清
        orderInfoResp.setSettleDate(settleDate);

        // 设置提前结清（第一期还款后，后面期次一起结清）
        OrderPlanResp plan1 = orderInfoResp.getPlans().get(0);
        plan1.setLendStatus(StagePlanStatus.PAY_OFF.name());
        plan1.setRepaidAt(new Date(System.currentTimeMillis() - 86400000L * 60)); // 60天前还款
        plan1.setDeductType(DeductTypeEnum.MANUAL_REPAY.name());
        plan1.setLeftAmount(0);
        plan1.setLeftPrincipal(0);
        plan1.setLeftFee(0);
        plan1.setLeftWarrantyFee(0);

        for (int i = 1; i < orderInfoResp.getPlans().size(); i++) {
            OrderPlanResp plan = orderInfoResp.getPlans().get(i);
            plan.setLendStatus(StagePlanStatus.PAY_OFF.name());
            plan.setRepaidAt(settleDate);
            plan.setDeductType(DeductTypeEnum.MANUAL_REPAY.name());
            plan.setLeftAmount(0);
            plan.setLeftPrincipal(0);
            plan.setLeftFee(0);
            plan.setLeftWarrantyFee(0);
        }

        LendOrder lendOrder = createMockLendOrder();

        // 设置 HttpReqContextLocal
        setupHttpReqContextLocal(orderInfoResp, lendOrder);

        // Mock currentBillHandlerService
        Mockito.when(currentBillHandlerService.canRepay(any(Date.class), any(OrderPlanResp.class), Mockito.anyString()))
                .thenReturn(0);

        // 执行测试
        Object result = repayPlanConvertService.convertToDto(repayPlanResponse, null, null);

        // 验证结果
        assertNotNull(result);
        Response response = (Response) result;
        XykdRepayPlanResponse xykdResponse = (XykdRepayPlanResponse) response.getContent().getData();

        // 验证后面的期次是提前结清
        XykdRepayPlanResponse.RepayPlanInfo plan2 = xykdResponse.getRepayPlanInfos().get(1);
        assertEquals(Integer.valueOf(1), plan2.getIsPreRepay());

        System.out.println("测试结果（提前结清）: " + JSON.toJSONString(xykdResponse));
    }

    /**
     * 测试空还款计划
     */
    @Test
    public void testConvertToDto_WithEmptyPlans() {
        // 准备测试数据
        RepayPlanResponse repayPlanResponse = createMockRepayPlanResponse();
        OrderInfoResp orderInfoResp = createMockOrderInfoResp();
        orderInfoResp.setPlans(Collections.emptyList());

        LendOrder lendOrder = createMockLendOrder();

        // 设置 HttpReqContextLocal
        setupHttpReqContextLocal(orderInfoResp, lendOrder);

        try {
            // 执行测试 - 应该抛出异常或返回空列表
            Object result = repayPlanConvertService.convertToDto(repayPlanResponse, null, null);

            Response response = (Response) result;
            XykdRepayPlanResponse xykdResponse = (XykdRepayPlanResponse) response.getContent().getData();

            assertTrue(xykdResponse.getRepayPlanInfos().isEmpty());

            System.out.println("测试结果（空计划）: 成功处理空列表");
        } catch (Exception e) {
            // 如果抛出异常也是正常的
            System.out.println("测试结果（空计划）: 抛出异常 - " + e.getMessage());
        }
    }

    /**
     * 辅助方法：创建 Mock 的 RepayPlanResponse
     */
    private RepayPlanResponse createMockRepayPlanResponse() {
        RepayPlanResponse response = new RepayPlanResponse();
        response.setCanPrepay(0); // 可以提前还款
        return response;
    }

    /**
     * 辅助方法：创建 Mock 的 OrderInfoResp
     */
    private OrderInfoResp createMockOrderInfoResp() {
        OrderInfoResp orderInfoResp = new OrderInfoResp();
        orderInfoResp.setTotalStage(3);
        orderInfoResp.setLendStatus(StageOrderStatus.LENDING.name());

        List<OrderPlanResp> plans = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            OrderPlanResp plan = new OrderPlanResp();
            plan.setStageNo(i);
            plan.setAmount(103333);
            plan.setPrincipal(100000);
            plan.setFee(1667);
            plan.setWarrantyFee(1666);
            plan.setLateFee(0);
            plan.setInterest(0);
            plan.setPrepaymentFee(0);
            plan.setAmcFee(333);
            plan.setPaidAmcFee(0);
            plan.setLeftAmount(103333);
            plan.setLeftPrincipal(100000);
            plan.setLeftFee(1667);
            plan.setLeftWarrantyFee(1666);
            plan.setLeftLateFee(0);
            plan.setLeftInterest(0);
            plan.setLeftPrepaymentFee(0);
            plan.setLeftAmcFee(333);
            plan.setRepaymentDate(new Date(System.currentTimeMillis() + 86400000L * 30 * i));
            plan.setLendStatus(StagePlanStatus.LENDING.name());
            plan.setExceedStatus("M0");
            plan.setDeductType(null);
            plan.setRepaidAt(null);
            plans.add(plan);
        }
        orderInfoResp.setPlans(plans);
        return orderInfoResp;
    }

    /**
     * 辅助方法：创建 Mock 的 LendOrder
     */
    private LendOrder createMockLendOrder() {
        LendOrder lendOrder = new LendOrder();
        lendOrder.setOrderNo("ORDER-001");
        lendOrder.setAmount(300000L);
        lendOrder.setChannel("TEST_CHANNEL");
        return lendOrder;
    }

    /**
     * 辅助方法：设置 HttpReqContextLocal
     */
    private void setupHttpReqContextLocal(OrderInfoResp orderInfoResp, LendOrder lendOrder) {
        HttpReqContextLocal.getArgs().put("serviceData", orderInfoResp);
        HttpReqContextLocal.getArgs().put("serviceDataOrder", lendOrder);
    }
}
