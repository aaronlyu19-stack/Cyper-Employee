package cn.caijiajia.accountingoperation.common.constants;

public enum ReconciliationDifferencesTypesEnum {
    ONLINE_BANK_MORE_CHARGE_UP_LESS(101, "网银多,挂账少"),
    CHARGE_UP_MORE_ONLINE_BANK_LESS(102, "挂账多,网银少"),
    CHARGE_UP_MORE_REPAY_REVERSE_LESS(201,"挂账多,还款冲销少"),
    REPAY_REVERSE_MORE_CHARGE_UP_LESS(202,"还款冲销多,挂账少"),
    WORK_ORDER_MORE_CHARGE_OFF_LESS(301, "工单多,销账少"),
    CHARGE_OFF_MORE_WORK_ORDER_LESS(302, "销账多,工单少");

    private Integer code;
    private String desc;

    ReconciliationDifferencesTypesEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }
}
