package cn.caijiajia.channelcore.openapi.handle.htjr;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.defaults.handle.repay.RepayTrialHandlerService;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.config.RepayConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayTrialRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayTrialResponse;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.openapi.constant.htjr.HtjrOrderRepayStatus;
import cn.caijiajia.channelcore.openapi.entity.htjr.HtjrDueRepayBillQueryRequest;
import cn.caijiajia.channelcore.openapi.entity.htjr.HtjrDueRepayBillQueryResponse;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import cn.caijiajia.repayengine.common.resp.RepayTrialResp;
import org.joda.time.DateTime;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.when;

/**
 * HtjrDueRepayBillQueryHandler 单元测试（使用JUnit4，不mock静态方法）
 */
public class HtjrDueRepayBillQueryHandlerTest {

    private static final String LEND_STATUS_LENDING = "LENDING";
    private static final String LEND_STATUS_OVERDUE = "OVERDUE";
    private static final String LEND_STATUS_PAY_OFF = "PAY_OFF";

    @InjectMocks
    private HtjrDueRepayBillQueryHandler handler;

    @Mock
    private ILendBasicService lendBasicService;

    @Mock
    private IRepayPlanService repayPlanService;

    @Mock
    private RepayTrialHandlerService repayTrialHandlerService;

