package cn.caijiajia.channelcore.exception;

/**
 * 加密异常
 *
 * @author toyz
 */
public class EncryptException extends RuntimeException {

    public EncryptException(String message) {
        super(message);
    }

    public EncryptException(Throwable throwable) {
        super(throwable);
    }

    public EncryptException(String message, Throwable throwable) {
        super(message, throwable);
    }
}
