package cn.caijiajia.payment.common.constant;

import lombok.Getter;

/**
 * @author liMingLiang
 * @date 2019-05-08
 */
public enum PayStatus {
    /**
     * PayStatus
     */
    SUCCESS("成功"),
    FAILED("失败"),
    UNKNOWN("处理中"),
    ;

    @Getter
    private String caption;

    PayStatus(String caption) {
        this.caption = caption;
    }

    public static boolean isFinalStatus(PayStatus value) {
        return value == SUCCESS || value == FAILED;
    }
}
