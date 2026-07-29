package cn.caijiajia.customercenter.customer.verify.items;


import base.BaseMockTest;
import cn.caijiajia.customercenter.base.enums.CertificateType;
import cn.caijiajia.customercenter.base.enums.CodeEnum;
import cn.caijiajia.customercenter.base.enums.CustomerRealnameStatus;
import cn.caijiajia.customercenter.base.util.ExceptionUtil;
import cn.caijiajia.customercenter.customer.configuration.CustomerConfigs;
import cn.caijiajia.customercenter.customer.po.CustomerMainInfo;
import cn.caijiajia.customercenter.customer.service.ICustomerMainService;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.mockito.Mockito.*;


/**
 * 功能:
 *
 * @author 刘豪
 * @date 2025/9/3
 */
public class CertificateNoExistVerifyItemTest extends BaseMockTest {

    // 被测试的类实例
    @InjectMocks
    private CertificateNoExistVerifyItem verifyItem;

    // 需要被Mock的依赖
    @Mock
    private ICustomerMainService customerMainService;

    @Mock
    private CustomerConfigs customerConfigs;

    // 测试用常量
    private static final CertificateType CERT_TYPE = CertificateType.ID_CARD;
    private static final String CERT_NO = "123456789012345678";
    private static final String UID_CURRENT = "uid_current";
    private static final String UID_OTHER = "uid_other";

    @Before
    public void setUp() {
        // 默认配置时间为60分钟
        when(customerConfigs.getCustomerCreateBeforeTimeVerify()).thenReturn(60);
    }

    /**
     * TC001: 证件号不存在，预期不抛出异常
     */
    @Test
    public void verify_ShouldPass_WhenCertificateNoDoesNotExist() {
        // Arrange: 模拟服务返回null
        when(customerMainService.findCustomer(CERT_TYPE, CERT_NO)).thenReturn(null);
        when(customerMainService.findCustomerByCertificateNo(CERT_TYPE, CERT_NO)).thenReturn(new ArrayList<>());

        // Act: 调用被测方法，不应抛出异常
        verifyItem.verify(CERT_TYPE, CERT_NO, UID_CURRENT);

        // Assert: 验证方法被调用
        verify(customerMainService, times(1)).findCustomer(CERT_TYPE, CERT_NO);
        verify(customerMainService, times(1)).findCustomerByCertificateNo(CERT_TYPE, CERT_NO);
    }

    /**
     * TC002: 证件号存在且属于当前用户，预期不抛出异常
     */
    @Test
    public void verify_ShouldPass_WhenCertificateNoBelongsToCurrentUser() {
        // Arrange: 创建一个属于当前用户的客户信息
        CustomerMainInfo existingCustomer = CustomerMainInfo.builder()
                .uid(UID_CURRENT)
                .certificateType(CERT_TYPE.name())
                .certificateNo(CERT_NO)
                .createdAt(new Date())  // 添加创建时间
                .realname(CustomerRealnameStatus.REALNAME.getCode())  // 已实名
                .build();
        when(customerMainService.findCustomer(CERT_TYPE, CERT_NO)).thenReturn(existingCustomer);
        when(customerMainService.findCustomerByCertificateNo(CERT_TYPE, CERT_NO)).thenReturn(Lists.newArrayList(existingCustomer));

        // Act: 调用被测方法，不应抛出异常
        verifyItem.verify(CERT_TYPE, CERT_NO, UID_CURRENT);

        // Assert: 验证方法被调用
        verify(customerMainService, times(1)).findCustomer(CERT_TYPE, CERT_NO);
    }

    /**
     * TC003: 证件号存在且属于其他用户，预期抛出 CCVE_CERTIFICATE_NO_EXIST 异常
     */
    @Test(expected = CjjClientException.class)
    public void verify_ShouldThrowException_WhenCertificateNoBelongsToAnotherUser() {
        // Arrange: 创建一个属于其他用户的客户信息
        CustomerMainInfo existingCustomer = CustomerMainInfo.builder()
                .uid(UID_OTHER)
                .certificateType(CERT_TYPE.name())
                .certificateNo(CERT_NO)
                .build();
        when(customerMainService.findCustomer(CERT_TYPE, CERT_NO)).thenReturn(existingCustomer);

        // Act: 调用被测方法,期望抛出异常
        verifyItem.verify(CERT_TYPE, CERT_NO, UID_CURRENT);
    }

