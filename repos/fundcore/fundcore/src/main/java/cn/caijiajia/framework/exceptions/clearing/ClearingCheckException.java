package cn.caijiajia.framework.exceptions.clearing;

import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import org.springframework.http.HttpStatus;

public class ClearingCheckException extends CjjException {

    private static final long serialVersionUID = -7522842624612125682L;

    public ClearingCheckException(String message) {
        super(HttpStatus.INTERNAL_SERVER_ERROR.value(), ErrorResponse.SYSTEM_ERROR_CODE, message);
    }

    public ClearingCheckException(int code, String message) {
        super(HttpStatus.INTERNAL_SERVER_ERROR.value(), code, message);
    }

    public ClearingCheckException(int code, String message, ErrorLevel errorLevel) {
        super(HttpStatus.INTERNAL_SERVER_ERROR.value(), code, message, errorLevel);
    }

    public ClearingCheckException(int code, String message, String developerMessage) {
        super(HttpStatus.INTERNAL_SERVER_ERROR.value(), code, message, developerMessage);
    }

    public ClearingCheckException(int code, String message, Throwable cause) {
        super(HttpStatus.INTERNAL_SERVER_ERROR.value(), code, message, cause);
    }

    public ClearingCheckException(int code, String message, ErrorLevel errorLevel, Throwable cause) {
        super(HttpStatus.INTERNAL_SERVER_ERROR.value(), code, message, errorLevel, cause);
    }

    public ClearingCheckException(int code, String message, String developerMessage, Throwable cause) {
        super(HttpStatus.INTERNAL_SERVER_ERROR.value(), code, message, developerMessage, cause);
    }

    public ClearingCheckException(int code, String message, String developerMessage, ErrorLevel errorLevel) {
        super(HttpStatus.INTERNAL_SERVER_ERROR.value(), code, message, developerMessage, errorLevel);
    }

    public ClearingCheckException(int code, String message, String developerMessage, ErrorLevel errorLevel, Throwable cause) {
        super(HttpStatus.INTERNAL_SERVER_ERROR.value(), code, message, developerMessage, errorLevel, cause);
    }
}