    @Mock
    private ConfigsUtil configsUtil;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * 测试正常流程 - 有逾期且支持提前还款
     */
    @Test
    public void testHandle_NormalFlow_WithOverdue_AndCanPrepay() throws Exception {
        // 准备数据
        HtjrDueRepayBillQueryRequest request = new HtjrDueRepayBillQueryRequest();
        request.setUserId("user123");
        List<String> outOrderNoList = Arrays.asList("order1", "order2");
        request.setOutOrderNo(outOrderNoList);

        LendOrder lendOrder = new LendOrder();
        lendOrder.setSerial("order1");
        lendOrder.setOrderNo("orderNo1");
        lendOrder.setLentTime(new Date());
        lendOrder.setAmount(10000L);
        lendOrder.setStage(12);
        lendOrder.setBankCardNo("card123");
        lendOrder.setBankName("bank123");
        lendOrder.setCuid("user123");

        List<LendOrder> lendOrderList = Arrays.asList(lendOrder);

        OrderPlanResp orderPlanResp1 = new OrderPlanResp();
        orderPlanResp1.setStageNo(1);
        orderPlanResp1.setRepaymentDate(new DateTime().minusDays(5).toDate()); // 5天前到期
        orderPlanResp1.setLendStatus(LEND_STATUS_OVERDUE);
        orderPlanResp1.setOverDueDays(5);
        orderPlanResp1.setLeftAmount(1000);
        orderPlanResp1.setLeftPrincipal(500);
        orderPlanResp1.setLeftFee(300);
        orderPlanResp1.setLeftInterest(100);
        orderPlanResp1.setLeftLateFee(50);
        orderPlanResp1.setLeftWarrantyFee(50);
        orderPlanResp1.setLeftPrepaymentFee(0);

        OrderPlanResp orderPlanResp2 = new OrderPlanResp();
        orderPlanResp2.setStageNo(2);
        orderPlanResp2.setRepaymentDate(new DateTime().plusDays(5).toDate()); // 5天后到期
        orderPlanResp2.setLendStatus(LEND_STATUS_LENDING);
        orderPlanResp2.setOverDueDays(0);
        orderPlanResp2.setLeftAmount(1000);
        orderPlanResp2.setLeftPrincipal(500);
        orderPlanResp2.setLeftFee(300);
        orderPlanResp2.setLeftInterest(100);
        orderPlanResp2.setLeftLateFee(50);
        orderPlanResp2.setLeftWarrantyFee(50);
        orderPlanResp2.setLeftPrepaymentFee(0);

        List<OrderPlanResp> plans = Arrays.asList(orderPlanResp1, orderPlanResp2);

        OrderInfoResp orderInfoResp = new OrderInfoResp();
        orderInfoResp.setPlans(plans);

        ChannelConfig channelConfig = new ChannelConfig();
        RepayConfig repayConfig = new RepayConfig();
        repayConfig.setCanPrepay(1); // 支持提前还款
        channelConfig.setRepayConfig(repayConfig);

        RepayTrialResponse repayTrialResponse = new RepayTrialResponse();
        repayTrialResponse.setResult(RespChannelCoreCode.STATUS_S.getCode());
        repayTrialResponse.setAmount(1000);
        repayTrialResponse.setPrincipal(500);
        repayTrialResponse.setFee(300);
        repayTrialResponse.setInterest(100);
        repayTrialResponse.setLateFee(50);
        repayTrialResponse.setWarrantyFee(50);
        repayTrialResponse.setPrepaymentFee(0);

        RepayTrialResp.StageRepayTrial planTrial1 = new RepayTrialResp.StageRepayTrial();
        planTrial1.setStageNo(1);
        planTrial1.setPlanRepayAmount(1000);
        planTrial1.setPrincipal(500);
        planTrial1.setFee(300);
        planTrial1.setInterest(100);
        planTrial1.setLateFee(50);
        planTrial1.setWarrantyFee(50);
        planTrial1.setPmtDueDate(new DateTime().minusDays(5).toDate());

        repayTrialResponse.setPlanRepayTrialList(Arrays.asList(planTrial1));

        // Mock 方法
        when(lendBasicService.queryBySerialsAndStatusAndChannel(
                any(),
                any(),
                any(),
                any()
        )).thenReturn(lendOrderList);

        when(configsUtil.fetchChannelConfigGray(SystemConstant.HTJR_ROUTENAME)).thenReturn(channelConfig);

        when(repayPlanService.getRepayPlanV2(any(RepayPlanReq.class))).thenReturn(orderInfoResp);

        when(repayTrialHandlerService.handle(any(RepayTrialRequest.class)))
                .thenReturn(repayTrialResponse); // 普通还款试算

        // 提前结清试算
        RepayTrialResponse payOffRepayTrialResponse = new RepayTrialResponse();
        payOffRepayTrialResponse.setResult(RespChannelCoreCode.STATUS_S.getCode());
        payOffRepayTrialResponse.setAmount(2000);
        payOffRepayTrialResponse.setPrincipal(1000);
        payOffRepayTrialResponse.setFee(600);
        payOffRepayTrialResponse.setInterest(200);
        payOffRepayTrialResponse.setLateFee(100);
        payOffRepayTrialResponse.setWarrantyFee(100);
        payOffRepayTrialResponse.setPrepaymentFee(0);
        when(repayTrialHandlerService.handle(any()))
                .thenReturn(payOffRepayTrialResponse);

        // 执行测试
        HtjrDueRepayBillQueryResponse response = handler.handle(request);

        // 验证结果
        assertNotNull(response);
        assertNotNull(response.getOrderInfos());
        assertEquals(1, response.getOrderInfos().size());

        HtjrDueRepayBillQueryResponse.OrderInfo orderInfo = response.getOrderInfos().get(0);
        assertEquals("order1", orderInfo.getOutOrderNo());
        assertEquals(HtjrOrderRepayStatus.BAN_PRE_REPAY.name(), orderInfo.getStatus());
        assertEquals(Integer.valueOf(1000), orderInfo.getRepayAmount());
        assertEquals(Integer.valueOf(500), orderInfo.getRepayPrincipal());
        assertEquals(Integer.valueOf(300), orderInfo.getRepayInterest());
        assertEquals(Integer.valueOf(0), orderInfo.getRepayFee());
        assertEquals(Integer.valueOf(150), orderInfo.getPrinPenalty()); // interest(100) + lateFee(50)
        assertEquals(Integer.valueOf(0), orderInfo.getInterPenalty());
        assertEquals(Integer.valueOf(0), orderInfo.getInsuranceAmount());
        assertEquals(Integer.valueOf(50), orderInfo.getGuaranteeAmount());
        assertEquals(Integer.valueOf(0), orderInfo.getGuaranteeConsultAmount());

        // 提前结清金额
        assertEquals(Integer.valueOf(2000), orderInfo.getPreRepayAmount());
        assertEquals(Integer.valueOf(1000), orderInfo.getPreRepayPrincipal());
        assertEquals(Integer.valueOf(600), orderInfo.getPreRepayInterest());
        assertEquals(Integer.valueOf(0), orderInfo.getPreRepayFee());
        assertEquals(Integer.valueOf(300), orderInfo.getPreRepayOvdPrinPenalty()); // interest(200) + lateFee(100)
        assertEquals(Integer.valueOf(100), orderInfo.getPreGuaranteeAmount());
        assertEquals(Integer.valueOf(0), orderInfo.getPreInsuranceAmount());
        assertEquals(Integer.valueOf(0), orderInfo.getPreGuaranteeConsultAmount());
        assertEquals(Integer.valueOf(0), orderInfo.getPreReductionAmount());
        assertEquals(Integer.valueOf(0), orderInfo.getPreRepayOvdInterPenalty());
        assertEquals(Integer.valueOf(0), orderInfo.getPrePenalty());

        // 还款计划项
        assertEquals(1, orderInfo.getRepayPlanItems().size());
        HtjrDueRepayBillQueryResponse.RepayPlanItem repayPlanItem = orderInfo.getRepayPlanItems().get(0);
        assertEquals(Integer.valueOf(1), repayPlanItem.getTermNo());
        assertEquals(Integer.valueOf(1000), repayPlanItem.getTermAmount());
        assertEquals(Integer.valueOf(500), repayPlanItem.getTermPrincipal());
        assertEquals(Integer.valueOf(300), repayPlanItem.getTermInterest());
        assertEquals(Integer.valueOf(150), repayPlanItem.getTermPrinPenalty()); // interest(100) + lateFee(50)
        assertEquals(Integer.valueOf(0), repayPlanItem.getTermInterPenalty());
        assertEquals(Integer.valueOf(0), repayPlanItem.getTermFee());
        assertEquals(Integer.valueOf(0), repayPlanItem.getTermInsuranceAmount());
        assertEquals(Integer.valueOf(50), repayPlanItem.getTermGuaranteeAmount());
        assertEquals(Integer.valueOf(0), repayPlanItem.getTermReductionAmount());
        assertTrue(repayPlanItem.getOverdueDays() >= 5); // 当前逾期天数应该>=5
    }

