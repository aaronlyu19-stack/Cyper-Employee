package cn.caijiajia.channelcore.service.common.repay.impl;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.integration.http.feign.loan.LoanDelegator;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loanutil.enums.DeductTypeEnum;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Matchers.*;

/**
 * RepayPlanServiceImpl 单元测试
 *
 * @author liuchenglong
 * @date 2025-10-27
 */
public class RepayPlanServiceImplTest {

    @InjectMocks
    private RepayPlanServiceImpl repayPlanService;

    @Mock
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;

    @Mock
    private LoanDelegator loanDelegator;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * 测试正常的还款计划查询
     */
    @Test
    public void testGetRepayPlan_NormalCase() {
        // 准备测试数据
        RepayPlanReq req = createMockRepayPlanReq();
        LendOrderExt lendOrderExt = createMockLendOrderExt();
        StageOrdersResp stageOrdersResp = createMockStageOrdersResp();

        // Mock 依赖服务
        Mockito.when(lendOrderExtWrapMapper.queryExtByOrderNo(anyString()))
                .thenReturn(lendOrderExt);
        Mockito.when(loanDelegator.getOrdersInfo(anyString(), anyListOf(String.class), anyListOf(String.class), eq(true)))
                .thenReturn(stageOrdersResp);

        // 执行测试
        OrderInfoResp result = repayPlanService.getRepayPlan(req);

        // 验证结果
        assertNotNull(result);
        assertEquals("UID-001", result.getUid());
        assertEquals("ORDER-001", result.getOrderNo());
        assertEquals(Integer.valueOf(3), result.getTotalStage());
        assertEquals("LENDING", result.getLendStatus());
        assertEquals(300000, (int) result.getPrincipal());
        assertEquals(300000, (int) result.getTotalAmount());
        assertEquals(5000, (int) result.getTotalFee());
        assertEquals(4998, (int) result.getTotalGuaranteeFee());

        assertNotNull(result.getPlans());
        assertEquals(3, result.getPlans().size());

        // 验证第一期计划
        OrderPlanResp plan1 = result.getPlans().get(0);
        assertEquals(Integer.valueOf(1), plan1.getStageNo());
        assertEquals(103333, (int) plan1.getAmount());
        assertEquals(100000, (int) plan1.getPrincipal());
        assertEquals(1667, (int) plan1.getFee());
        assertEquals(1666, (int) plan1.getWarrantyFee());
        assertEquals("LENDING", plan1.getLendStatus());

        System.out.println("测试结果: " + JSON.toJSONString(result));
    }

    /**
     * 测试订单不存在的情况
     */
    @Test(expected = ServiceException.class)
    public void testGetRepayPlan_OrderNotFound() {
        // 准备测试数据
        RepayPlanReq req = createMockRepayPlanReq();

        // Mock 依赖服务 - 返回 null
        Mockito.when(lendOrderExtWrapMapper.queryExtByOrderNo(anyString()))
                .thenReturn(null);

        // 执行测试 - 应该抛出 ServiceException
        repayPlanService.getRepayPlan(req);
    }

    /**
     * 测试 loanDelegator 返回 null
     */
    @Test(expected = ServiceException.class)
    public void testGetRepayPlan_NullResponse() {
        // 准备测试数据
        RepayPlanReq req = createMockRepayPlanReq();
        LendOrderExt lendOrderExt = createMockLendOrderExt();

        // Mock 依赖服务
        Mockito.when(lendOrderExtWrapMapper.queryExtByOrderNo(anyString()))
                .thenReturn(lendOrderExt);
        Mockito.when(loanDelegator.getOrdersInfo(anyString(), anyListOf(String.class), anyListOf(String.class), eq(true)))
                .thenReturn(null);

        // 执行测试 - 应该抛出 ServiceException
        repayPlanService.getRepayPlan(req);
    }

