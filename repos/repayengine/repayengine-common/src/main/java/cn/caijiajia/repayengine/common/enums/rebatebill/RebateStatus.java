package cn.caijiajia.repayengine.common.enums.rebatebill;

import lombok.Getter;

/**
 * 优惠券提现状态枚举
 */
public enum RebateStatus {

    INIT("优惠返现待返现"), PRE_REBATE("优惠返现锁定"), REBATING("优惠返现处理中"), ABORTED("优惠返现废弃"),
    REBATE_SUCCESS("优惠返现成功"), REBATE_FAILED("优惠返现失败");
    @Getter
    private String caption;

    RebateStatus(String caption) {
        this.caption = caption;
    }

    /**
     * 当前状态是否为终态
     */
    public boolean isFinishedStatus() {
        return REBATE_SUCCESS.equals(this) || REBATE_FAILED.equals(this) || ABORTED.equals(this);
    }
}
