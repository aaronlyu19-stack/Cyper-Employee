package cn.caijiajia.channelcore.constants.enums;
/**
 * <strong>资产渠道业务类型</strong>
 * </br>
 * * CASH业务类型只有哈啰出行在使用（历史原因）
 * </br>
 * @author shaowei.duan
 *
 */
public enum ApiBusinessTypeEnum {

	API_ASSET("资产对接-重"),API_LIGHT("资产对接-轻"),CASH("还呗现金分期")
	;
	
	private String describe ; // 描述

	String getDescribe() {
		return describe;
	}

	void setDescribe(String describe) {
		this.describe = describe;
	}

	ApiBusinessTypeEnum(String describe) {
		this.describe = describe;
	}
	
	
}
