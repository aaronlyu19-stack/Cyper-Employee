package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 账单状态
 * 
 * @author yuyang
 */
@EnumInfo({
	"U|未出账单",
	"N|已出账单",
	"D|逾期账单"
})
public enum StmtStatus {

	/**
	 * 未出账单
	 */
	U,
	/**
	 * 已出账单
	 */
	N,
	/**
	 * 逾期账单
	 */
	D
}
