package cn.caijiajia.accountingoperation.constant;

public enum ReconciliationResultEnum {

    CONSISTENT(0, "一致"),
    INCONSISTENT(1, "不一致");

    private int code;
    private String desc;

    ReconciliationResultEnum(int code, String desc) {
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
