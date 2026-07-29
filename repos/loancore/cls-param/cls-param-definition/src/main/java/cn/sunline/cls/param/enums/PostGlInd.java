package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 总账入账方式
 * 
 * @author yuyang
 */
@EnumInfo({
	"N|正常入账交易",
	"W|核销交易"
})
public enum PostGlInd {

	/**
	 *	正常入账交易 
	 */
	N,
	/**
	 *	核销交易 
	 */
	W
}