    /**
     * 测试 loanDelegator 返回空列表
     */
    @Test(expected = ServiceException.class)
    public void testGetRepayPlan_EmptyOrdersList() {
        // 准备测试数据
        RepayPlanReq req = createMockRepayPlanReq();
        LendOrderExt lendOrderExt = createMockLendOrderExt();
        StageOrdersResp stageOrdersResp = new StageOrdersResp();
        stageOrdersResp.setOrdersInfoList(Collections.emptyList());

        // Mock 依赖服务
        Mockito.when(lendOrderExtWrapMapper.queryExtByOrderNo(anyString()))
                .thenReturn(lendOrderExt);
        Mockito.when(loanDelegator.getOrdersInfo(anyString(), anyListOf(String.class), anyListOf(String.class), eq(true)))
                .thenReturn(stageOrdersResp);

        // 执行测试 - 应该抛出 ServiceException
        repayPlanService.getRepayPlan(req);
    }

    /**
     * 测试 loanDelegator 返回多个订单（异常情况）
     */
    @Test(expected = ServiceException.class)
    public void testGetRepayPlan_MultipleOrders() {
        // 准备测试数据
        RepayPlanReq req = createMockRepayPlanReq();
        LendOrderExt lendOrderExt = createMockLendOrderExt();
        StageOrdersResp stageOrdersResp = new StageOrdersResp();

        List<OrdersInfo> ordersInfoList = new ArrayList<>();
        ordersInfoList.add(createMockOrdersInfo());
        ordersInfoList.add(createMockOrdersInfo()); // 添加第二个订单
        stageOrdersResp.setOrdersInfoList(ordersInfoList);

        // Mock 依赖服务
        Mockito.when(lendOrderExtWrapMapper.queryExtByOrderNo(anyString()))
                .thenReturn(lendOrderExt);
        Mockito.when(loanDelegator.getOrdersInfo(anyString(), anyListOf(String.class), anyListOf(String.class), eq(true)))
                .thenReturn(stageOrdersResp);

        // 执行测试 - 应该抛出 ServiceException
        repayPlanService.getRepayPlan(req);
    }

    /**
     * 测试已还清的还款计划
     */
    @Test
    public void testGetRepayPlan_WithPayOffStatus() {
        // 准备测试数据
        RepayPlanReq req = createMockRepayPlanReq();
        LendOrderExt lendOrderExt = createMockLendOrderExt();
        StageOrdersResp stageOrdersResp = createMockStageOrdersResp();

        // 设置订单为已还清状态
        OrdersInfo ordersInfo = stageOrdersResp.getOrdersInfoList().get(0);
        ordersInfo.setLendStatus("PAY_OFF");
        ordersInfo.setSettleDate(new Date(System.currentTimeMillis() - 86400000L * 10)); // 10天前结清

        // 设置所有期次为已还清
        for (OrdersInfo.PlanInfo plan : ordersInfo.getPlanInfoList()) {
            plan.setLendStatus(StagePlanStatus.PAY_OFF.name());
            plan.setRepaidAt(new Date(System.currentTimeMillis() - 86400000L * 10));
            plan.setDeductType(DeductTypeEnum.AUTO_DEDUCT.name());
            plan.setLeftAmount(0);
            plan.setLeftPrincipal(0);
            plan.setLeftFee(0);
            plan.setLeftWarrantyFee(0);
            plan.setLeftLateFee(0);
            plan.setLeftInterest(0);
            plan.setLeftPrepaymentFee(0);
            plan.setLeftAmcFee(0);
            plan.setPaidAmount(plan.getAmount());
            plan.setPaidPrincipal(plan.getPrincipal());
            plan.setPaidFee(plan.getFee());
            plan.setPaidWarrantyFee(plan.getWarrantyFee());
        }

        ordersInfo.setOrderLeftAmount(0);
        ordersInfo.setOrderLeftPrincipal(0);
        ordersInfo.setOrderLeftFee(0);
        ordersInfo.setOrderLeftWarrantyFee(0);

        // Mock 依赖服务
        Mockito.when(lendOrderExtWrapMapper.queryExtByOrderNo(anyString()))
                .thenReturn(lendOrderExt);
        Mockito.when(loanDelegator.getOrdersInfo(anyString(), anyListOf(String.class), anyListOf(String.class), eq(true)))
                .thenReturn(stageOrdersResp);

        // 执行测试
        OrderInfoResp result = repayPlanService.getRepayPlan(req);

        // 验证结果
        assertNotNull(result);
        assertEquals("PAY_OFF", result.getLendStatus());
        assertEquals(0, (int) result.getLeftAmount());
        assertEquals(0, (int) result.getLeftPrincipal());
        assertEquals(300000, (int) result.getPaidAmount());

        // 验证所有期次都是已还清
        for (OrderPlanResp plan : result.getPlans()) {
            assertEquals("PAY_OFF", plan.getLendStatus());
            assertEquals(0, (int) plan.getLeftAmount());
            assertNotNull(plan.getRepaidAt());
        }

        System.out.println("测试结果（已还清）: " + JSON.toJSONString(result));
    }

