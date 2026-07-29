package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 核算模式
 *
 * @author yuyang
 */
@EnumInfo({
	"P|轻资产",
	"I|重资产"
})
public enum AcctingMode {

	/**
	 * 轻资产
	 */
	P("轻资产"),
	/**
	 * 重资产
	 */
	I("重资产");
	private String description;

	private AcctingMode(String description) {
		this.description = description;
	}
	
	public String getDescription() {
		return description;
	}
	
}
