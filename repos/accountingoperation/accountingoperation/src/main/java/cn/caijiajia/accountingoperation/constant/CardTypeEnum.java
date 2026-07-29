package cn.caijiajia.accountingoperation.constant;

/**
 * 卡类型枚举
 */
public enum CardTypeEnum {

    DEBIT("溢缴款"),
    DEBIT_CARD("银行卡");

    private String description;

    CardTypeEnum(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

}
