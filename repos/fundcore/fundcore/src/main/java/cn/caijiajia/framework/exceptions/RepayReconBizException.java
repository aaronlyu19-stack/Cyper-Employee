package cn.caijiajia.framework.exceptions;

public class RepayReconBizException extends RuntimeException {
    public RepayReconBizException() {
        super();
    }

    public RepayReconBizException(String message) {
        super(message);
    }

    public RepayReconBizException(String message, Throwable cause) {
        super(message, cause);
    }

    public RepayReconBizException(Throwable cause) {
        super(cause);
    }
}
