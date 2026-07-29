package cn.caijiajia.channelcore.difference.fql.exception;

/**
 * @author wuxiaoxing
 * @date 2023/3/22 15:40
 */
public class FqlBizException extends RuntimeException {
    public FqlBizException() {
        super();
    }

    public FqlBizException(String msg) {
        super(msg);
    }

    public FqlBizException(Throwable throwable) {
        super(throwable);
    }

    public FqlBizException(String msg,Throwable throwable) {
        super(msg, throwable);
    }
}
