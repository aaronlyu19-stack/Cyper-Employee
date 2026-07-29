package cn.caijiajia.channelcore.difference.tckj.exception;

import cn.caijiajia.channelcore.difference.tckj.constants.ResCode;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.TckjResponseWrapper;
import cn.caijiajia.channelcore.exception.TerminationException;

/**
 * 验签失败异常
 *
 * @author wangtaotao
 * @Descriprion:
 * @Date：created in 2019/8/14
 */
public class SignVerifyException extends TerminationException {

    public SignVerifyException() {
        super(TckjResponseWrapper.builder()
                .code(ResCode.SIGN_ERROR.getCode())
                .msg(ResCode.SIGN_ERROR.getMsg()).build());
    }

    public SignVerifyException(Throwable throwable) {
        super(throwable, TckjResponseWrapper.builder()
                .code(ResCode.SIGN_ERROR.getCode())
                .msg(ResCode.SIGN_ERROR.getMsg()).build());
    }
}
