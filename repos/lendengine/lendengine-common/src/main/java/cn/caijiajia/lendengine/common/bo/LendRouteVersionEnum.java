package cn.caijiajia.lendengine.common.bo;

import lombok.Getter;

@Getter
public enum LendRouteVersionEnum {
	V1("借款1.0"),
	V2("借款2.0"),
	V3("借款丘比特");

	private final String desc;

	LendRouteVersionEnum(String name) {
		this.desc = name;
	}
}
