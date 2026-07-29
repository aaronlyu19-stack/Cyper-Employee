package cn.caijiajia.channelcore.exception;

/**
 * 解密异常
 *
 * @author toyz
 */
public class DecryptException extends RuntimeException {

    public DecryptException(String message) {
        super(message);
    }

    public DecryptException(Throwable throwable) {
        super(throwable);
    }

    public DecryptException(String message, Throwable throwable) {
        super(message, throwable);
    }
}
