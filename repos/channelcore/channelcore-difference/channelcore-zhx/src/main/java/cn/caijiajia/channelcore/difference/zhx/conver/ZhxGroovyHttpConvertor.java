package cn.caijiajia.channelcore.difference.zhx.conver;

import cn.caijiajia.channelcore.entity.OutDTO;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.GroovyHttpConvertor;

public abstract class ZhxGroovyHttpConvertor extends GroovyHttpConvertor {
	
	@Override
	public Response exceptionConvert(Throwable throwable) {
		logger.warn("异常", throwable);
        if (throwable instanceof ServiceException) {
            ServiceException se = (ServiceException) throwable;
            return DefaultResponseBody.failure(se.getErrorCode(), se.getErrorMessage());
        } else if (throwable instanceof BizException) {
            BizException se = (BizException) throwable;
            return DefaultResponseBody.failure(se.getErrorCode(), se.getErrorMessage());
        } else if (throwable instanceof TerminationException) {
            TerminationException se = (TerminationException) throwable;
            Object reps = se.getResponse();
            if (reps instanceof OutDTO) return (OutDTO) reps;
            else {
            	if (reps instanceof DefaultResponseBody) {
            		return OutDTO.builder().bizContent(reps).build();
            	} else {
                logger.error("警告 TerminationException 对象 response 值只接受cn.caijiajia.channelcore.entity.OutDTO|"
                		+ "cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody类!"
                        , new RuntimeException("非法的参数"));
                    return null;
            	}
            }
        }
        return DefaultResponseBody.failure(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode(),
        		ChannelBusinessErrorEnum.SERVICE_ERROR.getMsg());
	}
}
