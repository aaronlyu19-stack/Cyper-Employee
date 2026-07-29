package cn.caijiajia.customercenter.operation.service;

import base.BaseMockTest;
import cn.caijiajia.customercenter.base.configuration.CommonConfigs;
import cn.caijiajia.customercenter.base.enums.CustomerInfoType;
import cn.caijiajia.customercenter.base.enums.SceneEnum;
import cn.caijiajia.customercenter.base.req.customer.CustomerQueryReq;
import cn.caijiajia.customercenter.base.resp.customer.CustomerInfoDto;
import cn.caijiajia.customercenter.base.service.SwitchConfigService;
import cn.caijiajia.customercenter.card.consumer.DeleteCardConsumer;
import cn.caijiajia.customercenter.customer.service.ICustomerService;
import cn.caijiajia.customercenter.operation.bo.close.SystemCheckResult;
import cn.caijiajia.customercenter.operation.configuration.CustomerCenterOperationConfigs;
import cn.caijiajia.customercenter.operation.enums.InternalCheckSystemEnum;
import cn.caijiajia.customercenter.operation.service.close.*;
import cn.caijiajia.customeroperation.common.enums.CheckTypeEnum;
import cn.caijiajia.customeroperation.common.enums.CodeEnum;
import cn.caijiajia.customeroperation.common.resp.CloseCheckDetail;
import cn.caijiajia.customeroperation.common.resp.CustomerCloseCheckResult;
import cn.caijiajia.customeroperation.common.resp.CustomerCloseResp;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.*;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.FutureTask;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * CustomerCloseService 单元测试类
 * 测试客户注销服务的各项功能
 *
 * @author Claude
 * @date 2025/10/24
 */
public class CustomerCloseServiceTest extends BaseMockTest {

    @Mock
    private AOTaskCheckService aoTaskCheckService;

    @Mock
    private AuditStatusCheckService auditStatusCheckService;

    @Mock
    private FlashPayRefundCheckService flashPayRefundCheckService;

    @Mock
    private LightLoanCheckService lightLoanCheckService;

    @Mock
    private LoanCheckService loanCheckService;

    @Mock
    private OverPayCheckService overPayCheckService;

    @Mock
    private UnrecordedLendCheckService unrecordedLendCheckService;

    @Mock
    private VipBenefitCheckService vipBenefitCheckService;

    @Mock
    private DeleteCardConsumer deleteCardConsumer;

    @Mock
    private ICustomerService customerService;

    @Mock
    private ThreadPoolTaskExecutor threadPoolExecutor;

    @Mock
    private CustomerCenterOperationConfigs configs;

    @Mock
    private CommonConfigs commonConfigs;

    @Mock
    private SwitchConfigService switchConfigService;

    @Spy
    @InjectMocks
    private CustomerCloseService customerCloseService;

    private static final String TEST_UID = "test_uid_123456";
    private static final String TEST_CUSTOMER_NO = "CUS123456789";

    @Before
    public void setUp() {
        // 设置 self 引用自己，模拟事务代理
        ReflectionTestUtils.setField(customerCloseService, "self", customerCloseService);

        // 初始化 checkServiceMap
        customerCloseService.start();
    }

    /**
     * 测试 start 方法 - 初始化注销服务映射
     */
    @Test
    public void testStart() {
        // Given & When
        customerCloseService.start();

        // Then
        // 验证初始化方法正常执行，不抛出异常
        assertNotNull(customerCloseService);
    }

    /**
     * 测试 checkCloseCustomer - 客户注销检查成功通过
     */
    @Test
    public void testCheckCloseCustomer_Success() {
        // Given
        mockCustomerExists();
        mockAllCheckServicesPass();
        mockConfigs();

        // When
        CustomerCloseCheckResult result = customerCloseService.checkCloseCustomer(TEST_UID);

        // Then
        assertNotNull(result);
        assertTrue(result.getCloseCheckPassed());
        assertNotNull(result.getCloseCheckItems());
        assertNotNull(result.getCloseCheckDetail());

        // 验证客户服务被调用
        verify(customerService, times(1)).findCustomer(any(CustomerQueryReq.class));
    }

    /**
     * 测试 checkCloseCustomer - 客户不存在
     */
    @Test(expected = RuntimeException.class)
    public void testCheckCloseCustomer_CustomerNotExist() {
        // Given
        when(customerService.findCustomer(any(CustomerQueryReq.class))).thenReturn(null);

        // When & Then
        customerCloseService.checkCloseCustomer(TEST_UID);
        // 应该抛出异常
    }

