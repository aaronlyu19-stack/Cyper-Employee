package cn.caijiajia.channelcore.difference.skzx.crypt.exception;


/**
 * 360数科智信业务失败异常
 *
 * @author wangtaotao
 * @Descriprion:
 * @Date：created in 2019/8/9
 */
public class SkzxBizException extends RuntimeException {

    private static final long serialVersionUID = -6840372071121243558L;

    public SkzxBizException() {
        super();
    }

    public SkzxBizException(String msg) {
        super(msg);
    }

    public SkzxBizException(Throwable throwable) {
        super(throwable);
    }

    public SkzxBizException(String msg,Throwable throwable) {
        super(msg, throwable);
    }
}
