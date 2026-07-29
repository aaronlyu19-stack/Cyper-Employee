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
 * RepayTrialSingleServiceImpl 单元测试
 *
 * @author liuchenglong
 * @date 2025-10-27
 */
public class RepayTrialSingleServiceImplTest {

    @InjectMocks
    private RepayTrialSingleServiceImpl repayTrialSingleService;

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
     * 测试正常的单期还款试算
     */
    @Test
    public void testRepayTrial_NormalCase() {
        // 准备测试数据
        RepayTrialReq repayTrialReq = createMockRepayTrialReq(Collections.singletonList(1));
        OrderInfoResp orderInfoResp = createMockOrderInfoResp();
        RepayTrialResp repayTrialResp = createMockRepayTrialResp();

        // Mock 依赖服务
        Mockito.when(repayPlanService.getRepayPlan(any(RepayPlanReq.class)))
                .thenReturn(orderInfoResp);
        Mockito.when(repayFeignClient.repayTrial(any(cn.caijiajia.repayengine.common.req.RepayTrialReq.class)))
                .thenReturn(repayTrialResp);

        // 执行测试
        RepayTrialTotalResp result = repayTrialSingleService.repayTrial(repayTrialReq);

        // 验证结果
        assertNotNull(result);
        assertEquals(100000, result.getTotalPrincipal());
        assertEquals(1667, result.getTotalFee());
        assertEquals(1666, result.getTotalWarrantyFee());
        assertEquals(0, result.getTotalLateFee());
        assertEquals(0, result.getTotalInterest());
        assertEquals(0, result.getTotalEarlySettleFee());
        assertEquals(333, result.getTotalAmcFee());

        // 验证服务调用
        Mockito.verify(repayPlanService).getRepayPlan(any(RepayPlanReq.class));
        Mockito.verify(repayFeignClient).repayTrial(any(cn.caijiajia.repayengine.common.req.RepayTrialReq.class));
    }

    /**
     * 测试期数列表大小不为1（应该抛出异常）
     */
    @Test
    public void testRepayTrial_StagesSizeNotOne() {
        // 准备测试数据 - 请求2期
        RepayTrialReq repayTrialReq = createMockRepayTrialReq(Arrays.asList(1, 2));

        // 执行测试 - 应该抛出 ServiceException
        try {
            repayTrialSingleService.repayTrial(repayTrialReq);
            fail("Expected ServiceException to be thrown");
        } catch (ServiceException e) {
            assertEquals(ChannelBusinessErrorEnum.ORDER_REPAY_ONLY_ONE.getCode(), e.getErrorCode());
        }
    }

    /**
     * 测试空期数列表（应该抛出异常）
     */
    @Test
    public void testRepayTrial_EmptyStages() {
        // 准备测试数据 - 空期数列表
        RepayTrialReq repayTrialReq = createMockRepayTrialReq(Collections.emptyList());

        // 执行测试 - 应该抛出 ServiceException
        try {
            repayTrialSingleService.repayTrial(repayTrialReq);
            fail("Expected ServiceException to be thrown");
        } catch (ServiceException e) {
            assertEquals(ChannelBusinessErrorEnum.ORDER_REPAY_ONLY_ONE.getCode(), e.getErrorCode());
        }
    }

    /**
     * 测试所有期次都已还清（应该抛出异常）
     */
    @Test
    public void testRepayTrial_AllStagesPayOff() {
        // 准备测试数据
        RepayTrialReq repayTrialReq = createMockRepayTrialReq(Collections.singletonList(1));
        OrderInfoResp orderInfoResp = createMockOrderInfoRespAllPayOff();

        // Mock 依赖服务
        Mockito.when(repayPlanService.getRepayPlan(any(RepayPlanReq.class)))
                .thenReturn(orderInfoResp);

        // 执行测试 - 应该抛出 ServiceException
        try {
            repayTrialSingleService.repayTrial(repayTrialReq);
            fail("Expected ServiceException to be thrown");
        } catch (ServiceException e) {
            assertEquals(ChannelBusinessErrorEnum.NO_CAN_REPAY_PLAN.getCode(), e.getErrorCode());
        }
    }

