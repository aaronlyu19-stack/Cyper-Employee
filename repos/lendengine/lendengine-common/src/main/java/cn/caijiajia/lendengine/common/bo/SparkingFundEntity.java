package cn.caijiajia.lendengine.common.bo;

import lombok.Data;

@Data
public class SparkingFundEntity {
	private String assetIdName;
	private String assetIdWeight = "0";
	private String assetIdModelKey;
	private String assetIdUsr;
	private String assetIdScore = "0";
	private String tcSetValue = "0";
	private String tcRealValue = "0";
	private String successRate = "0";
}
