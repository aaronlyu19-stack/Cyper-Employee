package cn.caijiajia.channelcore.difference.defaults.handle.lend;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.entity.entity.EquityOrderInfoVO;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryResponse;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.lend.LendQueryReq;
import cn.caijiajia.channelcore.service.common.equity.EquityServiceProxy;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendQueryService;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;

import java.math.BigDecimal;
import java.util.*;

import static org.junit.Assert.*;

/**
 * LendQueryHandlerService 单元测试
 *
 * @author liuchenglong
 * @date 2025-10-27
 */
public class LendQueryHandlerServiceTest {

    @InjectMocks
    private LendQueryHandlerService lendQueryHandlerService;

    @Mock
    private ILendBasicService lendBasicService;

    @Mock
    private ILendQueryService lendQueryService;

    @Mock
    private EquityServiceProxy equityServiceProxy;

    private static final String CONTEXT_LENDORDER = "serviceDataOrder";

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        HttpReqContextLocal.creation();
    }

    /**
     * 测试正常的借款查询流程 - 有完整的订单信息和还款计划
     */
    @Test
    public void testHandle_WithCompleteOrderInfo() {
        // 准备测试数据
        LendQueryRequest request = new LendQueryRequest();
        request.setUserId("test-user-001");
        request.setThirdOrderNo("third-order-001");

        // 准备 LendOrder
        LendOrder lendOrder = createMockLendOrder();
        HttpReqContextLocal.getArgs().put(CONTEXT_LENDORDER, lendOrder);

        // 准备 LendOrderExt
        LendOrderExt lendOrderExt = new LendOrderExt();
        lendOrderExt.setBank("ICBC");

        // 准备 OrdersInfo
        OrdersInfo ordersInfo = createMockOrdersInfo();

        // Mock 方法调用
        Mockito.when(lendBasicService.queryExtBySerialAndChannel(
                Mockito.eq("third-order-001"),
                Mockito.anyString()))
                .thenReturn(lendOrderExt);

        Mockito.when(lendQueryService.lendQuery(Mockito.any(LendQueryReq.class)))
                .thenReturn(ordersInfo);

        // 执行测试
        LendQueryResponse response = lendQueryHandlerService.handle(request);

        // 验证结果
        assertNotNull(response);
        assertEquals("test-user-001", response.getUserId());
        assertEquals("third-order-001", response.getThirdOrderNo());
        assertEquals("ORDER-001", response.getFundsOrderNo());
        assertEquals("test-uid-001", response.getUid());
        assertEquals(Integer.valueOf(100000), response.getAmount());
        assertEquals(LendOrderStatusEnum.LEND_SUCCESS.name(), response.getLoanStatus());
        assertEquals("ICBC", response.getAssetBank());
        assertEquals(RespChannelCoreCode.STATUS_S.getCode(), response.getResult());

        // 验证 AMC 相关信息
        assertEquals(Integer.valueOf(5000), response.getOrderAmcFee());
        assertEquals("XX资管公司", response.getAmcCompany());
        assertEquals("Y", response.getWhetherAmc());
        assertEquals(Integer.valueOf(3000), response.getOrderLeftAmcFee());
        assertEquals(new BigDecimal("18.50"), response.getAnnualFeeRate());

        // 验证还款日期
        assertNotNull(response.getRepaymentDate());

        // 验证 serviceData 被放入 ThreadLocal
        Object serviceData = HttpReqContextLocal.get().getArguments().get("serviceData");
        assertNotNull(serviceData);
        assertTrue(serviceData instanceof OrdersInfo);

        System.out.println("测试结果: " + JSON.toJSONString(response));
    }

    /**
     * 测试借款查询 - 订单已结清的场景
     */
    @Test
    public void testHandle_WithPayOffOrder() {
        // 准备测试数据
        LendQueryRequest request = new LendQueryRequest();
        request.setUserId("test-user-002");
        request.setThirdOrderNo("third-order-002");

        // 准备 LendOrder
        LendOrder lendOrder = createMockLendOrder();
        lendOrder.setLoanStatus(LendOrderStatusEnum.LEND_SUCCESS.name());
        HttpReqContextLocal.getArgs().put(CONTEXT_LENDORDER, lendOrder);

        // 准备 OrdersInfo 包含结清信息
        OrdersInfo ordersInfo = createMockOrdersInfo();
        ordersInfo.setStage(2);
        List<OrdersInfo.PlanInfo> planInfoList = new ArrayList<>();

        OrdersInfo.PlanInfo plan1 = new OrdersInfo.PlanInfo();
        plan1.setStageNo(1);
        plan1.setRepaymentDate(new Date());
        planInfoList.add(plan1);

        OrdersInfo.PlanInfo plan2 = new OrdersInfo.PlanInfo();
        plan2.setStageNo(2);
        plan2.setRepaymentDate(new Date());
        plan2.setSoldPayoff("Y"); // 已结清
        plan2.setSoldPayoffTime(new Date(System.currentTimeMillis() - 86400000)); // 昨天结清
        planInfoList.add(plan2);

        ordersInfo.setPlanInfoList(planInfoList);

        // Mock 方法调用
        Mockito.when(lendBasicService.queryExtBySerialAndChannel(Mockito.anyString(), Mockito.anyString()))
                .thenReturn(null);

        Mockito.when(lendQueryService.lendQuery(Mockito.any(LendQueryReq.class)))
                .thenReturn(ordersInfo);

        // 执行测试
        LendQueryResponse response = lendQueryHandlerService.handle(request);

        // 验证结果 - 状态应该变成 PAY_OFF
        assertNotNull(response);
        assertEquals(LendOrderStatusEnum.PAY_OFF.name(), response.getLoanStatus());
        assertEquals(LendOrderStatusEnum.PAY_OFF.getDescribe(), response.getMessage());
        assertNotNull(response.getResultTime());
        assertEquals(plan2.getSoldPayoffTime().getTime(), response.getResultTime().longValue());

        System.out.println("测试结果（已结清）: " + JSON.toJSONString(response));
    }

    /**
     * 测试借款查询 - 包含权益订单信息
     */
    @Test
    public void testHandle_WithEquityOrderInfo() {
        // 准备测试数据
        LendQueryRequest request = new LendQueryRequest();
        request.setUserId("test-user-003");
        request.setThirdOrderNo("third-order-003");

        // 准备 LendOrder
        LendOrder lendOrder = createMockLendOrder();
        HttpReqContextLocal.getArgs().put(CONTEXT_LENDORDER, lendOrder);

        // 准备 LendOrderExt 包含权益订单号
        LendOrderExt lendOrderExt = new LendOrderExt();
        lendOrderExt.setBank("CCB");
        lendOrderExt.setChannelEquityOrderNo("EQUITY-ORDER-001");

        // 准备 OrdersInfo
        OrdersInfo ordersInfo = createMockOrdersInfo();

        // 准备权益信息
        EquityOrderInfoVO equityOrderInfoVO = new EquityOrderInfoVO();
        equityOrderInfoVO.setEquityOrderNo("EQUITY-ORDER-001");

        // Mock 方法调用
        Mockito.when(lendBasicService.queryExtBySerialAndChannel(Mockito.anyString(), Mockito.anyString()))
                .thenReturn(lendOrderExt);

        Mockito.when(lendQueryService.lendQuery(Mockito.any(LendQueryReq.class)))
                .thenReturn(ordersInfo);

        Mockito.when(equityServiceProxy.queryEquityOrderInfo(
                Mockito.any(LendOrderExt.class),
                Mockito.any(LendOrder.class)))
                .thenReturn(equityOrderInfoVO);

        // 执行测试
        LendQueryResponse response = lendQueryHandlerService.handle(request);

        // 验证结果
        assertNotNull(response);
        assertNotNull(response.getEquityOrderInfo());
        assertEquals("EQUITY-ORDER-001", response.getEquityOrderInfo().getEquityOrderNo());

        // 验证 equityServiceProxy 被调用
        Mockito.verify(equityServiceProxy, Mockito.times(1))
                .queryEquityOrderInfo(Mockito.any(LendOrderExt.class), Mockito.any(LendOrder.class));

        System.out.println("测试结果（含权益）: " + JSON.toJSONString(response));
    }

    /**
     * 测试借款查询 - OrderNo 为空的场景
     */
    @Test
    public void testHandle_WithEmptyOrderNo() {
        // 准备测试数据
        LendQueryRequest request = new LendQueryRequest();
        request.setUserId("test-user-004");
        request.setThirdOrderNo("third-order-004");

        // 准备 LendOrder，orderNo 为空
        LendOrder lendOrder = createMockLendOrder();
        lendOrder.setOrderNo(""); // 空字符串
        HttpReqContextLocal.getArgs().put(CONTEXT_LENDORDER, lendOrder);

        // Mock 方法调用
        Mockito.when(lendBasicService.queryExtBySerialAndChannel(Mockito.anyString(), Mockito.anyString()))
                .thenReturn(null);

        // 执行测试
        LendQueryResponse response = lendQueryHandlerService.handle(request);

        // 验证结果 - 不会调用 lendQueryService
        assertNotNull(response);
        assertEquals("test-user-004", response.getUserId());
        assertNull(response.getAnnualFeeRate());
        assertNull(response.getOrderAmcFee());

        // 验证 lendQueryService 未被调用
        Mockito.verify(lendQueryService, Mockito.never()).lendQuery(Mockito.any(LendQueryReq.class));

        System.out.println("测试结果（空订单号）: " + JSON.toJSONString(response));
    }

    /**
     * 测试借款查询 - lendQueryService 抛出异常
     */
    @Test
    public void testHandle_WithLendQueryServiceException() {
        // 准备测试数据
        LendQueryRequest request = new LendQueryRequest();
        request.setUserId("test-user-005");
        request.setThirdOrderNo("third-order-005");

        // 准备 LendOrder
        LendOrder lendOrder = createMockLendOrder();
        HttpReqContextLocal.getArgs().put(CONTEXT_LENDORDER, lendOrder);

        // Mock 方法调用 - lendQueryService 抛出异常
        Mockito.when(lendBasicService.queryExtBySerialAndChannel(Mockito.anyString(), Mockito.anyString()))
                .thenReturn(null);

        Mockito.when(lendQueryService.lendQuery(Mockito.any(LendQueryReq.class)))
                .thenThrow(new RuntimeException("查询订单信息失败"));

        // 执行测试 - 应该捕获异常继续执行
        LendQueryResponse response = lendQueryHandlerService.handle(request);

        // 验证结果 - 基本信息应该正常返回
        assertNotNull(response);
        assertEquals("test-user-005", response.getUserId());
        assertEquals("ORDER-001", response.getFundsOrderNo());

        // AMC 相关信息应该为空（因为查询失败）
        assertNull(response.getOrderAmcFee());
        assertNull(response.getAnnualFeeRate());

        System.out.println("测试结果（异常场景）: " + JSON.toJSONString(response));
    }

    /**
     * 测试借款查询 - LendOrderExt 为 null
     */
    @Test
    public void testHandle_WithNullLendOrderExt() {
        // 准备测试数据
        LendQueryRequest request = new LendQueryRequest();
        request.setUserId("test-user-006");
        request.setThirdOrderNo("third-order-006");

        // 准备 LendOrder
        LendOrder lendOrder = createMockLendOrder();
        HttpReqContextLocal.getArgs().put(CONTEXT_LENDORDER, lendOrder);

        // Mock 方法调用 - lendOrderExt 返回 null
        Mockito.when(lendBasicService.queryExtBySerialAndChannel(Mockito.anyString(), Mockito.anyString()))
                .thenReturn(null);

        OrdersInfo ordersInfo = createMockOrdersInfo();
        Mockito.when(lendQueryService.lendQuery(Mockito.any(LendQueryReq.class)))
                .thenReturn(ordersInfo);

        // 执行测试
        LendQueryResponse response = lendQueryHandlerService.handle(request);

        // 验证结果 - assetBank 应该为 null
        assertNotNull(response);
        assertNull(response.getAssetBank());
        assertNull(response.getEquityOrderInfo());

        System.out.println("测试结果（无扩展信息）: " + JSON.toJSONString(response));
    }

    /**
     * 测试借款查询 - 订单状态为 SUBMIT_FAIL
     */
    @Test
    public void testHandle_WithSubmitFailStatus() {
        // 准备测试数据
        LendQueryRequest request = new LendQueryRequest();
        request.setUserId("test-user-007");
        request.setThirdOrderNo("third-order-007");

        // 准备 LendOrder - 状态为提交失败
        LendOrder lendOrder = createMockLendOrder();
        lendOrder.setLoanStatus(LendOrderStatusEnum.SUBMIT_FAIL.name());
        lendOrder.setMessage("提交失败原因");
        HttpReqContextLocal.getArgs().put(CONTEXT_LENDORDER, lendOrder);

        // Mock 方法调用
        Mockito.when(lendBasicService.queryExtBySerialAndChannel(Mockito.anyString(), Mockito.anyString()))
                .thenReturn(null);

        // 执行测试
        LendQueryResponse response = lendQueryHandlerService.handle(request);

        // 验证结果 - result 应该为 F（失败）
        assertNotNull(response);
        assertEquals(RespChannelCoreCode.STATUS_F.getCode(), response.getResult());
        assertEquals(LendOrderStatusEnum.SUBMIT_FAIL.name(), response.getLoanStatus());
        assertNotNull(response.getReasonCode());
        assertNotNull(response.getReasonMsg());

        System.out.println("测试结果（提交失败）: " + JSON.toJSONString(response));
    }

    /**
     * 测试借款查询 - 订单状态为 LEND_FAIL
     */
    @Test
    public void testHandle_WithLendFailStatus() {
        // 准备测试数据
        LendQueryRequest request = new LendQueryRequest();
        request.setUserId("test-user-008");
        request.setThirdOrderNo("third-order-008");

        // 准备 LendOrder - 状态为放款失败
        LendOrder lendOrder = createMockLendOrder();
        lendOrder.setLoanStatus(LendOrderStatusEnum.LEND_FAIL.name());
        lendOrder.setMessage("放款失败原因");
        HttpReqContextLocal.getArgs().put(CONTEXT_LENDORDER, lendOrder);

        // Mock 方法调用
        Mockito.when(lendBasicService.queryExtBySerialAndChannel(Mockito.anyString(), Mockito.anyString()))
                .thenReturn(null);

        // 执行测试
        LendQueryResponse response = lendQueryHandlerService.handle(request);

        // 验证结果
        assertNotNull(response);
        assertEquals(RespChannelCoreCode.STATUS_F.getCode(), response.getResult());
        assertEquals(LendOrderStatusEnum.LEND_FAIL.name(), response.getLoanStatus());

        System.out.println("测试结果（放款失败）: " + JSON.toJSONString(response));
    }

    /**
     * 测试借款查询 - 订单状态为 PROCESSING
     */
    @Test
    public void testHandle_WithProcessingStatus() {
        // 准备测试数据
        LendQueryRequest request = new LendQueryRequest();
        request.setUserId("test-user-009");
        request.setThirdOrderNo("third-order-009");

        // 准备 LendOrder - 状态为处理中
        LendOrder lendOrder = createMockLendOrder();
        lendOrder.setLoanStatus(LendOrderStatusEnum.PROCESSING.name());
        lendOrder.setLentTime(null); // 处理中没有放款时间
        HttpReqContextLocal.getArgs().put(CONTEXT_LENDORDER, lendOrder);

        // Mock 方法调用
        Mockito.when(lendBasicService.queryExtBySerialAndChannel(Mockito.anyString(), Mockito.anyString()))
                .thenReturn(null);

        // 执行测试
        LendQueryResponse response = lendQueryHandlerService.handle(request);

        // 验证结果 - result 应该为 P（处理中）
        assertNotNull(response);
        assertEquals(RespChannelCoreCode.STATUS_P.getCode(), response.getResult());
        assertEquals(LendOrderStatusEnum.PROCESSING.name(), response.getLoanStatus());
        assertNull(response.getLendSuccessTime()); // 没有放款成功时间

        System.out.println("测试结果（处理中）: " + JSON.toJSONString(response));
    }

    /**
     * 测试借款查询 - 订单状态为 CREATED
     */
    @Test
    public void testHandle_WithCreatedStatus() {
        // 准备测试数据
        LendQueryRequest request = new LendQueryRequest();
        request.setUserId("test-user-010");
        request.setThirdOrderNo("third-order-010");

        // 准备 LendOrder - 状态为已创建
        LendOrder lendOrder = createMockLendOrder();
        lendOrder.setLoanStatus(LendOrderStatusEnum.CREATED.name());
        HttpReqContextLocal.getArgs().put(CONTEXT_LENDORDER, lendOrder);

        // Mock 方法调用
        Mockito.when(lendBasicService.queryExtBySerialAndChannel(Mockito.anyString(), Mockito.anyString()))
                .thenReturn(null);

        // 执行测试
        LendQueryResponse response = lendQueryHandlerService.handle(request);

        // 验证结果 - CREATED 状态也映射为 P（处理中）
        assertNotNull(response);
        assertEquals(RespChannelCoreCode.STATUS_P.getCode(), response.getResult());
        assertEquals(LendOrderStatusEnum.CREATED.name(), response.getLoanStatus());

        System.out.println("测试结果（已创建）: " + JSON.toJSONString(response));
    }

    /**
     * 辅助方法：创建 Mock 的 LendOrder
     */
    private LendOrder createMockLendOrder() {
        LendOrder lendOrder = new LendOrder();
        lendOrder.setOrderNo("ORDER-001");
        lendOrder.setUid("test-uid-001");
        lendOrder.setAmount(100000L);
        lendOrder.setLoanStatus(LendOrderStatusEnum.LEND_SUCCESS.name());
        lendOrder.setAuditStatus("PASS");
        lendOrder.setMessage("放款成功");
        lendOrder.setUpdatedAt(new Date());
        lendOrder.setLentTime(new Date(System.currentTimeMillis() - 3600000)); // 1小时前放款
        return lendOrder;
    }

    /**
     * 辅助方法：创建 Mock 的 OrdersInfo
     */
    private OrdersInfo createMockOrdersInfo() {
        OrdersInfo ordersInfo = new OrdersInfo();
        ordersInfo.setAnnualFeeRate(new BigDecimal("18.50"));
        ordersInfo.setOrderAmcFee(5000);
        ordersInfo.setAmcCompany("XX资管公司");
        ordersInfo.setWhetherAmc("Y");
        ordersInfo.setOrderLeftAmcFee(3000);
        ordersInfo.setStage(1);

        // 添加还款计划
        List<OrdersInfo.PlanInfo> planInfoList = new ArrayList<>();
        OrdersInfo.PlanInfo plan1 = new OrdersInfo.PlanInfo();
        plan1.setStageNo(1);
        plan1.setRepaymentDate(new Date(System.currentTimeMillis() + 86400000L * 30)); // 30天后
        planInfoList.add(plan1);

        OrdersInfo.PlanInfo plan2 = new OrdersInfo.PlanInfo();
        plan2.setStageNo(2);
        plan2.setRepaymentDate(new Date(System.currentTimeMillis() + 86400000L * 60)); // 60天后
        planInfoList.add(plan2);

        ordersInfo.setPlanInfoList(planInfoList);

        return ordersInfo;
    }
}