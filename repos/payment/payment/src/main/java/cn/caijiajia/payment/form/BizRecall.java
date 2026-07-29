package cn.caijiajia.payment.form;

/**
 * Created by roderickWang on 1/15/16.
 */
public class BizRecall {

    public BizRecall(String bizCode, String state) {
        this.bizCode = bizCode;
        this.state = state;
    }

    private String bizCode;

    private String state;

    public String getBizCode() {
        return bizCode;
    }

    public void setBizCode(String bizCode) {
        this.bizCode = bizCode;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }
}
