package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 确认结果
 * 
 * @author yuyang
 */
@EnumInfo({
	"U|未确认",
	"S|已通过",
	"F|未通过"
})
public enum ConfirmResult {

	/**
	 * 未确认
	 */
	U,
	/**
	 * 已通过
	 */
	S,
	/**
	 * 未通过
	 */
	F
}
