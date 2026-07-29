package cn.caijiajia.channelcoreapi.constants.repay;

import lombok.Getter;

/**
 * 还款状态
 *
 * @author wuqingwu
 * @create 2025/02/13 10:21
 */
@Getter
public enum RepayStatusEnum {

    /**
     * 还款状态
     */
    INIT("初始化", "P"),
    SUBMIT_FAILED("提交失败", "F"),
    PRE_PROCESSING("还款待处理", "P"),
    PROCESSING("还款处理中", "P"),
    SUBMIT_SUCCESS("提交成功", "P"),
    SUCCESS("还款成功", "S"),
    PART_SUCCESS("还款部分成功", "S"),
    FAILED("还款失败", "F");


    private String message;
    private String repayStatus;

    RepayStatusEnum(String message, String repayStatus) {
        this.message = message;
        this.repayStatus = repayStatus;
    }

    /**
     * 是否是还款处理中
     *
     * @param repayStatus 还款状态
     * @return boolean
     */
    public static boolean isProcessing(RepayStatusEnum repayStatus) {
        return INIT.equals(repayStatus) || PRE_PROCESSING.equals(repayStatus) || PROCESSING.equals(repayStatus);
    }

    /**
     * 是否还款提交失败
     *
     * @param repayStatus 还款状态
     * @return boolean
     */
    public static boolean isSubmitFailed(RepayStatusEnum repayStatus) {
        return SUBMIT_FAILED.equals(repayStatus);
    }

    public boolean isFinishedStatus() {
        return SUBMIT_FAILED.equals(this) ||
                SUCCESS.equals(this) ||
                PART_SUCCESS.equals(this) ||
                FAILED.equals(this);
    }

    public boolean isSuccessStatus() {
        return SUCCESS.equals(this) ||
                PART_SUCCESS.equals(this);
    }

    public boolean isPreProcessing() {
        return PRE_PROCESSING.equals(this);
    }

    public boolean isProcessing() {
        return PROCESSING.equals(this);
    }
}
