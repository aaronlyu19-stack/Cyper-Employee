package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 估算状态
 * 
 * @author yuyang
 */
@EnumInfo({
	"U|未估算",
	"N|准确",
	"T|可容忍",
	"E|差错"
})
public enum EstiStatus {

	/**
	 * 未估算 
	 */
	U,
	/**
	 * 准确
	 */
	N,
	/**
	 * 可容忍
	 */
	T,
	/**
	 * 差错
	 */
	E
}
