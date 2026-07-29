package cn.caijiajia.repayengine.common.enums;

/**
 * @desc：TODO
 * @date：2019-07-23 10:45
 * @author：lujie
 */
@Deprecated
public enum DecisionReturnTypeEnum {
    REPAY_SPIT_LIMIT("repaySpitByBankLimit"),
    REPAY_SPIT_DEFAULT("repaySpitDefault");

    private String value;

    private DecisionReturnTypeEnum(String value) {
        this.value = value;
    }

    public String getValue() {
        return this.value;
    }
}
