package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 账龄变更类型
 * @author yuyang
 */
@EnumInfo({
	"A|调账",
	"R|还款",
	"C|周期日",
	"P|代偿",
	"W|核销",
	"D|溢缴款分配"
})
public enum AgingChgMode {

	/**
	 * 调账 Adjust
	 */
	A,
	/**
	 * 还款 REPAY
	 */
	R,
	/**
	 * 周期日 到期还款日 宽限日
	 */
	C,
	/**
	 * 代偿
	 */
	P,
	/**
	 * 核销
	 */
	W,
	/**
	 * 溢缴款分配
	 */
	D
}
