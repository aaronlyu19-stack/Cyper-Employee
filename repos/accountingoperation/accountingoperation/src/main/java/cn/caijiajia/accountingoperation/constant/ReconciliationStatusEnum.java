package cn.caijiajia.accountingoperation.constant;

public enum ReconciliationStatusEnum {

    UNRECONCILED(0, "未对账"),
    RECONCILING(1, "对账中"),
    RECONCILED(2,"已经对账");
    private int code;
    private String desc;

    ReconciliationStatusEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }
}