    /**
     * 测试逾期的还款计划
     */
    @Test
    public void testGetRepayPlan_WithOverdueStatus() {
        // 准备测试数据
        RepayPlanReq req = createMockRepayPlanReq();
        LendOrderExt lendOrderExt = createMockLendOrderExt();
        StageOrdersResp stageOrdersResp = createMockStageOrdersResp();

        // 设置订单为逾期状态
        OrdersInfo ordersInfo = stageOrdersResp.getOrdersInfoList().get(0);
        ordersInfo.setLendStatus("OVERDUE");
        ordersInfo.setExceedStatus("M1");
        ordersInfo.setExceedDay(10);

        // 设置第一期逾期
        OrdersInfo.PlanInfo plan1 = ordersInfo.getPlanInfoList().get(0);
        plan1.setLendStatus("OVERDUE");
        plan1.setExceedStatus("M1");
        plan1.setRepaymentDate(new Date(System.currentTimeMillis() - 86400000L * 10)); // 10天前应还
        plan1.setLateFee(500); // 滞纳金
        plan1.setLeftLateFee(500);

        // Mock 依赖服务
        Mockito.when(lendOrderExtWrapMapper.queryExtByOrderNo(anyString()))
                .thenReturn(lendOrderExt);
        Mockito.when(loanDelegator.getOrdersInfo(anyString(), anyListOf(String.class), anyListOf(String.class), eq(true)))
                .thenReturn(stageOrdersResp);

        // 执行测试
        OrderInfoResp result = repayPlanService.getRepayPlan(req);

        // 验证结果
        assertNotNull(result);
        assertEquals("OVERDUE", result.getLendStatus());
        assertEquals("M1", result.getExceedStatus());
        assertEquals(10, result.getExceedDay());

        // 验证第一期是逾期状态
        OrderPlanResp overduePlan = result.getPlans().get(0);
        assertEquals("OVERDUE", overduePlan.getLendStatus());
        assertEquals("M1", overduePlan.getExceedStatus());
        assertTrue(overduePlan.getOverDueDays() >= 10);
        assertEquals(500, (int) overduePlan.getLateFee());

        System.out.println("测试结果（逾期）: " + JSON.toJSONString(result));
    }

    /**
     * 测试使用 serial 和 channel 查询订单
     */
    @Test
    public void testGetRepayPlan_WithSerialAndChannel() {
        // 准备测试数据
        RepayPlanReq req = new RepayPlanReq();
        req.setSerial("SERIAL-001");
        req.setChannel("TEST_CHANNEL");

        LendOrderExt lendOrderExt = createMockLendOrderExt();
        StageOrdersResp stageOrdersResp = createMockStageOrdersResp();

        // Mock 依赖服务
        Mockito.when(lendOrderExtWrapMapper.queryExtBySerialAndChannel(anyString(), anyString()))
                .thenReturn(lendOrderExt);
        Mockito.when(loanDelegator.getOrdersInfo(anyString(), anyListOf(String.class), anyListOf(String.class), eq(true)))
                .thenReturn(stageOrdersResp);

        // 执行测试
        OrderInfoResp result = repayPlanService.getRepayPlan(req);

        // 验证结果
        assertNotNull(result);
        assertEquals("ORDER-001", result.getOrderNo());

        // 验证调用了正确的查询方法
        Mockito.verify(lendOrderExtWrapMapper).queryExtBySerialAndChannel("SERIAL-001", "TEST_CHANNEL");
        Mockito.verify(lendOrderExtWrapMapper, Mockito.never()).queryExtByOrderNo(anyString());

        System.out.println("测试结果（使用 serial 查询）: " + JSON.toJSONString(result));
    }

