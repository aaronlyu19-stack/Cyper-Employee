package cn.caijiajia.accountingoperation.constant;

public enum OrderStatusEnum {
    effect("生效"),normal("正常"),overdue("逾期"),settle("结清"),all("全部");

    private String description;

    OrderStatusEnum(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}