    /**
     * 测试请求期数不是第一个未还清期次（应该抛出异常）
     */
    @Test
    public void testRepayTrial_StageNotMatch() {
        // 准备测试数据 - 请求第2期，但第1期是第一个未还清期次
        RepayTrialReq repayTrialReq = createMockRepayTrialReq(Collections.singletonList(2));
        OrderInfoResp orderInfoResp = createMockOrderInfoResp();

        // Mock 依赖服务
        Mockito.when(repayPlanService.getRepayPlan(any(RepayPlanReq.class)))
                .thenReturn(orderInfoResp);

        // 执行测试 - 应该抛出 ServiceException
        try {
            repayTrialSingleService.repayTrial(repayTrialReq);
            fail("Expected ServiceException to be thrown");
        } catch (ServiceException e) {
            assertEquals(ChannelBusinessErrorEnum.SINGLE_REPAY_ORDER_ERROR.getCode(), e.getErrorCode());
        }
    }

    /**
     * 测试还款第2期（第1期已还清）
     */
    @Test
    public void testRepayTrial_SecondStage() {
        // 准备测试数据
        RepayTrialReq repayTrialReq = createMockRepayTrialReq(Collections.singletonList(2));
        OrderInfoResp orderInfoResp = createMockOrderInfoRespFirstStagePayOff();
        RepayTrialResp repayTrialResp = createMockRepayTrialRespSecondStage();

        // Mock 依赖服务
        Mockito.when(repayPlanService.getRepayPlan(any(RepayPlanReq.class)))
                .thenReturn(orderInfoResp);
        Mockito.when(repayFeignClient.repayTrial(any(cn.caijiajia.repayengine.common.req.RepayTrialReq.class)))
                .thenReturn(repayTrialResp);

        // 执行测试
        RepayTrialTotalResp result = repayTrialSingleService.repayTrial(repayTrialReq);

        // 验证结果
        assertNotNull(result);
        assertEquals(100000, result.getTotalPrincipal());
        assertEquals(1667, result.getTotalFee());
        assertEquals(2, result.getPlanRepayTrialList().get(0).getStageNo().intValue());
    }

    /**
     * 测试包含逾期费用的还款试算
     */
    @Test
    public void testRepayTrial_WithLateFee() {
        // 准备测试数据
        RepayTrialReq repayTrialReq = createMockRepayTrialReq(Collections.singletonList(1));
        OrderInfoResp orderInfoResp = createMockOrderInfoResp();
        RepayTrialResp repayTrialResp = createMockRepayTrialRespWithLateFee();

        // Mock 依赖服务
        Mockito.when(repayPlanService.getRepayPlan(any(RepayPlanReq.class)))
                .thenReturn(orderInfoResp);
        Mockito.when(repayFeignClient.repayTrial(any(cn.caijiajia.repayengine.common.req.RepayTrialReq.class)))
                .thenReturn(repayTrialResp);

        // 执行测试
        RepayTrialTotalResp result = repayTrialSingleService.repayTrial(repayTrialReq);

        // 验证结果
        assertNotNull(result);
        assertEquals(100000, result.getTotalPrincipal());
        assertEquals(500, result.getTotalLateFee());
    }

    /**
     * 测试 repayFeignClient 参数正确性
     */
    @Test
    public void testRepayTrial_VerifyRepayFeignClientParams() {
        // 准备测试数据
        RepayTrialReq repayTrialReq = createMockRepayTrialReq(Collections.singletonList(1));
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
        repayTrialSingleService.repayTrial(repayTrialReq);

        // 捕获传递给 repayFeignClient 的参数
        ArgumentCaptor<cn.caijiajia.repayengine.common.req.RepayTrialReq> captor =
                ArgumentCaptor.forClass(cn.caijiajia.repayengine.common.req.RepayTrialReq.class);
        Mockito.verify(repayFeignClient).repayTrial(captor.capture());

        // 验证参数正确性
        cn.caijiajia.repayengine.common.req.RepayTrialReq capturedReq = captor.getValue();
        assertEquals("UID-001", capturedReq.getUid());
        assertNotNull(capturedReq.getBizSerial());
        assertEquals(103333, capturedReq.getRepayAmount().intValue());
        assertNotNull(capturedReq.getStageRepayTrialList());
        assertEquals(1, capturedReq.getStageRepayTrialList().size());
        assertEquals("ORDER-001", capturedReq.getStageRepayTrialList().get(0).getStageOrderNo());
        assertEquals("PLAN-001", capturedReq.getStageRepayTrialList().get(0).getStagePlanNo());
        assertEquals(1, capturedReq.getStageRepayTrialList().get(0).getStageNo().intValue());
    }

