package cn.caijiajia.repayengine.common.enums;

import lombok.Getter;

/**
 * @author limingliang
 */

public enum DeductStatus {
    /**
     * DeductStatus
     */
    INIT("已创建"),
    PRE_DEDUCT("待扣款"),
    DEDUCTING("扣款中"),
    DEDUCT_SUCCESS("扣款成功"),
    DEDUCT_FAILED("扣款失败"),
    RECORD_SUCCESS("入账成功"),
    RECORD_FAILED("入账失败"),
    ABORTED("已作废");

    @Getter
    private String caption;

    DeductStatus(String caption) {
        this.caption = caption;
    }

    /**
     * 当前状态是否为终态
     */
    public boolean isFinishedStatus() {
        return DEDUCT_SUCCESS.equals(this) || DEDUCT_FAILED.equals(this) ||
                RECORD_SUCCESS.equals(this) ||
                RECORD_FAILED.equals(this) ||
                ABORTED.equals(this);
    }

    /**
     * 当前状态是否为终态
     */
    public boolean isDeductUnFinished() {
        return INIT.equals(this) || DEDUCTING.equals(this) || PRE_DEDUCT.equals(this);
    }


    /**
     * 当前状态是否为终态
     */
    public boolean isDeductFinished() {
        return DEDUCT_SUCCESS.equals(this) || DEDUCT_FAILED.equals(this) || ABORTED.equals(this);

    }

    /**
     * 当前状态是否为终态
     */
    public boolean isReconFinished() {
        return RECORD_SUCCESS.equals(this) || RECORD_FAILED.equals(this);
    }

    /**
     * 当前状态是否为终态
     */
    public boolean isRepayFinished() {
        return RECORD_SUCCESS.equals(this) || RECORD_FAILED.equals(this) || ABORTED.equals(this);
    }

    /**
     * 当前状态是否为已创建
     */
    public boolean isInit() {
        return INIT.equals(this);
    }

    /**
     * 当前状态是否为扣款中
     */
    public boolean isDeducting() {
        return DEDUCTING.equals(this);
    }
}
