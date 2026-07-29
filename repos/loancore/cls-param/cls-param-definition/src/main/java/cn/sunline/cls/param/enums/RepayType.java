package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 还款类型
 * 
 * @author yuyang
 */
@EnumInfo({
	"C|对公还款",
	"P|承诺还款",
	"O|线下还款"
})
public enum RepayType {

	/**
	 * 对公还款 Corporate
	 */
	C,
	/**
	 * 承诺还款 Promise
	 */
	P,
	/**
	 * 线下还款 Offline
	 */
	O,
	;
}
