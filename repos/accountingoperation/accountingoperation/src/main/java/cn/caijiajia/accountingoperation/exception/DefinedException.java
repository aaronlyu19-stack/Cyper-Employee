package cn.caijiajia.accountingoperation.exception;

/**
 * @author : wangzhicheng
 * @create 2023/6/3 12:11 PM
 */
public class DefinedException extends RuntimeException{
    private static final long serialVersionUID = -1814878190103898946L;
    private int httpStatus;
    private int code;
    private String developerMessage;
    private String errorLevel;

    public DefinedException(int code, String message) {
        super(message);
        this.errorLevel = DefinedException.ErrorLevel.FATAL.getValue();
        this.httpStatus = 422;
        this.code = code;
    }

    public DefinedException(int httpStatus, int code, String message) {
        super(message);
        this.errorLevel = DefinedException.ErrorLevel.FATAL.getValue();
        this.httpStatus = httpStatus;
        this.code = code;
    }

    public DefinedException(int httpStatus, int code, String message, DefinedException.ErrorLevel errorLevel) {
        super(message);
        this.errorLevel = DefinedException.ErrorLevel.FATAL.getValue();
        this.httpStatus = httpStatus;
        this.code = code;
        this.errorLevel = errorLevel.getValue();
    }

    public DefinedException(int httpStatus, int code, String message, String developerMessage) {
        super(message);
        this.errorLevel = DefinedException.ErrorLevel.FATAL.getValue();
        this.httpStatus = httpStatus;
        this.code = code;
        this.developerMessage = developerMessage;
    }

    public DefinedException(int httpStatus, int code, String message, Throwable cause) {
        super(message, cause);
        this.errorLevel = DefinedException.ErrorLevel.FATAL.getValue();
        this.httpStatus = httpStatus;
        this.code = code;
    }

    public DefinedException(int httpStatus, int code, String message, DefinedException.ErrorLevel errorLevel, Throwable cause) {
        super(message, cause);
        this.errorLevel = DefinedException.ErrorLevel.FATAL.getValue();
        this.httpStatus = httpStatus;
        this.code = code;
        this.errorLevel = errorLevel.getValue();
    }

    public DefinedException(int httpStatus, int code, String message, String developerMessage, Throwable cause) {
        super(message, cause);
        this.errorLevel = DefinedException.ErrorLevel.FATAL.getValue();
        this.httpStatus = httpStatus;
        this.code = code;
        this.developerMessage = developerMessage;
    }

    public DefinedException(int httpStatus, int code, String message, String developerMessage, DefinedException.ErrorLevel errorLevel) {
        super(message);
        this.errorLevel = DefinedException.ErrorLevel.FATAL.getValue();
        this.httpStatus = httpStatus;
        this.code = code;
        this.developerMessage = developerMessage;
        this.errorLevel = errorLevel.getValue();
    }

    public DefinedException(int httpStatus, int code, String message, String developerMessage, DefinedException.ErrorLevel errorLevel, Throwable cause) {
        super(message, cause);
        this.errorLevel = DefinedException.ErrorLevel.FATAL.getValue();
        this.httpStatus = httpStatus;
        this.code = code;
        this.developerMessage = developerMessage;
        this.errorLevel = errorLevel.getValue();
    }

    public int getCode() {
        return this.code;
    }

    public int getHttpStatus() {
        return this.httpStatus;
    }

    public String getDeveloperMessage() {
        return this.developerMessage;
    }

    public String getErrorLevel() {
        return this.errorLevel;
    }

    public static enum ErrorLevel {
        WEAK("-1"),
        NORMAL("0"),
        FATAL("1");

        private String value;

        private ErrorLevel(String value) {
            this.value = value;
        }

        public String getValue() {
            return this.value;
        }
    }
}
