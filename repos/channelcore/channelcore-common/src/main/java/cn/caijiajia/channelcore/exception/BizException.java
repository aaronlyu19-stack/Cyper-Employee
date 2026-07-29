package cn.caijiajia.channelcore.exception;

import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespSystemCode;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BizException extends RuntimeException {
    private static final long serialVersionUID = 5552247856246043653L;
    private String errorCode;
    private String errorMessage;
    private String st;

    public BizException() {
        this.st = RespSystemCode.STATUS_F.getCode();
    }
    public BizException(ChannelBusinessErrorEnum errorEnum) {
        super(errorEnum.getMsg());
        this.errorCode = errorEnum.getCode();
        this.errorMessage = errorEnum.getMsg();
    }
    public BizException(String errorCode) {
        super(errorCode);
        this.st = RespSystemCode.STATUS_F.getCode();
    }

    public BizException(Throwable cause) {
        super(cause);
        this.st = RespSystemCode.STATUS_F.getCode();
    }

    public BizException(String errorCode, Throwable cause) {
        super(cause);
        this.st = RespSystemCode.STATUS_F.getCode();
        this.errorCode = errorCode;
    }

    public BizException(String errorCode, String message) {
        super(message);
        this.st = RespSystemCode.STATUS_F.getCode();
        this.errorCode = errorCode;
        this.errorMessage = message;
    }

    public BizException(String errorCode, String message, Throwable cause) {
        super(cause);
        this.st = RespSystemCode.STATUS_F.getCode();
        this.errorCode = errorCode;
        this.errorMessage = message;
    }

}
