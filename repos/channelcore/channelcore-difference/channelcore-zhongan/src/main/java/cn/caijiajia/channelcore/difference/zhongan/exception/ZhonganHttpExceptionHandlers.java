package cn.caijiajia.channelcore.difference.zhongan.exception;

import cn.caijiajia.channelcore.difference.zhongan.constants.ZhonganSystemConstant;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.ZhonganInDTO;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.ZhonganOutDTO;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.ZhonganOutDTO.ZhonganOutDTOBuilder;
import cn.caijiajia.channelcore.difference.zhongan.enums.RespZhonganSysCode;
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

@HttpHandlerException(group = ZhonganSystemConstant.RouteName_Code)
public class ZhonganHttpExceptionHandlers implements HttpExceptionHandler {
    protected final Logger logger = LoggerFactory.getLogger(getClass());

    @Override
    @ResponseBody
    public ResponseEntity<Object> handleException(Throwable throwable) {
        ZhonganInDTO inDto = (ZhonganInDTO) HttpReqContextLocal.get().getRequest();
        ZhonganOutDTOBuilder outDtoBuilder = ZhonganOutDTO.builder();
        Object resBo = HttpReqContextLocal.getArgs().get(RestFullHandlerService.HttpException_Conver_Response);
        if (null != resBo) {
            if (resBo instanceof ZhonganOutDTO) {
                return new ResponseEntity<Object>(resBo, HttpReqContextLocal.get().getResponseHeaders(),
                        HttpReqContextLocal.get().getResponseHttpStatus());
            } else {
                outDtoBuilder.bizContent(JSON.toJSONString(resBo));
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
            outDtoBuilder.errorCode(RespZhonganSysCode.FAIL.getCode())
                    .errorMsg(RespZhonganSysCode.FAIL.getMsg());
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
        ZhonganInDTO inDto = (ZhonganInDTO) HttpReqContextLocal.get().getRequest();
        ZhonganOutDTOBuilder outDtoBuilder = ZhonganOutDTO.builder();
        if (e instanceof BizException) {
            BizException error = (BizException) e;
            outDtoBuilder.errorCode(RespZhonganSysCode.FAIL.getCode())
                    .errorMsg(error.getErrorMessage());
            return new ResponseEntity<Object>(outDtoBuilder.build(), HttpReqContextLocal.get().getResponseHeaders(),
                    HttpReqContextLocal.get().getResponseHttpStatus());
        }
        if (e instanceof TerminationException) {
            TerminationException error = (TerminationException) e;
            outDtoBuilder.errorCode(RespZhonganSysCode.FAIL.getCode()).errorMsg(JSON.toJSONString(error.getResponse()));
            return new ResponseEntity<Object>(outDtoBuilder.build(), HttpReqContextLocal.get().getResponseHeaders(),
                    HttpReqContextLocal.get().getResponseHttpStatus());
        }
        if (e instanceof ServiceException) {
            ServiceException error = (ServiceException) e;
            if (StringUtils.isEmpty(error.getSt())) {
                error.setSt(RespChannelCoreCode.STATUS_U.getCode());
            }
            outDtoBuilder.errorCode(RespZhonganSysCode.FAIL.getCode())
                    .errorMsg(error.getErrorMessage());
            return new ResponseEntity<Object>(outDtoBuilder.build(),
                    HttpReqContextLocal.get().getResponseHeaders(),
                    HttpReqContextLocal.get().getResponseHttpStatus());
        }

        if (e instanceof Exception) {
            outDtoBuilder.errorCode(RespZhonganSysCode.FAIL.getCode())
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
        ZhonganInDTO inDto = (ZhonganInDTO) HttpReqContextLocal.get().getRequest();
        ZhonganOutDTOBuilder outDtoBuilder = ZhonganOutDTO.builder();
        //++++++ BindException
        if (e instanceof BindException) {
            return new ResponseEntity<Object>(outDtoBuilder.errorCode(RespZhonganSysCode.FAIL.getCode())
                    .errorMsg(((BindException) e).getBindingResult().toString())
                    .build(), HttpStatus.OK);
        }
        //++++++ HttpMediaTypeNotSupportedException
        if (e instanceof HttpMediaTypeNotSupportedException) {
            return new ResponseEntity<Object>(outDtoBuilder.errorCode(RespZhonganSysCode.FAIL.getCode())
                    .errorMsg(((HttpMediaTypeNotSupportedException) e).getMessage())
                    .build(), HttpStatus.OK);
        }
        //+++++ HttpMediaTypeNotAcceptableException
        if (e instanceof HttpMediaTypeNotAcceptableException) {
            return new ResponseEntity<Object>(outDtoBuilder.errorCode(RespZhonganSysCode.FAIL.getCode())
                    .errorMsg(((HttpMediaTypeNotAcceptableException) e).getMessage())
                    .build(), HttpStatus.OK);
        }
        //+++++ NoHandlerFoundException
        if (e instanceof NoHandlerFoundException) {
            return new ResponseEntity<Object>(outDtoBuilder.errorCode(RespZhonganSysCode.FAIL.getCode())
                    .errorMsg(((NoHandlerFoundException) e).getMessage())
                    .build(), HttpStatus.OK);
        }
        return null;
    }


}
