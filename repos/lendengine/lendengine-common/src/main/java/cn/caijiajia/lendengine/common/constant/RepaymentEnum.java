package cn.caijiajia.lendengine.common.constant;

import lombok.Getter;

@Getter
public enum RepaymentEnum {
	/** 还款方式*/
	ANY_REPAY("随借随还"),
	PLAN_REPAY("分期还款"),
	FREE_REPAY("灵活还款");


	private String caption;

	RepaymentEnum(String caption) {
		this.caption = caption;
	}

	public static boolean isRepayAny(String value) {
		return ANY_REPAY.name().equals(value);
	}

	public static boolean isRepayAny(RepaymentEnum value) {
		return ANY_REPAY.equals(value);
	}

	public static boolean isFreeRepay(String value) {
		return FREE_REPAY.name().equals(value);
	}

	public static boolean isFreeRepay(RepaymentEnum value) {
		return FREE_REPAY.equals(value);
	}
	public static boolean isRepayByStagePlan(String value) {
		return PLAN_REPAY.name().equals(value);
	}

	public static boolean isRepayByStagePlan(RepaymentEnum value) {
		return PLAN_REPAY.equals(value);
	}

}