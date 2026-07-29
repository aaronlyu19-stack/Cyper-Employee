package cn.caijiajia.hbloandeal.contants;

/**
 * 借款记录上返回给前端用来区分借款记录中订单类型
 *
 * @author hh～～
 * @date 2024-02-01 14:56
 */
public enum LendLogOrderTypeEnums {
    LOAN("借款"), ENJOY_PAY("还享花");

    private String desc;

    LendLogOrderTypeEnums(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }
}
