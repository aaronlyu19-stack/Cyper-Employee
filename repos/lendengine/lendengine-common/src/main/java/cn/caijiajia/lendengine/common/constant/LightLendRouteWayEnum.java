package cn.caijiajia.lendengine.common.constant;

import lombok.Getter;

public enum LightLendRouteWayEnum {
	FIST_COME("首次路由"),
	HVY_TO_LGT("重转轻"),
	POLL("订单轮询标识"),
	;
	@Getter
	private final String desc;

	LightLendRouteWayEnum(String desc) {
		this.desc = desc;
	}
}