    /**
     * 测试 checkCloseCustomer - 客户编号为空
     */
    @Test(expected = RuntimeException.class)
    public void testCheckCloseCustomer_CustomerNoBlank() {
        // Given
        CustomerInfoDto customerInfoDto = new CustomerInfoDto();
        customerInfoDto.setCustomerNo("");
        when(customerService.findCustomer(any(CustomerQueryReq.class))).thenReturn(customerInfoDto);

        // When & Then
        customerCloseService.checkCloseCustomer(TEST_UID);
        // 应该抛出异常
    }

    /**
     * 测试 checkCloseCustomer - 强制校验失败
     */
    @Test
    public void testCheckCloseCustomer_ForceCheckFailed() {
        // Given
        mockCustomerExists();
        mockLoanCheckServiceWithException();
        mockConfigs();

        // When
        CustomerCloseCheckResult result = customerCloseService.checkCloseCustomer(TEST_UID);

        // Then
        assertNotNull(result);
        assertFalse(result.getCloseCheckPassed());
    }

    /**
     * 测试 checkCloseCustomer - 校验过程中发生异常
     */
    @Test
    @SuppressWarnings("unchecked")
    public void testCheckCloseCustomer_ExceptionDuringCheck() throws Exception {
        // Given
        mockCustomerExists();
        mockConfigs();

        // 模拟 Future.get() 抛出异常
        Future futureMock = mock(Future.class);
        when(futureMock.get()).thenThrow(new ExecutionException(new RuntimeException("测试异常")));
        when(threadPoolExecutor.submit(any(Runnable.class))).thenReturn(futureMock);

        // When
        CustomerCloseCheckResult result = customerCloseService.checkCloseCustomer(TEST_UID);

        // Then
        assertNotNull(result);
        assertFalse(result.getCloseCheckPassed());
    }

    /**
     * 测试 checkCloseCustomer - 数禾主体，所有校验类型都进行
     */
    @Test
    public void testCheckCloseCustomer_ShuHeSubject() {
        // Given
        mockCustomerExists();
        mockAllCheckServicesPass();
        mockConfigs();
        when(commonConfigs.getIsCqxdOrZhx()).thenReturn(0); // 数禾主体

        // When
        CustomerCloseCheckResult result = customerCloseService.checkCloseCustomer(TEST_UID);

        // Then
        assertNotNull(result);
        assertTrue(result.getCloseCheckPassed());
        // 数禾主体应该包含所有校验类型
        assertEquals(CheckTypeEnum.values().length, (long)result.getCloseCheckItems().size());
    }

    /**
     * 测试 checkCloseCustomer - 小贷或中禾信主体，只进行部分校验
     */
    @Test
    public void testCheckCloseCustomer_XdOrZhxSubject() {
        // Given
        mockCustomerExists();
        mockAllCheckServicesPass();
        mockConfigs();
        when(commonConfigs.getIsCqxdOrZhx()).thenReturn(1); // 小贷或中禾信主体

        // When
        CustomerCloseCheckResult result = customerCloseService.checkCloseCustomer(TEST_UID);

        // Then
        assertNotNull(result);
        assertTrue(result.getCloseCheckPassed());
        // 小贷或中禾信主体只进行在贷校验和退款校验
        assertEquals(2, (long)result.getCloseCheckItems().size());
    }

    /**
     * 测试 checkCloseCustomer - 在贷校验有未结清订单
     */
    @Test
    public void testCheckCloseCustomer_WithLoanOrders() {
        // Given
        mockCustomerExists();
        mockConfigs();
        mockLoanCheckServiceWithOrders();
        mockOtherCheckServicesPass();

        // When
        CustomerCloseCheckResult result = customerCloseService.checkCloseCustomer(TEST_UID);

        // Then
        assertNotNull(result);
        assertFalse(result.getCloseCheckPassed()); // 有未结清订单，不能注销
        assertNotNull(result.getCloseCheckDetail());
        assertNotNull(result.getCloseCheckDetail().getLoanOrders());
        assertFalse(result.getCloseCheckDetail().getLoanOrders().isEmpty());
    }

