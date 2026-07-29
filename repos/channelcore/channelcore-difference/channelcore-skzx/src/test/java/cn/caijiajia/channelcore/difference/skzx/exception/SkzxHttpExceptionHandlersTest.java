package cn.caijiajia.channelcore.difference.skzx.exception;

import cn.caijiajia.channelcore.difference.skzx.PowerMockBaseTest;
import cn.caijiajia.channelcore.difference.skzx.constants.ResCode;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.SkzxResponseWrapper;
import cn.caijiajia.channelcore.difference.skzx.service.web.SkzxResponseService;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.module.remoting.rpc.restful.RestFullHandlerService;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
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
 * Unit test for SkzxHttpExceptionHandlers
 */
public class SkzxHttpExceptionHandlersTest extends PowerMockBaseTest {

    @InjectMocks
    private SkzxHttpExceptionHandlers exceptionHandler;

    @Mock
    private SkzxResponseService responseService;

    private SkzxResponseWrapper mockResponseWrapper;

    @Before
    public void setUp() {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.get().setResponseHeaders(new HttpHeaders());
        HttpReqContextLocal.get().setResponseHttpStatus(HttpStatus.OK);

        // 创建一个通用的 mock response
        mockResponseWrapper = SkzxResponseWrapper.builder()
                .method("testMethod")
                .partner("testPartner")
                .sign("testSign")
                .data("testData")
                .encFlag("N")
                .cmp("N")
                .rect("1234567890")
                .rett("1234567890")
                .build();
    }

    @After
    public void tearDown() {
        HttpReqContextLocal.clear();
    }

