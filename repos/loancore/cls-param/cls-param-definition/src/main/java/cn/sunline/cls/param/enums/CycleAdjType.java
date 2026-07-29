package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 结息日调整类型
 * 
 * @author yuyang
 */
@EnumInfo({
//	"F|固定日期",
	"T|月末保持不变",
	"A|月末提前天数",
	"D|月末推迟天数",
	"S|月末调整到本月日期",
	"N|月末调整到次月日期"
})
public enum CycleAdjType {

	/**
	 * 固定日期
	 */
//	F,
	/**
	 * 月末保持不变 Today
	 */
	T("月末保持不变"),
	/**
	 * 月末提前 Advance
	 */
	A("月末提前天数"),
	/**
	 * 月末推迟 Delay
	 */
	D("月末推迟天数"),
	/**
	 * 月末调整到本月 day of Same month
	 */
	S("月末调整到本月日期"),
	/**
	 * 月末调整到次月日期 day of Next month
	 */
	N("月末调整到次月日期");
	private String description;

	public String getDescription() {
		return description;
	}

	private CycleAdjType(String description) {
		this.description = description;
	}

	
	
}
