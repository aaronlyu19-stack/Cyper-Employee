package cn.caijiajia.repayengine.common.enums;

/**
 * @desc：TODO
 * @date：2019-07-23 10:46
 * @author：lujie
 */
@Deprecated
public enum DecisionTypeEnum {
    COMPARE_IMPL("compareUtil"),
    RANDOM_IMPL("randomUtil"),
    ALL_IMPL("defaultUtil"),
    USERPAY_IMPL("userPayUtil"),
    MVEL_IMPL("mvelUtil");

    private String value;

    private DecisionTypeEnum(String value) {
        this.value = value;
    }

    public String getValue() {
        return this.value;
    }
}
