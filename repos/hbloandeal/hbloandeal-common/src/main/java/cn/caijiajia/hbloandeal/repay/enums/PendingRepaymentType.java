package cn.caijiajia.hbloandeal.repay.enums;

/**
 * @program: hbloandeal
 * @description: 待还类型
 * @author: chenxinxin
 * @create: 2020-07-21 16:52
 **/
public enum PendingRepaymentType {

    SEVEN_DAY(1, "7日内待还"),

    THIRTY_DAY(2, "30日内待还"),

    TOTAL(3, "总待还");

    private Integer order;
    private String desc;

    PendingRepaymentType(Integer order, String desc) {
        this.order = order;
        this.desc = desc;
    }
    public Integer getOrder() {
        return order;
    }
    public String getDesc() {
        return this.desc;
    }

}
