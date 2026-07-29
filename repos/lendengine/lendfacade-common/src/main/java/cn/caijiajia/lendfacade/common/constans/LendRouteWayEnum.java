package cn.caijiajia.lendfacade.common.constans;

import lombok.Getter;

public enum LendRouteWayEnum {
	@Deprecated
	OUT("外部调入"),
	OUT_AD("准入调入"),
	OUT_ST("策略调入"),
	POLL("轮询调入");
	@Getter
	private final String desc;

	LendRouteWayEnum(String desc) {
		this.desc = desc;
	}
}
