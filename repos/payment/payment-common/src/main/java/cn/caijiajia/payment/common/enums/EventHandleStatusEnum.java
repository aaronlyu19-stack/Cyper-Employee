package cn.caijiajia.payment.common.enums;

/**
 * event执行状态
 *
 * @date 2021-09-15 17:51
 */
public enum EventHandleStatusEnum {
    
    INIT, RETRY, SUCCESS, FAILED;

    public static boolean isInit(String value) {
        return INIT.name().equals(value);
    }

    public static boolean isInit(EventHandleStatusEnum value) {
        return INIT.equals(value);
    }

    public static boolean isRetry(String value) {
        return RETRY.name().equals(value);
    }

    public static boolean isRetry(EventHandleStatusEnum value) {
        return RETRY.equals(value);
    }

    public static boolean isSuccess(String value) {
        return SUCCESS.name().equals(value);
    }

    public static boolean isSuccess(EventHandleStatusEnum value) {
        return SUCCESS.equals(value);
    }

    public static boolean isFailed(String value) {
        return FAILED.name().equals(value);
    }

    public static boolean isFailed(EventHandleStatusEnum value) {
        return FAILED.equals(value);
    }

    public static boolean isFinished(String value) {
        return FAILED.name().equals(value) || SUCCESS.name().equals(value);
    }

    public static boolean isFinished(EventHandleStatusEnum value) {
        return FAILED.equals(value) || SUCCESS.equals(value);
    }

    public boolean isInit() {
        return INIT.equals(this);
    }

    public boolean isRetry() {
        return RETRY.equals(this);
    }

    public boolean isSuccess() {
        return SUCCESS.equals(this);
    }

    public boolean isFailed() {
        return FAILED.equals(this);
    }
}
