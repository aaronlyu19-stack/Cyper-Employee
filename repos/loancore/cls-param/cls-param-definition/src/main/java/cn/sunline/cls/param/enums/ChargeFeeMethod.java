package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 手续费收取方式
 * 
 * @author yuyang
 */
@EnumInfo({
//	"B|收取后生效",
	"S|生效时收取"
//	"A|生效后收取"
})
public enum ChargeFeeMethod {

	/**
	 * 收取后生效 Before
	 */
//	B,
	/**
	 * 生效时收取 Same time
	 */
	S
	/**
	 * 生效后收取 After
	 */
//	A
}