    /**
     * TC004: 存在一个近期创建的待实名客户，预期抛出 CCVE_CUSTOMER_REALNAMED_OCCUPY_ERROR 异常
     */
    @Test(expected = CjjClientException.class)
    public void verify_ShouldThrowException_WhenRecentUnrealnamedCustomerExists() {
        // Arrange: 创建一个近期创建且为待实名状态的客户
        CustomerMainInfo recentUnrealnamedCustomer = CustomerMainInfo.builder()
                .uid(UID_OTHER) // 不是当前用户
                .certificateType(CERT_TYPE.name())
                .certificateNo(CERT_NO)
                .realname(CustomerRealnameStatus.TO_REALNAME.getCode()) // 待实名
                .createdAt(new Date()) // 刚创建
                .build();

        when(customerMainService.findCustomer(CERT_TYPE, CERT_NO)).thenReturn(null); // 或者其他值，不影响此用例
        when(customerMainService.findCustomerByCertificateNo(CERT_TYPE, CERT_NO))
                .thenReturn(Lists.newArrayList(recentUnrealnamedCustomer));

        // Act: 调用被测方法,期望抛出异常
        verifyItem.verify(CERT_TYPE, CERT_NO, UID_CURRENT);
    }

    /**
     * TC005: 存在一个近期创建的非待实名客户，预期不抛出异常
     */
    @Test
    public void verify_ShouldPass_WhenRecentNonUnrealnamedCustomerExists() {
        // Arrange: 创建一个近期创建但已实名的客户
        CustomerMainInfo recentNamedCustomer = CustomerMainInfo.builder()
                .uid(UID_OTHER)
                .certificateType(CERT_TYPE.name())
                .certificateNo(CERT_NO)
                .realname(CustomerRealnameStatus.REALNAME.getCode()) // 已实名
                .createdAt(new Date())
                .build();

        when(customerMainService.findCustomer(CERT_TYPE, CERT_NO)).thenReturn(null);
        when(customerMainService.findCustomerByCertificateNo(CERT_TYPE, CERT_NO))
                .thenReturn(Lists.newArrayList(recentNamedCustomer));

        // Act: 调用被测方法，不应抛出异常
        verifyItem.verify(CERT_TYPE, CERT_NO, UID_CURRENT);

        // Assert: 验证方法被调用
        verify(customerMainService, times(1)).findCustomerByCertificateNo(CERT_TYPE, CERT_NO);
    }

    /**
     * TC006: 存在一个非近期创建的待实名客户，预期不抛出异常
     */
    @Test
    public void verify_ShouldPass_WhenOldUnrealnamedCustomerExists() {
        // Arrange: 创建一个很久以前创建的待实名客户
        CustomerMainInfo oldUnrealnamedCustomer = CustomerMainInfo.builder()
                .uid(UID_OTHER)
                .certificateType(CERT_TYPE.name())
                .certificateNo(CERT_NO)
                .realname(CustomerRealnameStatus.TO_REALNAME.getCode())
                .createdAt(new Date(System.currentTimeMillis() - 2L * 60 * 60 * 1000)) // 2小时前
                .build();

        when(customerMainService.findCustomer(CERT_TYPE, CERT_NO)).thenReturn(null);
        when(customerMainService.findCustomerByCertificateNo(CERT_TYPE, CERT_NO))
                .thenReturn(Lists.newArrayList(oldUnrealnamedCustomer));

        // Act: 调用被测方法，不应抛出异常
        verifyItem.verify(CERT_TYPE, CERT_NO, UID_CURRENT);

        // Assert: 验证方法被调用
        verify(customerMainService, times(1)).findCustomerByCertificateNo(CERT_TYPE, CERT_NO);
    }
}