    /**
     * 测试场景：当HttpReqContextLocal中存在SkzxResponseWrapper类型的响应时
     */
    @Test
    public void testHandleException_WithSkzxResponseWrapperInContext() {
        // Arrange
        SkzxResponseWrapper expectedResponse = SkzxResponseWrapper.builder()
                .method("testMethod")
                .partner("partner")
                .sign("sign")
                .data("data")
                .encFlag("N")
                .cmp("N")
                .rect("123")
                .rett("456")
                .build();

        HttpReqContextLocal.get().refreshArgument(RestFullHandlerService.HttpException_Conver_Response, expectedResponse);

        // Act
        ResponseEntity<Object> response = exceptionHandler.handleException(new RuntimeException("测试异常"));

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody() instanceof SkzxResponseWrapper);
        SkzxResponseWrapper actualResponse = (SkzxResponseWrapper) response.getBody();
        assertEquals(expectedResponse.getMethod(), actualResponse.getMethod());
        assertEquals(expectedResponse.getData(), actualResponse.getData());
    }

    /**
     * 测试场景：当HttpReqContextLocal中存在非SkzxResponseWrapper类型的响应对象时
     */
    @Test
    public void testHandleException_WithNonSkzxResponseWrapperInContext() {
        // Arrange
        Map<String, String> customResponse = new HashMap<>();
        customResponse.put("status", "success");
        customResponse.put("message", "自定义响应");

        HttpReqContextLocal.get().refreshArgument(RestFullHandlerService.HttpException_Conver_Response, customResponse);

        when(responseService.buildResponse(Mockito.any(ResCode.class), Mockito.anyString(), Mockito.anyString()))
                .thenReturn(mockResponseWrapper);

        // Act
        ResponseEntity<Object> response = exceptionHandler.handleException(new RuntimeException("测试异常"));

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody() instanceof SkzxResponseWrapper);
    }

    /**
     * 测试场景：处理BindException协议异常
     */
    @Test
    public void testHandleException_BindException() {
        // Arrange
        BindingResult bindingResult = mock(BindingResult.class);
        BindException bindException = new BindException(bindingResult);

        when(responseService.buildResponse(Mockito.any(ResCode.class), Mockito.anyString()))
                .thenReturn(mockResponseWrapper);

        // Act
        ResponseEntity<Object> response = exceptionHandler.handleException(bindException);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody() instanceof SkzxResponseWrapper);
    }

    /**
     * 测试场景：处理HttpMediaTypeNotSupportedException协议异常
     */
    @Test
    public void testHandleException_HttpMediaTypeNotSupportedException() {
        // Arrange
        HttpMediaTypeNotSupportedException exception = new HttpMediaTypeNotSupportedException("不支持的媒体类型");

        when(responseService.buildResponse(Mockito.any(ResCode.class), Mockito.anyString()))
                .thenReturn(mockResponseWrapper);

        // Act
        ResponseEntity<Object> response = exceptionHandler.handleException(exception);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody() instanceof SkzxResponseWrapper);
    }

    /**
     * 测试场景：处理HttpMediaTypeNotAcceptableException协议异常
     */
    @Test
    public void testHandleException_HttpMediaTypeNotAcceptableException() {
        // Arrange
        HttpMediaTypeNotAcceptableException exception = new HttpMediaTypeNotAcceptableException("不可接受的媒体类型");

        when(responseService.buildResponse(Mockito.any(ResCode.class), Mockito.anyString()))
                .thenReturn(mockResponseWrapper);

        // Act
        ResponseEntity<Object> response = exceptionHandler.handleException(exception);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody() instanceof SkzxResponseWrapper);
    }

    /**
     * 测试场景：处理NoHandlerFoundException协议异常
     */
    @Test
    public void testHandleException_NoHandlerFoundException() {
        // Arrange
        NoHandlerFoundException exception = new NoHandlerFoundException("GET", "/test/path", new HttpHeaders());

        when(responseService.buildResponse(Mockito.any(ResCode.class), Mockito.anyString()))
                .thenReturn(mockResponseWrapper);

        // Act
        ResponseEntity<Object> response = exceptionHandler.handleException(exception);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody() instanceof SkzxResponseWrapper);
    }

    /**
     * 测试场景：处理BizException业务异常
     */
    @Test
    public void testHandleException_BizException() {
        // Arrange
        BizException bizException = new BizException("ERR001", "业务异常消息");

        when(responseService.buildResponse(Mockito.any(ResCode.class), Mockito.anyString()))
                .thenReturn(mockResponseWrapper);

        // Act
        ResponseEntity<Object> response = exceptionHandler.handleException(bizException);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody() instanceof SkzxResponseWrapper);
    }

    /**
     * 测试场景：处理TerminationException业务异常 - response是SkzxResponseWrapper
     */
    @Test
    public void testHandleException_TerminationExceptionWithSkzxResponseWrapper() {
        // Arrange
        SkzxResponseWrapper terminationResponse = SkzxResponseWrapper.builder()
                .method("terminateMethod")
                .partner("partner")
                .sign("sign")
                .data("terminationData")
                .encFlag("N")
                .cmp("N")
                .rect("111")
                .rett("222")
                .build();

        TerminationException terminationException = new TerminationException(terminationResponse);

        // Act
        ResponseEntity<Object> response = exceptionHandler.handleException(terminationException);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody() instanceof SkzxResponseWrapper);
        SkzxResponseWrapper actualResponse = (SkzxResponseWrapper) response.getBody();
        assertEquals("terminateMethod", actualResponse.getMethod());
        assertEquals("terminationData", actualResponse.getData());
    }

    /**
     * 测试场景：处理TerminationException业务异常 - response不是SkzxResponseWrapper
     */
    @Test
    public void testHandleException_TerminationExceptionWithNonSkzxResponseWrapper() {
        // Arrange
        Map<String, Object> terminationResponse = new HashMap<>();
        terminationResponse.put("reason", "终止原因");
        TerminationException terminationException = new TerminationException(terminationResponse);

        when(responseService.buildResponse(Mockito.any(ResCode.class), Mockito.anyString()))
                .thenReturn(mockResponseWrapper);

        // Act
        ResponseEntity<Object> response = exceptionHandler.handleException(terminationException);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody() instanceof SkzxResponseWrapper);
    }

    /**
     * 测试场景：处理ServiceException业务异常
     */
    @Test
    public void testHandleException_ServiceException() {
        // Arrange
        ServiceException serviceException = new ServiceException("SVC001", "服务异常消息");

        when(responseService.buildResponse(Mockito.any(ResCode.class), Mockito.anyString()))
                .thenReturn(mockResponseWrapper);

        // Act
        ResponseEntity<Object> response = exceptionHandler.handleException(serviceException);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody() instanceof SkzxResponseWrapper);
    }

    /**
     * 测试场景：处理未知异常类型 - 默认业务异常处理
     */
    @Test
    public void testHandleException_UnknownThrowable() {
        // Arrange
        Throwable throwable = new Throwable("未知异常");

        when(responseService.buildResponse(Mockito.any(ResCode.class), Mockito.anyString()))
                .thenReturn(mockResponseWrapper);

        // Act
        ResponseEntity<Object> response = exceptionHandler.handleException(throwable);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody() instanceof SkzxResponseWrapper);
    }

    /**
     * 测试场景：处理普通Exception - 走默认业务异常处理
     */
    @Test
    public void testHandleException_GenericException() {
        // Arrange
        Exception exception = new Exception("普通异常消息");

        when(responseService.buildResponse(Mockito.any(ResCode.class), Mockito.anyString()))
                .thenReturn(mockResponseWrapper);

        // Act
        ResponseEntity<Object> response = exceptionHandler.handleException(exception);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody() instanceof SkzxResponseWrapper);
    }

    /**
     * 测试场景：args为空时处理异常
     */
    @Test
    public void testHandleException_WithEmptyArgs() {
        // Arrange
        when(responseService.buildResponse(Mockito.any(ResCode.class), Mockito.anyString()))
                .thenReturn(mockResponseWrapper);

        // Act
        ResponseEntity<Object> response = exceptionHandler.handleException(new RuntimeException("测试异常"));

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody() instanceof SkzxResponseWrapper);
    }


    /**
     * 测试场景：协议异常优先于业务异常处理
     */
    @Test
    public void testHandleException_ProtocolExceptionTakesPriority() {
        // Arrange
        // BindException是协议异常，应该优先处理
        BindingResult bindingResult = mock(BindingResult.class);
        BindException bindException = new BindException(bindingResult);

        when(responseService.buildResponse(Mockito.any(ResCode.class), Mockito.anyString()))
                .thenReturn(mockResponseWrapper);

        // Act
        ResponseEntity<Object> response = exceptionHandler.handleException(bindException);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody() instanceof SkzxResponseWrapper);
    }

    /**
     * 测试场景：当没有预设响应且是非协议异常时，走业务异常处理
     */
    @Test
    public void testHandleException_NoPresetResponseWithBizException() {
        // Arrange
        BizException bizException = new BizException("BIZ_ERR", "业务错误");

        when(responseService.buildResponse(Mockito.any(ResCode.class), Mockito.anyString()))
                .thenReturn(mockResponseWrapper);

        // Act
        ResponseEntity<Object> response = exceptionHandler.handleException(bizException);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody() instanceof SkzxResponseWrapper);
    }

    /**
     * 测试场景：RuntimeException作为默认业务异常处理
     */
    @Test
    public void testHandleException_RuntimeException() {
        // Arrange
        RuntimeException runtimeException = new RuntimeException("运行时异常");

        when(responseService.buildResponse(Mockito.any(ResCode.class), Mockito.anyString()))
                .thenReturn(mockResponseWrapper);

        // Act
        ResponseEntity<Object> response = exceptionHandler.handleException(runtimeException);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody() instanceof SkzxResponseWrapper);
    }

    /**
     * 测试场景：完整的异常处理流程 - 有预设响应
     */
    @Test
    public void testHandleException_FullFlowWithPresetResponse() {
        // Arrange
        String testData = "{\"result\":\"success\"}";
        HttpReqContextLocal.get().refreshArgument(RestFullHandlerService.HttpException_Conver_Response, testData);

        when(responseService.buildResponse(Mockito.any(ResCode.class), Mockito.anyString(), Mockito.anyString()))
                .thenReturn(mockResponseWrapper);

        // Act
        ResponseEntity<Object> response = exceptionHandler.handleException(new Exception("测试异常"));

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody() instanceof SkzxResponseWrapper);
    }
}