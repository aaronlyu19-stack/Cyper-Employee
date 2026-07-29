package cn.caijiajia.channelcore.difference.bairong.exception;

import cn.caijiajia.channelcore.difference.bairong.PowerMockBaseTest;
import cn.caijiajia.channelcore.difference.bairong.entity.webvo.BairongInDTO;
import cn.caijiajia.channelcore.difference.bairong.entity.webvo.BairongOutDTO;
import cn.caijiajia.channelcore.difference.bairong.enums.RespBairongSysCode;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.module.remoting.rpc.restful.RestFullHandlerService;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.validation.BindingResult;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Unit test for BairongHttpExceptionHandlers
 */
public class BairongHttpExceptionHandlersTest extends PowerMockBaseTest {

    @InjectMocks
    private BairongHttpExceptionHandlers exceptionHandler;

    @Before
    public void setUp() {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.get().refreshRequest(BairongInDTO.builder().build());
        HttpReqContextLocal.get().setResponseHeaders(new HttpHeaders());
        HttpReqContextLocal.get().setResponseHttpStatus(HttpStatus.OK);
    }

    @After
    public void tearDown() {
        HttpReqContextLocal.clear();
    }

    /**
     * 测试场���：当HttpReqContextLocal中存在BairongOutDTO类型的响应时
     */
    @Test
    public void testHandleException_WithBairongOutDTOInContext() {
        // Arrange
        BairongOutDTO expectedResponse = BairongOutDTO.builder()
                .code(RespBairongSysCode.SUCCESS.getCode())
                .msg("预设响应")
                .data("{\"test\":\"data\"}")
                .build();

        HttpReqContextLocal.get().refreshArgument(RestFullHandlerService.HttpException_Conver_Response, expectedResponse);

        // Act
        ResponseEntity<Object> response = exceptionHandler.handleException(new RuntimeException("测试异常"));

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody() instanceof BairongOutDTO);
        BairongOutDTO actualResponse = (BairongOutDTO) response.getBody();
        assertEquals(expectedResponse.getCode(), actualResponse.getCode());
        assertEquals(expectedResponse.getMsg(), actualResponse.getMsg());
    }

    /**
     * 测试场景：当HttpReqContextLocal中存在非BairongOutDTO类型的响应对象时
     */
    @Test
    public void testHandleException_WithNonBairongOutDTOInContext() {
        // Arrange
        Map<String, String> customResponse = new HashMap<>();
        customResponse.put("status", "success");
        customResponse.put("message", "自定义响应");

        HttpReqContextLocal.get().refreshArgument(RestFullHandlerService.HttpException_Conver_Response, customResponse);

        // Act
        ResponseEntity<Object> response = exceptionHandler.handleException(new RuntimeException("测试异常"));

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody() instanceof BairongOutDTO);
        BairongOutDTO actualResponse = (BairongOutDTO) response.getBody();
        assertNotNull(actualResponse.getData());
        assertTrue(actualResponse.getData().contains("status"));
    }

    /**
     * 测试场景：处理BindException协议异常
     */
    @Test
    public void testHandleException_BindException() {
        // Arrange
        BindingResult bindingResult = mock(BindingResult.class);
        when(bindingResult.toString()).thenReturn("字段验证错误");
        BindException bindException = new BindException(bindingResult);

        // Act
        ResponseEntity<Object> response = exceptionHandler.handleException(bindException);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody() instanceof BairongOutDTO);
        BairongOutDTO actualResponse = (BairongOutDTO) response.getBody();
        assertEquals(RespBairongSysCode.ERROR_API.getCode(), actualResponse.getCode());
        assertTrue(actualResponse.getMsg().contains("字段验证错误"));
    }

    /**
     * 测试场景：处理HttpMediaTypeNotSupportedException协议异常
     */
    @Test
    public void testHandleException_HttpMediaTypeNotSupportedException() {
        // Arrange
        HttpMediaTypeNotSupportedException exception = new HttpMediaTypeNotSupportedException("不支持的媒体类型");

        // Act
        ResponseEntity<Object> response = exceptionHandler.handleException(exception);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody() instanceof BairongOutDTO);
        BairongOutDTO actualResponse = (BairongOutDTO) response.getBody();
        assertEquals(RespBairongSysCode.ERROR_API.getCode(), actualResponse.getCode());
    }

    /**
     * 测试场景：处理HttpMediaTypeNotAcceptableException协议异常
     */
    @Test
    public void testHandleException_HttpMediaTypeNotAcceptableException() {
        // Arrange
        HttpMediaTypeNotAcceptableException exception = new HttpMediaTypeNotAcceptableException("不可接受的媒体类型");

        // Act
        ResponseEntity<Object> response = exceptionHandler.handleException(exception);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody() instanceof BairongOutDTO);
        BairongOutDTO actualResponse = (BairongOutDTO) response.getBody();
        assertEquals(RespBairongSysCode.ERROR_API.getCode(), actualResponse.getCode());
    }

    /**
     * 测试场景：处理NoHandlerFoundException协议异常
     */
    @Test
    public void testHandleException_NoHandlerFoundException() {
        // Arrange
        NoHandlerFoundException exception = new NoHandlerFoundException("GET", "/test/path", new HttpHeaders());

        // Act
        ResponseEntity<Object> response = exceptionHandler.handleException(exception);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody() instanceof BairongOutDTO);
        BairongOutDTO actualResponse = (BairongOutDTO) response.getBody();
        assertEquals(RespBairongSysCode.ERROR_API.getCode(), actualResponse.getCode());
    }

    /**
     * 测试场景：处理BizException业务异常
     */
    @Test
    public void testHandleException_BizException() {
        // Arrange
        BizException bizException = new BizException("ERR001", "业务异常消息");

        // Act
        ResponseEntity<Object> response = exceptionHandler.handleException(bizException);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody() instanceof BairongOutDTO);
        BairongOutDTO actualResponse = (BairongOutDTO) response.getBody();
        assertEquals(RespBairongSysCode.ERROR_API.getCode(), actualResponse.getCode());
        assertEquals("业务异常消息", actualResponse.getMsg());
    }

    /**
     * 测试场景：处理参数校验错误的BizException
     */
    @Test
    public void testHandleException_BizExceptionWithParamError() {
        // Arrange
        BizException bizException = new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), "参数校验失败");

        // Act
        ResponseEntity<Object> response = exceptionHandler.handleException(bizException);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody() instanceof BairongOutDTO);
        BairongOutDTO actualResponse = (BairongOutDTO) response.getBody();
        assertEquals(RespBairongSysCode.ERROR_PARAM.getCode(), actualResponse.getCode());
        assertEquals("参数校验失败", actualResponse.getMsg());
    }

    /**
     * 测试场景：处理TerminationException业务异常
     */
    @Test
    public void testHandleException_TerminationException() {
        // Arrange
        Map<String, Object> terminationResponse = new HashMap<>();
        terminationResponse.put("reason", "终止原因");
        TerminationException terminationException = new TerminationException(terminationResponse);

        // Act
        ResponseEntity<Object> response = exceptionHandler.handleException(terminationException);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody() instanceof BairongOutDTO);
        BairongOutDTO actualResponse = (BairongOutDTO) response.getBody();
        assertEquals(RespBairongSysCode.ERROR_API.getCode(), actualResponse.getCode());
        assertNotNull(actualResponse.getMsg());
    }

    /**
     * 测试场景：处理ServiceException业务异常
     */
    @Test
    public void testHandleException_ServiceException() {
        // Arrange
        ServiceException serviceException = new ServiceException("SVC001", "服务异常消息");

        // Act
        ResponseEntity<Object> response = exceptionHandler.handleException(serviceException);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody() instanceof BairongOutDTO);
        BairongOutDTO actualResponse = (BairongOutDTO) response.getBody();
        assertEquals(RespBairongSysCode.ERROR_API.getCode(), actualResponse.getCode());
        assertEquals("服务异常消息", actualResponse.getMsg());
    }

    /**
     * 测试场景：处理普通Exception业务异常
     */
    @Test
    public void testHandleException_GenericException() {
        // Arrange
        Exception exception = new Exception("普通异常消息");

        // Act
        ResponseEntity<Object> response = exceptionHandler.handleException(exception);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody() instanceof BairongOutDTO);
        BairongOutDTO actualResponse = (BairongOutDTO) response.getBody();
        assertEquals(RespBairongSysCode.ERROR_API.getCode(), actualResponse.getCode());
        assertEquals("普通异常消息", actualResponse.getMsg());
    }

    /**
     * 测试场景：处理未知异常类型，返回默认错误响应
     */
    @Test
    public void testHandleException_UnknownThrowable() {
        // Arrange
        Throwable throwable = new Throwable("未知异常");

        // Act
        ResponseEntity<Object> response = exceptionHandler.handleException(throwable);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody() instanceof BairongOutDTO);
        BairongOutDTO actualResponse = (BairongOutDTO) response.getBody();
        assertEquals(RespBairongSysCode.ERROR_API.getCode(), actualResponse.getCode());
        assertEquals(RespBairongSysCode.ERROR_API.getMsg(), actualResponse.getMsg());
    }

    /**
     * 测试场景：当args为空Map时处理异常
     */
    @Test
    public void testHandleException_WithEmptyArgs() {
        // Arrange - args is an empty map
        // Already set up in setUp() method, no custom response in args

        // Act
        ResponseEntity<Object> response = exceptionHandler.handleException(new RuntimeException("测试异常"));

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody() instanceof BairongOutDTO);
        BairongOutDTO actualResponse = (BairongOutDTO) response.getBody();
        assertEquals(RespBairongSysCode.ERROR_API.getCode(), actualResponse.getCode());
    }
}