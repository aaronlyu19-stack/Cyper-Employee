/**
 *
 */
package cn.caijiajia.hbloandeal.common.enums;


public enum LendRatePositionEnum {
    RATE_POSITION_RATE("年化利率位置"),
    RATE_POSITION_AMOUNT("金额位置"),
    RATE_POSITION_REPAY("还款方式位置"),
    RATE_RATE_POSITION_RATE_YEAR("年化利率位置-年华"),
    RATE_RATE_POSITION_RATE_DAY("年化利率位置-日");

    private String describe;

    LendRatePositionEnum(String describe) {
        this.describe = describe;
    }

    public String getDescribe() {
        return describe;
    }
}
