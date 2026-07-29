package cn.caijiajia.channelcore.openapi.convert.nwd;

import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.openapi.constant.nwd.NwdQuotaStatus;
import cn.caijiajia.channelcore.openapi.entity.nwd.NwdCreditLimitResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.openapi.entity.nwd.NwdResponse;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;

import static org.junit.Assert.*;

/**
 * NwdCreditLimitConvertServiceImpl 单元测试类 (JUnit4版本)
 */
public class NwdCreditLimitConvertServiceImplTest {

    @InjectMocks
    private NwdCreditLimitConvertServiceImpl convertService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * 测试用例 TC001：throwable 为 null
     */
    @Test
    public void testExceptionConvert_WhenThrowableIsNull_ShouldReturnNull() {
        // Given
        Throwable throwable = null;
        Request request = new Request() {};

        // When
        Response response = convertService.exceptionConvert(throwable, request);

        // Then
        assertNull(response);
    }

    /**
     * 测试用例 TC002：throwable 为非 ServiceException 异常
     */
    @Test
    public void testExceptionConvert_WhenThrowableIsNotServiceException_ShouldReturnNull() {
        // Given
        Throwable throwable = new RuntimeException("普通异常");
        Request request = new Request() {};

        // When
        Response response = convertService.exceptionConvert(throwable, request);

        // Then
        assertNull(response);
    }

    /**
     * 测试用例 TC003：throwable 为 ServiceException，但错误码不是 SERVICE_DEGRADATION
     */
    @Test
    public void testExceptionConvert_WhenServiceExceptionButNotServiceDegradation_ShouldReturnNull() {
        // Given
        ServiceException serviceException = new ServiceException("C001", "参数错误");
        Request request = new Request() {};

        // When
        Response response = convertService.exceptionConvert(serviceException, request);

        // Then
        assertNull(response);
    }

    /**
     * 测试用例 TC004：throwable 为 ServiceException，错误码为 SERVICE_DEGRADATION
     */
    @Test
    public void testExceptionConvert_WhenServiceExceptionAndIsServiceDegradation_ShouldReturnInactiveResponse() {
        // Given
        ServiceException serviceException = new ServiceException(
                ChannelBusinessErrorEnum.SERVICE_DEGRADATION.getCode(), 
                "服务降级");
        Request request = new Request() {};

        // When
        Response response = convertService.exceptionConvert(serviceException, request);

        // Then
        assertNotNull(response);
        assertTrue(((NwdResponse<?>) response).getPayload() instanceof NwdCreditLimitResponse);
        NwdCreditLimitResponse creditResponse = (NwdCreditLimitResponse) ((NwdResponse<?>) response).getPayload();
        assertEquals(NwdQuotaStatus.INACTIVE.getCode(), creditResponse.getStatus());
    }
}
