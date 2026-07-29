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
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * 测试类：NwdBindCardConvertServiceImpl#exceptionConvert (JUnit 4版本)
 */
@RunWith(MockitoJUnitRunner.class)
public class NwdBindCardConvertServiceImplTest {

    private NwdBindCardConvertServiceImpl convertService;

    @Mock
    private Request request;

    @Before
    public void setUp() {
        convertService = spy(new NwdBindCardConvertServiceImpl());
    }

    /**
     * 测试用例 TC01: 输入 ParamCheckException
     */
    @Test
    public void testExceptionConvert_ParamCheckException() {
        // 准备数据
        String errorMsg = "参数校验失败";
        ParamCheckException exception = new ParamCheckException(errorMsg);

        // 调用方法
        Response response = convertService.exceptionConvert(exception, request);

        // 验证结果
        assertNotNull(response);
        assertTrue(response instanceof NwdResponse);
        NwdResponse bindCardResponse = (NwdResponse) response;
        assertEquals(NwdResCode.PARAM_ERROR.getCode(), bindCardResponse.getCode());
        assertEquals(errorMsg, bindCardResponse.getMessage());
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

        // 调用方法
        Response response = convertService.exceptionConvert(exception, request);

        // 验证结果
        assertNotNull(response);
        assertTrue(response instanceof NwdResponse);
        NwdBindCardResponse bindCardResponse = ((NwdResponse<NwdBindCardResponse>) response).getPayload();
        assertEquals(NwdSigningCardStatus.BIND_CARD_ERROR.getCode(), bindCardResponse.getStatus());
        assertEquals(errorMsg, bindCardResponse.getDesc());
    }

    /**
     * 测试用例 TC03: 输入 ServiceException 且无 errorMessage
     */
    @Test
    public void testExceptionConvert_ServiceException_WithoutErrorMessage() {
        // 准备数据
        ServiceException exception = new ServiceException();

        // 调用方法
        Response response = convertService.exceptionConvert(exception, request);

        // 验证结果
        assertNotNull(response);
        assertTrue(response instanceof NwdResponse);
        NwdBindCardResponse bindCardResponse = ((NwdResponse<NwdBindCardResponse>) response).getPayload();
        assertEquals(NwdSigningCardStatus.BIND_CARD_ERROR.getCode(), bindCardResponse.getStatus());
        assertEquals(NwdSigningCardStatus.BIND_CARD_ERROR.getMsg(), bindCardResponse.getDesc());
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

        // 调用方法
        Response response = convertService.exceptionConvert(exception, request);

        // 验证结果
        assertNotNull(response);
        assertTrue(response instanceof NwdResponse);
        NwdBindCardResponse bindCardResponse = ((NwdResponse<NwdBindCardResponse>) response).getPayload();
        assertEquals(NwdSigningCardStatus.BIND_CARD_ERROR.getCode(), bindCardResponse.getStatus());
        assertEquals(errorMsg, bindCardResponse.getDesc());
    }

    /**
     * 测试用例 TC05: 输入 BizException 且无 errorMessage
     */
    @Test
    public void testExceptionConvert_BizException_WithoutErrorMessage() {
        // 准备数据
        BizException exception = new BizException();

        // 调用方法
        Response response = convertService.exceptionConvert(exception, request);

        // 验证结果
        assertNotNull(response);
        assertTrue(response instanceof NwdResponse);
        NwdBindCardResponse bindCardResponse = ((NwdResponse<NwdBindCardResponse>) response).getPayload();
        assertEquals(NwdSigningCardStatus.BIND_CARD_ERROR.getCode(), bindCardResponse.getStatus());
        assertEquals(NwdSigningCardStatus.BIND_CARD_ERROR.getMsg(), bindCardResponse.getDesc());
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
