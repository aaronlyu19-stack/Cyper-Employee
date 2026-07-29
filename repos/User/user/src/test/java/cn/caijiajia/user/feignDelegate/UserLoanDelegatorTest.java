package cn.caijiajia.user.feignDelegate;

import cn.caijiajia.user.BaseTest;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.ArgumentMatchers.any;

@RunWith(MockitoJUnitRunner.class)
public class UserLoanDelegatorTest extends BaseTest {

    @InjectMocks
    private UserLoanDelegator userLoanDelegator;
    @Mock
    private UserLoanFeignDelegator userLoanFeignDelegator;

    @Test
    public void createLatteUser() {
        try {
            PowerMockito.doNothing().when(userLoanFeignDelegator).createLatteUser(any());
            userLoanDelegator.createLatteUser(uid(), mobile(), deviceInfo());
        } catch (Exception e) {
            Assert.fail(e.getMessage());
        }
    }

    @Test
    public void latteLogin() {
        try {
            PowerMockito.doNothing().when(userLoanFeignDelegator).latteLogin(any());
            userLoanDelegator.latteLogin(uid(), mobile(), deviceInfo());
        } catch (Exception e) {
            Assert.fail(e.getMessage());
        }
    }
}
