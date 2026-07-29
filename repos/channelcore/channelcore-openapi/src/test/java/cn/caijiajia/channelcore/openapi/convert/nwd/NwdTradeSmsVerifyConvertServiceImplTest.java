package cn.caijiajia.channelcore.openapi.convert.nwd;

import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.openapi.constant.nwd.NwdResCode;
import cn.caijiajia.channelcore.openapi.constant.nwd.NwdSigningCardStatus;
import cn.caijiajia.channelcore.openapi.entity.nwd.NwdBindCardResponse;
import cn.caijiajia.channelcore.openapi.entity.nwd.NwdResponse;
import cn.caijiajia.channelcore.openapi.entity.nwd.NwdSigningCardResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * 测试类：NwdTradeSmsVerifyConvertServiceImpl#exceptionConvert
 */
class NwdTradeSmsVerifyConvertServiceImplTest {

    @InjectMocks
    private NwdTradeSmsVerifyConvertServiceImpl convertService;

    @Mock
    private Request request;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * 测试用例 TC01: 输入 ParamCheckException
     */
    @Test
    void testExceptionConvert_ParamCheckException() {
        // 准备数据
        String errorMsg = "参数校验失败";
        ParamCheckException exception = new ParamCheckException(errorMsg);

        // 调用方法
        Response response = convertService.exceptionConvert(exception, request);

        // 验证结果
        assertNotNull(response);
        assertTrue(response instanceof NwdResponse);
        NwdResponse signingCardResponse = (NwdResponse) response;
        assertEquals(NwdResCode.PARAM_ERROR.getCode(), signingCardResponse.getCode());
        assertEquals(errorMsg, signingCardResponse.getMessage());
    }

    /**
     * 测试用例 TC02: 输入 ServiceException 且有 errorMessage
     */
    @Test
    void testExceptionConvert_ServiceException_WithErrorMessage() {
        // 准备数据
        String errorMsg = "服务异常";
        ServiceException exception = new ServiceException();
        exception.setErrorMessage(errorMsg);

        // 调用方法
        Response response = convertService.exceptionConvert(exception, request);

        // 验证结果
        assertNotNull(response);
        assertTrue(response instanceof NwdResponse);
        NwdSigningCardResponse signingCardResponse = ((NwdResponse<NwdSigningCardResponse>) response).getPayload();
        assertEquals(NwdSigningCardStatus.TRADE_SIGN_CARD_ERROR.getCode(), signingCardResponse.getStatus());
        assertEquals(errorMsg, signingCardResponse.getDesc());
    }

    /**
     * 测试用例 TC03: 输入 ServiceException 且无 errorMessage
     */
    @Test
    void testExceptionConvert_ServiceException_WithoutErrorMessage() {
        // 准备数据
        ServiceException exception = new ServiceException();
        exception.setErrorMessage(null); // 明确设置为null

        // 调用方法
        Response response = convertService.exceptionConvert(exception, request);

        // 验证结果
        assertNotNull(response);
        assertTrue(response instanceof NwdResponse);
        NwdSigningCardResponse signingCardResponse = ((NwdResponse<NwdSigningCardResponse>) response).getPayload();
        assertEquals(NwdSigningCardStatus.TRADE_SIGN_CARD_ERROR.getCode(), signingCardResponse.getStatus());
        assertEquals(NwdSigningCardStatus.TRADE_SIGN_CARD_ERROR.getMsg(), signingCardResponse.getDesc());
    }

    /**
     * 测试用例 TC04: 输入 BizException 且有 errorMessage
     */
    @Test
    void testExceptionConvert_BizException_WithErrorMessage() {
        // 准备数据
        String errorMsg = "业务异常";
        BizException exception = new BizException();
        exception.setErrorMessage(errorMsg);

        // 调用方法
        Response response = convertService.exceptionConvert(exception, request);

        // 验证结果
        assertNotNull(response);
        assertTrue(response instanceof NwdResponse);
        NwdSigningCardResponse signingCardResponse = ((NwdResponse<NwdSigningCardResponse>) response).getPayload();
        assertEquals(NwdSigningCardStatus.TRADE_SIGN_CARD_ERROR.getCode(), signingCardResponse.getStatus());
        assertEquals(errorMsg, signingCardResponse.getDesc());
    }

    /**
     * 测试用例 TC05: 输入 BizException 且无 errorMessage
     */
    @Test
    void testExceptionConvert_BizException_WithoutErrorMessage() {
        // 准备数据
        BizException exception = new BizException();
        exception.setErrorMessage(null); // 明确设置为null

        // 调用方法
        Response response = convertService.exceptionConvert(exception, request);

        // 验证结果
        assertNotNull(response);
        assertTrue(response instanceof NwdResponse);
        NwdSigningCardResponse signingCardResponse = ((NwdResponse<NwdSigningCardResponse>) response).getPayload();
        assertEquals(NwdSigningCardStatus.TRADE_SIGN_CARD_ERROR.getCode(), signingCardResponse.getStatus());
        assertEquals(NwdSigningCardStatus.TRADE_SIGN_CARD_ERROR.getMsg(), signingCardResponse.getDesc());
    }

    /**
     * 测试用例 TC06: 输入未知异常类型
     */
    @Test
    void testExceptionConvert_UnknownException() {
        // 准备数据
        Exception unknownException = new Exception("未知异常");

        // 调用方法
        Response response = convertService.exceptionConvert(unknownException, request);

        // 验证结果
        assertNull(response);
    }
}
