package cn.caijiajia.channelcore.service.common.repay.impl;

import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.integration.http.feign.repayengine.RepayengineFeignClient;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.bo.repay.RepayTrialReq;
import cn.caijiajia.channelcore.service.bo.repay.RepayTrialTotalResp;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.repayengine.common.resp.RepayTrialResp;
import com.alibaba.fastjson.JSON;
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
 * RepayTrialMultiServiceImpl 单元测试
 *
 * @author liuchenglong
 * @date 2025-10-27
 */
public class RepayTrialMultiServiceImplTest {

    @InjectMocks
    private RepayTrialMultiServiceImpl repayTrialMultiService;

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
     * 测试正常的多期还款试算
     */
    @Test
    public void testRepayTrial_NormalCase() {
        // 准备测试数据
        RepayTrialReq repayTrialReq = createMockRepayTrialReq(Arrays.asList(1, 2));
        OrderInfoResp orderInfoResp = createMockOrderInfoResp();
        RepayTrialResp repayTrialResp = createMockRepayTrialResp();

        // Mock 依赖服务
        Mockito.when(repayPlanService.getRepayPlan(any(RepayPlanReq.class)))
                .thenReturn(orderInfoResp);
        Mockito.when(repayFeignClient.repayTrial(any(cn.caijiajia.repayengine.common.req.RepayTrialReq.class)))
                .thenReturn(repayTrialResp);

        // 执行测试
        RepayTrialTotalResp result = repayTrialMultiService.repayTrial(repayTrialReq);

        // 验证结果
        assertNotNull(result);
        assertEquals(200000, (int) result.getTotalPrincipal()); // 100000 * 2
        assertEquals(3334, (int) result.getTotalFee()); // 1667 * 2
        assertEquals(3332, (int) result.getTotalWarrantyFee()); // 1666 * 2
        assertEquals(0, (int) result.getTotalLateFee());
        assertEquals(0, (int) result.getTotalInterest());
        assertEquals(0, (int) result.getTotalEarlySettleFee());
        assertEquals(666, (int) result.getTotalAmcFee()); // 333 * 2

        // 验证服务调用
        Mockito.verify(repayPlanService).getRepayPlan(any(RepayPlanReq.class));
        Mockito.verify(repayFeignClient).repayTrial(any(cn.caijiajia.repayengine.common.req.RepayTrialReq.class));

        System.out.println("测试结果: " + JSON.toJSONString(result));
    }

    /**
     * 测试空期数列表（应该抛出异常）
     */
    @Test(expected = ServiceException.class)
    public void testRepayTrial_EmptyStages() {
        // 准备测试数据 - 空期数列表
        RepayTrialReq repayTrialReq = createMockRepayTrialReq(Collections.emptyList());

        // 执行测试 - 应该抛出 ServiceException
        repayTrialMultiService.repayTrial(repayTrialReq);
    }

    /**
     * 测试单期还款试算
     */
    @Test
    public void testRepayTrial_SingleStage() {
        // 准备测试数据
        RepayTrialReq repayTrialReq = createMockRepayTrialReq(Collections.singletonList(1));
        OrderInfoResp orderInfoResp = createMockOrderInfoResp();
        RepayTrialResp repayTrialResp = createMockRepayTrialRespSingleStage();

        // Mock 依赖服务
        Mockito.when(repayPlanService.getRepayPlan(any(RepayPlanReq.class)))
                .thenReturn(orderInfoResp);
        Mockito.when(repayFeignClient.repayTrial(any(cn.caijiajia.repayengine.common.req.RepayTrialReq.class)))
                .thenReturn(repayTrialResp);

        // 执行测试
        RepayTrialTotalResp result = repayTrialMultiService.repayTrial(repayTrialReq);

        // 验证结果
        assertNotNull(result);
        assertEquals(100000, (int) result.getTotalPrincipal());
        assertEquals(1667, (int) result.getTotalFee());
        assertEquals(1666, (int) result.getTotalWarrantyFee());

        System.out.println("测试结果（单期）: " + JSON.toJSONString(result));
    }

