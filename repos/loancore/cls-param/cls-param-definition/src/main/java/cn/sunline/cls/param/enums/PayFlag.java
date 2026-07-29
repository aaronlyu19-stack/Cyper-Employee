package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 付款标志
 * 
 * @author yuyang
 */
@EnumInfo({
	"P|对公",
	"I|对私"
})
public enum PayFlag {

	/**
	 * 对公 Public
	 */
	P,
	/**
	 * 对私 Individual
	 */
	I

}
