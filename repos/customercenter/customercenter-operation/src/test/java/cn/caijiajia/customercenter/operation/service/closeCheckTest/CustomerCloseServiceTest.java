package cn.caijiajia.customercenter.operation.service.closeCheckTest;

import cn.caijiajia.customercenter.base.configuration.CommonConfigs;
import cn.caijiajia.customercenter.base.enums.CustomerInfoType;
import cn.caijiajia.customercenter.base.req.customer.CustomerQueryReq;
import cn.caijiajia.customercenter.base.resp.customer.CustomerInfoDto;
import cn.caijiajia.customercenter.customer.service.ICustomerService;
import cn.caijiajia.customercenter.operation.bo.close.SystemCheckResult;
import cn.caijiajia.customercenter.operation.configuration.CustomerCenterOperationConfigs;
import cn.caijiajia.customercenter.operation.enums.InternalCheckSystemEnum;
import cn.caijiajia.customercenter.operation.service.CustomerCloseService;
import cn.caijiajia.customercenter.operation.service.close.*;
import cn.caijiajia.customeroperation.common.enums.CodeEnum;
import cn.caijiajia.customeroperation.common.resp.CustomerCloseCheckResult;
import cn.caijiajia.framework.exceptions.CjjException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 功能描述：注销校验单元测试
 *
 * @author 陈敬轩
 * @date 2025/8/3 17:08
 */
class CustomerCloseServiceTest {

    @Mock
    private AuditStatusCheckService auditStatusCheckService;

    @Mock
    private LightLoanCheckService LightLoanCheckService;

    @Mock
    private AOTaskCheckService aoTaskCheckService;

    @Mock
    private FlashPayRefundCheckService flashPayRefundCheckService;

    @Mock
    private LoanCheckService loanCheckService;

    @Mock
    private OverPayCheckService overPayCheckService;

    @Mock
    private VipBenefitCheckService vipBenefitCheckService;

    @Mock
    private ICustomerService customerService;

    @Mock
    private CustomerCenterOperationConfigs configs;

    @Mock
    private CommonConfigs commonConfigs;

    @Mock
    private ThreadPoolTaskExecutor threadPoolExecutor;

