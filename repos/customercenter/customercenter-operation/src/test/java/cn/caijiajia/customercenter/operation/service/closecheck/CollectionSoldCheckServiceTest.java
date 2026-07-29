package cn.caijiajia.customercenter.operation.service.closecheck;

import base.BaseMockTest;
import cn.caijiajia.customercenter.operation.configuration.CustomerCenterOperationConfigs;
import cn.caijiajia.customeroperation.common.enums.CloseCheckTypeEnum;
import cn.caijiajia.customeroperation.common.resp.CustomerCloseAuditReport;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

/**
 * 功能描述：出让订单检查服务单元测试
 *
 * @author 刘豪
 * @date 2024/5/30 11:21
 */
public class CollectionSoldCheckServiceTest extends BaseMockTest {

    @InjectMocks
    private CollectionSoldCheckService collectionSoldCheckService;

    @Mock
    private LoanFeignClientProxy loanFeignClientProxy;

    @Mock
    private ListHubService listHubService;

    @Mock
    private CustomerCenterOperationConfigs configs;

    private static final String TEST_UID = "test_uid_123456";
    private static final String TEST_ORDER_NO_1 = "ORDER_001";
    private static final String TEST_ORDER_NO_2 = "ORDER_002";
    private static final String TEST_ORDER_NO_3 = "ORDER_003";

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        // 默认配置转让状态列表
        List<String> transferStatusList = Arrays.asList("WRITE_OFF", "SOLD");
        when(configs.getTransferStatusList()).thenReturn(transferStatusList);
    }

    // ==================== 测试 checkClose 方法 ====================

    /**
     * 测试场景：无出让订单，允许注销
     */
    @Test
    public void testCheckClose_NoSoldOrder_AllowClose() {
        // 准备数据：返回空订单列表
        StageOrdersResp emptyResponse = buildStageOrdersResp(new ArrayList<>());
        when(loanFeignClientProxy.getOrdersInfo(eq(TEST_UID), isNull(), isNull(), anyList(), isNull(), isNull()))
                .thenReturn(emptyResponse);

        // 执行测试
        CustomerCloseAuditReport result = collectionSoldCheckService.checkClose(TEST_UID);

        // 验证结果
        assertNotNull(result);
        assertEquals(CloseCheckTypeEnum.SOLD.name(), result.getStepType());
        assertEquals(CloseCheckTypeEnum.SOLD.getDesc(), result.getStepName());
        assertEquals(TEST_UID, result.getCustomerUid());
        assertTrue(result.getAuditFlag());
        assertEquals(CollectionSoldCheckService.NODE_SOLD_ORDER_REASON, result.getAuditReason());
    }

    /**
     * 测试场景：订单列表为 null，允许注销
     */
    @Test
    public void testCheckClose_NullOrderList_AllowClose() {
        // 准备数据：返回 null 订单列表
        StageOrdersResp nullResponse = new StageOrdersResp();
        nullResponse.setOrdersInfoList(null);
        when(loanFeignClientProxy.getOrdersInfo(eq(TEST_UID), isNull(), isNull(), anyList(), isNull(), isNull()))
                .thenReturn(nullResponse);

        // 执行测试
        CustomerCloseAuditReport result = collectionSoldCheckService.checkClose(TEST_UID);

        // 验证结果
        assertNotNull(result);
        assertTrue(result.getAuditFlag());
        assertEquals(CollectionSoldCheckService.NODE_SOLD_ORDER_REASON, result.getAuditReason());
    }

    /**
     * 测试场景：出让全部已结清，允许注销
     */
    @Test
    public void testCheckClose_AllSoldSettled_AllowClose() {
        // 准备数据：有多个订单，全部已结清
        List<OrdersInfo> ordersInfoList = Arrays.asList(
                buildOrdersInfo(TEST_ORDER_NO_1),
                buildOrdersInfo(TEST_ORDER_NO_2)
        );
        StageOrdersResp response = buildStageOrdersResp(ordersInfoList);
        when(loanFeignClientProxy.getOrdersInfo(eq(TEST_UID), isNull(), isNull(), anyList(), isNull(), isNull()))
                .thenReturn(response);

        // Mock 出让状态检查：都已结清
        when(listHubService.orderTransferStatusCheck(TEST_ORDER_NO_1)).thenReturn(1);
        when(listHubService.orderTransferStatusCheck(TEST_ORDER_NO_2)).thenReturn(1);

        // 执行测试
        CustomerCloseAuditReport result = collectionSoldCheckService.checkClose(TEST_UID);

        // 验证结果
        assertNotNull(result);
        assertEquals(CloseCheckTypeEnum.SOLD.name(), result.getStepType());
        assertEquals(CloseCheckTypeEnum.SOLD.getDesc(), result.getStepName());
        assertEquals(TEST_UID, result.getCustomerUid());
        assertTrue(result.getAuditFlag());
        assertEquals(CollectionSoldCheckService.ALL_SOLD_SETTLED_REASON, result.getAuditReason());
    }

    /**
     * 测试场景：出让未结清（transferStatus = 2），不允许注销
     */
    @Test
    public void testCheckClose_SoldNotSettled_DenyClose() {
        // 准备数据：有订单，部分未结清
        List<OrdersInfo> ordersInfoList = Arrays.asList(
                buildOrdersInfo(TEST_ORDER_NO_1),
                buildOrdersInfo(TEST_ORDER_NO_2)
        );
        StageOrdersResp response = buildStageOrdersResp(ordersInfoList);
        when(loanFeignClientProxy.getOrdersInfo(eq(TEST_UID), isNull(), isNull(), anyList(), isNull(), isNull()))
                .thenReturn(response);

        // Mock 出让状态检查：第一个已结清，第二个未结清
        when(listHubService.orderTransferStatusCheck(TEST_ORDER_NO_1)).thenReturn(1);
        when(listHubService.orderTransferStatusCheck(TEST_ORDER_NO_2)).thenReturn(2); // 未结清

        // 执行测试 - 期望抛出异常被捕获
        CustomerCloseAuditReport result = collectionSoldCheckService.checkClose(TEST_UID);

        // 验证结果
        assertNotNull(result);
        assertFalse(result.getAuditFlag());
        assertFalse(result.getSkipAuditFlag());
        assertTrue(result.getAuditReason().contains("出让未结清"));
        assertTrue(result.getAuditReason().contains(TEST_ORDER_NO_2));
    }

    /**
     * 测试场景：通过诉讼状态检查（transferStatus = 0），最终全部结清
     */
    @Test
    public void testCheckClose_CheckLawsuit_AllSettled_AllowClose() {
        // 准备数据：有订单
        List<OrdersInfo> ordersInfoList = Arrays.asList(
                buildOrdersInfo(TEST_ORDER_NO_1),
                buildOrdersInfo(TEST_ORDER_NO_2)
        );
        StageOrdersResp response = buildStageOrdersResp(ordersInfoList);
        when(loanFeignClientProxy.getOrdersInfo(eq(TEST_UID), isNull(), isNull(), anyList(), isNull(), isNull()))
                .thenReturn(response);

        // Mock 出让状态检查：返回 0，需要走诉讼检查
        when(listHubService.orderTransferStatusCheck(TEST_ORDER_NO_1)).thenReturn(0);
        when(listHubService.orderTransferStatusCheck(TEST_ORDER_NO_2)).thenReturn(0);

        // Mock 诉讼状态检查：都已结清
        when(listHubService.orderLawsuitStatusCheck(TEST_ORDER_NO_1)).thenReturn(0); // 已结清
        when(listHubService.orderLawsuitStatusCheck(TEST_ORDER_NO_2)).thenReturn(0); // 已结清

        // 执行测试
        CustomerCloseAuditReport result = collectionSoldCheckService.checkClose(TEST_UID);

        // 验证结果
        assertNotNull(result);
        assertTrue(result.getAuditFlag());
        assertEquals(CollectionSoldCheckService.ALL_SOLD_SETTLED_REASON, result.getAuditReason());
    }

    /**
     * 测试场景：通过诉讼状态检查，部分未结清（lawsuitStatus = 1、3、4）
     */
    @Test
    public void testCheckClose_CheckLawsuit_NotSettled_DenyClose() {
        // 准备数据：有订单
        List<OrdersInfo> ordersInfoList = Arrays.asList(
                buildOrdersInfo(TEST_ORDER_NO_1),
                buildOrdersInfo(TEST_ORDER_NO_2),
                buildOrdersInfo(TEST_ORDER_NO_3)
        );
        StageOrdersResp response = buildStageOrdersResp(ordersInfoList);
        when(loanFeignClientProxy.getOrdersInfo(eq(TEST_UID), isNull(), isNull(), anyList(), isNull(), isNull()))
                .thenReturn(response);

        // Mock 出让状态检查：返回 0，需要走诉讼检查
        when(listHubService.orderTransferStatusCheck(TEST_ORDER_NO_1)).thenReturn(0);
        when(listHubService.orderTransferStatusCheck(TEST_ORDER_NO_2)).thenReturn(0);
        when(listHubService.orderTransferStatusCheck(TEST_ORDER_NO_3)).thenReturn(0);

        // Mock 诉讼状态检查：不同状态
        when(listHubService.orderLawsuitStatusCheck(TEST_ORDER_NO_1)).thenReturn(1); // 未诉讼，未结清
        when(listHubService.orderLawsuitStatusCheck(TEST_ORDER_NO_2)).thenReturn(3); // 诉讼中，未结清
        when(listHubService.orderLawsuitStatusCheck(TEST_ORDER_NO_3)).thenReturn(4); // 诉讼未结清

        // 执行测试
        CustomerCloseAuditReport result = collectionSoldCheckService.checkClose(TEST_UID);

        // 验证结果
        assertNotNull(result);
        assertFalse(result.getAuditFlag());
        assertFalse(result.getSkipAuditFlag());
        assertTrue(result.getAuditReason().contains("出让未结清"));
    }

    /**
     * 测试场景：通过诉讼状态检查，查询异常（lawsuitStatus = 2）
     */
    @Test
    public void testCheckClose_CheckLawsuit_QueryFail_ThrowException() {
        // 准备数据：有订单
        List<OrdersInfo> ordersInfoList = Arrays.asList(
                buildOrdersInfo(TEST_ORDER_NO_1)
        );
        StageOrdersResp response = buildStageOrdersResp(ordersInfoList);
        when(loanFeignClientProxy.getOrdersInfo(eq(TEST_UID), isNull(), isNull(), anyList(), isNull(), isNull()))
                .thenReturn(response);

        // Mock 出让状态检查：返回 0，需要走诉讼检查
        when(listHubService.orderTransferStatusCheck(TEST_ORDER_NO_1)).thenReturn(0);

        // Mock 诉讼状态检查：返回 2 表示查询失败
        when(listHubService.orderLawsuitStatusCheck(TEST_ORDER_NO_1)).thenReturn(2);

        // 执行测试
        CustomerCloseAuditReport result = collectionSoldCheckService.checkClose(TEST_UID);

        // 验证结果 - 异常被捕获
        assertNotNull(result);
        assertFalse(result.getAuditFlag());
        assertFalse(result.getSkipAuditFlag());
        assertTrue(result.getAuditReason().contains("通用查询订单信息-出让订单 - 请求失败"));
    }

    /**
     * 测试场景：混合场景 - 部分已结清，部分走诉讼检查
     */
    @Test
    public void testCheckClose_MixedStatus_AllSettled_AllowClose() {
        // 准备数据：有订单
        List<OrdersInfo> ordersInfoList = Arrays.asList(
                buildOrdersInfo(TEST_ORDER_NO_1),
                buildOrdersInfo(TEST_ORDER_NO_2),
                buildOrdersInfo(TEST_ORDER_NO_3)
        );
        StageOrdersResp response = buildStageOrdersResp(ordersInfoList);
        when(loanFeignClientProxy.getOrdersInfo(eq(TEST_UID), isNull(), isNull(), anyList(), isNull(), isNull()))
                .thenReturn(response);

        // Mock 出让状态检查：混合状态
        when(listHubService.orderTransferStatusCheck(TEST_ORDER_NO_1)).thenReturn(1); // 已结清
        when(listHubService.orderTransferStatusCheck(TEST_ORDER_NO_2)).thenReturn(0); // 未查到，需要走诉讼
        when(listHubService.orderTransferStatusCheck(TEST_ORDER_NO_3)).thenReturn(0); // 未查到，需要走诉讼

        // Mock 诉讼状态检查：都已结清
        when(listHubService.orderLawsuitStatusCheck(TEST_ORDER_NO_2)).thenReturn(0); // 已结清
        when(listHubService.orderLawsuitStatusCheck(TEST_ORDER_NO_3)).thenReturn(0); // 已结清

        // 执行测试
        CustomerCloseAuditReport result = collectionSoldCheckService.checkClose(TEST_UID);

        // 验证结果
        assertNotNull(result);
        assertTrue(result.getAuditFlag());
        assertEquals(CollectionSoldCheckService.ALL_SOLD_SETTLED_REASON, result.getAuditReason());
    }

    /**
     * 测试场景：获取出让订单异常
     */
    @Test
    public void testCheckClose_GetOrdersException_DenyClose() {
        // Mock 抛出异常
        String errorMsg = "Feign client error";
        when(loanFeignClientProxy.getOrdersInfo(eq(TEST_UID), isNull(), isNull(), anyList(), isNull(), isNull()))
                .thenThrow(new CjjServerException(500, errorMsg));

        // 执行测试
        CustomerCloseAuditReport result = collectionSoldCheckService.checkClose(TEST_UID);

        // 验证结果
        assertNotNull(result);
        assertFalse(result.getAuditFlag());
        assertFalse(result.getSkipAuditFlag());
        assertTrue(result.getAuditReason().contains("通用查询订单信息-出让订单 - 请求失败"));
    }

    /**
     * 测试场景：获取出让订单返回 null
     */
    @Test
    public void testCheckClose_GetOrdersReturnNull_DenyClose() {
        // Mock 返回 null
        when(loanFeignClientProxy.getOrdersInfo(eq(TEST_UID), isNull(), isNull(), anyList(), isNull(), isNull()))
                .thenReturn(null);

        // 执行测试
        CustomerCloseAuditReport result = collectionSoldCheckService.checkClose(TEST_UID);

        // 验证结果
        assertNotNull(result);
        assertFalse(result.getAuditFlag());
        assertFalse(result.getSkipAuditFlag());
        assertTrue(result.getAuditReason().contains("通用查询订单信息-出让订单 - 返回为空(null)"));
    }

    /**
     * 测试场景：异常发生在 generateSoldCheckReport 中
     */
    @Test
    public void testCheckClose_GenerateReportException_DenyClose() {
        // 准备数据：有订单
        List<OrdersInfo> ordersInfoList = Arrays.asList(
                buildOrdersInfo(TEST_ORDER_NO_1)
        );
        StageOrdersResp response = buildStageOrdersResp(ordersInfoList);
        when(loanFeignClientProxy.getOrdersInfo(eq(TEST_UID), isNull(), isNull(), anyList(), isNull(), isNull()))
                .thenReturn(response);

        // Mock 抛出运行时异常
        when(listHubService.orderTransferStatusCheck(TEST_ORDER_NO_1))
                .thenThrow(new RuntimeException("Unexpected error"));

        // 执行测试
        CustomerCloseAuditReport result = collectionSoldCheckService.checkClose(TEST_UID);

        // 验证结果
        assertNotNull(result);
        assertFalse(result.getAuditFlag());
        assertFalse(result.getSkipAuditFlag());
        assertEquals("Unexpected error", result.getAuditReason());
    }

    /**
     * 测试场景：数据源信息正确设置
     */
    @Test
    public void testCheckClose_DataSourceCorrectlySet() {
        // 准备数据：返回空订单列表
        StageOrdersResp emptyResponse = buildStageOrdersResp(new ArrayList<>());
        when(loanFeignClientProxy.getOrdersInfo(eq(TEST_UID), isNull(), isNull(), anyList(), isNull(), isNull()))
                .thenReturn(emptyResponse);

        // 执行测试
        CustomerCloseAuditReport result = collectionSoldCheckService.checkClose(TEST_UID);

        // 验证数据源信息
        assertNotNull(result.getDataSource());
        assertTrue(result.getDataSource().contains("/loan/ordersInfo"));
        assertTrue(result.getDataSource().contains("stageControllerProxy.getOrdersInfo"));
    }

    /**
     * 测试场景：多订单混合场景 - 部分未结清
     */
    @Test
    public void testCheckClose_MultipleOrders_PartiallyNotSettled_DenyClose() {
        // 准备数据：有多个订单
        List<OrdersInfo> ordersInfoList = Arrays.asList(
                buildOrdersInfo(TEST_ORDER_NO_1),
                buildOrdersInfo(TEST_ORDER_NO_2),
                buildOrdersInfo(TEST_ORDER_NO_3)
        );
        StageOrdersResp response = buildStageOrdersResp(ordersInfoList);
        when(loanFeignClientProxy.getOrdersInfo(eq(TEST_UID), isNull(), isNull(), anyList(), isNull(), isNull()))
                .thenReturn(response);

        // Mock 出让状态检查：混合状态
        when(listHubService.orderTransferStatusCheck(TEST_ORDER_NO_1)).thenReturn(1); // 已结清
        when(listHubService.orderTransferStatusCheck(TEST_ORDER_NO_2)).thenReturn(0); // 未查到，走诉讼
        when(listHubService.orderTransferStatusCheck(TEST_ORDER_NO_3)).thenReturn(2); // 未结清

        // Mock 诉讼状态检查
        when(listHubService.orderLawsuitStatusCheck(TEST_ORDER_NO_2)).thenReturn(1); // 未诉讼，标记为未结清

        // 执行测试
        CustomerCloseAuditReport result = collectionSoldCheckService.checkClose(TEST_UID);

        // 验证结果
        assertNotNull(result);
        assertFalse(result.getAuditFlag());
        assertFalse(result.getSkipAuditFlag());
        assertTrue(result.getAuditReason().contains("出让未结清"));
        // 验证包含未结清的订单号
        assertTrue(result.getAuditReason().contains(TEST_ORDER_NO_2) ||
                   result.getAuditReason().contains(TEST_ORDER_NO_3));
    }

    // ==================== 辅助方法 ====================

    /**
     * 构建 StageOrdersResp 对象
     */
    private StageOrdersResp buildStageOrdersResp(List<OrdersInfo> ordersInfoList) {
        StageOrdersResp response = new StageOrdersResp();
        response.setOrdersInfoList(ordersInfoList);
        return response;
    }

    /**
     * 构建 OrdersInfo 对象
     */
    private OrdersInfo buildOrdersInfo(String orderNo) {
        OrdersInfo ordersInfo = new OrdersInfo();
        ordersInfo.setOrderNo(orderNo);
        return ordersInfo;
    }
}
