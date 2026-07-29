package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 银行卡代收付类型
 * 
 * @author yuyang
 */
@EnumInfo({
	"R|仅代收",
	"P|仅代付",
	"B|代收代付"
})
public enum PayDirection {

	/**
	 * 仅代收 Receive
	 */
	R,
	/**
	 * 仅代付 Pay
	 */
	P,
	/**
	 * 代收代付 Both
	 */
	B

}
