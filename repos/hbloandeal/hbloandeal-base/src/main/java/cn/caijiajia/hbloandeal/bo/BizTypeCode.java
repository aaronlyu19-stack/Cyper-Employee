package cn.caijiajia.hbloandeal.bo;

import lombok.Getter;

/**
 * 业务类型枚举
 *
 * @Auther: houjun
 * @Date: 2018/5/17 18:41
 * @Description:
 */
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
    ENJOY_PAY("还享花"),
    HB_MICROCREDITBILL_LV1("小额消费账户-账单制-一级账户"),
    API_LIGHT("API轻资产"),
    API_ASSET("资产渠道接入"),
    TRIAL_FUND("体验金"),
    ;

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

    public static boolean isHbImpRest(String value) {
        return HB_IMPREST.name().equals(value);
    }

    public static boolean isHbImpRest(BizTypeCode value) {
        return HB_IMPREST.equals(value);
    }

    public static boolean isTrialFund(String value) {
        return TRIAL_FUND.name().equals(value);
    }
}