    @InjectMocks
    private CustomerCloseService customerCloseService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        // 使用反射设置私有静态字段
        try {
            // 初始化checkServiceMap
            java.lang.reflect.Field checkServiceMapField = CustomerCloseService.class.getDeclaredField("checkServiceMap");
            checkServiceMapField.setAccessible(true);
            LinkedHashMap<InternalCheckSystemEnum, CloseCheckServiceInterface> checkServiceMap =
                    (LinkedHashMap<InternalCheckSystemEnum, CloseCheckServiceInterface>) checkServiceMapField.get(null);
            if (checkServiceMap == null) {
                checkServiceMap = new LinkedHashMap<>();
                checkServiceMapField.set(null, checkServiceMap);
            }
            checkServiceMap.clear();
            checkServiceMap.put(InternalCheckSystemEnum.LOAN, loanCheckService);
            checkServiceMap.put(InternalCheckSystemEnum.FLASH_PAY_REFUND, flashPayRefundCheckService);
            checkServiceMap.put(InternalCheckSystemEnum.OVERPAY, overPayCheckService);
            checkServiceMap.put(InternalCheckSystemEnum.VIP_BENEFIT, vipBenefitCheckService);
            checkServiceMap.put(InternalCheckSystemEnum.LIGHT_LOAN, LightLoanCheckService);
            checkServiceMap.put(InternalCheckSystemEnum.AO_TASK, aoTaskCheckService);
            checkServiceMap.put(InternalCheckSystemEnum.AUDIT_STATUS, auditStatusCheckService);
        } catch (Exception e) {
            fail("Failed to set up checkServiceMap: " + e.getMessage());
        }
    }

    @Test
    void testCheckCloseCustomer_Success() {
        // 准备测试数据
        String uid = "testUid";
        List<String> closeCheckSystemList = Arrays.asList("LOAN", "LIGHT_LOAN");

        CustomerInfoDto customerInfo = new CustomerInfoDto();
        customerInfo.setCustomerNo("CUST001");

        SystemCheckResult loanCheckResult = SystemCheckResult.builder()
                .systemType(InternalCheckSystemEnum.LOAN)
                .build();
        loanCheckResult.markAsPassed();

        SystemCheckResult lightLoanCheckResult = SystemCheckResult.builder()
                .systemType(InternalCheckSystemEnum.LIGHT_LOAN)
                .build();
        lightLoanCheckResult.markAsPassed();

        // 创建模拟的Future对象
        Future<SystemCheckResult> loanFuture = mock(Future.class);
        Future<SystemCheckResult> lightLoanFuture = mock(Future.class);

        try {
            when(loanFuture.get()).thenReturn(loanCheckResult);
            when(lightLoanFuture.get()).thenReturn(lightLoanCheckResult);
        } catch (Exception e) {
            fail("Failed to setup Future mock: " + e.getMessage());
        }

        // 模拟依赖行为
        when(configs.getCloseCheckSystemList()).thenReturn(closeCheckSystemList);
        when(customerService.findCustomer(any(CustomerQueryReq.class))).thenReturn(customerInfo);
        when(threadPoolExecutor.submit(any(Callable.class)))
                .thenReturn(loanFuture)
                .thenReturn(lightLoanFuture);
        when(loanCheckService.checkClose(uid)).thenReturn(loanCheckResult);

        // 执行测试
        CustomerCloseCheckResult result = customerCloseService.checkCloseCustomer(uid);

        // 验证结果
        assertNotNull(result);
        assertNotNull(result.getCloseCheckDetail());
        assertNotNull(result.getCloseCheckItems());
        assertFalse(result.getCloseCheckItems().isEmpty());
        assertTrue(result.getCloseCheckPassed());

        // 验证依赖调用
        verify(customerService, times(1)).findCustomer(any(CustomerQueryReq.class));
        verify(threadPoolExecutor, times(2)).submit(any(Callable.class));
    }

    @Test
    void testCheckCloseCustomer_CustomerNotExist() {
        // 准备测试数据
        String uid = "testUid";

        // 模拟依赖行为
        when(customerService.findCustomer(any(CustomerQueryReq.class))).thenReturn(null);

        // 执行测试并验证异常
        CjjException exception = assertThrows(CjjException.class, () -> {
            customerCloseService.checkCloseCustomer(uid);
        });

        assertEquals(CodeEnum.CUSTOMER_NOT_EXIST.getCode(), exception.getCode());

        // 验证依赖调用
        verify(customerService, times(1)).findCustomer(any(CustomerQueryReq.class));
    }

    @Test
    void testCheckCloseCustomer_CustomerNoBlank() {
        // 准备测试数据
        String uid = "testUid";
        CustomerInfoDto customerInfo = new CustomerInfoDto();
        customerInfo.setCustomerNo(""); // 空客户号

        // 模拟依赖行为
        when(customerService.findCustomer(any(CustomerQueryReq.class))).thenReturn(customerInfo);

        // 执行测试并验证异常
        CjjException exception = assertThrows(CjjException.class, () -> {
            customerCloseService.checkCloseCustomer(uid);
        });

        assertEquals(CodeEnum.CUSTOMER_NOT_EXIST.getCode(), exception.getCode());

        // 验证依赖调用
        verify(customerService, times(1)).findCustomer(any(CustomerQueryReq.class));
    }


    @Test
    void testExecuteSystemCloseCheckParallel() throws Exception {
        // 准备测试数据
        String uid = "testUid";
        List<String> closeCheckSystemList = Arrays.asList("LOAN");

        SystemCheckResult loanCheckResult = SystemCheckResult.builder()
                .systemType(InternalCheckSystemEnum.LOAN)
                .build();
        loanCheckResult.markAsPassed();

        // 创建模拟的Future对象
        Future<SystemCheckResult> loanFuture = mock(Future.class);
        when(loanFuture.get()).thenReturn(loanCheckResult);

        // 模拟依赖行为
        when(configs.getCloseCheckSystemList()).thenReturn(closeCheckSystemList);
        when(threadPoolExecutor.submit(any(Callable.class))).thenReturn(loanFuture);
        when(loanCheckService.checkClose(uid)).thenReturn(loanCheckResult);

        // 通过反射调用私有方法
        java.lang.reflect.Method method = CustomerCloseService.class.getDeclaredMethod(
                "executeSystemCloseCheckParallel", String.class);
        method.setAccessible(true);
        List<Future<SystemCheckResult>> result = (List<Future<SystemCheckResult>>) method.invoke(customerCloseService, uid);

        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.size()); // 只有LOAN系统在checkServiceMap中且在配置列表中

        // 验证依赖调用
        verify(threadPoolExecutor, times(1)).submit(any(Callable.class));
    }

    @Test
    void testCheckIfCustomerExist_Success() {
        // 准备测试数据
        String uid = "testUid";
        CustomerInfoDto customerInfo = new CustomerInfoDto();
        customerInfo.setCustomerNo("CUST001");

        // 模拟依赖行为
        when(customerService.findCustomer(any(CustomerQueryReq.class))).thenReturn(customerInfo);

        // 通过反射调用私有方法
        assertDoesNotThrow(() -> {
            java.lang.reflect.Method method = CustomerCloseService.class.getDeclaredMethod(
                    "checkIfCustomerExist", String.class);
            method.setAccessible(true);
            method.invoke(customerCloseService, uid);
        });

        // 验证依赖调用
        ArgumentCaptor<CustomerQueryReq> captor = ArgumentCaptor.forClass(CustomerQueryReq.class);
        verify(customerService, times(1)).findCustomer(captor.capture());

        CustomerQueryReq capturedReq = captor.getValue();
        assertNotNull(capturedReq);
        assertTrue(capturedReq.getCustomerInfoTypeSet().contains(CustomerInfoType.MAIN_INFO));
        assertEquals(uid, capturedReq.getUid());
    }

    @Test
    void testCheckIfCustomerExist_CustomerNotExist() {
        // 准备测试数据
        String uid = "testUid";

        // 模拟依赖行为
        when(customerService.findCustomer(any(CustomerQueryReq.class))).thenReturn(null);

        // 直接测试公有方法 checkCloseCustomer，它会调用 checkIfCustomerExist
        CjjException exception = assertThrows(CjjException.class, () -> {
            customerCloseService.checkCloseCustomer(uid);
        });

        assertEquals(CodeEnum.CUSTOMER_NOT_EXIST.getCode(), exception.getCode());

        // 验证依赖调用
        verify(customerService, times(1)).findCustomer(any(CustomerQueryReq.class));
    }
}
