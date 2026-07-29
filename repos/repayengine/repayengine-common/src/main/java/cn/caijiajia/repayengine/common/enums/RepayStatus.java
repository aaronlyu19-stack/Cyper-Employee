package cn.caijiajia.repayengine.common.enums;

import lombok.Getter;

/**
 * @author shehong
 * @date 2018/11/28
 */
public enum RepayStatus {

    INIT("还款处理中"),
    INIT_ABORT("还款提交失败"),
    PRE_LOCK("还款待扣款"),
    PROCESSING("还款扣款中"),
    SUCCESS("还款成功"),
    PART_SUCCESS("部分还款成功"),
    FAILURE("还款失败");

    @Getter
    private String caption;

    RepayStatus(String caption) {
        this.caption = caption;
    }

    public static boolean isInit(RepayStatus value) {
        return INIT.equals(value);
    }

    public static boolean isProcessing(RepayStatus value) {
        return PROCESSING.equals(value);
    }

    public static boolean isPartSuccess(RepayStatus value) {
        return PART_SUCCESS.equals(value);
    }

    public static boolean isSuccess(RepayStatus value) {
        return SUCCESS.equals(value);
    }

    public static boolean isFailure(RepayStatus value) {
        return FAILURE.equals(value);
    }

    public static boolean isInitAbort(RepayStatus value) {
        return INIT_ABORT.equals(value);
    }

    public boolean isInit() {
        return INIT.equals(this);
    }

    public boolean isProcessing() {
        return PROCESSING.equals(this);
    }

    public boolean isPartSuccess() {
        return PART_SUCCESS.equals(this);
    }

    public boolean isSuccess() {
        return SUCCESS.equals(this);
    }

    public boolean isFailure() {
        return FAILURE.equals(this);
    }

    public boolean isInitAbort() {
        return INIT_ABORT.equals(this);
    }

    public boolean isFinished() {
        return this.isPartSuccess() || this.isSuccess() || this.isFailure() || this.isInitAbort();
    }
}
