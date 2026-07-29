package cn.caijiajia.accountingoperation.constant;

public enum LoanStatusEnum {
	CREATED("投标中"),LENDING("正常"),LEND_FAIL("放款失败"),
	PAY_OFF("结清"),LOAN_FAIL("借款失败"),EXCEED("逾期"),THIRD_PAYING("放款中"),CANCELLED("借款取消");
    private String description;
    
    LoanStatusEnum(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String eventType) {
        this.description = eventType;
    }


}