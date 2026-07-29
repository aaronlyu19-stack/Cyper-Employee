package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 周期间隔类型
 * 
 * @author yuyang
 */
@EnumInfo({
	"I|子产品统一间隔",
	"R|子产品定义间隔"
})
public enum CycleIntervalType {

	/**
	 * 子产品统一间隔 Invariable
	 */
	I("子产品统一间隔"),
	/**
	 * 子产品定义间隔 Range
	 */
	R("子产品定义间隔");
	private String description;

	public String getDescription() {
		return description;
	}

	private CycleIntervalType(String description) {
		this.description = description;
	}

	
	
}
