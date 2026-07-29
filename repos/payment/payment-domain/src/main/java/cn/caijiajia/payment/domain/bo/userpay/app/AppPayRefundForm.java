package cn.caijiajia.payment.domain.bo.userpay.app;

/**
 * Created by roderickWang on 3/1/17.
 */
public class AppPayRefundForm {

    private String bizCode;

    private String originBizSerial;

    private String bizSerial;

    private String reason;

    private String amount;

    /**
     * 退款交易明细: List<TransDetailBo>
     */
    private String transDetail;

    private String transactionChannelSource;

    public String getAmount() {
        return amount;
    }

    public void setAmount(String amount) {
        this.amount = amount;
    }

    public AppPayRefundForm() {
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getOriginBizSerial() {
        return originBizSerial;
    }

    public void setOriginBizSerial(String originBizSerial) {
        this.originBizSerial = originBizSerial;
    }

    public String getBizSerial() {
        return bizSerial;
    }

    public void setBizSerial(String bizSerial) {
        this.bizSerial = bizSerial;
    }

    public String getTransDetail() {
        return transDetail;
    }

    public void setTransDetail(String transDetail) {
        this.transDetail = transDetail;
    }

    public String getTransactionChannelSource() {
        return transactionChannelSource;
    }

    public void setTransactionChannelSource(String transactionChannelSource) {
        this.transactionChannelSource = transactionChannelSource;
    }

    public String getBizCode() {
        return bizCode;
    }

    public void setBizCode(String bizCode) {
        this.bizCode = bizCode;
    }
}
