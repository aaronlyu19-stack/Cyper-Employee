package cn.caijiajia.lendengine.constant;

public enum HandleStatus {

    INIT, RETRY, SUCCESS, FAILED, SUSPEND;

    public static boolean isInit(String value) {
        return INIT.name().equals(value);
    }

    public static boolean isInit(HandleStatus value) {
        return INIT.equals(value);
    }

    public static boolean isRetry(String value) {
        return RETRY.name().equals(value);
    }

    public static boolean isRetry(HandleStatus value) {
        return RETRY.equals(value);
    }

    public static boolean isSuccess(String value) {
        return SUCCESS.name().equals(value);
    }

    public static boolean isSuccess(HandleStatus value) {
        return SUCCESS.equals(value);
    }

    public static boolean isFailed(String value) {
        return FAILED.name().equals(value);
    }

    public static boolean isFailed(HandleStatus value) {
        return FAILED.equals(value);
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
