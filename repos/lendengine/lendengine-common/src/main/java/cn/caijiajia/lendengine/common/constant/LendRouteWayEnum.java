package cn.caijiajia.lendengine.common.constant;

import lombok.Getter;

public enum LendRouteWayEnum {
	@Deprecated
	OUT("外部调入"),
	OUT_AD("准入调入"),
	OUT_ST("策略调入"),
	TEST("内部验单"),
	POLL("轮询调入"),
	LIGHT_ASSET("轻资产路由调用"),
	OUT_PL("预借款调用"),
	;
	@Getter
	private final String desc;

	LendRouteWayEnum(String desc) {
		this.desc = desc;
	}
}