    /**
     * 测试部分还款的还款计划
     */
    @Test
    public void testGetRepayPlan_WithPartialPayment() {
        // 准备测试数据
        RepayPlanReq req = createMockRepayPlanReq();
        LendOrderExt lendOrderExt = createMockLendOrderExt();
        StageOrdersResp stageOrdersResp = createMockStageOrdersResp();

        // 设置第一期部分还款
        OrdersInfo ordersInfo = stageOrdersResp.getOrdersInfoList().get(0);
        OrdersInfo.PlanInfo plan1 = ordersInfo.getPlanInfoList().get(0);
        plan1.setLeftAmount(50000); // 已还一半
        plan1.setLeftPrincipal(50000);
        plan1.setLeftFee(834);
        plan1.setLeftWarrantyFee(833);
        plan1.setPaidAmount(53333);
        plan1.setPaidPrincipal(50000);
        plan1.setPaidFee(833);
        plan1.setPaidWarrantyFee(833);

        // Mock 依赖服务
        Mockito.when(lendOrderExtWrapMapper.queryExtByOrderNo(anyString()))
                .thenReturn(lendOrderExt);
        Mockito.when(loanDelegator.getOrdersInfo(anyString(), anyListOf(String.class), anyListOf(String.class), eq(true)))
                .thenReturn(stageOrdersResp);

        // 执行测试
        OrderInfoResp result = repayPlanService.getRepayPlan(req);

        // 验证结果
        assertNotNull(result);

        OrderPlanResp partialPlan = result.getPlans().get(0);
        assertEquals(50000, (int) partialPlan.getLeftAmount());
        assertEquals(50000, (int) partialPlan.getLeftPrincipal());
        assertEquals(53333, (int) partialPlan.getPaidAmount());

        System.out.println("测试结果（部分还款）: " + JSON.toJSONString(result));
    }

    /**
     * 辅助方法：创建 Mock 的 RepayPlanReq
     */
    private RepayPlanReq createMockRepayPlanReq() {
        RepayPlanReq req = new RepayPlanReq();
        req.setOrderNo("ORDER-001");
        req.setChannel("TEST_CHANNEL");
        return req;
    }

    /**
     * 辅助方法：创建 Mock 的 LendOrderExt
     */
    private LendOrderExt createMockLendOrderExt() {
        LendOrderExt lendOrderExt = new LendOrderExt();
        lendOrderExt.setOrderNo("ORDER-001");
        lendOrderExt.setUid("UID-001");
        lendOrderExt.setChannel("TEST_CHANNEL");
        lendOrderExt.setSerial("SERIAL-001");
        return lendOrderExt;
    }

    /**
     * 辅助方法：创建 Mock 的 StageOrdersResp
     */
    private StageOrdersResp createMockStageOrdersResp() {
        StageOrdersResp stageOrdersResp = new StageOrdersResp();
        List<OrdersInfo> ordersInfoList = new ArrayList<>();
        ordersInfoList.add(createMockOrdersInfo());
        stageOrdersResp.setOrdersInfoList(ordersInfoList);
        return stageOrdersResp;
    }

