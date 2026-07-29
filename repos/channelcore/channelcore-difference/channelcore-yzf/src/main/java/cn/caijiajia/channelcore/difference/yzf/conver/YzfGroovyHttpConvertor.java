package cn.caijiajia.channelcore.difference.yzf.conver;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.GroovyHttpConvertor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public abstract class YzfGroovyHttpConvertor extends GroovyHttpConvertor {
    @Override
    public Response exceptionConvert(Throwable throwable) {
        log.warn("异常", throwable);
        String erroCode = null;
        String errMsg = "服务异常";
        if (throwable instanceof ServiceException) {
            ServiceException se = (ServiceException) throwable;
            erroCode = se.getErrorCode();
            errMsg = se.getErrorMessage();
        } else if (throwable instanceof BizException) {
            BizException se = (BizException) throwable;
            erroCode = se.getErrorCode();
            errMsg = se.getErrorMessage();
        } else if (throwable instanceof TerminationException) {
            TerminationException se = (TerminationException) throwable;
            Object reps = se.getResponse();
            if (reps instanceof DefaultResponseBody) return (DefaultResponseBody) reps;
            else {
                log.error("警告 TerminationException 对象 response 值只接受DefaultResponseBody类!"
                        , new RuntimeException("非法的参数"));
                return null;
            }
        }

        DefaultResponseBody responseBody = DefaultResponseBody.builder()
                .result(RespChannelCoreCode.STATUS_F.getCode())
                .reasonCode(erroCode)
                .reasonMsg(errMsg)
                .build();

        return responseBody;
    }
}