    /**
     * 测试借款订单查询结果为空
     */
    @Test
    public void testHandle_EmptyLendOrderList() throws Exception {
        // 准备数据
        HtjrDueRepayBillQueryRequest request = new HtjrDueRepayBillQueryRequest();
        request.setUserId("user123");
        List<String> outOrderNoList = Arrays.asList("order1", "order2");
        request.setOutOrderNo(outOrderNoList);

        // Mock 方法
        when(lendBasicService.queryBySerialsAndStatusAndChannel(
                any(),
                any(),
                any(),
                any()
        )).thenReturn(Collections.emptyList());

        // 执行测试
        HtjrDueRepayBillQueryResponse response = handler.handle(request);

        // 验证结果
        assertNotNull(response);
        assertNotNull(response.getOrderInfos());
        assertTrue(response.getOrderInfos().isEmpty());
    }

    /**
     * 测试未还清的还款计划为空
     */
    @Test
    public void testHandle_EmptyUnPayOffList() throws Exception {
        // 准备数据
        HtjrDueRepayBillQueryRequest request = new HtjrDueRepayBillQueryRequest();
        request.setUserId("user123");
        List<String> outOrderNoList = Arrays.asList("order1");
        request.setOutOrderNo(outOrderNoList);

        LendOrder lendOrder = new LendOrder();
        lendOrder.setSerial("order1");
        lendOrder.setOrderNo("orderNo1");
        lendOrder.setLentTime(new Date());
        lendOrder.setAmount(10000L);
        lendOrder.setStage(12);
        lendOrder.setBankCardNo("card123");
        lendOrder.setBankName("bank123");
        lendOrder.setCuid("user123");

        List<LendOrder> lendOrderList = Arrays.asList(lendOrder);

        // 所有计划都已还清
        OrderPlanResp orderPlanResp = new OrderPlanResp();
        orderPlanResp.setStageNo(1);
        orderPlanResp.setRepaymentDate(new Date());
        orderPlanResp.setLendStatus(StagePlanStatus.PAY_OFF.name());

        List<OrderPlanResp> plans = Arrays.asList(orderPlanResp);

        OrderInfoResp orderInfoResp = new OrderInfoResp();
        orderInfoResp.setPlans(plans);

        ChannelConfig channelConfig = new ChannelConfig();
        RepayConfig repayConfig = new RepayConfig();
        repayConfig.setCanPrepay(1);
        channelConfig.setRepayConfig(repayConfig);

        // Mock 方法
        when(lendBasicService.queryBySerialsAndStatusAndChannel(
                any(),
                any(),
                any(),
                any()
        )).thenReturn(lendOrderList);

        when(configsUtil.fetchChannelConfigGray(SystemConstant.HTJR_ROUTENAME)).thenReturn(channelConfig);

        when(repayPlanService.getRepayPlanV2(any(RepayPlanReq.class))).thenReturn(orderInfoResp);

        // 执行测试
        HtjrDueRepayBillQueryResponse response = handler.handle(request);

        // 验证结果
        assertNotNull(response);
        assertNotNull(response.getOrderInfos());
        assertTrue(response.getOrderInfos().isEmpty());
    }

