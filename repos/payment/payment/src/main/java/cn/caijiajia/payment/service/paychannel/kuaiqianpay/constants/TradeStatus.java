package cn.caijiajia.payment.service.paychannel.kuaiqianpay.constants;

/**
 * @author liMingLiang
 * @date 2019-05-17
 */
public enum TradeStatus {
    /**
     * TradeStatus
     */
    SUCCESS("成功"),
    FAILED("失败"),
    UNKNOWN("未知"),
    ;

    /**
     * 业务描述
     */
    private String caption;

    TradeStatus(String caption) {
        this.caption = caption;
    }
}
