package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 账单周期类型
 * 
 * @author yuyang
 */
@EnumInfo({
	"D|天",
	"M|月",
	"Y|年",
	"A|按月实际天数",
})
public enum CycleType{
	
	/**
	 * 天 Day
	 */
	D(RatePeriod.D),
	/**
	 * 月 Month
	 */
	M(RatePeriod.M),
	/**
	 * 年
	 */
	Y(RatePeriod.Y),
	/**
	 * 按月实际天数
	 */
	A(RatePeriod.D),
	;
	
	private RatePeriod ratePeriod;
	
	CycleType(RatePeriod ratePeriod) {
		this.ratePeriod = ratePeriod;
	}

	public RatePeriod getRatePeriod() {
		return ratePeriod;
	}

	public void setRatePeriod(RatePeriod ratePeriod) {
		this.ratePeriod = ratePeriod;
	}
	
}
