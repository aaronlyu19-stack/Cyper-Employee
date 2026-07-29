package cn.caijiajia.accountingoperation.constant.standingbook;

public enum ChargeTransEnum {
    /**
     *
     */
    CHARGE_UP("挂帐"),
    CHARGE_OFF("消帐"),
    ;

    private String description;

    ChargeTransEnum(String description) {
        this.description = description;
    }

    private String getDescription() {
        return description;
    }

    private void setDescription(String description) {
        this.description = description;
    }
}