    /**
     * 测试还款状态为 THIRD_PAYING
     */
    @Test
    public void testHandle_ThirdPayingStatus() throws Exception {
        // 准备数据
        HtjrDueRepayBillQueryRequest request = new HtjrDueRepayBillQueryRequest();
        request.setUserId("user123");
        List<String> outOrderNoList = Arrays.asList("order1");
        request.setOutOrderNo(outOrderNoList);

        LendOrder lendOrder = new LendOrder();
        lendOrder.setSerial("order1");
        lendOrder.setOrderNo("orderNo1");
        lendOrder.setLentTime(new Date());
        lendOrder.setAmount(10000L);
        lendOrder.setStage(12);
        lendOrder.setBankCardNo("card123");
        lendOrder.setBankName("bank123");
        lendOrder.setCuid("user123");

        List<LendOrder> lendOrderList = Arrays.asList(lendOrder);

        OrderPlanResp orderPlanResp = new OrderPlanResp();
        orderPlanResp.setStageNo(1);
        orderPlanResp.setRepaymentDate(new Date());
        orderPlanResp.setLendStatus(StagePlanStatus.THIRD_PAYING.name());
        orderPlanResp.setOverDueDays(0);
        orderPlanResp.setLeftAmount(1000);
        orderPlanResp.setLeftPrincipal(500);
        orderPlanResp.setLeftFee(300);
        orderPlanResp.setLeftInterest(100);
        orderPlanResp.setLeftLateFee(50);
        orderPlanResp.setLeftWarrantyFee(50);
        orderPlanResp.setLeftPrepaymentFee(0);

        List<OrderPlanResp> plans = Arrays.asList(orderPlanResp);

        OrderInfoResp orderInfoResp = new OrderInfoResp();
        orderInfoResp.setPlans(plans);

        ChannelConfig channelConfig = new ChannelConfig();
        RepayConfig repayConfig = new RepayConfig();
        repayConfig.setCanPrepay(1);
        channelConfig.setRepayConfig(repayConfig);

        RepayTrialResponse repayTrialResponse = new RepayTrialResponse();
        repayTrialResponse.setResult(RespChannelCoreCode.STATUS_S.getCode());
        repayTrialResponse.setAmount(1000);
        repayTrialResponse.setPrincipal(500);
        repayTrialResponse.setFee(300);
        repayTrialResponse.setInterest(100);
        repayTrialResponse.setLateFee(50);
        repayTrialResponse.setWarrantyFee(50);
        repayTrialResponse.setPrepaymentFee(0);

        // Mock 方法
        when(lendBasicService.queryBySerialsAndStatusAndChannel(
                any(),
                any(),
                any(),
                any()
        )).thenReturn(lendOrderList);

        when(configsUtil.fetchChannelConfigGray(SystemConstant.HTJR_ROUTENAME)).thenReturn(channelConfig);

        when(repayPlanService.getRepayPlanV2(any(RepayPlanReq.class))).thenReturn(orderInfoResp);

        when(repayTrialHandlerService.handle(any(RepayTrialRequest.class))).thenReturn(repayTrialResponse);

        // 执行测试
        HtjrDueRepayBillQueryResponse response = handler.handle(request);

        // 验证结果
        assertNotNull(response);
        assertNotNull(response.getOrderInfos());
        assertEquals(1, response.getOrderInfos().size());
        HtjrDueRepayBillQueryResponse.OrderInfo orderInfo = response.getOrderInfos().get(0);
        assertEquals("order1", orderInfo.getOutOrderNo());
        assertEquals(HtjrOrderRepayStatus.REPAYING.name(), orderInfo.getStatus());
    }

