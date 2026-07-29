package cn.caijiajia.accountingoperation.constant;

public enum StagePlanStatus {
    //创建，借款成功未还清，第三方支付代扣中，还清,失败（也要记）
CREATED(0, "EE9D47","创建"), LENDING(1, "46A1CF","未还款"), THIRD_PAYING(2, "46A1CF","还款中"), PAY_OFF(3, "BBC0CA","已还清"), FAILED(4, "EE5947","失败"), RETURN_GOOD(5, "BBC0CA", "退货"),
    WRITING_OFF(6, "", "核销处理中"), WRITE_OFF(7, "", "核销"), SOLD(8, "", "出让");

    private Integer code;
    private String color;
    private String description;

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    StagePlanStatus(Integer code, String color, String description) {
        this.code = code;
        this.color = color;
        this.description = description;
    }
}
