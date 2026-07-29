package cn.caijiajia.channelcore.components.common.param;

import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;

/**
 * 参数校验异常
 *
 * @author wuxiaoxing
 * @date 2023/4/20 17:01
 */
public class ParamCheckException extends BizException {

    /**
     * 构造方法
     *
     * @param message 错误信息
     */
    public ParamCheckException(String message) {
        super(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), message);
    }

}
