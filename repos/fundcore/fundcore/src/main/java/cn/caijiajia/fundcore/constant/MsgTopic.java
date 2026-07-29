package cn.caijiajia.fundcore.constant;

public class MsgTopic {
    public static final String DEDUCT_SUCCESS_TRIGGER = "loanmarket.trigger.deductSuccess";
    public static final String DEDUCT_SUCCESS_EXCHANGE = "loanmarket.exchange.deductSuccess";
    public static final String EXCHANGE_LEND_FAIL_REASON = "pay.exchange.lendFailReason";
    public static final String LEND_EXCHAGE_TRIALINFO = "lend.exchange.trialinfo";
    public static final String EXCHANGE_DOTSA = "contract.exchange.dotsa";
    // 发送神策的数据
    public static final String SENSORSDATA_FUNDCORE = "sensorsdata.exchange.fundcore";

    //借款成功
    public static final String EXCHANGE_LEND_SUCCESS = "bankgateway.exchange.lendSuccess";

    //结清证明通知
    public static final String SETTLE_CERT = "fundcore.exchange.settle.cert";


    private MsgTopic() {
    }
}
