package cn.caijiajia.lendengine.common.constant;

import lombok.Getter;

public enum LendAccountTypeEnum {
	BT("BT"),
	TT_CREDITED("TT已授信"),
	TT_NO_CREDIT("TT未授信");

	@Getter
	private String caption;

	LendAccountTypeEnum(String caption) {
		this.caption = caption;
	}

	public static boolean isBt(String value) {
		return BT.name().equals(value);
	}

	public static boolean isBt(LendAccountTypeEnum value) {
		return BT.equals(value);
	}

	public static boolean isTtCredited(String value) {
		return TT_CREDITED.name().equals(value);
	}

	public static boolean isTtCredited(LendAccountTypeEnum value) {
		return TT_CREDITED.equals(value);
	}

	public static boolean isTtNoCredit(String value) {
		return TT_NO_CREDIT.name().equals(value);
	}

	public static boolean isTtNoCredit(LendAccountTypeEnum value) {
		return TT_NO_CREDIT.equals(value);
	}

	public boolean isBt() {
		return BT.equals(this);
	}

	public boolean isTtCredited() {
		return TT_CREDITED.equals(this);
	}

	public boolean isTtNoCredit() {
		return TT_NO_CREDIT.equals(this);
	}
}
