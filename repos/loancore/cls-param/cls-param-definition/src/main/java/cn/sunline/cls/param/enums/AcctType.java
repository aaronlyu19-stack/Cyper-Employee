package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 账户类型
 */
@EnumInfo({ 
	"D|溢缴款账户",
	"P|积分账户"
})
public enum AcctType {

	/**
	 * 溢缴款账户
	 */
	D,
	/**
	 * 积分账户
	 */
	P;

}

