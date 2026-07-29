package cn.caijiajia.loancore.function.enums;

import lombok.Getter;

public enum CouponGroup {
	AMOUNT("金额"),
	RATE("利率")
	;

	@Getter
	private String description;

	private CouponGroup(String description){
		this.description = description;
	}


}
