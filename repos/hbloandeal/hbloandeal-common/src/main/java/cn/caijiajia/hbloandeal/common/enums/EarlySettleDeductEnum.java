package cn.caijiajia.hbloandeal.common.enums;

/**
 * @author shehong
 * @date 2019/12/7
 */
public enum EarlySettleDeductEnum {

    AMOUNT_BREAK("减免"),CASH_BACK("返现"),AMOUNT_BREAK_AND_CASH_BACK("返现加减免");

    private String description;

    EarlySettleDeductEnum(String description) {
        this.description = description;
    }


    public String getDescription() {
        return this.description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

}
