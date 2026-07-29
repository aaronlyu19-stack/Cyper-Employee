package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 费率上限
 * 
 * @author tzx
 */
@EnumInfo({
	"F|LPR4倍",
	"S|自定义固定值",
	"U|不限制"
})
public enum UpperLimitOfRate {

	/**
	 * LPR4倍
	 */
	F,
	/**
	 * 自定义固定值
	 */
	S,
	/**
	 * 不限制
	 */
	U
}