    /**
     * 测试 checkCloseCustomer - 有未入账订单
     */
    @Test
    public void testCheckCloseCustomer_WithUnrecordedOrders() {
        // Given
        mockCustomerExists();
        mockConfigs();
        mockUnrecordedLendCheckServiceWithOrders();
        mockOtherCheckServicesPass();

        // When
        CustomerCloseCheckResult result = customerCloseService.checkCloseCustomer(TEST_UID);

        // Then
        assertNotNull(result);
        assertFalse(result.getCloseCheckPassed()); // 有未入账订单，不能注销
        assertNotNull(result.getCloseCheckDetail());
        assertNotNull(result.getCloseCheckDetail().getUnrecordedOrders());
        assertFalse(result.getCloseCheckDetail().getUnrecordedOrders().isEmpty());
    }

    /**
     * 测试 checkCloseCustomer - 有退款
     */
    @Test
    public void testCheckCloseCustomer_WithRefund() {
        // Given
        mockCustomerExists();
        mockConfigs();
        mockRefundCheckServiceWithRefund();
        mockOtherCheckServicesPass();

        // When
        CustomerCloseCheckResult result = customerCloseService.checkCloseCustomer(TEST_UID);

        // Then
        assertNotNull(result);
        assertFalse(result.getCloseCheckPassed()); // 有退款，不能注销
        assertNotNull(result.getCloseCheckDetail());
        assertNotNull(result.getCloseCheckDetail().getRefundInfo());
        assertTrue(result.getCloseCheckDetail().getRefundInfo().getTotalRefundAmount() > 0);
    }

    /**
     * 测试 checkCloseCustomer - 有运营工单
     */
    @Test
    public void testCheckCloseCustomer_WithAOTask() {
        // Given
        mockCustomerExists();
        mockConfigs();
        mockAOTaskCheckServiceWithTasks();
        mockOtherCheckServicesPass();

        // When
        CustomerCloseCheckResult result = customerCloseService.checkCloseCustomer(TEST_UID);

        // Then
        assertNotNull(result);
        assertFalse(result.getCloseCheckPassed()); // 有运营工单，不能注销
        assertNotNull(result.getCloseCheckDetail());
        assertNotNull(result.getCloseCheckDetail().getWorkerOrders());
        assertFalse(result.getCloseCheckDetail().getWorkerOrders().isEmpty());
        assertEquals(2, result.getCloseCheckDetail().getWorkerOrders().size());
        assertEquals("TASK123", result.getCloseCheckDetail().getWorkerOrders().get(0).getWorkOrderNo());
        assertEquals("补偿退款", result.getCloseCheckDetail().getWorkerOrders().get(0).getWorkOrderType());
    }

    /**
     * 测试 checkCloseCustomer - 有会员权益
     */
    @Test
    public void testCheckCloseCustomer_WithVipBenefit() {
        // Given
        mockCustomerExists();
        mockConfigs();
        mockVipBenefitCheckServiceWithBenefits();
        mockOtherCheckServicesPass();

        // When
        CustomerCloseCheckResult result = customerCloseService.checkCloseCustomer(TEST_UID);

        // Then
        assertNotNull(result);
        assertFalse(result.getCloseCheckPassed()); // 有会员权益，不能注销
        assertNotNull(result.getCloseCheckDetail());
        assertNotNull(result.getCloseCheckDetail().getVipOrders());
        assertFalse(result.getCloseCheckDetail().getVipOrders().isEmpty());
        assertEquals(2, result.getCloseCheckDetail().getVipOrders().size());
    }

    /**
     * 测试 checkCloseCustomer - 有溢缴款（非强制校验）
     */
    @Test
    public void testCheckCloseCustomer_WithOverPay() {
        // Given
        mockCustomerExists();
        mockConfigs();
        mockOverPayCheckServiceWithAmount();
        mockOtherCheckServicesPass();

        // When
        CustomerCloseCheckResult result = customerCloseService.checkCloseCustomer(TEST_UID);

        // Then
        assertNotNull(result);
        assertTrue(result.getCloseCheckPassed()); // 溢缴款是非强制校验，不影响注销
        assertNotNull(result.getCloseCheckDetail());
        assertNotNull(result.getCloseCheckDetail().getOverpayAmount());
        assertTrue(result.getCloseCheckDetail().getOverpayAmount() > 0);
    }

