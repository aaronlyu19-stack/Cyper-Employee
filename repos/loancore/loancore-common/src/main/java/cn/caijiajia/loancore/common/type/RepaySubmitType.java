package cn.caijiajia.loancore.common.type;

import lombok.AllArgsConstructor;
import lombok.Getter;


@AllArgsConstructor
@Getter
public enum RepaySubmitType {
	BY_ORDER("按订单还款"),
	BY_PLAN("按期还款"),
	;
	private String description;

}
