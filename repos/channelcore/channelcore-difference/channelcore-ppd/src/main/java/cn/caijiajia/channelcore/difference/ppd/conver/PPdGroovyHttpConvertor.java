package cn.caijiajia.channelcore.difference.ppd.conver;

import cn.caijiajia.channelcore.difference.ppd.entity.webvo.PPdOutDTO;
import cn.caijiajia.channelcore.difference.ppd.enums.RespPPdSysCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.GroovyHttpConvertor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public abstract class PPdGroovyHttpConvertor extends GroovyHttpConvertor {

    @Override
    public Response exceptionConvert(Throwable throwable) {
        log.warn("异常", throwable);
        String errMsg = "服务异常";
        if (throwable instanceof ServiceException) {
            ServiceException se = (ServiceException) throwable;
            errMsg = se.getErrorMessage();
        } else if (throwable instanceof BizException) {
            BizException se = (BizException) throwable;
            errMsg = se.getErrorMessage();
        } else if (throwable instanceof TerminationException) {
        	TerminationException se = (TerminationException) throwable;
        	Object reps = se.getResponse() ;
        	if (reps instanceof PPdOutDTO) return (PPdOutDTO)reps; 
        	else {
        		log.error("警告 TerminationException 对象 response 值只接受PPdOutDTO类!"
        				,new RuntimeException("非法的参数"));
        		return null ;
        	}
        } ;
        PPdOutDTO responseBody = PPdOutDTO.builder()
                .code(RespPPdSysCode.ERROR_500.getCode())
                .msg(errMsg)
                .build();
        return responseBody;
    }
}
