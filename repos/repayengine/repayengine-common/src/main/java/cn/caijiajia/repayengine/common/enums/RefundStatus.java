package cn.caijiajia.repayengine.common.enums;

import lombok.Getter;

public enum RefundStatus {

    /**
     * RefundStatus
     */
    INIT("初始"), PRE_REFUND("待退款"), REFUNDING("退款处理中"), ABORTED("废弃"),
    REFUND_SUCCESS("退款成功"), REFUND_FAILED("退款失败");
    @Getter
    private String caption;

    RefundStatus(String caption) {
        this.caption = caption;
    }

    /**
     * 当前状态是否为终态
     */
    public boolean isFinishedStatus() {
        return REFUND_SUCCESS.equals(this) || REFUND_FAILED.equals(this) || ABORTED.equals(this);
    }
}
