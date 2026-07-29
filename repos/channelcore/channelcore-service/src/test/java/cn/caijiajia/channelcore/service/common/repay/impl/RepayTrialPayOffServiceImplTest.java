package cn.caijiajia.channelcore.service.common.repay.impl;

import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.integration.http.feign.repayengine.RepayengineFeignClient;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.bo.repay.RepayTrialReq;
import cn.caijiajia.channelcore.service.bo.repay.RepayTrialTotalResp;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.repayengine.common.resp.RepayTrialResp;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Matchers.any;

/**
 * RepayTrialPayOffServiceImpl 单元测试
 *
 * @author liuchenglong
 * @date 2025-10-27
 */
public class RepayTrialPayOffServiceImplTest {

    @InjectMocks
    private RepayTrialPayOffServiceImpl repayTrialPayOffService;

    @Mock
    private IRepayPlanService repayPlanService;

    @Mock
    private RepayengineFeignClient repayFeignClient;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        // 初始化 HttpReqContextLocal
        HttpReqContextLocal.creation();
    }

    /**
     * 测试正常的提前还款试算（还款剩余2期）
     */
    @Test
    public void testRepayTrial_NormalCase() {
        // 准备测试数据
        RepayTrialReq repayTrialReq = createMockRepayTrialReq(Arrays.asList(2, 3));
        OrderInfoResp orderInfoResp = createMockOrderInfoResp();
        RepayTrialResp repayTrialResp = createMockRepayTrialResp();

        // Mock 依赖服务
        Mockito.when(repayPlanService.getRepayPlan(any(RepayPlanReq.class)))
                .thenReturn(orderInfoResp);
        Mockito.when(repayFeignClient.repayTrial(any(cn.caijiajia.repayengine.common.req.RepayTrialReq.class)))
                .thenReturn(repayTrialResp);

        // 执行测试
        RepayTrialTotalResp result = repayTrialPayOffService.repayTrial(repayTrialReq);

        // 验证结果
        assertNotNull(result);
        assertEquals(200000, result.getTotalPrincipal()); // 100000 * 2
        assertEquals(3334, result.getTotalFee()); // 1667 * 2
        assertEquals(3332, result.getTotalWarrantyFee()); // 1666 * 2
        assertEquals(0, result.getTotalLateFee());
        assertEquals(0, result.getTotalInterest());
        assertEquals(1000, result.getTotalEarlySettleFee()); // 500 * 2
        assertEquals(666, result.getTotalAmcFee()); // 333 * 2

        // 验证服务调用
        Mockito.verify(repayPlanService).getRepayPlan(any(RepayPlanReq.class));
        Mockito.verify(repayFeignClient).repayTrial(any(cn.caijiajia.repayengine.common.req.RepayTrialReq.class));

    }

    /**
     * 测试空期数列表（应该抛出异常）
     */
    @Test(expected = ServiceException.class)
    public void testRepayTrial_EmptyStages() {
        // 准备测试数据 - 空期数列表
        RepayTrialReq repayTrialReq = createMockRepayTrialReq(Collections.emptyList());

        // 执行测试 - 应该抛出 ServiceException
        repayTrialPayOffService.repayTrial(repayTrialReq);
    }

    /**
     * 测试存在逾期期次（应该抛出异常）
     */
    @Test
    public void testRepayTrial_WithOverduePlan() {
        // 准备测试数据
        RepayTrialReq repayTrialReq = createMockRepayTrialReq(Arrays.asList(2, 3));
        OrderInfoResp orderInfoResp = createMockOrderInfoResp();

        // 设置第2期为逾期状态（exceedStatus != M0）
        orderInfoResp.getPlans().get(1).setExceedStatus("M1");

        // Mock 依赖服务
        Mockito.when(repayPlanService.getRepayPlan(any(RepayPlanReq.class)))
                .thenReturn(orderInfoResp);

        // 执行测试 - 应该抛出 ServiceException
        try {
            repayTrialPayOffService.repayTrial(repayTrialReq);
            fail("Expected ServiceException to be thrown");
        } catch (ServiceException e) {
            assertEquals(ChannelBusinessErrorEnum.OVERDURE_REPAY_OFF_ERROR.getCode(), e.getErrorCode());
        }
    }

    /**
     * 测试期数不连续（应该抛出异常）
     */
    @Test
    public void testRepayTrial_StagesNotSequential() {
        // 准备测试数据 - 请求期数为 [1, 3]（跳过了第2期）
        RepayTrialReq repayTrialReq = createMockRepayTrialReq(Arrays.asList(1, 3));
        OrderInfoResp orderInfoResp = createMockOrderInfoResp();

        // Mock 依赖服务
        Mockito.when(repayPlanService.getRepayPlan(any(RepayPlanReq.class)))
                .thenReturn(orderInfoResp);

        // 执行测试 - 应该抛出 ServiceException（期数不匹配）
        try {
            repayTrialPayOffService.repayTrial(repayTrialReq);
            fail("Expected ServiceException to be thrown");
        } catch (ServiceException e) {
            assertEquals(ChannelBusinessErrorEnum.REPAY_LIST_ERROR.getCode(), e.getErrorCode());
        }
    }

    /**
     * 测试请求期数超过未还清期数（应该抛出异常）
     */
    @Test
    public void testRepayTrial_RequestMoreStagesThanAvailable() {
        // 准备测试数据 - 请求3期，但只有2期未还清
        RepayTrialReq repayTrialReq = createMockRepayTrialReq(Arrays.asList(2, 3, 4));
        OrderInfoResp orderInfoResp = createMockOrderInfoResp();

        // Mock 依赖服务
        Mockito.when(repayPlanService.getRepayPlan(any(RepayPlanReq.class)))
                .thenReturn(orderInfoResp);

        // 执行测试 - 应该抛出 ServiceException（期数不匹配）
        try {
            repayTrialPayOffService.repayTrial(repayTrialReq);
            fail("Expected ServiceException to be thrown");
        } catch (ServiceException e) {
            assertEquals(ChannelBusinessErrorEnum.REPAY_LIST_ERROR.getCode(), e.getErrorCode());
        }
    }

    /**
     * 测试全部提前还款（所有未还清期次）
     */
    @Test
    public void testRepayTrial_PayOffAllStages() {
        // 准备测试数据 - 3期全部提前还款
        RepayTrialReq repayTrialReq = createMockRepayTrialReq(Arrays.asList(1, 2, 3));
        OrderInfoResp orderInfoResp = createMockOrderInfoRespAllUnpaid();
        RepayTrialResp repayTrialResp = createMockRepayTrialRespThreeStages();

        // Mock 依赖服务
        Mockito.when(repayPlanService.getRepayPlan(any(RepayPlanReq.class)))
                .thenReturn(orderInfoResp);
        Mockito.when(repayFeignClient.repayTrial(any(cn.caijiajia.repayengine.common.req.RepayTrialReq.class)))
                .thenReturn(repayTrialResp);

        // 执行测试
        RepayTrialTotalResp result = repayTrialPayOffService.repayTrial(repayTrialReq);

        // 验证结果
        assertNotNull(result);
        assertEquals(300000, result.getTotalPrincipal()); // 100000 * 3
        assertEquals(5001, result.getTotalFee()); // 1667 * 3
        assertEquals(1500, result.getTotalEarlySettleFee()); // 500 * 3
    }

    /**
     * 测试单期提前还款
     */
    @Test
    public void testRepayTrial_SingleStagePayOff() {
        // 准备测试数据 - 只还第2期（第一个未还清期次）
        RepayTrialReq repayTrialReq = createMockRepayTrialReq(Collections.singletonList(2));
        OrderInfoResp orderInfoResp = createMockOrderInfoResp();
        RepayTrialResp repayTrialResp = createMockRepayTrialRespSingleStage();

        // Mock 依赖服务
        Mockito.when(repayPlanService.getRepayPlan(any(RepayPlanReq.class)))
                .thenReturn(orderInfoResp);
        Mockito.when(repayFeignClient.repayTrial(any(cn.caijiajia.repayengine.common.req.RepayTrialReq.class)))
                .thenReturn(repayTrialResp);

        // 执行测试
        RepayTrialTotalResp result = repayTrialPayOffService.repayTrial(repayTrialReq);

        // 验证结果
        assertNotNull(result);
        assertEquals(100000, result.getTotalPrincipal());
        assertEquals(1667, result.getTotalFee());
        assertEquals(500, result.getTotalEarlySettleFee());
    }

    /**
     * 测试 repayFeignClient 参数正确性
     */
    @Test
    public void testRepayTrial_VerifyRepayFeignClientParams() {
        // 准备测试数据
        RepayTrialReq repayTrialReq = createMockRepayTrialReq(Arrays.asList(2, 3));
        repayTrialReq.setThirdOrderNo("THIRD-ORDER-001");
        repayTrialReq.setChannel("TEST_CHANNEL");

        OrderInfoResp orderInfoResp = createMockOrderInfoResp();
        orderInfoResp.setUid("UID-001");
        orderInfoResp.setOrderNo("ORDER-001");

        RepayTrialResp repayTrialResp = createMockRepayTrialResp();

        // Mock 依赖服务
        Mockito.when(repayPlanService.getRepayPlan(any(RepayPlanReq.class)))
                .thenReturn(orderInfoResp);
        Mockito.when(repayFeignClient.repayTrial(any(cn.caijiajia.repayengine.common.req.RepayTrialReq.class)))
                .thenReturn(repayTrialResp);

        // 执行测试
        repayTrialPayOffService.repayTrial(repayTrialReq);

        // 捕获传递给 repayFeignClient 的参数
        ArgumentCaptor<cn.caijiajia.repayengine.common.req.RepayTrialReq> captor =
                ArgumentCaptor.forClass(cn.caijiajia.repayengine.common.req.RepayTrialReq.class);
        Mockito.verify(repayFeignClient).repayTrial(captor.capture());

        // 验证参数正确性
        cn.caijiajia.repayengine.common.req.RepayTrialReq capturedReq = captor.getValue();
        assertEquals("UID-001", capturedReq.getUid());
        assertNotNull(capturedReq.getBizSerial());
        assertEquals(206666, capturedReq.getRepayAmount().intValue()); // 103333 * 2
        assertNotNull(capturedReq.getStageRepayTrialList());
        assertEquals(2, capturedReq.getStageRepayTrialList().size());
    }

    /**
     * 测试 HttpReqContextLocal 数据存储
     */
    @Test
    public void testRepayTrial_VerifyHttpReqContextLocal() {
        // 准备测试数据
        RepayTrialReq repayTrialReq = createMockRepayTrialReq(Collections.singletonList(2));
        OrderInfoResp orderInfoResp = createMockOrderInfoResp();
        RepayTrialResp repayTrialResp = createMockRepayTrialRespSingleStage();

        // Mock 依赖服务
        Mockito.when(repayPlanService.getRepayPlan(any(RepayPlanReq.class)))
                .thenReturn(orderInfoResp);
        Mockito.when(repayFeignClient.repayTrial(any(cn.caijiajia.repayengine.common.req.RepayTrialReq.class)))
                .thenReturn(repayTrialResp);

        // 执行测试
        repayTrialPayOffService.repayTrial(repayTrialReq);

        // 验证 HttpReqContextLocal 中存储了数据
        Object storedData = HttpReqContextLocal.get().getArguments().get("repayTrialData");
        assertNotNull(storedData);
        assertTrue(storedData instanceof RepayTrialResp);
    }

    /**
     * 测试包含 null 值的费用计算
     */
    @Test
    public void testRepayTrial_WithNullFees() {
        // 准备测试数据
        RepayTrialReq repayTrialReq = createMockRepayTrialReq(Arrays.asList(2, 3));
        OrderInfoResp orderInfoResp = createMockOrderInfoResp();
        RepayTrialResp repayTrialResp = createMockRepayTrialRespWithNullFees();

        // Mock 依赖服务
        Mockito.when(repayPlanService.getRepayPlan(any(RepayPlanReq.class)))
                .thenReturn(orderInfoResp);
        Mockito.when(repayFeignClient.repayTrial(any(cn.caijiajia.repayengine.common.req.RepayTrialReq.class)))
                .thenReturn(repayTrialResp);

        // 执行测试
        RepayTrialTotalResp result = repayTrialPayOffService.repayTrial(repayTrialReq);

        // 验证结果 - null 值应该被转换为 0
        assertNotNull(result);
        assertEquals(200000, result.getTotalPrincipal());
        assertEquals(0, result.getTotalFee()); // null 转换为 0
        assertEquals(0, result.getTotalWarrantyFee()); // null 转换为 0
    }

    /**
     * 测试期数顺序不同（请求 [3, 2] 应该正确排序）
     */
    @Test
    public void testRepayTrial_UnorderedStages() {
        // 准备测试数据 - 请求期数顺序为 [3, 2]
        RepayTrialReq repayTrialReq = createMockRepayTrialReq(Arrays.asList(3, 2));
        OrderInfoResp orderInfoResp = createMockOrderInfoResp();
        RepayTrialResp repayTrialResp = createMockRepayTrialResp();

        // Mock 依赖服务
        Mockito.when(repayPlanService.getRepayPlan(any(RepayPlanReq.class)))
                .thenReturn(orderInfoResp);
        Mockito.when(repayFeignClient.repayTrial(any(cn.caijiajia.repayengine.common.req.RepayTrialReq.class)))
                .thenReturn(repayTrialResp);

        // 执行测试 - 应该能够正确处理（内部会排序）
        RepayTrialTotalResp result = repayTrialPayOffService.repayTrial(repayTrialReq);

        // 验证结果
        assertNotNull(result);
        assertEquals(200000, result.getTotalPrincipal());
    }

    /**
     * 辅助方法：创建 Mock 的 RepayTrialReq
     */
    private RepayTrialReq createMockRepayTrialReq(List<Integer> stages) {
        RepayTrialReq req = new RepayTrialReq();
        req.setThirdOrderNo("THIRD-ORDER-001");
        req.setChannel("TEST_CHANNEL");
        req.setStages(stages);
        return req;
    }

    /**
     * 辅助方法：创建 Mock 的 OrderInfoResp（第1期已还清，2-3期未还）
     */
    private OrderInfoResp createMockOrderInfoResp() {
        OrderInfoResp orderInfoResp = new OrderInfoResp();
        orderInfoResp.setUid("UID-001");
        orderInfoResp.setOrderNo("ORDER-001");
        orderInfoResp.setTotalStage(3);

        List<OrderPlanResp> plans = new ArrayList<>();

        // 第1期 - 已还清
        OrderPlanResp plan1 = new OrderPlanResp();
        plan1.setStageNo(1);
        plan1.setStagePlanNo("PLAN-001");
        plan1.setAmount(103333);
        plan1.setPrincipal(100000);
        plan1.setFee(1667);
        plan1.setWarrantyFee(1666);
        plan1.setLeftAmount(0);
        plan1.setLeftPrincipal(0);
        plan1.setLeftFee(0);
        plan1.setLeftWarrantyFee(0);
        plan1.setLateFee(0);
        plan1.setInterest(0);
        plan1.setAmcFee(333);
        plan1.setLendStatus("PAY_OFF");
        plan1.setExceedStatus("M0");
        plans.add(plan1);

        // 第2-3期 - 未还清
        for (int i = 2; i <= 3; i++) {
            OrderPlanResp plan = new OrderPlanResp();
            plan.setStageNo(i);
            plan.setStagePlanNo("PLAN-00" + i);
            plan.setAmount(103333);
            plan.setPrincipal(100000);
            plan.setFee(1667);
            plan.setWarrantyFee(1666);
            plan.setLeftAmount(103333);
            plan.setLeftPrincipal(100000);
            plan.setLeftFee(1667);
            plan.setLeftWarrantyFee(1666);
            plan.setLateFee(0);
            plan.setInterest(0);
            plan.setAmcFee(333);
            plan.setLendStatus("LENDING");
            plan.setExceedStatus("M0");
            plans.add(plan);
        }
        orderInfoResp.setPlans(plans);
        return orderInfoResp;
    }

    /**
     * 辅助方法：创建 Mock 的 OrderInfoResp（全部未还清）
     */
    private OrderInfoResp createMockOrderInfoRespAllUnpaid() {
        OrderInfoResp orderInfoResp = new OrderInfoResp();
        orderInfoResp.setUid("UID-001");
        orderInfoResp.setOrderNo("ORDER-001");
        orderInfoResp.setTotalStage(3);

        List<OrderPlanResp> plans = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            OrderPlanResp plan = new OrderPlanResp();
            plan.setStageNo(i);
            plan.setStagePlanNo("PLAN-00" + i);
            plan.setAmount(103333);
            plan.setPrincipal(100000);
            plan.setFee(1667);
            plan.setWarrantyFee(1666);
            plan.setLeftAmount(103333);
            plan.setLeftPrincipal(100000);
            plan.setLeftFee(1667);
            plan.setLeftWarrantyFee(1666);
            plan.setLateFee(0);
            plan.setInterest(0);
            plan.setAmcFee(333);
            plan.setLendStatus("LENDING");
            plan.setExceedStatus("M0");
            plans.add(plan);
        }
        orderInfoResp.setPlans(plans);
        return orderInfoResp;
    }

    /**
     * 辅助方法：创建 Mock 的 RepayTrialResp（两期）
     */
    private RepayTrialResp createMockRepayTrialResp() {
        RepayTrialResp resp = new RepayTrialResp();
        resp.setRepayAmount(207666);

        List<RepayTrialResp.StageRepayTrial> planList = new ArrayList<>();
        for (int i = 2; i <= 3; i++) {
            RepayTrialResp.StageRepayTrial trial = new RepayTrialResp.StageRepayTrial();
            trial.setStageNo(i);
            trial.setPrincipal(100000);
            trial.setFee(1667);
            trial.setWarrantyFee(1666);
            trial.setLateFee(0);
            trial.setInterest(0);
            trial.setEarlySettleFee(500); // 提前结清费
            trial.setAmcFee(333);
            planList.add(trial);
        }
        resp.setPlanRepayTrialList(planList);
        return resp;
    }

    /**
     * 辅助方法：创建 Mock 的 RepayTrialResp（三期）
     */
    private RepayTrialResp createMockRepayTrialRespThreeStages() {
        RepayTrialResp resp = new RepayTrialResp();
        resp.setRepayAmount(311499);

        List<RepayTrialResp.StageRepayTrial> planList = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            RepayTrialResp.StageRepayTrial trial = new RepayTrialResp.StageRepayTrial();
            trial.setStageNo(i);
            trial.setPrincipal(100000);
            trial.setFee(1667);
            trial.setWarrantyFee(1666);
            trial.setLateFee(0);
            trial.setInterest(0);
            trial.setEarlySettleFee(500); // 提前结清费
            trial.setAmcFee(333);
            planList.add(trial);
        }
        resp.setPlanRepayTrialList(planList);
        return resp;
    }

    /**
     * 辅助方法：创建 Mock 的 RepayTrialResp（单期）
     */
    private RepayTrialResp createMockRepayTrialRespSingleStage() {
        RepayTrialResp resp = new RepayTrialResp();
        resp.setRepayAmount(103833);

        List<RepayTrialResp.StageRepayTrial> planList = new ArrayList<>();
        RepayTrialResp.StageRepayTrial trial = new RepayTrialResp.StageRepayTrial();
        trial.setStageNo(2);
        trial.setPrincipal(100000);
        trial.setFee(1667);
        trial.setWarrantyFee(1666);
        trial.setLateFee(0);
        trial.setInterest(0);
        trial.setEarlySettleFee(500);
        trial.setAmcFee(333);
        planList.add(trial);

        resp.setPlanRepayTrialList(planList);
        return resp;
    }

    /**
     * 辅助方法：创建包含 null 费用的 RepayTrialResp
     */
    private RepayTrialResp createMockRepayTrialRespWithNullFees() {
        RepayTrialResp resp = new RepayTrialResp();
        resp.setRepayAmount(200000);

        List<RepayTrialResp.StageRepayTrial> planList = new ArrayList<>();
        for (int i = 2; i <= 3; i++) {
            RepayTrialResp.StageRepayTrial trial = new RepayTrialResp.StageRepayTrial();
            trial.setStageNo(i);
            trial.setPrincipal(100000);
            trial.setFee(null); // null 值
            trial.setWarrantyFee(null); // null 值
            trial.setLateFee(null);
            trial.setInterest(null);
            trial.setEarlySettleFee(null);
            trial.setAmcFee(null);
            planList.add(trial);
        }
        resp.setPlanRepayTrialList(planList);
        return resp;
    }
}