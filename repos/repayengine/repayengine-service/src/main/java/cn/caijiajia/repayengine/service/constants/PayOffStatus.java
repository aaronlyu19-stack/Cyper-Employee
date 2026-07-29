package cn.caijiajia.repayengine.service.constants;

/**
 * 还款状态
 */
public enum PayOffStatus {
    EXCEED_PAY_OFF("逾期还款"),
    PAY_OFF("正常还款"),
    EARLY_PAY_OFF("提前还款"),
    ORDER_EARLY_PAY_OFF("订单提前结清"),
    MIX_PAY_OFF("混合还款");

    private String desc;

    private PayOffStatus(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return this.desc;
    }
}
