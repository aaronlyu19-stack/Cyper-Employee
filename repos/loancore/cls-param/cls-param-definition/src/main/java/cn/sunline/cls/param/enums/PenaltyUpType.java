package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 罚息利率升档类型
 * 
 * @author yuyang
 */
@EnumInfo({
	"N|不启用",
//	"A|账龄",
	"O|逾期天数",
	"C|cpd天数",
	"D|dpd天数"
})
public enum PenaltyUpType {
	
	/**
	 * 不启用 None
	 */
	N,
	/**
	 * 账龄 Age code
	 */
//	A,
	/**
	 * 逾期天数 Over due days
	 */
	O,
	/**
	 * cpd天数 Cpd days
	 */
	C,
	/**
	 * dpd天数 Dpd days
	 */
	D
}