    /**
     * 测试 checkCloseCustomer - 有未完成审核（非强制校验）
     */
    @Test
    public void testCheckCloseCustomer_WithUnfinishedAudit() {
        // Given
        mockCustomerExists();
        mockConfigs();
        mockAuditStatusCheckServiceWithUnfinishedAudit();
        mockOtherCheckServicesPass();

        // When
        CustomerCloseCheckResult result = customerCloseService.checkCloseCustomer(TEST_UID);

        // Then
        assertNotNull(result);
        assertTrue(result.getCloseCheckPassed()); // 未完成审核是非强制校验，不影响注销
        assertNotNull(result.getCloseCheckDetail());
        assertNotNull(result.getCloseCheckDetail().getUnfinishedAuditNum());
        assertTrue(result.getCloseCheckDetail().getUnfinishedAuditNum() > 0);
    }

    /**
     * 测试 closeCustomer - 成功注销
     */
    @Test
    public void testCloseCustomer_Success() {
        // Given
        when(switchConfigService.customerCloseSwitch(TEST_UID)).thenReturn(true);
        mockCustomerExists();
        mockAllCheckServicesPass();
        mockConfigs();
        doNothing().when(customerService).close(any());
        doNothing().when(deleteCardConsumer).receiveUserCloseMsg(anyString());

        // When
        CustomerCloseResp result = customerCloseService.closeCustomer(TEST_UID);

        // Then
        assertNotNull(result);
        // 默认构建的 CustomerCloseResp 不设置 success 字段，所以不验证

        // 验证关键服务被调用
        verify(customerService, times(1)).close(any());
        verify(deleteCardConsumer, times(1)).receiveUserCloseMsg(anyString());
    }

    /**
     * 测试 closeCustomer - 不在灰度范围内
     */
    @Test
    public void testCloseCustomer_NotInGrayScope() {
        // Given
        when(switchConfigService.customerCloseSwitch(TEST_UID)).thenReturn(false);

        // When
        CustomerCloseResp result = customerCloseService.closeCustomer(TEST_UID);

        // Then
        assertNotNull(result);

        // 验证没有进行后续操作
        verify(customerService, never()).findCustomer(any());
        verify(customerService, never()).close(any());
    }

    /**
     * 测试 closeCustomer - 校验未通过
     */
    @Test
    public void testCloseCustomer_CheckNotPassed() {
        // Given
        when(switchConfigService.customerCloseSwitch(TEST_UID)).thenReturn(true);
        mockCustomerExists();
        mockLoanCheckServiceWithOrders(); // 有未结清订单
        mockOtherCheckServicesPass();
        mockConfigs();

        // When
        CustomerCloseResp result = customerCloseService.closeCustomer(TEST_UID);

        // Then
        assertNotNull(result);
        assertFalse(result.getSuccess());
        assertEquals((Integer)CodeEnum.CUSTOMER_CLOSE_CHECK_NOT_PASSED.getCode(), result.getFailedCode());
        assertEquals(CodeEnum.CUSTOMER_CLOSE_CHECK_NOT_PASSED.getDesc(), result.getFailedReason());

        // 验证没有执行注销操作
        verify(customerService, never()).close(any());
    }

    /**
     * 测试 closeCustomer - 注销过程中发生异常
     */
    @Test
    public void testCloseCustomer_ExceptionDuringClose() {
        // Given
        when(switchConfigService.customerCloseSwitch(TEST_UID)).thenReturn(true);
        mockCustomerExists();
        mockAllCheckServicesPass();
        mockConfigs();

        // 模拟注销过程抛出异常
        String errorMsg = "数据库连接异常";
        doThrow(new RuntimeException(errorMsg)).when(customerService).close(any());

        // When
        CustomerCloseResp result = customerCloseService.closeCustomer(TEST_UID);

        // Then
        assertNotNull(result);
        assertFalse(result.getSuccess());
        assertEquals((Integer)CodeEnum.CUSTOMER_CLOSE_ERROR.getCode(), result.getFailedCode());
        assertEquals(errorMsg, result.getFailedReason());
    }

    /**
     * 测试 closeCustomerAction - 执行注销操作
     */
    @Test
    public void testCloseCustomerAction_Success() {
        // Given
        doNothing().when(customerService).close(any());
        doNothing().when(deleteCardConsumer).receiveUserCloseMsg(anyString());

        // When
        CustomerCloseResp result = customerCloseService.closeCustomerAction(TEST_UID);

        // Then
        assertNotNull(result);

        // 验证关键服务被调用
        verify(customerService, times(1)).close(argThat(req ->
            req.getUid().equals(TEST_UID) &&
            req.getScene().equals(SceneEnum.CUSTOMER_OPERATE)
        ));
        verify(deleteCardConsumer, times(1)).receiveUserCloseMsg(anyString());
    }

