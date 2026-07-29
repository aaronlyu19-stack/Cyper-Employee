package cn.caijiajia.channelcore.difference.tcfq.exception;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.entity.webvo.ResponseWrapper;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.module.remoting.HttpExceptionHandler;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerException;
import cn.caijiajia.channelcore.module.remoting.rpc.restful.RestFullHandlerService;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import com.alibaba.fastjson.JSON;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
@HttpHandlerException(group = SystemConstant.TCFQ_ROUTENAME)
public class TcfqHttpExceptionHandlers implements HttpExceptionHandler {
    protected final Logger logger = LoggerFactory.getLogger(getClass());

    @Override
    @ResponseBody
    public ResponseEntity<Object> handleException(Throwable throwable) {
        ResponseWrapper response = ResponseWrapper.builder().build();
        // 正常响应
        Object resBo = HttpReqContextLocal.getArgs().get(RestFullHandlerService.HttpException_Conver_Response);
        if (null != resBo) {
            if (resBo instanceof ResponseWrapper) {
                response = (ResponseWrapper) resBo;
            } else {
                response.setBizContent(JSON.toJSONString(resBo));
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
        ResponseWrapper response = ResponseWrapper.builder().build();
        if (e instanceof BizException) {
            BizException error = (BizException) e;
            response.setCode(RespChannelCoreCode.STATUS_500.getCode());
            response.setMsg(error.getErrorMessage());
            return new ResponseEntity<>(response, HttpReqContextLocal.get().getResponseHeaders(),
                    HttpReqContextLocal.get().getResponseHttpStatus());
        }
        if (e instanceof TerminationException) {
            TerminationException error = (TerminationException) e;
            response.setCode(RespChannelCoreCode.STATUS_500.getCode());
            response.setMsg(JSON.toJSONString(error.getResponse()));
            return new ResponseEntity<>(response, HttpReqContextLocal.get().getResponseHeaders(),
                    HttpReqContextLocal.get().getResponseHttpStatus());
        }
        if (e instanceof ServiceException) {
            ServiceException error = (ServiceException) e;
            response.setCode(RespChannelCoreCode.STATUS_500.getCode());
            response.setMsg(error.getErrorMessage());
            return new ResponseEntity<>(response, HttpReqContextLocal.get().getResponseHeaders(),
                    HttpReqContextLocal.get().getResponseHttpStatus());
        }
        // 默认系统异常
        response.setCode(RespChannelCoreCode.STATUS_500.getCode());
        response.setMsg(RespChannelCoreCode.STATUS_500.getMsg());
        return new ResponseEntity<>(response,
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
        ResponseWrapper response = ResponseWrapper.builder().build();
        //++++++ BindException
        if (e instanceof BindException) {
            response.setCode(RespChannelCoreCode.STATUS_400.getCode());
            response.setMsg(((BindException) e).getBindingResult().toString());
            return new ResponseEntity<>(response, HttpStatus.OK);
        }
        ;
        //++++++ HttpMediaTypeNotSupportedException
        if (e instanceof HttpMediaTypeNotSupportedException) {
            response.setCode(RespChannelCoreCode.STATUS_400.getCode());
            response.setMsg(e.getMessage());
            return new ResponseEntity<>(response, HttpStatus.OK);
        }
        ;
        //+++++ HttpMediaTypeNotAcceptableException
        if (e instanceof HttpMediaTypeNotAcceptableException) {
            response.setCode(RespChannelCoreCode.STATUS_400.getCode());
            response.setMsg(e.getMessage());
            return new ResponseEntity<>(response, HttpStatus.OK);
        }
        ;
        //+++++ NoHandlerFoundException
        if (e instanceof NoHandlerFoundException) {
            response.setCode(RespChannelCoreCode.STATUS_400.getCode());
            response.setMsg(e.getMessage());
            return new ResponseEntity<>(response, HttpStatus.OK);
        }
        return null;
    }


}
