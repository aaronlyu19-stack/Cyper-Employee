package cn.caijiajia.channelcore.difference.didi.conver;

import cn.caijiajia.channelcore.difference.didi.entity.webvo.DidiOutDTO;
import cn.caijiajia.channelcore.difference.didi.enums.RespDidiSysCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.GroovyHttpConvertor;

public abstract class DidiGroovyHttpConvertor extends GroovyHttpConvertor {
    @Override
    public Response exceptionConvert(Throwable throwable) {
        logger.warn("异常", throwable);
        String errMsg = "服务异常";
        int code = RespDidiSysCode.ERROR.getCode();
        if (throwable instanceof ServiceException) {
            ServiceException se = (ServiceException) throwable;
            errMsg = se.getErrorMessage();
        } else if (throwable instanceof BizException) {
            BizException se = (BizException) throwable;
            errMsg = se.getErrorMessage();
        } else if (throwable instanceof TerminationException) {
            TerminationException se = (TerminationException) throwable;
            Object reps = se.getResponse();
            if (reps instanceof DidiOutDTO) return (DidiOutDTO) reps;
            else {
                logger.error("警告 TerminationException 对象 response 值只接受DidiOutDTO类!"
                        , new RuntimeException("非法的参数"));
                return null;
            }
        }
        return DidiOutDTO.builder()
                .errorCode(code)
                .errorMsg(errMsg)
                .build();
    }
}
