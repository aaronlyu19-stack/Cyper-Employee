package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 利率计量期限
 * 
 * @author yuyang
 */
@EnumInfo({
	"Y|年",
	"M|月",
	"D|日"
})
public enum RatePeriod {
	
	/**
	 * 年 Year
	 */
	Y(365, 360),
	
	/**
	 * 月 Month
	 */
	M(31, 30),
	
	/**
	 * 日 Day
	 */
	D(1, 1);
	
	private int big;
	private int small;
	
	RatePeriod(int big, int small) {
		this.big = big;
		this.small = small;
	}
	
	public int getBig() {
		return big;
	}

	public void setBig(int big) {
		this.big = big;
	}

	public int getSmall() {
		return small;
	}

	public void setSmall(int small) {
		this.small = small;
	}

}
