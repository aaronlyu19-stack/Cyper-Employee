package cn.caijiajia.channelcore.difference.didi.exception;

import cn.caijiajia.channelcore.difference.didi.constants.DidiSystemConstant;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.DidiInDTO;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.DidiOutDTO;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.DidiOutDTO.DidiOutDTOBuilder;
import cn.caijiajia.channelcore.difference.didi.enums.RespDidiSysCode;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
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
import org.springframework.util.StringUtils;
import org.springframework.validation.BindException;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.NoHandlerFoundException;

@HttpHandlerException(group = DidiSystemConstant.RouteName_Code)
public class DidiHttpExceptionHandlers implements HttpExceptionHandler {
    protected final Logger logger = LoggerFactory.getLogger(getClass());

    @Override
    @ResponseBody
    public ResponseEntity<Object> handleException(Throwable throwable) {
        DidiInDTO inDto = (DidiInDTO) HttpReqContextLocal.get().getRequest();
        DidiOutDTOBuilder outDtoBuilder = DidiOutDTO.builder();
        Object resBo = HttpReqContextLocal.getArgs().get(RestFullHandlerService.HttpException_Conver_Response);
        if (null != resBo) {
            if (resBo instanceof DidiOutDTO) {
                return new ResponseEntity<Object>(resBo, HttpReqContextLocal.get().getResponseHeaders(),
                        HttpReqContextLocal.get().getResponseHttpStatus());
            } else {
                outDtoBuilder.data(JSON.toJSONString(resBo));
                return new ResponseEntity<Object>(outDtoBuilder.build(), HttpReqContextLocal.get().getResponseHeaders(),
                        HttpReqContextLocal.get().getResponseHttpStatus());
            }

        }
        ResponseEntity<Object> resp = null;
        resp = httpProtocolhandleError(throwable);
        if (resp == null) {
            resp = handleBusinessException(throwable);
        }
        /// 当获取不到异常结果 用默认的
        if (null == resp) {
            outDtoBuilder.errorCode(RespDidiSysCode.ERROR.getCode())
                    .errorMsg(RespDidiSysCode.ERROR.getMsg());
            resp = new ResponseEntity<Object>(outDtoBuilder.build(), HttpReqContextLocal.get().getResponseHeaders(),
                    HttpReqContextLocal.get().getResponseHttpStatus());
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
        DidiInDTO inDto = (DidiInDTO) HttpReqContextLocal.get().getRequest();
        DidiOutDTOBuilder outDtoBuilder = DidiOutDTO.builder();
        if (e instanceof BizException) {
            BizException error = (BizException) e;
            outDtoBuilder.errorCode(RespDidiSysCode.ERROR.getCode())
                    .errorMsg(error.getErrorMessage());
            //如果是参数校验错误，返回滴滴特定的错误代码
            if (ChannelBusinessErrorEnum.PARAM_ERROR.getCode().equals(error.getErrorCode())) {
                outDtoBuilder.errorCode(RespDidiSysCode.ERROR.getCode())
                        .errorMsg(error.getErrorMessage());
            }
            return new ResponseEntity<Object>(outDtoBuilder.build(), HttpReqContextLocal.get().getResponseHeaders(),
                    HttpReqContextLocal.get().getResponseHttpStatus());
        }
        if (e instanceof TerminationException) {
            TerminationException error = (TerminationException) e;
            outDtoBuilder.errorCode(RespDidiSysCode.ERROR.getCode()).errorMsg(JSON.toJSONString(error.getResponse()));
            return new ResponseEntity<Object>(outDtoBuilder.build(), HttpReqContextLocal.get().getResponseHeaders(),
                    HttpReqContextLocal.get().getResponseHttpStatus());
        }
        if (e instanceof ServiceException) {
            ServiceException error = (ServiceException) e;
            if (StringUtils.isEmpty(error.getSt())) {
                error.setSt(RespChannelCoreCode.STATUS_U.getCode());
            }
            outDtoBuilder.errorCode(RespDidiSysCode.ERROR.getCode())
                    .errorMsg(error.getErrorMessage());
            return new ResponseEntity<Object>(outDtoBuilder.build(),
                    HttpReqContextLocal.get().getResponseHeaders(),
                    HttpReqContextLocal.get().getResponseHttpStatus());
        }

        if (e instanceof Exception) {
            outDtoBuilder.errorCode(RespDidiSysCode.ERROR.getCode())
                    .errorMsg(e.getMessage());
            return new ResponseEntity<Object>(outDtoBuilder.build(),
                    HttpReqContextLocal.get().getResponseHeaders(),
                    HttpReqContextLocal.get().getResponseHttpStatus());
        }
        return null;
    }

    /**
     * <strong>协议异常</strong>
     *
     * @param e
     * @return
     */
    private ResponseEntity<Object> httpProtocolhandleError(Throwable e) {
        logger.warn("接口服务异常!", e);
        DidiInDTO inDto = (DidiInDTO) HttpReqContextLocal.get().getRequest();
        DidiOutDTOBuilder outDtoBuilder = DidiOutDTO.builder();
        //++++++ BindException
        if (e instanceof BindException) {
            return new ResponseEntity<Object>(outDtoBuilder.errorCode(RespDidiSysCode.ERROR.getCode())
                    .errorMsg(((BindException) e).getBindingResult().toString())
                    .build(), HttpStatus.OK);
        }
        //++++++ HttpMediaTypeNotSupportedException
        if (e instanceof HttpMediaTypeNotSupportedException) {
            return new ResponseEntity<Object>(outDtoBuilder.errorCode(RespDidiSysCode.ERROR.getCode())
                    .errorMsg(((HttpMediaTypeNotSupportedException) e).getMessage())
                    .build(), HttpStatus.OK);
        }
        //+++++ HttpMediaTypeNotAcceptableException
        if (e instanceof HttpMediaTypeNotAcceptableException) {
            return new ResponseEntity<Object>(outDtoBuilder.errorCode(RespDidiSysCode.ERROR.getCode())
                    .errorMsg(((HttpMediaTypeNotAcceptableException) e).getMessage())
                    .build(), HttpStatus.OK);
        }
        //+++++ NoHandlerFoundException
        if (e instanceof NoHandlerFoundException) {
            return new ResponseEntity<Object>(outDtoBuilder.errorCode(RespDidiSysCode.ERROR.getCode())
                    .errorMsg(((NoHandlerFoundException) e).getMessage())
                    .build(), HttpStatus.OK);
        }
        return null;
    }


}
