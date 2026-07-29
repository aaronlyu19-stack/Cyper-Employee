package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 到期还款日合并规则
 *
 * @author yuyang
 */
@EnumInfo({
		"N|不合并",
		"S|开户日期",
		"B|生日",
		"F|固定日期",
		"R|上送日期",
		"P|参数配置",
})
public enum StmtDayType {

	/**
	 * Never 不合并
	 */
	N,
	/**
	 * Setup 开户日期
	 */
	S,
	/**
	 * Birthday 生日
	 */
	B,
	/**
	 * Fix 固定账单日
	 */
	F,
	/**
	 * Request 上送
	 */
	R,
	/**
	 * 产品组参数配置
	 */
	P
}
