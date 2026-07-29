package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 表内外标识
 * 
 * @author yuyang
 */
@EnumInfo({
	"N|正常",
	"I|表内",
	"O|表外"
})
public enum BalSheet {

	/**
	 * 正常
	 */
	N,
	/**
	 * 表内
	 */
	I,
	/**
	 * 表外
	 */
	O
}
