package cn.caijiajia.accountingoperation.constant.standingbook;

public enum PledgeHandleStatus {
    U("未发送"),
    S("发送成功"),
    ;

    private String description;

    PledgeHandleStatus(String description) {
        this.description = description;
    }

    private String getDescription() {
        return description;
    }

    private void setDescription(String description) {
        this.description = description;
    }
}
