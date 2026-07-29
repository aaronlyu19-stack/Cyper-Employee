package cn.caijiajia.channelcore.difference.tcfq.conver;

import cn.caijiajia.channelcore.difference.tcfq.exception.ParamConvertException;
import cn.caijiajia.channelcore.entity.webvo.ResponseWrapper;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.GroovyHttpConvertor;

/**
 * 甜橙分期请求参数转换器基类
 *
 * @author wangtaotao
 */
public abstract class TcfqGroovyHttpConvertor extends GroovyHttpConvertor {

    /**
     * 转换过程中产生的自定义异常处理
     *
     * @param throwable
     * @return
     */
    @Override
    public Response exceptionConvert(Throwable throwable) {
        if (throwable instanceof ParamConvertException) {
            ParamConvertException se = (ParamConvertException) throwable;
            return ResponseWrapper.builder()
                    .code(RespChannelCoreCode.STATUS_400.getCode())
                    .msg(se.getErrorMessage())
                    .build();
        }
        if (throwable instanceof BizException) {
            BizException ex = (BizException) throwable;
            if (ChannelBusinessErrorEnum.PARAM_ERROR.getCode().equals(ex.getErrorCode())) {
                return ResponseWrapper.builder()
                        .code(RespChannelCoreCode.STATUS_400.getCode())
                        .msg(ex.getErrorMessage())
                        .build();
            }
        }
        return null;
    }
}
