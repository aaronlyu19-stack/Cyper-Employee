package cn.caijiajia.lendengine.constant;

import lombok.Getter;

/**
 * @Auther: houjun
 * @Date: 2018/5/17 18:36
 * @Description:
 */
public enum LendTypeCode {

    LOAN("借款"),
    PRELOAN("重资产预借款"),
    LIGHT_PRELOAN("轻资产预借款"),
    ;
    @Getter
    private String caption;

    LendTypeCode(String caption) {
        this.caption = caption;
    }

    public static boolean isLoan(String value) {
        return LOAN.name().equals(value);
    }

    public static boolean isLoan(LendTypeCode value) {
        return LOAN.equals(value);
    }

    public static boolean isPreLoan(String value) {
        return PRELOAN.name().equals(value);
    }

    public static boolean isPreLoan(LendTypeCode value) {
        return PRELOAN.equals(value);
    }

    public static boolean notPreLoan(LendTypeCode value) {
        return !PRELOAN.equals(value);
    }

    public static boolean isPreloan(String value) {
        return PRELOAN.name().equals(value);
    }

    public static boolean isPreloan(LendTypeCode value) {
        return PRELOAN.equals(value);
    }

    public static boolean isLightPreLoan(LendTypeCode value) {
        return LendTypeCode.LIGHT_PRELOAN.equals(value);
    }

    public static boolean isLightPreLoan(String value) {
        return LendTypeCode.LIGHT_PRELOAN.name().equals(value);
    }

    public boolean isLoan() {
        return LOAN.equals(this);
    }

    public boolean isPreloan() {
        return PRELOAN.equals(this);
    }
}
