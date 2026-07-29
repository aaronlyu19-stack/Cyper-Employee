package cn.caijiajia.loancore.common.type;

import lombok.Getter;

public enum RepayMethod {
	AT("随借随还账单制"),
	AP("等额本金"),
	AI("等额本息"),
	XF("等本等费"),
	IF("先息后本"),
	OT("一次性还本付息"),
	PP("分期还本")
	;
	@Getter
	private String description;

	private RepayMethod(String description){
		this.description = description;
	}


}
