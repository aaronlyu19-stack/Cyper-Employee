package cn.caijiajia.lendengine.common.constant;

import lombok.Getter;

@Getter
public enum LendAmountUnitEnum {
	BAI("roundBai", "整百金额"),
	ALL("all", "任意金额"),
	INT("int", "任意整数");

	private String code;
	private String desc;

	LendAmountUnitEnum(String code, String desc) {
		this.code = code;
		this.desc = desc;
	}
}
