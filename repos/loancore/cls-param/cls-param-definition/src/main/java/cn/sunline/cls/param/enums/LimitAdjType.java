package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 额度调整类型
 * 
 * @author yuyang
 */
@EnumInfo({
	"E|有效期延长(月)",
	"S|有效期缩短(月)",
	"U|额度提升",
	"D|额度降低",
	"F|额度冻结",
	"T|额度解冻" 
})
public enum LimitAdjType {
	
	/**
	 * 有效期延长(月) Extend
	 */
	E,
	/**
	 * 有效期缩短(月) Shorten
	 */
	S,
	/**
	 * 额度提升 limit Up
	 */
	U,
	/**
	 * 额度降低 limit Down
	 */
	D,
	/**
	 * 额度冻结 Frozen
	 */
	F,
	/**
	 * 额度解冻 Thaw
	 */
	T
}
