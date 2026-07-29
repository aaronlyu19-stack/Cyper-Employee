package cn.caijiajia.accountingoperation.constant;

/**
 *
 */
public enum RepaymentStatus {
    NORMAL_PAY_OFF("正常结清"),OVERDUE_PAY_OFF("逾期结清"),AHEAD_PAY_OFF("提前结清");

    private String description;

    RepaymentStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
