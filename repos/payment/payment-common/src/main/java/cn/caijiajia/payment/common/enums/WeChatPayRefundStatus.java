package cn.caijiajia.payment.common.enums;

/**
 * Created by huchaofeng on 2017/6/16.
 */
public enum WeChatPayRefundStatus {
    //退款初始状态—退款成功—退款关闭—退款处理中-退款异常
    INIT("UNKNOWN"),SUCCESS("SUCCESS"),REFUNDCLOSE("FAILED"),PROCESSING("UNKNOWN"),CHANGE("FAILED"),FAIL("FAILED");

    private String result;

    WeChatPayRefundStatus(String result) {
        this.result = result;
    }

    public String getResult() {
        return result;
    }

}
