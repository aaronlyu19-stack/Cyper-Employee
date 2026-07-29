package cn.caijiajia.paymentengine.common.enums;

import java.util.EnumSet;

/**
 * @author wuxiaoxing
 * @create 2019-01-31 13:45
 */
public enum PayTradeHandleStatus {
    INIT("初始"),
    PROCESSING("处理中"),
    SUCCESS("成功"),
    PART_SUCCESS("部分成功"),
    FAILURE("失败"),
    INIT_ABORT("已作废");

    private String caption;

    private PayTradeHandleStatus(String caption) {
        this.caption = caption;
    }

    public String getCaption() {
        return this.caption;
    }

    public static boolean isProcessing(String value) {
        return PROCESSING.equals(PayTradeHandleStatus.valueOf(value));
    }

    public static boolean isProcessing(PayTradeHandleStatus value) {
        return PROCESSING.equals(value);
    }

    public static boolean isInit(String value) {
        return INIT.equals(PayTradeHandleStatus.valueOf(value));
    }

    public static boolean isInit(PayTradeHandleStatus value) {
        return INIT.equals(value);
    }

    public static boolean isFinalStatus(PayTradeHandleStatus value) {
        EnumSet<PayTradeHandleStatus> finalStatus = EnumSet.of(SUCCESS, FAILURE, PART_SUCCESS, INIT_ABORT);
        return finalStatus.contains(value);
    }
}
