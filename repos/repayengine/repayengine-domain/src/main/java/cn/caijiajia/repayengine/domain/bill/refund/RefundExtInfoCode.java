package cn.caijiajia.repayengine.domain.bill.refund;

import lombok.Getter;

/**
 * @author liMingLiang
 * @date 2020/4/15
 */
public enum RefundExtInfoCode {

    /**
     * refundExtInfoCode
     */
    REQUEST_SOURCE("requestSource", "请求来源"),
    REFUND_SCENE("refundScene", "退款场景"),
    ;

    @Getter
    private final String key;

    @Getter
    private final String caption;

    RefundExtInfoCode(String key, String caption) {
        this.key = key;
        this.caption = caption;
    }
}
