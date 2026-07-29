package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;


@EnumInfo({
	"D|溢缴款",
	"C|还当期",
	"A|提前还款"
})

/**
 * 溢缴款入账方式
 */
public enum DepositPostMethod{
	
	/**
	 * 溢缴款 repay Deposit
	 */
	D,
	
	/**
	 * 还当期 repay Current term
	 */
	C,
	
	/**
	 * 提前还款 repay all
	 */
	A,
	;
	
}