    /**
     * 测试还款试算异常
     */
    @Test
    public void testHandle_RepayTrialException() throws Exception {
        // 准备数据
        HtjrDueRepayBillQueryRequest request = new HtjrDueRepayBillQueryRequest();
        request.setUserId("user123");
        List<String> outOrderNoList = Arrays.asList("order1");
        request.setOutOrderNo(outOrderNoList);

        LendOrder lendOrder = new LendOrder();
        lendOrder.setSerial("order1");
        lendOrder.setOrderNo("orderNo1");
        lendOrder.setLentTime(new Date());
        lendOrder.setAmount(10000L);
        lendOrder.setStage(12);
        lendOrder.setBankCardNo("card123");
        lendOrder.setBankName("bank123");
        lendOrder.setCuid("user123");

        List<LendOrder> lendOrderList = Arrays.asList(lendOrder);

        OrderPlanResp orderPlanResp = new OrderPlanResp();
        orderPlanResp.setStageNo(1);
        orderPlanResp.setRepaymentDate(new Date());
        orderPlanResp.setLendStatus(LEND_STATUS_LENDING);
        orderPlanResp.setOverDueDays(0);
        orderPlanResp.setLeftAmount(1000);
        orderPlanResp.setLeftPrincipal(500);
        orderPlanResp.setLeftFee(300);
        orderPlanResp.setLeftInterest(100);
        orderPlanResp.setLeftLateFee(50);
        orderPlanResp.setLeftWarrantyFee(50);
        orderPlanResp.setLeftPrepaymentFee(0);

        List<OrderPlanResp> plans = Arrays.asList(orderPlanResp);

        OrderInfoResp orderInfoResp = new OrderInfoResp();
        orderInfoResp.setPlans(plans);

        ChannelConfig channelConfig = new ChannelConfig();
        RepayConfig repayConfig = new RepayConfig();
        repayConfig.setCanPrepay(1);
        channelConfig.setRepayConfig(repayConfig);

        // Mock 方法
        when(lendBasicService.queryBySerialsAndStatusAndChannel(
                any(),
                any(),
                any(),
                any()
        )).thenReturn(lendOrderList);

        when(configsUtil.fetchChannelConfigGray(SystemConstant.HTJR_ROUTENAME)).thenReturn(channelConfig);

        when(repayPlanService.getRepayPlanV2(any(RepayPlanReq.class))).thenReturn(orderInfoResp);

        when(repayTrialHandlerService.handle(any(RepayTrialRequest.class))).thenThrow(new RuntimeException("Test Exception"));

        // 执行测试
        HtjrDueRepayBillQueryResponse response = handler.handle(request);

        // 验证结果
        assertNotNull(response);
        assertNotNull(response.getOrderInfos());
        assertTrue(response.getOrderInfos().isEmpty());
    }

