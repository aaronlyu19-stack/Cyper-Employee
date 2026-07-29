package cn.caijiajia.hbloandeal.common.constant;
/**
 *  我的账单展示类型
 * */
public enum BillTypeEnum {

    REPAY("应还"),TO_REPAY("待还"),HISTORY("历史");

    private String describe;

    BillTypeEnum(String describe) {
        this.describe = describe;
    }

    public String getDescribe() {
        return describe;
    }

    public void setDescribe(String describe) {
        this.describe = describe;
    }

}
