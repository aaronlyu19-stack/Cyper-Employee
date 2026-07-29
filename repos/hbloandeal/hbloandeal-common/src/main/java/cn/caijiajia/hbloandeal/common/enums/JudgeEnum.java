package cn.caijiajia.hbloandeal.common.enums;



public enum JudgeEnum {
    YES("是"),
    NO("否");

    private String description;

    JudgeEnum(String description) {
        this.description = description;
    }

    public String getDescription() {
        return this.description;
    }

}
