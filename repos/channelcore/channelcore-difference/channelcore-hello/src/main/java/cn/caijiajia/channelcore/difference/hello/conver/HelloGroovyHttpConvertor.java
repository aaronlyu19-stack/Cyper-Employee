package cn.caijiajia.channelcore.difference.hello.conver;

import cn.caijiajia.channelcore.difference.hello.entity.webvo.HelloResponseBody;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.GroovyHttpConvertor;
import lombok.extern.slf4j.Slf4j;

/**
 * @author xun.wang
 * @description HelloGroovyHttpConvertor
 * @date 2020/9/24 3:23 下午
 */
@Slf4j
public abstract class HelloGroovyHttpConvertor extends GroovyHttpConvertor {

    @Override
    public Response exceptionConvert(Throwable throwable) {
        log.warn("异常",throwable);
        String errMsg="服务异常";
        if (throwable instanceof ServiceException) {
            ServiceException se = (ServiceException)throwable;
            errMsg=se.getErrorMessage();
        }else if(throwable instanceof BizException){
            BizException se = (BizException)throwable;
            errMsg=se.getErrorMessage();
        }else if(throwable instanceof TerminationException) {
        }

        HelloResponseBody responseBody = HelloResponseBody.builder()
                .result(1)
                .errMsg(errMsg)
                .build();

        return responseBody;
    }
}
