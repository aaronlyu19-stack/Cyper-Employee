package cn.caijiajia.hbloandeal.common.constant;

/**
 * Created by huchaofeng on 2017/5/16.
 */
public enum RepaymentResultType {

    REPAY_FAILED("还款失败"),REPAY_SUCCESS("还款成功"),REPAY_PAYING("还款中");

    private String describe;


    RepaymentResultType(String describe) {
        this.describe = describe;
    }

    public String getDescribe() {
        return describe;
    }

    public void setDescribe(String describe) {
        this.describe = describe;
    }

}