    /**
     * 测试包含逾期费用的还款试算
     */
    @Test
    public void testRepayTrial_WithLateFee() {
        // 准备测试数据
        RepayTrialReq repayTrialReq = createMockRepayTrialReq(Arrays.asList(1, 2));
        OrderInfoResp orderInfoResp = createMockOrderInfoResp();
        RepayTrialResp repayTrialResp = createMockRepayTrialRespWithLateFee();

        // Mock 依赖服务
        Mockito.when(repayPlanService.getRepayPlan(any(RepayPlanReq.class)))
                .thenReturn(orderInfoResp);
        Mockito.when(repayFeignClient.repayTrial(any(cn.caijiajia.repayengine.common.req.RepayTrialReq.class)))
                .thenReturn(repayTrialResp);

        // 执行测试
        RepayTrialTotalResp result = repayTrialMultiService.repayTrial(repayTrialReq);

        // 验证结果
        assertNotNull(result);
        assertEquals(200000, (int) result.getTotalPrincipal());
        assertEquals(1000, (int) result.getTotalLateFee()); // 500 * 2

        System.out.println("测试结果（含逾期费）: " + JSON.toJSONString(result));
    }

    /**
     * 测试包含提前结清费用的还款试算
     */
    @Test
    public void testRepayTrial_WithEarlySettleFee() {
        // 准备测试数据
        RepayTrialReq repayTrialReq = createMockRepayTrialReq(Arrays.asList(1, 2, 3));
        OrderInfoResp orderInfoResp = createMockOrderInfoResp();
        RepayTrialResp repayTrialResp = createMockRepayTrialRespWithEarlySettleFee();

        // Mock 依赖服务
        Mockito.when(repayPlanService.getRepayPlan(any(RepayPlanReq.class)))
                .thenReturn(orderInfoResp);
        Mockito.when(repayFeignClient.repayTrial(any(cn.caijiajia.repayengine.common.req.RepayTrialReq.class)))
                .thenReturn(repayTrialResp);

        // 执行测试
        RepayTrialTotalResp result = repayTrialMultiService.repayTrial(repayTrialReq);

        // 验证结果
        assertNotNull(result);
        assertEquals(300000, (int) result.getTotalPrincipal());
        assertEquals(1500, (int) result.getTotalEarlySettleFee()); // 500 * 3

        System.out.println("测试结果（含提前结清费）: " + JSON.toJSONString(result));
    }

    /**
     * 测试 repayFeignClient 参数正确性
     */
    @Test
    public void testRepayTrial_VerifyRepayFeignClientParams() {
        // 准备测试数据
        RepayTrialReq repayTrialReq = createMockRepayTrialReq(Arrays.asList(1, 2));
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
        repayTrialMultiService.repayTrial(repayTrialReq);

        // 捕获传递给 repayFeignClient 的参数
        ArgumentCaptor<cn.caijiajia.repayengine.common.req.RepayTrialReq> captor =
                ArgumentCaptor.forClass(cn.caijiajia.repayengine.common.req.RepayTrialReq.class);
        Mockito.verify(repayFeignClient).repayTrial(captor.capture());

        // 验证参数正确性
        cn.caijiajia.repayengine.common.req.RepayTrialReq capturedReq = captor.getValue();
        assertEquals("UID-001", capturedReq.getUid());
        assertNotNull(capturedReq.getBizSerial());
        assertEquals(206666, (int) capturedReq.getRepayAmount()); // 103333 * 2
        assertNotNull(capturedReq.getStageRepayTrialList());
        assertEquals(2, capturedReq.getStageRepayTrialList().size());

        System.out.println("测试结果: repayFeignClient 参数正确");
    }

    /**
     * 测试 HttpReqContextLocal 数据存储
     */
    @Test
    public void testRepayTrial_VerifyHttpReqContextLocal() {
        // 准备测试数据
        RepayTrialReq repayTrialReq = createMockRepayTrialReq(Collections.singletonList(1));
        OrderInfoResp orderInfoResp = createMockOrderInfoResp();
        RepayTrialResp repayTrialResp = createMockRepayTrialRespSingleStage();

        // Mock 依赖服务
        Mockito.when(repayPlanService.getRepayPlan(any(RepayPlanReq.class)))
                .thenReturn(orderInfoResp);
        Mockito.when(repayFeignClient.repayTrial(any(cn.caijiajia.repayengine.common.req.RepayTrialReq.class)))
                .thenReturn(repayTrialResp);

        // 执行测试
        repayTrialMultiService.repayTrial(repayTrialReq);

        // 验证 HttpReqContextLocal 中存储了数据
        Object storedData = HttpReqContextLocal.get().getArguments().get("repayTrialData");
        assertNotNull(storedData);
        assertTrue(storedData instanceof RepayTrialResp);

        System.out.println("测试结果: HttpReqContextLocal 数据存储正确");
    }