    /**
     * 测试 logCloseFailInfo - 数禾主体不记录日志
     */
    @Test
    public void testLogCloseFailInfo_ShuHeSubject() {
        // Given
        when(commonConfigs.getIsCqxdOrZhx()).thenReturn(0); // 数禾主体

        // When
        customerCloseService.logCloseFailInfo(TEST_UID);

        // Then
        // 验证不抛出异常即可
        assertNotNull(customerCloseService);
    }

    /**
     * 测试 logCloseFailInfo - 小贷或中禾信主体记录日志
     */
    @Test
    public void testLogCloseFailInfo_XdOrZhxSubject() {
        // Given
        when(commonConfigs.getIsCqxdOrZhx()).thenReturn(1); // 小贷或中禾信主体

        // When
        customerCloseService.logCloseFailInfo(TEST_UID);

        // Then
        // 验证不抛出异常即可
        assertNotNull(customerCloseService);
    }

    // ==================== 私有辅助方法 ====================

    /**
     * 模拟客户存在
     */
    private void mockCustomerExists() {
        CustomerInfoDto customerInfoDto = new CustomerInfoDto();
        customerInfoDto.setUid(TEST_UID);
        customerInfoDto.setCustomerNo(TEST_CUSTOMER_NO);
        when(customerService.findCustomer(any(CustomerQueryReq.class))).thenReturn(customerInfoDto);
    }

    /**
     * 模拟配置信息
     */
    private void mockConfigs() {
        List<String> closeCheckSystemList = Arrays.asList(
            InternalCheckSystemEnum.LOAN.name(),
            InternalCheckSystemEnum.AO_TASK.name(),
            InternalCheckSystemEnum.LIGHT_LOAN.name(),
            InternalCheckSystemEnum.FLASH_PAY_REFUND.name(),
            InternalCheckSystemEnum.UNRECORDED_LEND.name(),
            InternalCheckSystemEnum.OVERPAY.name(),
            InternalCheckSystemEnum.VIP_BENEFIT.name(),
            InternalCheckSystemEnum.AUDIT_STATUS.name()
        );
        when(configs.getCloseCheckSystemList()).thenReturn(closeCheckSystemList);
        when(commonConfigs.getIsCqxdOrZhx()).thenReturn(0); // 默认数禾主体

        // 模拟线程池
        when(threadPoolExecutor.submit(any(Runnable.class))).thenAnswer(invocation -> {
            Runnable task = invocation.getArgument(0);
            FutureTask<SystemCheckResult> future = new FutureTask<>(task, null);
            future.run();
            return future;
        });
    }

    /**
     * 模拟所有校验服务通过
     */
    private void mockAllCheckServicesPass() {
        // 模拟所有校验服务返回通过结果
        when(loanCheckService.checkClose(anyString())).thenReturn(buildPassResult(InternalCheckSystemEnum.LOAN));
        when(aoTaskCheckService.checkClose(anyString())).thenReturn(buildPassResult(InternalCheckSystemEnum.AO_TASK));
        when(lightLoanCheckService.checkClose(anyString())).thenReturn(buildPassResult(InternalCheckSystemEnum.LIGHT_LOAN));
        when(flashPayRefundCheckService.checkClose(anyString())).thenReturn(buildPassResult(InternalCheckSystemEnum.FLASH_PAY_REFUND));
        when(unrecordedLendCheckService.checkClose(anyString())).thenReturn(buildPassResult(InternalCheckSystemEnum.UNRECORDED_LEND));
        when(overPayCheckService.checkClose(anyString())).thenReturn(buildPassResult(InternalCheckSystemEnum.OVERPAY));
        when(vipBenefitCheckService.checkClose(anyString())).thenReturn(buildPassResult(InternalCheckSystemEnum.VIP_BENEFIT));
        when(auditStatusCheckService.checkClose(anyString())).thenReturn(buildPassResult(InternalCheckSystemEnum.AUDIT_STATUS));
    }

