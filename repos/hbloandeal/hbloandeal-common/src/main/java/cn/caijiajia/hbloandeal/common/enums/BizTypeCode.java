package cn.caijiajia.hbloandeal.common.enums;

import lombok.Getter;

/**
 * @author: create by wangtingting
 * @version: v1.0
 * @description: cn.caijiajia.hbloandeal.enums
 * @date:2020/7/10
 **/
public enum BizTypeCode {

    BALANCE_TRANSFER("余额代偿"),
    CASH("现金贷"), LARGE_LOAN("大额贷"), TT_CASH("轻资产借现金"),
    TRAFFIC_TRANSFER("轻资产代偿"),
    CREDIT_TRANSACTION("白条"),
    HUGE_LOAN("大额贷"),
    HUGE_LOAN_OFFLINE("线下大额"),
    BUSINESS_LOAN("小微贷"),
    FOCUS_LOAN_CORE("分众小贷核心借款"),
    HB_IMPREST("备用金"),
    ENJOY_PAY("还享花");
    @Getter
    private String caption;

    BizTypeCode(String caption) {
        this.caption = caption;
    }

    public static boolean isBalanceTransfer(String value) {
        return BALANCE_TRANSFER.name().equals(value);
    }

    public static boolean isBalanceTransfer(BizTypeCode value) {
        return BALANCE_TRANSFER.equals(value);
    }

    public boolean isBalanceTransfer() {
        return BALANCE_TRANSFER.equals(this);
    }

    public static boolean isCash(String value) {
        return CASH.name().equals(value);
    }

    public static boolean isCash(BizTypeCode value) {
        return CASH.equals(value);
    }

    public boolean isCash() {
        return CASH.equals(this);
    }

    public static boolean isLargeLoan(String value) {
        return LARGE_LOAN.name().equals(value);
    }

    public static boolean isLargeLoan(BizTypeCode value) {
        return LARGE_LOAN.equals(value);
    }

    public boolean isLargeLoan() {
        return LARGE_LOAN.equals(this);
    }

    public static boolean isHugeLoan(String value) {
        return HUGE_LOAN.name().equals(value);
    }

    public static boolean isHugeLoan(BizTypeCode value) {
        return HUGE_LOAN.equals(value);
    }

    public boolean isHugeLoan() {
        return HUGE_LOAN.equals(this);
    }

    public static boolean isEnjoyPay(String value) {
        return ENJOY_PAY.name().equals(value);
    }

    public static boolean isEnjoyPay(BizTypeCode value) {
        return ENJOY_PAY.equals(value);
    }

    public boolean isEnjoyPay() {
        return ENJOY_PAY.equals(this);
    }

    public static boolean isBusinessLoan(BizTypeCode value) {
        return BUSINESS_LOAN.equals(value);
    }

    public static boolean isBusinessLoan(String value) {
        return BUSINESS_LOAN.name().equals(value);
    }

    public boolean isBusinessLoan() {
        return BUSINESS_LOAN.equals(this);
    }

    public static boolean isHugeLoanOffLine(BizTypeCode value) {
        return HUGE_LOAN_OFFLINE.equals(value);
    }

    public static boolean isHugeLoanOffLine(String value) {
        return HUGE_LOAN_OFFLINE.name().equals(value);
    }

    public boolean isHugeLoanOffLine() {
        return HUGE_LOAN_OFFLINE.equals(this);
    }

    public static boolean isHbImprest(String value) {
        return HB_IMPREST.name().equals(value);
    }

    public boolean isHbImprest() {
        return HB_IMPREST.equals(this);
    }

}
