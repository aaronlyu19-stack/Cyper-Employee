package cn.caijiajia.lendengine.common.constant;

import lombok.Getter;

public enum BizTypeEnum {
	BALANCE_TRANSFER("余额代偿"),
	CASH("现金贷"),
	JXD("急现"),
	JXD_API("急现API"),
	LARGE_LOAN("大额贷"),
	HUGE_LOAN("大额贷"),
	ENJOY_PAY("还享花"),
	FLASH_PAY("闪付"),
	FLASH_PAY_EMPLOYEE("员工贷"),
	ECOM_PAY("电商支付"),
	HUGE_LOAN_OFFLINE("线下大额贷"),
	BUSINESS_LOAN("小微业主贷");
	@Getter
	private String caption;

	BizTypeEnum(String caption) {
		this.caption = caption;
	}

	public static boolean isBalanceTransfer(String value) {
		return BALANCE_TRANSFER.name().equals(value);
	}

	public static boolean isBalanceTransfer(BizTypeEnum value) {
		return BALANCE_TRANSFER.equals(value);
	}

	public boolean isBalanceTransfer() {
		return BALANCE_TRANSFER.equals(this);
	}

	public static boolean isCash(String value) {
		return CASH.name().equals(value);
	}

	public static boolean isCash(BizTypeEnum value) {
		return CASH.equals(value);
	}

	public boolean isCash() {
		return CASH.equals(this);
	}

	public static boolean isLargeLoan(String value) {
		return LARGE_LOAN.name().equals(value);
	}

	public static boolean isLargeLoan(BizTypeEnum value) {
		return LARGE_LOAN.equals(value);
	}

	public boolean isLargeLoan() {
		return LARGE_LOAN.equals(this);
	}

	public static boolean isHugeLoan(String value) {
		return HUGE_LOAN.name().equals(value);
	}

	public static boolean isHugeLoan(BizTypeEnum value) {
		return HUGE_LOAN.equals(value);
	}

	public boolean isHugeLoan() {
		return HUGE_LOAN.equals(this);
	}

	public static boolean isJxd(String value) {
		return JXD.name().equals(value);
	}

	public static boolean isJxd(BizTypeEnum value) {
		return JXD.equals(value);
	}

	public boolean isJxd() {
		return JXD.equals(this);
	}

	public static boolean isJxdApi(String value) {
		return JXD_API.name().equals(value);
	}

	public static boolean isJxdApi(BizTypeEnum value) {
		return JXD_API.equals(value);
	}

	public boolean isJxdApi() {
		return JXD_API.equals(this);
	}

	public static boolean isEnjoyPay(String value) {
		return ENJOY_PAY.name().equals(value);
	}

	public static boolean isEnjoyPay(BizTypeEnum value) {
		return ENJOY_PAY.equals(value);
	}

	public boolean isEnjoyPay() {
		return ENJOY_PAY.equals(this);
	}

	public static boolean isFLASH_PAY(String value) {
		return FLASH_PAY.name().equals(value);
	}

	public static boolean isFLASH_PAY(BizTypeEnum value) {
		return FLASH_PAY.equals(value);
	}

	public static boolean isFLASH_PAY_EMPLOYEE(String value) {
		return FLASH_PAY_EMPLOYEE.name().equals(value);
	}

	public static boolean isFLASH_PAY_EMPLOYEE(BizTypeEnum value) {
		return FLASH_PAY_EMPLOYEE.equals(value);
	}

	public boolean isFLASH_PAY() {
		return FLASH_PAY.equals(this);
	}

	public static boolean isHugeLoanOffLine(String value) {
		return HUGE_LOAN_OFFLINE.name().equals(value);
	}

	public static boolean isHugeLoanOffLine(BizTypeEnum value) {
		return HUGE_LOAN_OFFLINE.equals(value);
	}

	public boolean isHugeLoanOffLine() {
		return HUGE_LOAN_OFFLINE.equals(this);
	}

	public static boolean isBusinessLoan(String value) {
		return BUSINESS_LOAN.name().equals(value);
	}

	public static boolean isBusinessLoan(BizTypeEnum value) {
		return BUSINESS_LOAN.equals(value);
	}

	public boolean isBusinessLoan() {
		return BUSINESS_LOAN.equals(this);
	}
}