    /**
     * 辅助方法：创建 Mock 的 OrdersInfo
     */
    private OrdersInfo createMockOrdersInfo() {
        OrdersInfo ordersInfo = new OrdersInfo();
        ordersInfo.setUid("UID-001");
        ordersInfo.setOrderNo("ORDER-001");
        ordersInfo.setCusOrderNo("CUS-ORDER-001");
        ordersInfo.setAccountNo("ACCOUNT-001");
        ordersInfo.setBank("TEST_BANK");
        ordersInfo.setAssetId("ASSET-001");
        ordersInfo.setBusinessType("API_ASSET");
        ordersInfo.setStage(3);
        ordersInfo.setLendStatus("LENDING");
        ordersInfo.setExceedStatus("M0");
        ordersInfo.setExceedDay(0);
        ordersInfo.setFeeRate(BigDecimal.valueOf(0.02999167));
        ordersInfo.setAnnualFeeRate(BigDecimal.valueOf(35.99));
        ordersInfo.setInterestRate(BigDecimal.valueOf(0.0005));
        ordersInfo.setLateFeeRate(BigDecimal.valueOf(0.0005));
        ordersInfo.setLendCardId("CARD-001");
        ordersInfo.setCreatedAt(new Date());
        ordersInfo.setFirstInterestDate(new Date(System.currentTimeMillis() - 86400000L * 30));

        // 订单金额信息
        ordersInfo.setOrderAmount(300000);
        ordersInfo.setPrincipal(300000);
        ordersInfo.setOrderFee(5000);
        ordersInfo.setOrderWarrantyFee(4998);
        ordersInfo.setOrderInterest(0);
        ordersInfo.setOrderLateFee(0);
        ordersInfo.setOrderAmcFee(999);

        ordersInfo.setOrderLeftAmount(300000);
        ordersInfo.setOrderLeftPrincipal(300000);
        ordersInfo.setOrderLeftFee(5000);
        ordersInfo.setOrderLeftWarrantyFee(4998);
        ordersInfo.setOrderLeftInterest(0);
        ordersInfo.setOrderLeftLateFee(0);
        ordersInfo.setOrderLeftAmcFee(999);

        ordersInfo.setProductGroupCd("PRODUCT_GROUP_001");
        ordersInfo.setProductCd("PRODUCT_001");
        ordersInfo.setSoldTo("SOLD_TO_001");
        ordersInfo.setWhetherAmc("N");

        // 创建计划列表
        List<OrdersInfo.PlanInfo> planInfoList = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            OrdersInfo.PlanInfo planInfo = new OrdersInfo.PlanInfo();
            planInfo.setStagePlanNo("PLAN-00" + i);
            planInfo.setStageNo(i);
            planInfo.setAmount(103333);
            planInfo.setPrincipal(100000);
            planInfo.setFee(1667);
            planInfo.setWarrantyFee(1666);
            planInfo.setInterest(0);
            planInfo.setLateFee(0);
            planInfo.setPrepaymentFee(0);
            planInfo.setCompoundInterest(0);
            planInfo.setAmcFee(333);

            planInfo.setLeftAmount(103333);
            planInfo.setLeftPrincipal(100000);
            planInfo.setLeftFee(1667);
            planInfo.setLeftWarrantyFee(1666);
            planInfo.setLeftInterest(0);
            planInfo.setLeftLateFee(0);
            planInfo.setLeftPrepaymentFee(0);
            planInfo.setLeftAmcFee(333);

            planInfo.setPaidAmount(0);
            planInfo.setPaidPrincipal(0);
            planInfo.setPaidFee(0);
            planInfo.setPaidWarrantyFee(0);
            planInfo.setPaidInterest(0);
            planInfo.setPaidLateFee(0);
            planInfo.setPaidPrepaymentFee(0);
            planInfo.setPaidCompound(0);
            planInfo.setPaidAmcFee(0);

            planInfo.setRepaymentDate(new Date(System.currentTimeMillis() + 86400000L * 30 * i));
            planInfo.setLendStatus(StagePlanStatus.LENDING.name());
            planInfo.setExceedStatus("M0");
            planInfo.setDeductType(null);
            planInfo.setRepaidAt(null);

            planInfo.setCouponFeeDownAmount(0);
            planInfo.setCouponWarrantyFeeDownAmount(0);
            planInfo.setWorkOrderFeeDownAmount(0);
            planInfo.setWorkOrderWarrantyFeeDownAmount(0);
            planInfo.setWorkOrderInterestDownAmount(0);
            planInfo.setWorkOrderLateFeeDownAmount(0);

            planInfoList.add(planInfo);
        }
        ordersInfo.setPlanInfoList(planInfoList);

        return ordersInfo;
    }
}
