package cn.caijiajia.loancore.function.exception;

/**
 * 可重试异常
 * 抛出此异常时，任务状态将被设为RETRY，等待下次调度重试
 *
 * @author zfl
 * @date 2026-02-10
 */
public class RetryableException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * 重试错误
     * @param message 错误信息
     */
    public RetryableException(String message) {
        super(message);
    }

    /**
     * 重试错误
     * @param message 错误信息
     * @param cause 错误原因
     */
    public RetryableException(String message, Throwable cause) {
        super(message, cause);
    }
}