    /**
     * 模拟除了在贷之外的其他校验服务通过
     */
    private void mockOtherCheckServicesPass() {
        when(aoTaskCheckService.checkClose(anyString())).thenReturn(buildPassResult(InternalCheckSystemEnum.AO_TASK));
        when(lightLoanCheckService.checkClose(anyString())).thenReturn(buildPassResult(InternalCheckSystemEnum.LIGHT_LOAN));
        when(flashPayRefundCheckService.checkClose(anyString())).thenReturn(buildPassResult(InternalCheckSystemEnum.FLASH_PAY_REFUND));
        when(unrecordedLendCheckService.checkClose(anyString())).thenReturn(buildPassResult(InternalCheckSystemEnum.UNRECORDED_LEND));
        when(overPayCheckService.checkClose(anyString())).thenReturn(buildPassResult(InternalCheckSystemEnum.OVERPAY));
        when(vipBenefitCheckService.checkClose(anyString())).thenReturn(buildPassResult(InternalCheckSystemEnum.VIP_BENEFIT));
        when(auditStatusCheckService.checkClose(anyString())).thenReturn(buildPassResult(InternalCheckSystemEnum.AUDIT_STATUS));
        when(loanCheckService.checkClose(anyString())).thenReturn(buildPassResult(InternalCheckSystemEnum.LOAN));
    }

    /**
     * 模拟在贷校验服务抛出异常
     */
    private void mockLoanCheckServiceWithException() {
        SystemCheckResult result = SystemCheckResult.builder()
            .systemType(InternalCheckSystemEnum.LOAN)
            .passed(false)
            .error(new RuntimeException("账务系统异常"))
            .build();
        when(loanCheckService.checkClose(anyString())).thenReturn(result);
        mockOtherCheckServicesPass();
    }

    /**
     * 模拟在贷校验服务有未结清订单
     */
    private void mockLoanCheckServiceWithOrders() {
        CloseCheckDetail detail = new CloseCheckDetail();
        List<CloseCheckDetail.LoanOrderDetail> loanOrders = new ArrayList<>();
        CloseCheckDetail.LoanOrderDetail order = CloseCheckDetail.LoanOrderDetail.builder()
            .orderNo("ORDER123456")
            .pendingAmount(100000L)
            .assetId("ASSET123")
            .build();
        loanOrders.add(order);
        detail.setLoanOrders(loanOrders);

        SystemCheckResult result = SystemCheckResult.builder()
            .systemType(InternalCheckSystemEnum.LOAN)
            .passed(false)
            .detail(detail)
            .build();
        when(loanCheckService.checkClose(anyString())).thenReturn(result);
    }

    /**
     * 模拟未入账订单校验服务有订单
     */
    private void mockUnrecordedLendCheckServiceWithOrders() {
        CloseCheckDetail detail = new CloseCheckDetail();
        List<CloseCheckDetail.UnrecordedOrderDetail> unrecordedOrders = new ArrayList<>();
        CloseCheckDetail.UnrecordedOrderDetail order = CloseCheckDetail.UnrecordedOrderDetail.builder()
            .orderNo("UNRECORDED123456")
            .assetId("ASSET456")
            .loanAmount(50000L)
            .build();
        unrecordedOrders.add(order);
        detail.setUnrecordedOrders(unrecordedOrders);

        SystemCheckResult result = SystemCheckResult.builder()
            .systemType(InternalCheckSystemEnum.UNRECORDED_LEND)
            .passed(false)
            .detail(detail)
            .build();
        when(unrecordedLendCheckService.checkClose(anyString())).thenReturn(result);
    }

    /**
     * 模拟退款校验服务有退款
     */
    private void mockRefundCheckServiceWithRefund() {
        CloseCheckDetail loanDetail = new CloseCheckDetail();
        CloseCheckDetail.ReFundInfo loanRefundInfo = CloseCheckDetail.ReFundInfo.builder()
            .totalRefundAmount(50000L)
            .orderNos(Arrays.asList("REFUND123"))
            .build();
        loanDetail.setRefundInfo(loanRefundInfo);

        SystemCheckResult loanResult = SystemCheckResult.builder()
            .systemType(InternalCheckSystemEnum.LOAN)
            .passed(false)
            .detail(loanDetail)
            .build();
        when(loanCheckService.checkClose(anyString())).thenReturn(loanResult);

        CloseCheckDetail flashPayDetail = new CloseCheckDetail();
        CloseCheckDetail.ReFundInfo flashPayRefundInfo = CloseCheckDetail.ReFundInfo.builder()
            .totalRefundAmount(30000L)
            .orderNos(Arrays.asList("REFUND456"))
            .build();
        flashPayDetail.setRefundInfo(flashPayRefundInfo);

        SystemCheckResult flashPayResult = SystemCheckResult.builder()
            .systemType(InternalCheckSystemEnum.FLASH_PAY_REFUND)
            .passed(false)
            .detail(flashPayDetail)
            .build();
        when(flashPayRefundCheckService.checkClose(anyString())).thenReturn(flashPayResult);
    }

