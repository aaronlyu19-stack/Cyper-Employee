package cn.caijiajia.repayengine.util.exception;

import cn.caijiajia.mvc.exceptions.CjjClientException;

/**
 * 资源锁定失败异常，抛出此异常时，表示资源明确无法锁定，流程可以直接置失败。
 *
 * @author liMingLiang
 * @date 2020/10/22
 */
public class ResourceLockFailedException extends CjjClientException {

    public ResourceLockFailedException() {
    }

    public ResourceLockFailedException(Throwable cause) {
        super(cause);
    }

    public ResourceLockFailedException(int httpStatus) {
        super(httpStatus);
    }

    public ResourceLockFailedException(int httpStatus, int code, String message) {
        super(httpStatus, code, message);
    }

    public ResourceLockFailedException(int httpStatus, int code, String message, Throwable cause) {
        super(httpStatus, code, message, cause);
    }

    public ResourceLockFailedException(int code, String message) {
        super(code, message);
    }

    public ResourceLockFailedException(int code, String message, ErrorLevel errorLevel) {
        super(code, message, errorLevel);
    }

    public ResourceLockFailedException(int code, String message, String developerMessage) {
        super(code, message, developerMessage);
    }

    public ResourceLockFailedException(int code, String message, Throwable cause) {
        super(code, message, cause);
    }

    public ResourceLockFailedException(int code, String message, ErrorLevel errorLevel, Throwable cause) {
        super(code, message, errorLevel, cause);
    }

    public ResourceLockFailedException(int code, String message, String developerMessage, Throwable cause) {
        super(code, message, developerMessage, cause);
    }

    public ResourceLockFailedException(int code, String message, String developerMessage, ErrorLevel errorLevel) {
        super(code, message, developerMessage, errorLevel);
    }

    public ResourceLockFailedException(int code, String message, String developerMessage, ErrorLevel errorLevel, Throwable cause) {
        super(code, message, developerMessage, errorLevel, cause);
    }
}
