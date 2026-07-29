package cn.caijiajia.channelcore.exception;

/**
 * 签名异常
 *
 * @author toyz
 */
public class SignVerifyException extends RuntimeException {
    private static final String DEFAULT_MSG = "验签失败";

    public SignVerifyException() {
        super(DEFAULT_MSG);
    }

    public SignVerifyException(String message) {
        super(message);
    }

    public SignVerifyException(Throwable throwable) {
        super(throwable);
    }
}
