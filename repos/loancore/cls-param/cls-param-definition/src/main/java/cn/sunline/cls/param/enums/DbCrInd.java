package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 借贷标识
 * 
 * @author yuyang
 */
@EnumInfo({
	"M|备忘交易", 
	"D|借记交易", 
	"C|贷记交易"
})
public enum DbCrInd{
	
	/**
	 * 备忘交易 Memo
	 */
	M,
	/**
	 * 借记交易 Debit
	 */
	D,
	/**
	 * 贷记交易 Credit
	 */
	C
}
