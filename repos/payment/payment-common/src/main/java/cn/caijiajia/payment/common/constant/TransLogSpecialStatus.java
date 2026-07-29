package cn.caijiajia.payment.common.constant;

import lombok.Getter;

/**
 * transLog结果的特殊状态
 *
 * @author liMingLiang
 * @date 2019-08-06
 */
public enum TransLogSpecialStatus {
    /**
     * transLogSpecialStatus
     */
    INSUFFICIENT_AMOUNT("余额不足");

    @Getter
    private String caption;

    TransLogSpecialStatus(String caption) {
    }
}
