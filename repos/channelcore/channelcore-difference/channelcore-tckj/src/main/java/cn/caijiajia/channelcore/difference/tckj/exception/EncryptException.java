package cn.caijiajia.channelcore.difference.tckj.exception;

import cn.caijiajia.channelcore.difference.tckj.constants.ResCode;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.TckjResponseWrapper;
import cn.caijiajia.channelcore.exception.TerminationException;

/**
 * 解密失败异常
 *
 * @author wangtaotao
 * @Descriprion:
 * @Date：created in 2019/8/9
 */
public class EncryptException extends TerminationException {

    public EncryptException() {
        super(TckjResponseWrapper.builder()
                .code(ResCode.DECRYPT_ERROR.getCode())
                .msg(ResCode.DECRYPT_ERROR.getMsg()).build());
    }

    public EncryptException(String msg) {
        super(TckjResponseWrapper.builder()
                .code(ResCode.DECRYPT_ERROR.getCode())
                .msg(msg).build());
    }

    public EncryptException(Throwable throwable) {
        super(throwable, TckjResponseWrapper.builder()
                .code(ResCode.DECRYPT_ERROR.getCode())
                .msg(ResCode.DECRYPT_ERROR.getMsg()).build());
    }
}
