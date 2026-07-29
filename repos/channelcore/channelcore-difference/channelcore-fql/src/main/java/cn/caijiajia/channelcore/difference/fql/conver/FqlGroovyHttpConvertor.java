package cn.caijiajia.channelcore.difference.fql.conver;

import cn.caijiajia.channelcore.difference.fql.constants.ResCode;
import cn.caijiajia.channelcore.difference.fql.exception.ParamConvertException;
import cn.caijiajia.channelcore.difference.fql.service.web.FqlResponseService;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.GroovyHttpConvertor;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 360数科智信请求参数转换器基类
 *
 * @author wangtaotao
 */
public abstract class FqlGroovyHttpConvertor extends GroovyHttpConvertor {

    @Autowired
    private FqlResponseService responseService;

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
            return responseService.buildResponse(ResCode.FAIL, se.getMessage());
        }
        if (throwable instanceof BizException) {
            BizException ex = (BizException) throwable;
            if (ChannelBusinessErrorEnum.PARAM_ERROR.getCode().equals(ex.getErrorCode())) {
                return responseService.buildResponse(ResCode.FAIL, ex.getErrorMessage());
            }
        }
        return null;
    }
}
