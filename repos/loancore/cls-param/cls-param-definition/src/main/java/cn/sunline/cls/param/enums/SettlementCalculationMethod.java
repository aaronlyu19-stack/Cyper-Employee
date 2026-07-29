package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 结清计算方式
 * 
 * @author tzx
 */
@EnumInfo({
		"DAY|按定价按日计息",
		"DCB|按挡板按日计息",
		"TER|按挡板按期计息",
		"ALL|息费全收",
})
public enum SettlementCalculationMethod {

	/**
	 * 按定价按日计息
	 */
	DAY,
	/**
	 * 按挡板按日计息
	 */
	DCB,
	/**
	 * 按挡板按期计息
	 */
	TER,
	/**
	 * 息费全收
	 */
	ALL,
	/**
	 * 按策略计算
	 */
	TAC
}
