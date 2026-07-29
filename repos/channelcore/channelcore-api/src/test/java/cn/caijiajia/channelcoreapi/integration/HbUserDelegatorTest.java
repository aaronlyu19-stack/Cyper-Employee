package cn.caijiajia.channelcoreapi.integration;

import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.integration.user.impl.HbUserDelegator;
import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.user.feignclient.UserFeignClient;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

/**
 * 描述: HbUserDelegator测试类
 *
 * @author liuchenglong
 * @date 2025-05-29 18:25
 */
@ExtendWith(MockitoExtension.class)
class HbUserDelegatorTest {

    @InjectMocks
    private HbUserDelegator hbUserDelegator;

    @Mock
    private UserFeignClient userFeignClient;

    @Test
    void testNotUserMobileRegisterTimeOverLimit() {
        String errorMessage = "{\"code\":6000,\"errorLevel\":\"1\",\"message\":\"异常信息\",\"status\":422}";
        when(userFeignClient.openLogin(anyString())).thenThrow(new HttpClientException(errorMessage));
        ApiBizException apiBizException = assertThrows(
                ApiBizException.class,
                () -> hbUserDelegator.openLogin("channel", "mobile")
        );
        assertEquals(apiBizException.getErrorCode(), ResponseEnum.CALL_EXTERNAL_ERROR.getCode());
    }

    @Test
    void testUserMobileRegisterTimeOverLimit() {
        String errorMessage = "{\"code\":6074,\"errorLevel\":\"1\",\"message\":\"该手机号注册次数超限，请更换号码后重试\",\"status\":422}";
        when(userFeignClient.openLogin(anyString())).thenThrow(new HttpClientException(errorMessage));
        ApiBizException apiBizException = assertThrows(
                ApiBizException.class,
                () -> hbUserDelegator.openLogin("channel", "mobile")
        );
        assertEquals(apiBizException.getErrorCode(), ResponseEnum.USER_MOBILE_REGISTER_TIME_OVER_LIMIT.getCode());
    }
}
