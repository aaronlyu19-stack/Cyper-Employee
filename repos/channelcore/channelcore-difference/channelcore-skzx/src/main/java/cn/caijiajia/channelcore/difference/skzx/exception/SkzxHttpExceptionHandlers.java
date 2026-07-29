package cn.caijiajia.channelcore.difference.skzx.exception;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.skzx.constants.ResCode;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.SkzxResponseWrapper;
import cn.caijiajia.channelcore.difference.skzx.service.web.SkzxResponseService;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.module.remoting.HttpExceptionHandler;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerException;
import cn.caijiajia.channelcore.module.remoting.rpc.restful.RestFullHandlerService;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import com.alibaba.fastjson.JSON;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.util.Map;


/**
 * <strong> ‘数禾标准文档’异常处理器 </strong>
 *
 * @author shaowei.duan
 */
@HttpHandlerException(group = SystemConstant.SKZX_ROUTENAME)
public class SkzxHttpExceptionHandlers implements HttpExceptionHandler {

    @Autowired
    private SkzxResponseService responseService;

    @Override
    @ResponseBody
    public ResponseEntity<Object> handleException(Throwable throwable) {
        Map<String, Object> args = HttpReqContextLocal.getArgs();
        // 正常响应
        Object resBo = MapUtils.isEmpty(args) ? null : args.get(RestFullHandlerService.HttpException_Conver_Response);
        if (null != resBo) {
            SkzxResponseWrapper response;
            if (resBo instanceof SkzxResponseWrapper) {
                response = (SkzxResponseWrapper) resBo;
            } else {
                response = responseService.buildResponse(ResCode.SUCCESS, null, JSON.toJSONString(resBo));
            }
            return new ResponseEntity<>(response, HttpReqContextLocal.get().getResponseHeaders(),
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
            return new ResponseEntity<>(responseService.buildResponse(ResCode.BIZ_ERROR, error.getErrorMessage()), HttpReqContextLocal.get().getResponseHeaders(),
                    HttpReqContextLocal.get().getResponseHttpStatus());
        }
        if (e instanceof TerminationException) {
            TerminationException error = (TerminationException) e;
            Object response = error.getResponse();
            if (response instanceof SkzxResponseWrapper) {
                SkzxResponseWrapper responseWrapper = (SkzxResponseWrapper) response;
                return new ResponseEntity<>(responseWrapper, HttpReqContextLocal.get().getResponseHeaders(),
                        HttpReqContextLocal.get().getResponseHttpStatus());
            } else {
                return new ResponseEntity<>(responseService.buildResponse(ResCode.BIZ_ERROR, JSON.toJSONString(error.getResponse())), HttpReqContextLocal.get().getResponseHeaders(),
                        HttpReqContextLocal.get().getResponseHttpStatus());
            }
        }
        if (e instanceof ServiceException) {
            ServiceException error = (ServiceException) e;
            return new ResponseEntity<>(responseService.buildResponse(ResCode.BIZ_ERROR, error.getErrorMessage()), HttpReqContextLocal.get().getResponseHeaders(),
                    HttpReqContextLocal.get().getResponseHttpStatus());
        }
        // 默认系统异常
        return new ResponseEntity<>(responseService.buildResponse(ResCode.BIZ_ERROR, ""),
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
            return new ResponseEntity<>(responseService.buildResponse(ResCode.PARAM_ERROR, e.getMessage()), HttpStatus.OK);
        }
        ;
        //++++++ HttpMediaTypeNotSupportedException
        if (e instanceof HttpMediaTypeNotSupportedException) {
            return new ResponseEntity<>(responseService.buildResponse(ResCode.PARAM_ERROR, e.getMessage()), HttpStatus.OK);
        }
        ;
        //+++++ HttpMediaTypeNotAcceptableException
        if (e instanceof HttpMediaTypeNotAcceptableException) {
            return new ResponseEntity<>(responseService.buildResponse(ResCode.PARAM_ERROR, e.getMessage()), HttpStatus.OK);
        }
        ;
        //+++++ NoHandlerFoundException
        if (e instanceof NoHandlerFoundException) {
            return new ResponseEntity<>(responseService.buildResponse(ResCode.PARAM_ERROR, e.getMessage()), HttpStatus.OK);
        }
        return null;
    }

}
