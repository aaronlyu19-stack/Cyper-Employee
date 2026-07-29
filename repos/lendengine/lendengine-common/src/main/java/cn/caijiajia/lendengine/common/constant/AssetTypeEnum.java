package cn.caijiajia.lendengine.common.constant;

import lombok.Getter;

@Getter
public enum  AssetTypeEnum {
	HEAVY("1","重资产"),
	LIGHT("2","轻资产")
	;
	private String assetType;
	private String assetTypeDesc;

	AssetTypeEnum(String assetType, String assetTypeDesc) {
		this.assetType = assetType;
		this.assetTypeDesc = assetTypeDesc;
	}
}
