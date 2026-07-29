package cn.caijiajia.channelcore.difference.bairong.conver;

import cn.caijiajia.channelcore.difference.bairong.entity.webvo.BairongOutDTO;
import cn.caijiajia.channelcore.difference.bairong.enums.RespBairongSysCode;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.GroovyHttpConvertor;

public abstract class BairongGroovyHttpConvertor extends GroovyHttpConvertor {
    @Override
    public Response exceptionConvert(Throwable throwable) {
        logger.warn("异常", throwable);
        String errMsg = "服务异常";
        int code = RespBairongSysCode.ERROR_API.getCode();
        if (throwable instanceof ServiceException) {
            ServiceException se = (ServiceException) throwable;
            errMsg = se.getErrorMessage();
        } else if (throwable instanceof BizException) {
            BizException se = (BizException) throwable;
            errMsg = se.getErrorMessage();
            if (ChannelBusinessErrorEnum.PARAM_ERROR.getCode().equals(se.getErrorCode())) {
                code = RespBairongSysCode.ERROR_PARAM.getCode();
                errMsg = se.getErrorMessage();
            }
        } else if (throwable instanceof TerminationException) {
            TerminationException se = (TerminationException) throwable;
            Object reps = se.getResponse();
            if (reps instanceof BairongOutDTO) return (BairongOutDTO) reps;
            else {
                logger.error("警告 TerminationException 对象 response 值只接受BairongOutDTO类!"
                        , new RuntimeException("非法的参数"));
                return null;
            }
        }
        return BairongOutDTO.builder()
                .code(code)
                .msg(errMsg)
                .build();
    }
}
