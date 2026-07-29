package cn.caijiajia.lendengine.constant;

import lombok.Getter;

/**
 * 取值参照
 *
 * @Auther: houjun
 * @Date: 2018/5/17 18:41
 * @Description:
 */
public enum BizTypeCode {

    /**
     * bizTypeCode
     */
    BALANCE_TRANSFER("余额代偿"),
    CASH("现金贷"),
    JXD("急现"),
    JXD_API("急现API"),
    LARGE_LOAN("大额贷"),
    HUGE_LOAN("大额贷"),
    TRIAL_FUND("体验金"),

    @Deprecated
    ENJOY_PAY("还享花"),
    FLASH_PAY("闪付"),
    FLASH_PAY_EMPLOYEE("员工贷"),
    ECOM_PAY("电商支付"),
    HUGE_LOAN_OFFLINE("线下大额贷"),
    BUSINESS_LOAN("小微业主贷"),
    CREDIT_TRANSACTION("白条"),
    HB_IMPREST("备用金"),
    API_ASSET("API重资产"),
    API_LIGHT("API轻资产"),

    ;
    @Getter
    private final String caption;

    BizTypeCode(String caption) {
        this.caption = caption;
    }

    public static boolean isBalanceTransfer(String value) {
        return BALANCE_TRANSFER.name().equals(value);
    }

    public static boolean isBalanceTransfer(BizTypeCode value) {
        return BALANCE_TRANSFER.equals(value);
    }

    public static boolean isCash(String value) {
        return CASH.name().equals(value);
    }

    public static boolean isCash(BizTypeCode value) {
        return CASH.equals(value);
    }

    public static boolean isLargeLoan(String value) {
        return LARGE_LOAN.name().equals(value);
    }

    public static boolean isLargeLoan(BizTypeCode value) {
        return LARGE_LOAN.equals(value);
    }

    public static boolean isHugeLoan(String value) {
        return HUGE_LOAN.name().equals(value);
    }

    public static boolean isHugeLoan(BizTypeCode value) {
        return HUGE_LOAN.equals(value);
    }

    public static boolean isJxd(String value) {
        return JXD.name().equals(value);
    }

    public static boolean isJxd(BizTypeCode value) {
        return JXD.equals(value);
    }

    public static boolean isJxdApi(String value) {
        return JXD_API.name().equals(value);
    }

    public static boolean isJxdApi(BizTypeCode value) {
        return JXD_API.equals(value);
    }

    public static boolean isEnjoyPay(String value) {
        return ENJOY_PAY.name().equals(value);
    }

    public static boolean isEnjoyPay(BizTypeCode value) {
        return ENJOY_PAY.equals(value);
    }

    public static boolean isEcomPay(String value) {
        return ECOM_PAY.name().equals(value);
    }

    public static boolean isEcomPay(BizTypeCode value) {
        return ECOM_PAY.equals(value);
    }

    public static boolean isFLASH_PAY(String value) {
        return FLASH_PAY.name().equals(value);
    }

    public static boolean isFLASH_PAY(BizTypeCode value) {
        return FLASH_PAY.equals(value);
    }

    public static boolean isFLASH_PAY_EMPLOYEE(String value) {
        return FLASH_PAY_EMPLOYEE.name().equals(value);
    }

    public static boolean isFLASH_PAY_EMPLOYEE(BizTypeCode value) {
        return FLASH_PAY_EMPLOYEE.equals(value);
    }

    public static boolean isHugeLoanOffLine(String value) {
        return HUGE_LOAN_OFFLINE.name().equals(value);
    }

    public static boolean isHugeLoanOffLine(BizTypeCode value) {
        return HUGE_LOAN_OFFLINE.equals(value);
    }

    public static boolean isBusinessLoan(String value) {
        return BUSINESS_LOAN.name().equals(value);
    }

    public static boolean isBusinessLoan(BizTypeCode value) {
        return BUSINESS_LOAN.equals(value);
    }

    public static boolean isApiAsset(String value) {
        return API_ASSET.name().equals(value);
    }

    public static boolean isApiAsset(BizTypeCode value) {
        return API_ASSET.equals(value);
    }

    public static boolean isCreditTranaction(String value) {
        return CREDIT_TRANSACTION.name().equals(value);
    }

    public static boolean isCreditTranaction(BizTypeCode value) {
        return CREDIT_TRANSACTION.equals(value);
    }

    public static boolean isHBIMPREST(String value) {
        return HB_IMPREST.name().equals(value);
    }

    public static boolean isHBIMPREST(BizTypeCode value) {
        return HB_IMPREST.equals(value);
    }

    public static boolean isApiLight(String value) {
        return API_LIGHT.name().equals(value);
    }

    public static boolean isApiLight(BizTypeCode value) {
        return API_LIGHT.equals(value);
    }

    public static boolean isTrialFund(String value) {
        return TRIAL_FUND.name().equals(value);
    }

    public boolean isBalanceTransfer() {
        return BALANCE_TRANSFER.equals(this);
    }

    public boolean isCash() {
        return CASH.equals(this);
    }

    public boolean isLargeLoan() {
        return LARGE_LOAN.equals(this);
    }

    public boolean isHugeLoan() {
        return HUGE_LOAN.equals(this);
    }

    public boolean isJxd() {
        return JXD.equals(this);
    }

    public boolean isJxdApi() {
        return JXD_API.equals(this);
    }

    public boolean isEnjoyPay() {
        return ENJOY_PAY.equals(this);
    }

    public boolean isEcomPay() {
        return ECOM_PAY.equals(this);
    }

    public boolean isFLASH_PAY() {
        return FLASH_PAY.equals(this);
    }

    public boolean isFLASH_PAY_EMPLOYEE() {
        return FLASH_PAY_EMPLOYEE.equals(this);
    }

    public boolean isHugeLoanOffLine() {
        return HUGE_LOAN_OFFLINE.equals(this);
    }

    public boolean isBusinessLoan() {
        return BUSINESS_LOAN.equals(this);
    }

    public boolean isApiAsset() {
        return API_ASSET.equals(this);
    }

}
