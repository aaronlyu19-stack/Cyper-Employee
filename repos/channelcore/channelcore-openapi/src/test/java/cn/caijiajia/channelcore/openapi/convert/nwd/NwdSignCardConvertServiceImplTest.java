package cn.caijiajia.channelcore.openapi.convert.nwd;

import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.SigningCardRequest;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.openapi.constant.nwd.NwdResCode;
import cn.caijiajia.channelcore.openapi.constant.nwd.NwdSigningCardStatus;
import cn.caijiajia.channelcore.openapi.entity.nwd.NwdResponse;
import cn.caijiajia.channelcore.openapi.entity.nwd.NwdSigningCardResponse;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * 测试类：NwdSignCardConvertServiceImpl#exceptionConvert (JUnit 4版本)
 */
@RunWith(MockitoJUnitRunner.class)
public class NwdSignCardConvertServiceImplTest {

    private NwdSignCardConvertServiceImpl convertService;

    @Mock
    private Request request;

    @Before
    public void setUp() {
        convertService = new NwdSignCardConvertServiceImpl();
        // 使用 spy 来允许部分方法被 mock
        convertService = spy(convertService);
    }

    /**
     * 测试用例 TC01: 输入 ParamCheckException
     */
    @Test
    public void testExceptionConvert_ParamCheckException() {
        // 准备数据
        String errorMsg = "参数校验失败";
        ParamCheckException exception = new ParamCheckException(errorMsg);

        // Mock父类方法返回
        NwdResponse mockResponse = mock(NwdResponse.class);
        doReturn(mockResponse).when(convertService).error(NwdResCode.PARAM_ERROR, errorMsg);

        // 调用方法
        Response response = convertService.exceptionConvert(exception, request);

        // 验证结果
        assertNotNull(response);
        verify(convertService).error(NwdResCode.PARAM_ERROR, errorMsg);
    }

    /**
     * 测试用例 TC02: 输入 ServiceException 且有 errorMessage
     */
    @Test
    public void testExceptionConvert_ServiceException_WithErrorMessage() {
        // 准备数据
        String errorMsg = "服务异常";
        ServiceException exception = new ServiceException();
        exception.setErrorMessage(errorMsg);

        SigningCardRequest signingRequest = mock(SigningCardRequest.class);
        when(signingRequest.getRequestNo()).thenReturn("REQ123456");

        // 调用方法
        Response response = convertService.exceptionConvert(exception, signingRequest);

        // 验证结果
        assertNotNull(response);
        assertTrue(response instanceof NwdResponse);
        NwdSigningCardResponse payload = ((NwdResponse<NwdSigningCardResponse>) response).getPayload();
        assertEquals(NwdSigningCardStatus.CARD_ERROR.getCode(), payload.getStatus());
        assertEquals(errorMsg, payload.getDesc());
        assertTrue(payload.getNeedSms());
        assertEquals("REQ123456", payload.getSignNo());
    }

    /**
     * 测试用例 TC03: 输入 ServiceException 且无 errorMessage
     */
    @Test
    public void testExceptionConvert_ServiceException_WithoutErrorMessage() {
        // 准备数据
        ServiceException exception = new ServiceException();
        exception.setErrorMessage(null);

        SigningCardRequest signingRequest = mock(SigningCardRequest.class);
        when(signingRequest.getRequestNo()).thenReturn("REQ123456");

        // 调用方法
        Response response = convertService.exceptionConvert(exception, signingRequest);

        // 验证结果
        assertNotNull(response);
        assertTrue(response instanceof NwdResponse);
        NwdSigningCardResponse payload = ((NwdResponse<NwdSigningCardResponse>) response).getPayload();
        assertEquals(NwdSigningCardStatus.CARD_ERROR.getCode(), payload.getStatus());
        assertEquals(NwdSigningCardStatus.CARD_ERROR.getMsg(), payload.getDesc());
        assertTrue(payload.getNeedSms());
        assertEquals("REQ123456", payload.getSignNo());
    }

    /**
     * 测试用例 TC04: 输入 BizException 且有 errorMessage
     */
    @Test
    public void testExceptionConvert_BizException_WithErrorMessage() {
        // 准备数据
        String errorMsg = "业务异常";
        BizException exception = new BizException();
        exception.setErrorMessage(errorMsg);

        SigningCardRequest signingRequest = mock(SigningCardRequest.class);
        when(signingRequest.getRequestNo()).thenReturn("REQ123456");

        // 调用方法
        Response response = convertService.exceptionConvert(exception, signingRequest);

        // 验证结果
        assertNotNull(response);
        assertTrue(response instanceof NwdResponse);
        NwdSigningCardResponse payload = ((NwdResponse<NwdSigningCardResponse>) response).getPayload();
        assertEquals(NwdSigningCardStatus.CARD_ERROR.getCode(), payload.getStatus());
        assertEquals(errorMsg, payload.getDesc());
        assertTrue(payload.getNeedSms());
        assertEquals("REQ123456", payload.getSignNo());
    }

    /**
     * 测试用例 TC05: 输入 BizException 且无 errorMessage
     */
    @Test
    public void testExceptionConvert_BizException_WithoutErrorMessage() {
        // 准备数据
        BizException exception = new BizException();
        exception.setErrorMessage(null);

        SigningCardRequest signingRequest = mock(SigningCardRequest.class);
        when(signingRequest.getRequestNo()).thenReturn("REQ123456");

        // 调用方法
        Response response = convertService.exceptionConvert(exception, signingRequest);

        // 验证结果
        assertNotNull(response);
        assertTrue(response instanceof NwdResponse);
        NwdSigningCardResponse payload = ((NwdResponse<NwdSigningCardResponse>) response).getPayload();
        assertEquals(NwdSigningCardStatus.CARD_ERROR.getCode(), payload.getStatus());
        assertEquals(NwdSigningCardStatus.CARD_ERROR.getMsg(), payload.getDesc());
        assertTrue(payload.getNeedSms());
        assertEquals("REQ123456", payload.getSignNo());
    }

    /**
     * 测试用例 TC06: 输入未知异常类型
     */
    @Test
    public void testExceptionConvert_UnknownException() {
        // 准备数据
        Exception unknownException = new Exception("未知异常");

        // 调用方法
        Response response = convertService.exceptionConvert(unknownException, request);

        // 验证结果
        assertNull(response);
    }
}
