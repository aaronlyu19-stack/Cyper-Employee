package cn.caijiajia.paymentengine.common.enums;

import java.util.EnumSet;

/**
 * 打款结果状态
 */
public enum DepositHandleStatusEnum {
    INIT("初始"),
    PROCESSING("处理中"),
    SUCCESS("成功"),
    FAILURE("失败");

    private String caption;

    private DepositHandleStatusEnum(String caption) {
        this.caption = caption;
    }

    public String getCaption() {
        return this.caption;
    }

    public static boolean isProcessing(String value) {
        return PROCESSING.equals(DepositHandleStatusEnum.valueOf(value));
    }

    public static boolean isProcessing(DepositHandleStatusEnum value) {
        return PROCESSING.equals(value);
    }

    public static boolean isInit(String value) {
        return INIT.equals(DepositHandleStatusEnum.valueOf(value));
    }

    public static boolean isInit(DepositHandleStatusEnum value) {
        return INIT.equals(value);
    }

    public static boolean isFinalStatus(DepositHandleStatusEnum value) {
        EnumSet<DepositHandleStatusEnum> finalStatus = EnumSet.of(SUCCESS, FAILURE);
        return finalStatus.contains(value);
    }

    public static boolean isFinalStatus(String value) {
        return SUCCESS.equals(DepositHandleStatusEnum.valueOf(value))
                || FAILURE.equals(DepositHandleStatusEnum.valueOf(value));
    }

    public static boolean isSucess(String value) {
        return SUCCESS.equals(DepositHandleStatusEnum.valueOf(value));
    }

    public static boolean isSucess(DepositHandleStatusEnum value) {
        return SUCCESS.equals(value);
    }

}
