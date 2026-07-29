package cn.caijiajia.payment.bo;

/**
 * Created by roderickWang on 2/23/17.
 */
public class PayPassBack {
    private String bizCode;

    private String uid;

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public PayPassBack() {
    }

    public String getBizCode() {
        return bizCode;
    }

    public void setBizCode(String bizCode) {
        this.bizCode = bizCode;
    }
}
