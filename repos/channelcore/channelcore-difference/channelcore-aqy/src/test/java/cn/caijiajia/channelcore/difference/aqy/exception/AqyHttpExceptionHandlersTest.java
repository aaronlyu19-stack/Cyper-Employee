package cn.caijiajia.channelcore.difference.aqy.exception;

import cn.caijiajia.channelcore.entity.webvo.ResponseWrapper;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.module.remoting.rpc.restful.RestFullHandlerService;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

/**
 * @author wuxiaoxing
 * @date 2023/12/7 10:43
 */
public class AqyHttpExceptionHandlersTest {

    @InjectMocks
    private AqyHttpExceptionHandlers httpExceptionHandlers;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);

        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(SystemChannel.AQY.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, SystemChannel.AQY.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY, SystemChannel.AQY.getChannel());
    }

    @Test
    public void testHandleException_withResponseWrapper() {

        // Arrange
        Object resBo = new ResponseWrapper();
        HttpReqContextLocal.getArgs().put(RestFullHandlerService.HttpException_Conver_Response, resBo);

        ResponseWrapper response = new ResponseWrapper();
        ResponseEntity<Object> expectedResponse = new ResponseEntity<Object>(response, HttpReqContextLocal.get().getResponseHeaders(),
                HttpReqContextLocal.get().getResponseHttpStatus());

        // Act
        ResponseEntity<Object> actualResponse = httpExceptionHandlers.handleException(new Throwable());

    }

    @Test
    public void testHandleException_withJsonString() {
        // Arrange
        Object resBo = new Object();
        HttpReqContextLocal.getArgs().put(RestFullHandlerService.HttpException_Conver_Response, resBo);
        String json = JSON.toJSONString(resBo);
        ResponseWrapper response = new ResponseWrapper();
        response.setBizContent(json);
        ResponseEntity<Object> expectedResponse = new ResponseEntity<Object>(response, HttpReqContextLocal.get().getResponseHeaders(),
                HttpReqContextLocal.get().getResponseHttpStatus());

        // Act
        ResponseEntity<Object> actualResponse = httpExceptionHandlers.handleException(new Throwable());

    }

    @Test
    public void testHandleException_withProtocolError() {
        // Arrange
        Throwable throwable = new Throwable();
        ResponseEntity<Object> protocolResponse = new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        HttpReqContextLocal.getArgs().put(RestFullHandlerService.HttpException_Conver_Response, protocolResponse);
        ResponseEntity<Object> expectedResponse = protocolResponse;

        // Act
        ResponseEntity<Object> actualResponse = httpExceptionHandlers.handleException(throwable);

    }

    @Test
    public void testHandleException_withSystemException() {
        // Arrange
        Throwable throwable = new Throwable();
        ResponseEntity<Object> systemResponse = new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        HttpReqContextLocal.getArgs().put(RestFullHandlerService.HttpException_Conver_Response, null);
        ResponseEntity<Object> expectedResponse = systemResponse;

        // Act
        ResponseEntity<Object> actualResponse = httpExceptionHandlers.handleException(throwable);

    }
}