    /**
     * 测试包含 null 值的费用计算
     */
    @Test
    public void testRepayTrial_WithNullFees() {
        // 准备测试数据
        RepayTrialReq repayTrialReq = createMockRepayTrialReq(Arrays.asList(1, 2));
        OrderInfoResp orderInfoResp = createMockOrderInfoResp();
        RepayTrialResp repayTrialResp = createMockRepayTrialRespWithNullFees();

        // Mock 依赖服务
        Mockito.when(repayPlanService.getRepayPlan(any(RepayPlanReq.class)))
                .thenReturn(orderInfoResp);
        Mockito.when(repayFeignClient.repayTrial(any(cn.caijiajia.repayengine.common.req.RepayTrialReq.class)))
                .thenReturn(repayTrialResp);

        // 执行测试
        RepayTrialTotalResp result = repayTrialMultiService.repayTrial(repayTrialReq);

        // 验证结果 - null 值应该被转换为 0
        assertNotNull(result);
        assertEquals(200000, (int) result.getTotalPrincipal());
        assertEquals(0, (int) result.getTotalFee()); // null 转换为 0
        assertEquals(0, (int) result.getTotalWarrantyFee()); // null 转换为 0

        System.out.println("测试结果（含null费用）: " + JSON.toJSONString(result));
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
     * 辅助方法：创建 Mock 的 OrderInfoResp
     */
    private OrderInfoResp createMockOrderInfoResp() {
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
        resp.setRepayAmount(206666);

        List<RepayTrialResp.StageRepayTrial> planList = new ArrayList<>();
        for (int i = 1; i <= 2; i++) {
            RepayTrialResp.StageRepayTrial trial = new RepayTrialResp.StageRepayTrial();
            trial.setStageNo(i);
            trial.setPrincipal(100000);
            trial.setFee(1667);
            trial.setWarrantyFee(1666);
            trial.setLateFee(0);
            trial.setInterest(0);
            trial.setEarlySettleFee(0);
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
        resp.setRepayAmount(103333);

        List<RepayTrialResp.StageRepayTrial> planList = new ArrayList<>();
        RepayTrialResp.StageRepayTrial trial = new RepayTrialResp.StageRepayTrial();
        trial.setStageNo(1);
        trial.setPrincipal(100000);
        trial.setFee(1667);
        trial.setWarrantyFee(1666);
        trial.setLateFee(0);
        trial.setInterest(0);
        trial.setEarlySettleFee(0);
        trial.setAmcFee(333);
        planList.add(trial);

        resp.setPlanRepayTrialList(planList);
        return resp;
    }

    /**
     * 辅助方法：创建包含逾期费用的 RepayTrialResp
     */
    private RepayTrialResp createMockRepayTrialRespWithLateFee() {
        RepayTrialResp resp = new RepayTrialResp();
        resp.setRepayAmount(207666);

        List<RepayTrialResp.StageRepayTrial> planList = new ArrayList<>();
        for (int i = 1; i <= 2; i++) {
            RepayTrialResp.StageRepayTrial trial = new RepayTrialResp.StageRepayTrial();
            trial.setStageNo(i);
            trial.setPrincipal(100000);
            trial.setFee(1667);
            trial.setWarrantyFee(1666);
            trial.setLateFee(500); // 逾期费
            trial.setInterest(0);
            trial.setEarlySettleFee(0);
            trial.setAmcFee(333);
            planList.add(trial);
        }
        resp.setPlanRepayTrialList(planList);
        return resp;
    }

    /**
     * 辅助方法：创建包含提前结清费用的 RepayTrialResp
     */
    private RepayTrialResp createMockRepayTrialRespWithEarlySettleFee() {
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
     * 辅助方法：创建包含 null 费用的 RepayTrialResp
     */
    private RepayTrialResp createMockRepayTrialRespWithNullFees() {
        RepayTrialResp resp = new RepayTrialResp();
        resp.setRepayAmount(200000);

        List<RepayTrialResp.StageRepayTrial> planList = new ArrayList<>();
        for (int i = 1; i <= 2; i++) {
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