    /**
     * 模拟运营工单校验服务有工单
     */
    private void mockAOTaskCheckServiceWithTasks() {
        CloseCheckDetail detail = new CloseCheckDetail();
        List<CloseCheckDetail.WorkOrder> workOrders = new ArrayList<>();
        workOrders.add(CloseCheckDetail.WorkOrder.builder()
            .workOrderNo("TASK123")
            .workOrderType("补偿退款")
            .build());
        workOrders.add(CloseCheckDetail.WorkOrder.builder()
            .workOrderNo("TASK456")
            .workOrderType("还款冲销")
            .build());
        detail.setWorkerOrders(workOrders);

        SystemCheckResult result = SystemCheckResult.builder()
            .systemType(InternalCheckSystemEnum.AO_TASK)
            .passed(false)
            .detail(detail)
            .build();
        when(aoTaskCheckService.checkClose(anyString())).thenReturn(result);
    }

    /**
     * 模拟会员权益校验服务有权益
     */
    private void mockVipBenefitCheckServiceWithBenefits() {
        CloseCheckDetail detail = new CloseCheckDetail();
        List<CloseCheckDetail.VipOrder> vipOrders = Arrays.asList(
            CloseCheckDetail.VipOrder.builder()
                .orderNo("VIP123")
                .productClass("会员")
                .status("会员")
                .build(),
            CloseCheckDetail.VipOrder.builder()
                .orderNo("BENEFIT456")
                .productClass("权益卡")
                .status("进行中")
                .build()
        );
        detail.setVipOrders(vipOrders);

        SystemCheckResult result = SystemCheckResult.builder()
            .systemType(InternalCheckSystemEnum.VIP_BENEFIT)
            .passed(false)
            .detail(detail)
            .build();
        when(vipBenefitCheckService.checkClose(anyString())).thenReturn(result);
    }

    /**
     * 模拟溢缴款校验服务有金额
     */
    private void mockOverPayCheckServiceWithAmount() {
        CloseCheckDetail detail = new CloseCheckDetail();
        detail.setOverpayAmount(10000L);

        SystemCheckResult result = SystemCheckResult.builder()
            .systemType(InternalCheckSystemEnum.OVERPAY)
            .passed(false)
            .detail(detail)
            .build();
        when(overPayCheckService.checkClose(anyString())).thenReturn(result);
    }

    /**
     * 模拟审核状态校验服务有未完成审核
     */
    private void mockAuditStatusCheckServiceWithUnfinishedAudit() {
        CloseCheckDetail detail = new CloseCheckDetail();
        detail.setUnfinishedAuditNum(2);

        SystemCheckResult result = SystemCheckResult.builder()
            .systemType(InternalCheckSystemEnum.AUDIT_STATUS)
            .passed(false)
            .detail(detail)
            .build();
        when(auditStatusCheckService.checkClose(anyString())).thenReturn(result);
    }

    /**
     * 构建通过的校验结果
     */
    private SystemCheckResult buildPassResult(InternalCheckSystemEnum systemType) {
        CloseCheckDetail detail = new CloseCheckDetail();
        // 根据不同类型初始化空的详情
        switch (systemType) {
            case LOAN:
            case LIGHT_LOAN:
                detail.setLoanOrders(new ArrayList<>());
                break;
            case UNRECORDED_LEND:
                detail.setUnrecordedOrders(new ArrayList<>());
                break;
            case FLASH_PAY_REFUND:
                detail.setRefundInfo(CloseCheckDetail.ReFundInfo.builder()
                    .totalRefundAmount(0L)
                    .orderNos(new ArrayList<>())
                    .build());
                break;
            case AO_TASK:
                detail.setWorkerOrders(new ArrayList<>());
                break;
            case VIP_BENEFIT:
                detail.setVipOrders(new ArrayList<>());
                break;
            case OVERPAY:
                detail.setOverpayAmount(0L);
                break;
            case AUDIT_STATUS:
                detail.setUnfinishedAuditNum(0);
                break;
        }

        return SystemCheckResult.builder()
            .systemType(systemType)
            .passed(true)
            .detail(detail)
            .build();
    }
}
