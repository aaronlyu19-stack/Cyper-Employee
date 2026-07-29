package cn.caijiajia.channelcore.difference.eleme.conver;

import cn.caijiajia.channelcore.difference.eleme.entity.webvo.ElemeOutDTO;
import cn.caijiajia.channelcore.difference.eleme.enums.RespElemeSysCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.GroovyHttpConvertor;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;

import javax.annotation.Resource;

public abstract class ElemeGroovyHttpConvertor extends GroovyHttpConvertor {
    @Resource
    private ConfigsUtil configsUtil;

    @Override
    public Response exceptionConvert(Throwable throwable) {
        logger.warn("异常", throwable);
        String erroCode = RespElemeSysCode.FAIL.getCode();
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
            if (reps instanceof ElemeOutDTO) return (ElemeOutDTO) reps;
            else {
                logger.error("警告 TerminationException 对象 response 值只接受ElemeOutDTO类!"
                        , new RuntimeException("非法的参数"));
                return null;
            }
        }
        ElemeOutDTO responseBody = ElemeOutDTO.builder()
                .code(erroCode)
                .message(errMsg)
                .retryable("false")
                .successResponse(false)
                .build();
        return responseBody;
    }
}
