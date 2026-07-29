package cn.caijiajia.channelcore.difference.fql.exception;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.fql.constants.ResCode;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.FqlResponseWrapper;
import cn.caijiajia.channelcore.difference.fql.service.web.FqlResponseService;
import cn.caijiajia.channelcore.entity.webvo.ResponseWrapper;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.module.remoting.HttpExceptionHandler;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerException;
import cn.caijiajia.channelcore.module.remoting.rpc.restful.RestFullHandlerService;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.NoHandlerFoundException;


/**
 * <strong> ‘数禾标准文档’异常处理器 </strong>
 *
 * @author shaowei.duan
 */
@HttpHandlerException(group = SystemConstant.FQL_ROUTENAME)
public class FqlHttpExceptionHandlers implements HttpExceptionHandler {

    @Autowired
    private FqlResponseService responseService;

    @Override
    @ResponseBody
    public ResponseEntity<Object> handleException(Throwable throwable) {

        // 正常响应
        Object resBo = HttpReqContextLocal.getArgs().get(RestFullHandlerService.HttpException_Conver_Response);
        if (null != resBo) {
            FqlResponseWrapper response;
            if (resBo instanceof FqlResponseWrapper) {
                response = (FqlResponseWrapper) resBo;
            } else {
                response = responseService.buildResponse(ResCode.SUCCESS,null,JSON.toJSONString(resBo));
            }
            return new ResponseEntity<>(JSON.parseObject(JSON.toJSONString(response)), HttpReqContextLocal.get().getResponseHeaders(),
                    HttpReqContextLocal.get().getResponseHttpStatus());
        }
        ResponseEntity<Object> resp;
        // 协议异常处理
        resp = httpProtocolhandleError(throwable);
        if (resp == null) {
            // 系统异常处理
            resp = handleBusinessException(throwable);
        }
        return resp;
    }


    /**
     * <strong> 业务异常 </strong>
     *
     * @param e
     * @return
     */
    private ResponseEntity<Object> handleBusinessException(Throwable e) {
        if (e instanceof BizException) {
            BizException error = (BizException) e;
            return new ResponseEntity<>(responseService.buildResponse(ResCode.FAIL, error.getMessage()), HttpReqContextLocal.get().getResponseHeaders(),
                    HttpReqContextLocal.get().getResponseHttpStatus());
        }
        if (e instanceof TerminationException) {
            TerminationException error = (TerminationException) e;
            Object response = error.getResponse();
            if (response instanceof FqlResponseWrapper) {
                FqlResponseWrapper responseWrapper = (FqlResponseWrapper) response;
                return new ResponseEntity<>(responseWrapper, HttpReqContextLocal.get().getResponseHeaders(),
                        HttpReqContextLocal.get().getResponseHttpStatus());
            } else {
                return new ResponseEntity<>(responseService.buildResponse(ResCode.FAIL, JSON.toJSONString(error.getResponse())), HttpReqContextLocal.get().getResponseHeaders(),
                        HttpReqContextLocal.get().getResponseHttpStatus());
            }
        }
        if (e instanceof ServiceException) {
            ServiceException error = (ServiceException) e;
            return new ResponseEntity<>(responseService.buildResponse(ResCode.FAIL,error.getErrorMessage()), HttpReqContextLocal.get().getResponseHeaders(),
                    HttpReqContextLocal.get().getResponseHttpStatus());
        }
        // 默认系统异常
        return new ResponseEntity<>(responseService.buildResponse(ResCode.FAIL, e.getMessage()),
                HttpReqContextLocal.get().getResponseHeaders(),
                HttpReqContextLocal.get().getResponseHttpStatus());
    }

    /**
     * <strong>协议异常</strong>
     *
     * @param e
     * @return
     */
    private ResponseEntity<Object> httpProtocolhandleError(Throwable e) {
        //++++++ BindException
        if (e instanceof BindException) {
            return new ResponseEntity<>(responseService.buildResponse(ResCode.FAIL, ((BindException) e).getBindingResult().toString()), HttpStatus.OK);
        }
        ;
        //++++++ HttpMediaTypeNotSupportedException
        if (e instanceof HttpMediaTypeNotSupportedException) {
            return new ResponseEntity<>(responseService.buildResponse(ResCode.FAIL, e.getMessage()), HttpStatus.OK);
        }
        ;
        //+++++ HttpMediaTypeNotAcceptableException
        if (e instanceof HttpMediaTypeNotAcceptableException) {
            return new ResponseEntity<>(responseService.buildResponse(ResCode.FAIL, e.getMessage()), HttpStatus.OK);
        }
        ;
        //+++++ NoHandlerFoundException
        if (e instanceof NoHandlerFoundException) {
            return new ResponseEntity<>(responseService.buildResponse(ResCode.FAIL, e.getMessage()), HttpStatus.OK);
        }
        return null;
    }


}
