
package cn.caijiajia.customercenter.customer.service;

import cn.caijiajia.customercenter.base.enums.PhoneTypeEnum;
import cn.caijiajia.customercenter.customer.repository.CustomerContactCollectionFixRepo;
import cn.caijiajia.customercenter.customer.repository.CustomerContactCollectionRepo;
import cn.caijiajia.customercenter.customer.service.datafix.CustomerOnceFixService;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.transaction.TransactionSystemException;

import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class CustomerOnceFixServiceTest {

    @InjectMocks
    private CustomerOnceFixService customerOnceFixService;

    @Mock
    private CustomerContactCollectionRepo customerContactCollectionRepo;

    @Mock
    private CustomerContactCollectionFixRepo customerContactCollectionFixRepo;

    private final String testUid = "testUid";
    private final PhoneTypeEnum testPhoneTypeEnum = PhoneTypeEnum.PHONE_TYPE_CONTACTS_1;

    @Before
    public void setUp() {
        // 在每个测试之前进行任何必要的设置
    }

    @Test
    public void contactCollectionStatusFix_NormalFix() {
        // 调用方法
        customerOnceFixService.contactCollectionStatusFix(testUid, testPhoneTypeEnum);

        // 验证 phoneTypeLatestFix 方法是否被正确调用
        verify(customerContactCollectionRepo, times(1)).phoneTypeLatestFix(testUid, testPhoneTypeEnum);

        // 验证 success 方法是否被正确调用
        verify(customerContactCollectionFixRepo, times(1)).success(testUid, testPhoneTypeEnum);
    }

    @Test(expected = TransactionSystemException.class)
    public void contactCollectionStatusFix_Exception_Rollback() {
        // 模拟 phoneTypeLatestFix 方法抛出异常
        doThrow(new RuntimeException("Test Exception")).when(customerContactCollectionRepo).phoneTypeLatestFix(testUid, testPhoneTypeEnum);

        try {
            // 调用方法
            customerOnceFixService.contactCollectionStatusFix(testUid, testPhoneTypeEnum);
            assert (false);
        } catch (Exception e) {
            assert (true);
        } finally {
            // 验证 phoneTypeLatestFix 方法是否被正确调用
            verify(customerContactCollectionRepo, times(1)).phoneTypeLatestFix(testUid, testPhoneTypeEnum);

            // 验证 success 方法是否没有被调用
            verify(customerContactCollectionFixRepo, times(0)).success(testUid, testPhoneTypeEnum);
        }
    }
}