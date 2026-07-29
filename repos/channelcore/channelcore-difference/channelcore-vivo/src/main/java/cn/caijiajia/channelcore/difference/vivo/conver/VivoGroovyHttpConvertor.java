package cn.caijiajia.channelcore.difference.vivo.conver;

import cn.caijiajia.channelcore.difference.vivo.entity.webvo.VivoOutDTO;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.VivoResponseBody;
import cn.caijiajia.channelcore.difference.vivo.enums.RespVivoSysCode;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.GroovyHttpConvertor;

public abstract class VivoGroovyHttpConvertor extends GroovyHttpConvertor {

    @Override
    public Response exceptionConvert(Throwable throwable) {
        logger.warn("异常", throwable);
        String errMsg = "服务异常";
        if (throwable instanceof ServiceException) {
            ServiceException se = (ServiceException) throwable;
            errMsg = se.getErrorMessage();
        } else if (throwable instanceof BizException) {
            BizException se = (BizException) throwable;
            errMsg = se.getErrorMessage();
            if (ChannelBusinessErrorEnum.MOBILE_ERROR.getCode().equals(se.getErrorCode())) {
                return VivoResponseBody.builder()
                        .resultCode(RespVivoSysCode.MOBILE_ERROR.getCode())
                        .errorMsg(errMsg)
                        .build();
            }
        } else if (throwable instanceof TerminationException) {
            TerminationException se = (TerminationException) throwable;
            Object reps = se.getResponse();
            if (reps instanceof VivoOutDTO) return (VivoOutDTO) reps;
            else {
                logger.error("警告 TerminationException 对象 response 值只接受VivoOutDTO类!"
                        , new RuntimeException("非法的参数"));
                return null;
            }
        }
        VivoResponseBody responseBody = VivoResponseBody.builder()
                .resultCode(RespVivoSysCode.BIZ_ERROR.getCode())
                .errorMsg(errMsg)
                .build();
        return responseBody;
    }
}
