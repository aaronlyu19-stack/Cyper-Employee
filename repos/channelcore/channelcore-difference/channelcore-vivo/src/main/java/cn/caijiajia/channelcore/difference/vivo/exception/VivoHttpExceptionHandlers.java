package cn.caijiajia.channelcore.difference.vivo.exception;

import cn.caijiajia.channelcore.difference.vivo.constants.VivoSystemConstant;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.VivoOutDTO;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.VivoResponseBody;
import cn.caijiajia.channelcore.difference.vivo.enums.RespVivoSysCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.module.remoting.HttpExceptionHandler;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerException;
import cn.caijiajia.channelcore.module.remoting.rpc.restful.RestFullHandlerService;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.utils.DateUtil;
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

import java.util.Date;

/**
 * <strong> ‘数禾标准文档’异常处理器 </strong>
 *
 * @author shaowei.duan
 */
@HttpHandlerException(group = VivoSystemConstant.RouteName_Code)
public class VivoHttpExceptionHandlers implements HttpExceptionHandler {
    protected final Logger logger = LoggerFactory.getLogger(getClass());

    @Override
    @ResponseBody
    public ResponseEntity<Object> handleException(Throwable throwable) {
        VivoOutDTO outDto = VivoOutDTO.builder()
                .respDateTime(DateUtil.convert2Str(new Date(),DateUtil.SIMPLE_DATE_TIME_FORMAT))
                .encryptType("AES").build();
        Object resBo = HttpReqContextLocal.getArgs().get(RestFullHandlerService.HttpException_Conver_Response);
        if (null != resBo) {
            outDto.setBizContent(JSON.toJSONString(resBo));
            return new ResponseEntity<Object>(outDto, HttpReqContextLocal.get().getResponseHeaders(),
                    HttpReqContextLocal.get().getResponseHttpStatus());
        }
        ResponseEntity<Object> resp = null;
        resp = httpProtocolhandleError(throwable);
        if (resp == null) {
            resp = handleBusinessException(throwable);
        }
        ;
        /// 当获取不到异常结果 用默认的
        if (null == resp) {
            outDto.setRespCode(RespVivoSysCode.ERROR_500.getCode());
            outDto.setErrorMsg(RespVivoSysCode.ERROR_500.getMsg());
            resp = new ResponseEntity<Object>(outDto, HttpReqContextLocal.get().getResponseHeaders(),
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
        VivoOutDTO outDto = VivoOutDTO.builder()
                .respDateTime(DateUtil.convert2Str(new Date(),DateUtil.SIMPLE_DATE_TIME_FORMAT))
                .encryptType("AES").build();
        if (e instanceof BizException) {
            BizException error = (BizException) e;
            outDto.setRespCode(RespVivoSysCode.SUCCESS.getCode());
            outDto.setErrorMsg(RespVivoSysCode.SUCCESS.getMsg());
            outDto.setBizContent(JSON.toJSONString(VivoResponseBody.builder()
                    .resultCode(RespVivoSysCode.BIZ_ERROR.getCode()).errorMsg(error.getErrorMessage()).build()));
            return new ResponseEntity<Object>(outDto, HttpReqContextLocal.get().getResponseHeaders(),
                    HttpReqContextLocal.get().getResponseHttpStatus());
        }
        if (e instanceof TerminationException) {
            TerminationException error = (TerminationException) e;
            outDto.setRespCode(RespVivoSysCode.SUCCESS.getCode());
            outDto.setErrorMsg(RespVivoSysCode.SUCCESS.getMsg());
            outDto.setBizContent(JSON.toJSONString(error.getResponse()));
            return new ResponseEntity<Object>(outDto, HttpReqContextLocal.get().getResponseHeaders(),
                    HttpReqContextLocal.get().getResponseHttpStatus());
        }
        ;
        if (e instanceof ServiceException) {
            ServiceException error = (ServiceException) e;
            if (RespVivoSysCode.SUCCESS.getCode().equals(error.getErrorCode())) {
                outDto.setRespCode(RespVivoSysCode.SUCCESS.getCode());
                outDto.setErrorMsg(RespVivoSysCode.SUCCESS.getMsg());
                outDto.setBizContent(JSON.toJSONString(error.getResponse()));
            } else {
                outDto.setRespCode(RespVivoSysCode.SUCCESS.getCode());
                outDto.setErrorMsg(RespVivoSysCode.SUCCESS.getMsg());
                outDto.setBizContent(JSON.toJSONString(VivoResponseBody.builder()
                        .resultCode(RespVivoSysCode.BIZ_ERROR.getCode()).errorMsg(error.getErrorMessage()).build()));
            }
            ;
            return new ResponseEntity<Object>(outDto,
                    HttpReqContextLocal.get().getResponseHeaders(),
                    HttpReqContextLocal.get().getResponseHttpStatus());
        }
        ;

        if (e instanceof Exception) {
            outDto.setRespCode(RespVivoSysCode.SUCCESS.getCode());
            outDto.setErrorMsg(RespVivoSysCode.SUCCESS.getMsg());
            outDto.setBizContent(JSON.toJSONString(VivoResponseBody.builder()
                    .resultCode(RespVivoSysCode.BIZ_ERROR.getCode()).errorMsg(RespVivoSysCode.BIZ_ERROR.getMsg()).build()));
            return new ResponseEntity<Object>(outDto,
                    HttpReqContextLocal.get().getResponseHeaders(),
                    HttpReqContextLocal.get().getResponseHttpStatus());
        }
        return null;
    }

    ;

    /**
     * <strong>协议异常</strong>
     *
     * @param e
     * @return
     */
    private ResponseEntity<Object> httpProtocolhandleError(Throwable e) {
        logger.warn("接口服务异常!", e);
        VivoOutDTO outDto = VivoOutDTO.builder()
                .respDateTime(DateUtil.convert2Str(new Date(),DateUtil.SIMPLE_DATE_TIME_FORMAT))
                .encryptType("AES").build();
        //++++++ BindException
        if (e instanceof BindException) {
            outDto.setRespCode(RespVivoSysCode.ERROR_400.getCode());
            outDto.setErrorMsg(((BindException) e).getBindingResult().toString());
            return new ResponseEntity<Object>(outDto, HttpStatus.OK);
        }
        ;
        //++++++ HttpMediaTypeNotSupportedException
        if (e instanceof HttpMediaTypeNotSupportedException) {
            outDto.setRespCode(RespVivoSysCode.ERROR_400.getCode());
            outDto.setErrorMsg(((HttpMediaTypeNotSupportedException) e).getMessage());
            return new ResponseEntity<Object>(outDto, HttpStatus.OK);
        }
        ;
        //+++++ HttpMediaTypeNotAcceptableException
        if (e instanceof HttpMediaTypeNotAcceptableException) {
            outDto.setRespCode(RespVivoSysCode.ERROR_400.getCode());
            outDto.setErrorMsg(((HttpMediaTypeNotAcceptableException) e).getMessage());
            return new ResponseEntity<Object>(outDto, HttpStatus.OK);
        }
        ;
        //+++++ NoHandlerFoundException
        if (e instanceof NoHandlerFoundException) {
            outDto.setRespCode(RespVivoSysCode.ERROR_400.getCode());
            outDto.setErrorMsg(((NoHandlerFoundException) e).getMessage());
            return new ResponseEntity<Object>(outDto, HttpStatus.OK);
        }
        return null;
    }


}
