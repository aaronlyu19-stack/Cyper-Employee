package cn.caijiajia.hbloandeal.common.enums;



public enum AgreementEmailReconEnum {
    SUCCESS("成功"),
    FAILED("失败"),
    TIMEOUT("超时或异常");

    private String description;

    AgreementEmailReconEnum(String description) {
        this.description = description;
    }

    public String getDescription() {
        return this.description;
    }

}
