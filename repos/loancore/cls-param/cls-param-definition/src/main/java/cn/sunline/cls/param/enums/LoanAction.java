package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 贷款行动
 * 
 * @author yuyang
 */
@EnumInfo({ 
	"A|借款",
	"C|结息日变更",
	"E|展期",
	"U|缩期",
	"K|降额",
	"P|全额代偿",
	"T|终止",
	"W|核销",
	"R|退货",
	"S|提前结清",
	"V|借款撤销",
	"I|账单重分期"
})
public enum LoanAction {

	/**
	 * 借款(新建借据) Add
	 */
	A,
	/**
	 * 延期 Broaden
	 * 本期不还, 依次顺延还款计划
	 */
	B,
	/**
	 * 延付 Defer payment
	 * 本期不还, 下期一起还
	 */
//	D,
	/**
	 * 结息日变更 cycle day Change
	 */
	C,
	/**
	 * 展期 Extend term
	 */
	E,
	/**
	 * 缩期 redUce
	 */
	U,
	/**
	 * 缩额 shrinK
	 */
	K,
	/**
	 * 理赔结清 cLaim
	 */
//	L,
	/**
	 * 全额代偿 comPen
	 */
	P,
	/**
	 * 终止 Terminate
	 */
	T,
	/**
	 * 核销 Write off
	 */
	W,
	/**
	 * 退货 Return
	 */
	R,
	/**
	 * 提前结清 adv Settle
	 */
	S,
	/**
	 * 借款撤销
	 */
	V,
	/**
	 * 账单重分期
	 */
	I;
}
