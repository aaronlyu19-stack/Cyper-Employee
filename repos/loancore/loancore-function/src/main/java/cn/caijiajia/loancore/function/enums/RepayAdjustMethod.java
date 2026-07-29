package cn.caijiajia.loancore.function.enums;

import lombok.Getter;

public enum RepayAdjustMethod {
	CURRENT_DAY_ADJUST("当期按日计息，未来期调0"),
	;
	@Getter
	private String description;

	private RepayAdjustMethod(String description){
		this.description = description;
	}


}
