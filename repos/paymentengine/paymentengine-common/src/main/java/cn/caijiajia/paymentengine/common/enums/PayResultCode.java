package cn.caijiajia.paymentengine.common.enums;

import java.util.EnumSet;

/**
 * @author wuxiaoxing
 * @create 2019-02-13 11:22
 */
public enum PayResultCode {
    NOT_FOUND,
    PROCESSING,
    SUCCESS,
    FAILURE;

    public static boolean isNotFound(String value) {
        return NOT_FOUND.equals(PayResultCode.valueOf(value));
    }

    public static boolean isNotFound(PayResultCode value) {
        return NOT_FOUND.equals(value);
    }

    public static boolean isProcessing(String value) {
        return PROCESSING.equals(PayResultCode.valueOf(value));
    }

    public static boolean isProcessing(PayResultCode value) {
        return PROCESSING.equals(value);
    }

    public static boolean isSuccess(String value) {
        return SUCCESS.equals(PayResultCode.valueOf(value));
    }

    public static boolean isSuccess(PayResultCode value) {
        return SUCCESS.equals(value);
    }

    public static boolean isFailure(String value) {
        return FAILURE.equals(PayResultCode.valueOf(value));
    }

    public static boolean isFailure(PayResultCode value) {
        return FAILURE.equals(value);
    }

    public static boolean isFinalStatus(PayResultCode value) {
        EnumSet<PayResultCode> finalStatus = EnumSet.of(SUCCESS, FAILURE);
        return finalStatus.contains(value);
    }
}
