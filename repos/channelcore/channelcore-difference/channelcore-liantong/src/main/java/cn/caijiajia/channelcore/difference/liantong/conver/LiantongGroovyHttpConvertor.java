package cn.caijiajia.channelcore.difference.liantong.conver;

import cn.caijiajia.channelcore.difference.liantong.entity.webvo.LiantongOutDTO;
import cn.caijiajia.channelcore.difference.liantong.enums.RespLiantongSysCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.GroovyHttpConvertor;

public abstract class LiantongGroovyHttpConvertor extends GroovyHttpConvertor {
    @Override
    public Response exceptionConvert(Throwable throwable) {
    	logger.warn("异常", throwable);
        String erroCode = RespLiantongSysCode.FAIL.getCode();
        String errMsg = "服务异常";
        if (throwable instanceof ServiceException) {
            ServiceException se = (ServiceException) throwable;
            errMsg = se.getErrorMessage();
        } else if (throwable instanceof BizException) {
            BizException se = (BizException) throwable;
            errMsg = se.getErrorMessage();
        } else if (throwable instanceof TerminationException) {
            TerminationException se = (TerminationException) throwable;
            Object reps = se.getResponse();
            if (reps instanceof LiantongOutDTO) return (LiantongOutDTO) reps;
            else {
            	logger.error("警告 TerminationException 对象 response 值只接受LiantongOutDTO类!"
                        , new RuntimeException("非法的参数"));
                return null;
            }
        }
        LiantongOutDTO responseBody = LiantongOutDTO.builder()
                .code(erroCode)
                .msg(errMsg)
                .build();
        return responseBody;
    }
}
