package cn.caijiajia.channelcore.difference.tckj.conver;

import cn.caijiajia.channelcore.difference.tckj.constants.ResCode;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.TckjResponseWrapper;
import cn.caijiajia.channelcore.difference.tckj.exception.ParamConvertException;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.GroovyHttpConvertor;

/**
 * 58同城请求参数转换器基类
 * @author wangtaotao
 */
public abstract class TckjGroovyHttpConvertor extends GroovyHttpConvertor {

    /**
     * 转换过程中产生的自定义异常处理
     * @param throwable
     * @return
     */
    @Override
    public Response exceptionConvert(Throwable throwable) {
        if (throwable instanceof ParamConvertException) {
            ParamConvertException se = (ParamConvertException) throwable;
            return TckjResponseWrapper.builder()
                    .code(ResCode.PARAM_ERROR.getCode())
                    .msg(se.getErrorMessage())
                    .build();
        }
        if (throwable instanceof BizException) {
            BizException ex = (BizException) throwable;
            if (ChannelBusinessErrorEnum.PARAM_ERROR.getCode().equals(ex.getErrorCode())) {
                return TckjResponseWrapper.builder()
                        .code(ResCode.PARAM_ERROR.getCode())
                        .msg(ex.getErrorMessage())
                        .build();
            }
        }
        return null;
    }
}
