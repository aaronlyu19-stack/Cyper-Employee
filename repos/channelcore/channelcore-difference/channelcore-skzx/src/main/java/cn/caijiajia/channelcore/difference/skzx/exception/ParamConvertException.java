package cn.caijiajia.channelcore.difference.skzx.exception;

import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;

/**
 * 参数转换失败异常
 *
 * @author wangtaotao
 * @Descriprion:
 * @Date：created in 2019/8/9
 */
public class ParamConvertException extends BizException {

    public ParamConvertException(String message) {
        super(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), message);
    }

}