    /**
     * 测试不支持提前还款的情况
     */
    @Test
    public void testHandle_NotCanPrepay() throws Exception {
        // 准备数据
        HtjrDueRepayBillQueryRequest request = new HtjrDueRepayBillQueryRequest();
        request.setUserId("user123");
        List<String> outOrderNoList = Arrays.asList("order1");
        request.setOutOrderNo(outOrderNoList);

        LendOrder lendOrder = new LendOrder();
        lendOrder.setSerial("order1");
        lendOrder.setOrderNo("orderNo1");
        lendOrder.setLentTime(new Date());
        lendOrder.setAmount(10000L);
        lendOrder.setStage(12);
        lendOrder.setBankCardNo("card123");
        lendOrder.setBankName("bank123");
        lendOrder.setCuid("user123");

        List<LendOrder> lendOrderList = Arrays.asList(lendOrder);

        OrderPlanResp orderPlanResp = new OrderPlanResp();
        orderPlanResp.setStageNo(1);
        orderPlanResp.setRepaymentDate(new DateTime().minusDays(1).toDate()); // 昨天到期
        orderPlanResp.setLendStatus(LEND_STATUS_LENDING);
        orderPlanResp.setOverDueDays(1);
        orderPlanResp.setLeftAmount(1000);
        orderPlanResp.setLeftPrincipal(500);
        orderPlanResp.setLeftFee(300);
        orderPlanResp.setLeftInterest(100);
        orderPlanResp.setLeftLateFee(50);
        orderPlanResp.setLeftWarrantyFee(50);
        orderPlanResp.setLeftPrepaymentFee(0);

        List<OrderPlanResp> plans = Arrays.asList(orderPlanResp);

        OrderInfoResp orderInfoResp = new OrderInfoResp();
        orderInfoResp.setPlans(plans);

        ChannelConfig channelConfig = new ChannelConfig();
        RepayConfig repayConfig = new RepayConfig();
        repayConfig.setCanPrepay(0); // 不支持提前还款
        channelConfig.setRepayConfig(repayConfig);

        RepayTrialResponse repayTrialResponse = new RepayTrialResponse();
        repayTrialResponse.setResult(RespChannelCoreCode.STATUS_S.getCode());
        repayTrialResponse.setAmount(1000);
        repayTrialResponse.setPrincipal(500);
        repayTrialResponse.setFee(300);
        repayTrialResponse.setInterest(100);
        repayTrialResponse.setLateFee(50);
        repayTrialResponse.setWarrantyFee(50);
        repayTrialResponse.setPrepaymentFee(0);

        RepayTrialResp.StageRepayTrial planTrial1 = new RepayTrialResp.StageRepayTrial();
        planTrial1.setStageNo(1);
        planTrial1.setPlanRepayAmount(1000);
        planTrial1.setPrincipal(500);
        planTrial1.setFee(300);
        planTrial1.setInterest(100);
        planTrial1.setLateFee(50);
        planTrial1.setWarrantyFee(50);
        planTrial1.setPmtDueDate(new DateTime().minusDays(1).toDate());

        repayTrialResponse.setPlanRepayTrialList(Arrays.asList(planTrial1));

        // Mock 方法
        when(lendBasicService.queryBySerialsAndStatusAndChannel(
                any(),
                any(),
                any(),
                any()
        )).thenReturn(lendOrderList);

        when(configsUtil.fetchChannelConfigGray(SystemConstant.HTJR_ROUTENAME)).thenReturn(channelConfig);

        when(repayPlanService.getRepayPlanV2(any(RepayPlanReq.class))).thenReturn(orderInfoResp);

        when(repayTrialHandlerService.handle(any(RepayTrialRequest.class))).thenReturn(repayTrialResponse);

        // 提前结清试算
        RepayTrialResponse payOffRepayTrialResponse = new RepayTrialResponse();
        payOffRepayTrialResponse.setResult(RespChannelCoreCode.STATUS_S.getCode());
        payOffRepayTrialResponse.setAmount(1000);
        payOffRepayTrialResponse.setPrincipal(500);
        payOffRepayTrialResponse.setFee(300);
        payOffRepayTrialResponse.setInterest(100);
        payOffRepayTrialResponse.setLateFee(50);
        payOffRepayTrialResponse.setWarrantyFee(50);
        payOffRepayTrialResponse.setPrepaymentFee(0);
        when(repayTrialHandlerService.handle(any()))
                .thenReturn(payOffRepayTrialResponse);

        // 执行测试
        HtjrDueRepayBillQueryResponse response = handler.handle(request);

        // 验证结果
        assertNotNull(response);
        assertNotNull(response.getOrderInfos());
        assertEquals(1, response.getOrderInfos().size());
        HtjrDueRepayBillQueryResponse.OrderInfo orderInfo = response.getOrderInfos().get(0);
        assertEquals("order1", orderInfo.getOutOrderNo());
        assertEquals(HtjrOrderRepayStatus.REPAY.name(), orderInfo.getStatus()); // 因为不支持提前还款
    }