    /**
     * 测试 HttpReqContextLocal 数据存储
     */
    @Test
    public void testRepayTrial_VerifyHttpReqContextLocal() {
        // 准备测试数据
        RepayTrialReq repayTrialReq = createMockRepayTrialReq(Collections.singletonList(1));
        OrderInfoResp orderInfoResp = createMockOrderInfoResp();
        RepayTrialResp repayTrialResp = createMockRepayTrialResp();

        // Mock 依赖服务
        Mockito.when(repayPlanService.getRepayPlan(any(RepayPlanReq.class)))
                .thenReturn(orderInfoResp);
        Mockito.when(repayFeignClient.repayTrial(any(cn.caijiajia.repayengine.common.req.RepayTrialReq.class)))
                .thenReturn(repayTrialResp);

        // 执行测试
        repayTrialSingleService.repayTrial(repayTrialReq);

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
        RepayTrialReq repayTrialReq = createMockRepayTrialReq(Collections.singletonList(1));
        OrderInfoResp orderInfoResp = createMockOrderInfoResp();
        RepayTrialResp repayTrialResp = createMockRepayTrialRespWithNullFees();

        // Mock 依赖服务
        Mockito.when(repayPlanService.getRepayPlan(any(RepayPlanReq.class)))
                .thenReturn(orderInfoResp);
        Mockito.when(repayFeignClient.repayTrial(any(cn.caijiajia.repayengine.common.req.RepayTrialReq.class)))
                .thenReturn(repayTrialResp);

        // 执行测试
        RepayTrialTotalResp result = repayTrialSingleService.repayTrial(repayTrialReq);

        // 验证结果 - null 值应该被转换为 0
        assertNotNull(result);
        assertEquals(100000, result.getTotalPrincipal());
        assertEquals(0, result.getTotalFee()); // null 转换为 0
        assertEquals(0, result.getTotalWarrantyFee()); // null 转换为 0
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
     * 辅助方法：创建 Mock 的 OrderInfoResp（第1期未还清）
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
            plan.setLendStatus("LENDING");
            plans.add(plan);
        }
        orderInfoResp.setPlans(plans);
        return orderInfoResp;
    }

    /**
     * 辅助方法：创建 Mock 的 OrderInfoResp（第1期已还清，第2期未还清）
     */
    private OrderInfoResp createMockOrderInfoRespFirstStagePayOff() {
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
            plans.add(plan);
        }
        orderInfoResp.setPlans(plans);
        return orderInfoResp;
    }

    /**
     * 辅助方法：创建 Mock 的 OrderInfoResp（全部已还清）
     */
    private OrderInfoResp createMockOrderInfoRespAllPayOff() {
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
            plan.setLeftAmount(0);
            plan.setLeftPrincipal(0);
            plan.setLeftFee(0);
            plan.setLeftWarrantyFee(0);
            plan.setLateFee(0);
            plan.setInterest(0);
            plan.setAmcFee(333);
            plan.setLendStatus("PAY_OFF");
            plans.add(plan);
        }
        orderInfoResp.setPlans(plans);
        return orderInfoResp;
    }

    /**
     * 辅助方法：创建 Mock 的 RepayTrialResp
     */
    private RepayTrialResp createMockRepayTrialResp() {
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
     * 辅助方法：创建 Mock 的 RepayTrialResp（第2期）
     */
    private RepayTrialResp createMockRepayTrialRespSecondStage() {
        RepayTrialResp resp = new RepayTrialResp();
        resp.setRepayAmount(103333);

        List<RepayTrialResp.StageRepayTrial> planList = new ArrayList<>();
        RepayTrialResp.StageRepayTrial trial = new RepayTrialResp.StageRepayTrial();
        trial.setStageNo(2);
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
        resp.setRepayAmount(103833);

        List<RepayTrialResp.StageRepayTrial> planList = new ArrayList<>();
        RepayTrialResp.StageRepayTrial trial = new RepayTrialResp.StageRepayTrial();
        trial.setStageNo(1);
        trial.setPrincipal(100000);
        trial.setFee(1667);
        trial.setWarrantyFee(1666);
        trial.setLateFee(500); // 逾期费
        trial.setInterest(0);
        trial.setEarlySettleFee(0);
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
        resp.setRepayAmount(100000);

        List<RepayTrialResp.StageRepayTrial> planList = new ArrayList<>();
        RepayTrialResp.StageRepayTrial trial = new RepayTrialResp.StageRepayTrial();
        trial.setStageNo(1);
        trial.setPrincipal(100000);
        trial.setFee(null); // null 值
        trial.setWarrantyFee(null); // null 值
        trial.setLateFee(null);
        trial.setInterest(null);
        trial.setEarlySettleFee(null);
        trial.setAmcFee(null);
        planList.add(trial);

        resp.setPlanRepayTrialList(planList);
        return resp;
    }
}