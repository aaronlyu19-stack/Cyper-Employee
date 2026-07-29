package cn.caijiajia.accountingoperation.repository;

import cn.caijiajia.accountingoperation.bo.RefundPaymentBo;
import cn.caijiajia.accountingoperation.constant.PayTradeHandleStatus;
import cn.caijiajia.accountingoperation.domain.RefundPayment;
import cn.caijiajia.accountingoperation.mapper.RefundPaymentMapper;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.req.RefundIncomeReq;
import com.google.common.collect.Lists;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

import java.util.Date;
import java.util.List;
import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class RefundRepositoryTest{

    @Mock
    private RefundPaymentMapper refundPaymentMapper;

    @InjectMocks
    private RefundRepository refundRepository;

    /**
     * 测试场景：查询结果为空时返回空列表
     */
    @Test
    public void testQueryRefundPaymentByStatusAndUpdateAt_EmptyResult() {
        // 准备测试数据
        List<PayTradeHandleStatus> statuses = Lists.newArrayList(PayTradeHandleStatus.SUCCESS);
        Date updateAt = new Date();

        // 模拟mapper返回空列表
        when(refundPaymentMapper.selectByExampleWithBLOBs(any())).thenReturn(Lists.newArrayList());

        // 执行测试方法
        List<RefundPaymentBo> result = refundRepository.queryRefundPaymentByStatusAndUpdateAt(statuses, updateAt);

        // 验证结果
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    /**
     * 测试场景：查询结果不为空时正确转换为Bo对象
     */
    @Test
    public void testQueryRefundPaymentByStatusAndUpdateAt_WithData() {
        // 准备测试数据
        List<PayTradeHandleStatus> statuses = Lists.newArrayList(PayTradeHandleStatus.SUCCESS);
        Date updateAt = new Date();
        RefundPayment mockPayment = new RefundPayment();
        mockPayment.setId(1L);
        mockPayment.setRefundNo("REFUND001");
        mockPayment.setStatus(PayTradeHandleStatus.SUCCESS.name());
        mockPayment.setOrderNo("ORDER123");

        // 模拟mapper返回数据
        when(refundPaymentMapper.selectByExampleWithBLOBs(any())).thenReturn(Lists.newArrayList(mockPayment));

        // 执行测试方法
        List<RefundPaymentBo> result = refundRepository.queryRefundPaymentByStatusAndUpdateAt(statuses, updateAt);

        // 验证结果
        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        assertEquals("REFUND001", result.get(0).getRefundNo());
        assertEquals("ORDER123", result.get(0).getOrderNo());
    }

    /**
     * 测试场景：状态列表为空时的处理
     */
    @Test
    public void testQueryRefundPaymentByStatusAndUpdateAt_EmptyStatusList() {
        // 准备测试数据
        List<PayTradeHandleStatus> statuses = Lists.newArrayList();
        Date updateAt = new Date();

        // 执行测试方法（应抛出IllegalArgumentException）
        try {
            refundRepository.queryRefundPaymentByStatusAndUpdateAt(statuses, updateAt);
        } catch (IllegalArgumentException e) {
            // 预期异常
            assertTrue(e.getMessage().contains("状态列表不能为空"));
        }
    }

    /**
     * 测试场景：日期为空时的处理
     */
    @Test
    public void testQueryRefundPaymentByStatusAndUpdateAt_NullDate() {
        // 准备测试数据
        List<PayTradeHandleStatus> statuses = Lists.newArrayList(PayTradeHandleStatus.SUCCESS);

        // 执行测试方法（应抛出IllegalArgumentException）
        try {
            refundRepository.queryRefundPaymentByStatusAndUpdateAt(statuses, new Date());
        } catch (IllegalArgumentException e) {
            // 预期异常
            assertTrue(e.getMessage().contains("更新日期不能为空"));
        }
    }

    /**
     * 测试场景：rebateTerms - 退款金额等于单期可退金额
     */
    @Test
    public void testRebateTerms_AmountEqualsLeftRebateAmt() {
        // 准备测试数据
        RefundPayment payment = new RefundPayment();
        payment.setAmount(1000);

        OrdersInfo.PlanInfo planInfo = new OrdersInfo.PlanInfo();
        planInfo.setStagePlanNo("PLAN001");
        planInfo.setStageNo(1);
        planInfo.setLeftRebateAmt(1000);

        List<OrdersInfo.PlanInfo> planInfoList = Lists.newArrayList(planInfo);

        // 执行测试方法
        List<RefundIncomeReq.RebateTerm> result = refundRepository.rebateTerms(planInfoList, payment);

        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("PLAN001", result.get(0).getTermId());
        assertEquals(Integer.valueOf(1000), result.get(0).getRebateAmt());
    }

    /**
     * 测试场景：rebateTerms - 退款金额小于单期可退金额
     */
    @Test
    public void testRebateTerms_AmountLessThanLeftRebateAmt() {
        // 准备测试数据
        RefundPayment payment = new RefundPayment();
        payment.setAmount(500);

        OrdersInfo.PlanInfo planInfo = new OrdersInfo.PlanInfo();
        planInfo.setStagePlanNo("PLAN001");
        planInfo.setStageNo(1);
        planInfo.setLeftRebateAmt(1000);

        List<OrdersInfo.PlanInfo> planInfoList = Lists.newArrayList(planInfo);

        // 执行测试方法
        List<RefundIncomeReq.RebateTerm> result = refundRepository.rebateTerms(planInfoList, payment);

        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("PLAN001", result.get(0).getTermId());
        assertEquals(Integer.valueOf(500), result.get(0).getRebateAmt());
    }

    /**
     * 测试场景：rebateTerms - 退款金额大于单期可退金额，需要拆分到多期
     */
    @Test
    public void testRebateTerms_AmountGreaterThanSinglePlanLeftRebateAmt() {
        // 准备测试数据
        RefundPayment payment = new RefundPayment();
        payment.setAmount(1500);

        OrdersInfo.PlanInfo planInfo1 = new OrdersInfo.PlanInfo();
        planInfo1.setStagePlanNo("PLAN001");
        planInfo1.setStageNo(1);
        planInfo1.setLeftRebateAmt(1000);

        OrdersInfo.PlanInfo planInfo2 = new OrdersInfo.PlanInfo();
        planInfo2.setStagePlanNo("PLAN002");
        planInfo2.setStageNo(2);
        planInfo2.setLeftRebateAmt(800);

        List<OrdersInfo.PlanInfo> planInfoList = Lists.newArrayList(planInfo1, planInfo2);

        // 执行测试方法
        List<RefundIncomeReq.RebateTerm> result = refundRepository.rebateTerms(planInfoList, payment);

        // 验证结果
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("PLAN001", result.get(0).getTermId());
        assertEquals(Integer.valueOf(1000), result.get(0).getRebateAmt());
        assertEquals("PLAN002", result.get(1).getTermId());
        assertEquals(Integer.valueOf(500), result.get(1).getRebateAmt());
    }

    /**
     * 测试场景：rebateTerms - 包含可退金额为0或null的分期
     */
    @Test
    public void testRebateTerms_WithZeroOrNullLeftRebateAmt() {
        // 准备测试数据
        RefundPayment payment = new RefundPayment();
        payment.setAmount(1000);

        OrdersInfo.PlanInfo planInfo1 = new OrdersInfo.PlanInfo();
        planInfo1.setStagePlanNo("PLAN001");
        planInfo1.setStageNo(1);
        planInfo1.setLeftRebateAmt(0);

        OrdersInfo.PlanInfo planInfo2 = new OrdersInfo.PlanInfo();
        planInfo2.setStagePlanNo("PLAN002");
        planInfo2.setStageNo(2);
        planInfo2.setLeftRebateAmt(null);

        OrdersInfo.PlanInfo planInfo3 = new OrdersInfo.PlanInfo();
        planInfo3.setStagePlanNo("PLAN003");
        planInfo3.setStageNo(3);
        planInfo3.setLeftRebateAmt(1000);

        List<OrdersInfo.PlanInfo> planInfoList = Lists.newArrayList(planInfo1, planInfo2, planInfo3);

        // 执行测试方法
        List<RefundIncomeReq.RebateTerm> result = refundRepository.rebateTerms(planInfoList, payment);

        // 验证结果 - 只包含PLAN003
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("PLAN003", result.get(0).getTermId());
        assertEquals(Integer.valueOf(1000), result.get(0).getRebateAmt());
    }

    /**
     * 测试场景：rebateTerms - 退款金额覆盖所有分期的可退金额
     */
    @Test
    public void testRebateTerms_AmountCoversAllPlans() {
        // 准备测试数据
        RefundPayment payment = new RefundPayment();
        payment.setAmount(3000);

        OrdersInfo.PlanInfo planInfo1 = new OrdersInfo.PlanInfo();
        planInfo1.setStagePlanNo("PLAN001");
        planInfo1.setStageNo(1);
        planInfo1.setLeftRebateAmt(1000);

        OrdersInfo.PlanInfo planInfo2 = new OrdersInfo.PlanInfo();
        planInfo2.setStagePlanNo("PLAN002");
        planInfo2.setStageNo(2);
        planInfo2.setLeftRebateAmt(1000);

        OrdersInfo.PlanInfo planInfo3 = new OrdersInfo.PlanInfo();
        planInfo3.setStagePlanNo("PLAN003");
        planInfo3.setStageNo(3);
        planInfo3.setLeftRebateAmt(1000);

        List<OrdersInfo.PlanInfo> planInfoList = Lists.newArrayList(planInfo1, planInfo2, planInfo3);

        // 执行测试方法
        List<RefundIncomeReq.RebateTerm> result = refundRepository.rebateTerms(planInfoList, payment);

        // 验证结果 - 包含所有3期
        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals("PLAN001", result.get(0).getTermId());
        assertEquals(Integer.valueOf(1000), result.get(0).getRebateAmt());
        assertEquals("PLAN002", result.get(1).getTermId());
        assertEquals(Integer.valueOf(1000), result.get(1).getRebateAmt());
        assertEquals("PLAN003", result.get(2).getTermId());
        assertEquals(Integer.valueOf(1000), result.get(2).getRebateAmt());
    }

    /**
     * 测试场景：rebateTerms - 空的分期列表
     */
    @Test
    public void testRebateTerms_EmptyPlanList() {
        // 准备测试数据
        RefundPayment payment = new RefundPayment();
        payment.setAmount(1000);

        List<OrdersInfo.PlanInfo> planInfoList = Lists.newArrayList();

        // 执行测试方法
        List<RefundIncomeReq.RebateTerm> result = refundRepository.rebateTerms(planInfoList, payment);

        // 验证结果
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}