package cn.caijiajia.channelcoreapi.exception;

import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.framework.exceptions.CjjException;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpStatus;

/**
 * <pre>
 * 业务异常
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/31
 */
@Getter
public class ApiBizException extends CjjException {

    private static final long serialVersionUID = 5258028730596934340L;
    /**
     * 异常码
     */
    private final int errorCode;

    /**
     * 异常信息
     */
    private final String errorMsg;

    public ApiBizException(ResponseEnum responseEnum) {
        super(responseEnum.getHttpStatus().value(), responseEnum.getCode(), responseEnum.getMsg());
        this.errorCode = responseEnum.getCode();
        this.errorMsg = responseEnum.getMsg();
    }

    public ApiBizException(ResponseEnum responseEnum, Throwable cause) {
        super(responseEnum.getHttpStatus().value(), responseEnum.getCode(), responseEnum.getMsg(), cause);
        this.errorCode = responseEnum.getCode();
        this.errorMsg = responseEnum.getMsg();
    }

    public ApiBizException(int errorCode, String errorMsg) {
        super(HttpStatus.INTERNAL_SERVER_ERROR.value(), errorCode, errorMsg);
        this.errorCode = errorCode;
        this.errorMsg = errorMsg;
    }

    public ApiBizException(int errorCode, String errorMsg, Throwable cause) {
        super(HttpStatus.INTERNAL_SERVER_ERROR.value(), errorCode, errorMsg, cause);
        this.errorCode = errorCode;
        this.errorMsg = errorMsg;
    }

    public ApiBizException(ResponseEnum responseEnum, String message) {
        super(responseEnum.getHttpStatus().value(), responseEnum.getCode(), message);
        this.errorCode = responseEnum.getCode();
        this.errorMsg = StringUtils.defaultIfBlank(message, responseEnum.getMsg());
    }

}
