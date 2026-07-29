package cn.caijiajia.hbloandeal.common.enums;

/**
 * @author shehong
 * @date 2019/6/14
 */
public enum LendTypeEnum {

    LOAN("正式借款"), PRELOAN("预借款"), CREDIT_CARD_REPAY("信用卡还款"), LARGE_LOAN("大额贷"), LIGHT_PRELOAN("轻资产预借款");

    private String desc;

    LendTypeEnum(String desc) {
        this.desc = desc;
    }

    //借款流程
    public static boolean isLoan(String lendType) {
        return LOAN.name().equals(lendType) || LARGE_LOAN.name().equals(lendType);
    }

    public static boolean isLoan(LendTypeEnum lendType) {
        return LOAN.equals(lendType) || LARGE_LOAN.equals(lendType);
    }

    /**
     * 是否为预借款
     */
    public static boolean isHeavyPreLoan(String lendType) {
        return PRELOAN.name().equals(lendType);
    }

    /**
     * 是否为轻资产预借款
     */
    public static boolean isLightPreLoan(String lendType) {
        return LIGHT_PRELOAN.name().equals(lendType);
    }

}