    /**
     * 测试无逾期且支持提前还款的情况
     */
    @Test
    public void testHandle_NoOverdue_AndCanPrepay() throws Exception {
        // 准备数据
        HtjrDueRepayBillQueryRequest request = new HtjrDueRepayBillQueryRequest();
        request.setUserId("user123");
        List<String> outOrderNoList = Arrays.asList("order1");
        request.setOutOrderNo(outOrderNoList);

        LendOrder lendOrder = new LendOrder();
        lendOrder.setSerial("order1");
        lendOrder.setOrderNo("orderNo1");
        lendOrder.setLentTime(new Date());
        lendOrder.setAmount(10000L);
        lendOrder.setStage(12);
        lendOrder.setBankCardNo("card123");
        lendOrder.setBankName("bank123");
        lendOrder.setCuid("user123");

        List<LendOrder> lendOrderList = Arrays.asList(lendOrder);

        OrderPlanResp orderPlanResp = new OrderPlanResp();
        orderPlanResp.setStageNo(1);
        orderPlanResp.setRepaymentDate(new DateTime().plusDays(5).toDate()); // 5天后到期
        orderPlanResp.setLendStatus(LEND_STATUS_LENDING);
        orderPlanResp.setOverDueDays(0);
        orderPlanResp.setLeftAmount(1000);
        orderPlanResp.setLeftPrincipal(500);
        orderPlanResp.setLeftFee(300);
        orderPlanResp.setLeftInterest(100);
        orderPlanResp.setLeftLateFee(50);
        orderPlanResp.setLeftWarrantyFee(50);
        orderPlanResp.setLeftPrepaymentFee(0);

        List<OrderPlanResp> plans = Arrays.asList(orderPlanResp);

        OrderInfoResp orderInfoResp = new OrderInfoResp();
        orderInfoResp.setPlans(plans);

        ChannelConfig channelConfig = new ChannelConfig();
        RepayConfig repayConfig = new RepayConfig();
        repayConfig.setCanPrepay(1); // 支持提前还款
        channelConfig.setRepayConfig(repayConfig);

        RepayTrialResponse repayTrialResponse = new RepayTrialResponse();
        repayTrialResponse.setResult(RespChannelCoreCode.STATUS_S.getCode());
        repayTrialResponse.setAmount(1000);
        repayTrialResponse.setPrincipal(500);
        repayTrialResponse.setFee(300);
        repayTrialResponse.setInterest(100);
        repayTrialResponse.setLateFee(50);
        repayTrialResponse.setWarrantyFee(50);
        repayTrialResponse.setPrepaymentFee(0);

        RepayTrialResp.StageRepayTrial planTrial1 = new RepayTrialResp.StageRepayTrial();
        planTrial1.setStageNo(1);
        planTrial1.setPlanRepayAmount(1000);
        planTrial1.setPrincipal(500);
        planTrial1.setFee(300);
        planTrial1.setInterest(100);
        planTrial1.setLateFee(50);
        planTrial1.setWarrantyFee(50);
        planTrial1.setPmtDueDate(new DateTime().plusDays(5).toDate());

        repayTrialResponse.setPlanRepayTrialList(Arrays.asList(planTrial1));

        // Mock 方法
        when(lendBasicService.queryBySerialsAndStatusAndChannel(
                any(),
                any(),
                any(),
                any()
        )).thenReturn(lendOrderList);

        when(configsUtil.fetchChannelConfigGray(SystemConstant.HTJR_ROUTENAME)).thenReturn(channelConfig);

        when(repayPlanService.getRepayPlanV2(any(RepayPlanReq.class))).thenReturn(orderInfoResp);

        when(repayTrialHandlerService.handle(any(RepayTrialRequest.class))).thenReturn(repayTrialResponse);

        // 提前结清试算
        RepayTrialResponse payOffRepayTrialResponse = new RepayTrialResponse();
        payOffRepayTrialResponse.setResult(RespChannelCoreCode.STATUS_S.getCode());
        payOffRepayTrialResponse.setAmount(1000);
        payOffRepayTrialResponse.setPrincipal(500);
        payOffRepayTrialResponse.setFee(300);
        payOffRepayTrialResponse.setInterest(100);
        payOffRepayTrialResponse.setLateFee(50);
        payOffRepayTrialResponse.setWarrantyFee(50);
        payOffRepayTrialResponse.setPrepaymentFee(0);
        when(repayTrialHandlerService.handle(any()))
                .thenReturn(payOffRepayTrialResponse);

        // 执行测试
        HtjrDueRepayBillQueryResponse response = handler.handle(request);

        // 验证结果
        assertNotNull(response);
        assertNotNull(response.getOrderInfos());
        assertEquals(1, response.getOrderInfos().size());
        HtjrDueRepayBillQueryResponse.OrderInfo orderInfo = response.getOrderInfos().get(0);
        assertEquals("order1", orderInfo.getOutOrderNo());
        assertEquals(HtjrOrderRepayStatus.BAN_REPAY.name(), orderInfo.getStatus()); // 因为支持提前还款但无逾期
    }
}
