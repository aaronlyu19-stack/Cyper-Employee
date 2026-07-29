package cn.caijiajia.channelcore.difference.liantong.exception;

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

import com.alibaba.fastjson.JSON;

import cn.caijiajia.channelcore.difference.liantong.constants.LiantongSystemConstant;
import cn.caijiajia.channelcore.difference.liantong.entity.webvo.LiantongInDTO;
import cn.caijiajia.channelcore.difference.liantong.entity.webvo.LiantongOutDTO;
import cn.caijiajia.channelcore.difference.liantong.entity.webvo.LiantongOutDTO.LiantongOutDTOBuilder;
import cn.caijiajia.channelcore.difference.liantong.enums.RespLiantongSysCode;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.module.remoting.HttpExceptionHandler;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerException;
import cn.caijiajia.channelcore.module.remoting.rpc.restful.RestFullHandlerService;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;

@HttpHandlerException(group = LiantongSystemConstant.RouteName_Code)
public class LiantongHttpExceptionHandlers implements HttpExceptionHandler {
    protected final Logger logger = LoggerFactory.getLogger(getClass());

    @Override
    @ResponseBody
    public ResponseEntity<Object> handleException(Throwable throwable) {
        LiantongInDTO inDto = (LiantongInDTO) HttpReqContextLocal.get().getRequest();
        LiantongOutDTOBuilder outDtoBuilder = LiantongOutDTO.builder();
        Object resBo = HttpReqContextLocal.getArgs().get(RestFullHandlerService.HttpException_Conver_Response);
        if (null != resBo) {
            if (resBo instanceof LiantongOutDTO) {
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
            outDtoBuilder.code(RespLiantongSysCode.FAIL.getCode())
                    .msg(RespLiantongSysCode.FAIL.getMsg());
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
        LiantongInDTO inDto = (LiantongInDTO) HttpReqContextLocal.get().getRequest();
        LiantongOutDTOBuilder outDtoBuilder = LiantongOutDTO.builder();
        if (e instanceof BizException) {
            BizException error = (BizException) e;
            outDtoBuilder.code(RespLiantongSysCode.FAIL.getCode())
                    .msg(error.getErrorMessage());
            return new ResponseEntity<Object>(outDtoBuilder.build(), HttpReqContextLocal.get().getResponseHeaders(),
                    HttpReqContextLocal.get().getResponseHttpStatus());
        }
        if (e instanceof TerminationException) {
            TerminationException error = (TerminationException) e;
            outDtoBuilder.code(RespLiantongSysCode.FAIL.getCode()).msg(JSON.toJSONString(error.getResponse()));
            return new ResponseEntity<Object>(outDtoBuilder.build(), HttpReqContextLocal.get().getResponseHeaders(),
                    HttpReqContextLocal.get().getResponseHttpStatus());
        }
        if (e instanceof ServiceException) {
            ServiceException error = (ServiceException) e;
            if (StringUtils.isEmpty(error.getSt())) {
                error.setSt(RespChannelCoreCode.STATUS_U.getCode());
            }
            outDtoBuilder.code(RespLiantongSysCode.FAIL.getCode())
                    .msg(error.getErrorMessage());
            return new ResponseEntity<Object>(outDtoBuilder.build(),
                    HttpReqContextLocal.get().getResponseHeaders(),
                    HttpReqContextLocal.get().getResponseHttpStatus());
        }

        if (e instanceof Exception) {
            outDtoBuilder.code(RespLiantongSysCode.FAIL.getCode())
                    .msg(e.getMessage());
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
        LiantongInDTO inDto = (LiantongInDTO) HttpReqContextLocal.get().getRequest();
        LiantongOutDTOBuilder outDtoBuilder = LiantongOutDTO.builder();
        //++++++ BindException
        if (e instanceof BindException) {
            return new ResponseEntity<Object>(outDtoBuilder.code(RespLiantongSysCode.FAIL.getCode())
                    .msg(((BindException) e).getBindingResult().toString())
                    .build(), HttpStatus.OK);
        }
        //++++++ HttpMediaTypeNotSupportedException
        if (e instanceof HttpMediaTypeNotSupportedException) {
            return new ResponseEntity<Object>(outDtoBuilder.code(RespLiantongSysCode.FAIL.getCode())
                    .msg(((HttpMediaTypeNotSupportedException) e).getMessage())
                    .build(), HttpStatus.OK);
        }
        //+++++ HttpMediaTypeNotAcceptableException
        if (e instanceof HttpMediaTypeNotAcceptableException) {
            return new ResponseEntity<Object>(outDtoBuilder.code(RespLiantongSysCode.FAIL.getCode())
                    .msg(((HttpMediaTypeNotAcceptableException) e).getMessage())
                    .build(), HttpStatus.OK);
        }
        //+++++ NoHandlerFoundException
        if (e instanceof NoHandlerFoundException) {
            return new ResponseEntity<Object>(outDtoBuilder.code(RespLiantongSysCode.FAIL.getCode())
                    .msg(((NoHandlerFoundException) e).getMessage())
                    .build(), HttpStatus.OK);
        }
        return null;
    }


}
