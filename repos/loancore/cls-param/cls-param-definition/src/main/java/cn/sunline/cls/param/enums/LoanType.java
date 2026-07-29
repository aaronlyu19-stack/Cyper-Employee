package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 分期类型
 * 
 * @author yuyang
 */
@EnumInfo({
	"R|消费分期",
	"C|现金分期",
	"S|账单分期",
	"O|现金分期还账单",
	"T|账单重分期"
})
public enum LoanType {

	/**
	 * 消费分期 
	 */
	R,
	/**
	 * 现金分期
	 */
	C,
	/**
	 * 账单分期
	 */
	S,
	/**
	 * 现金分期还账单
	 */
	O,
	/**
	 * 账单重分期
	 */
	T;
	

}
