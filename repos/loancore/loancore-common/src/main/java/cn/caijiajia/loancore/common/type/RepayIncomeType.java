package cn.caijiajia.loancore.common.type;

import lombok.Getter;

@Getter
public enum RepayIncomeType {
	TERM("按期优先"),
	COMPONENT("按余额类型优先"),
	;
	private String description;

	RepayIncomeType(String description){
		this.description = description;
	}


}
