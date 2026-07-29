package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 期供状态
 * 
 * @author yuyang
 */
@EnumInfo({
	"U|未到期",
//	"B|已延期",
//	"D|已延付",
//	"I|待还款",
	"O|已逾期",
	"C|已代偿",
	"R|已退汇",
	"S|已还款",
	"X|未到期还款",
	"A|退货结清"
})
public enum TermStatus {

	/**
	 * 未到期 Undue
	 */
	U(false, false, false),
	/**
	 * 已延期 Broaden
	 */
//	B(false, true),
	/**
	 * 已延付 Defer
	 */
//	D(false),
	/**
	 * 待还款(免息期)
	 */
//	I(false, true),
	/**
	 * 已逾期 Overdue
	 */
	O(true, true, false),
	/**
	 * 已代偿 Compensatory claim
	 */
	C(false, true, true),
	/**
	 * 已退汇 Redeem
	 */
	R(false, true,true),
	/**
	 * 已还款 Settle
	 */
	S(false, true, true),
	
	/**
	 * 未到期还款
	 */
	X(false, true, false),
	
	/**
	 * 退货结清
	 */
	A(false, true, true);
	
	private boolean isOverDue;
	private boolean isXfr;
	private boolean isEnd;
	
	TermStatus(boolean isOverDue, boolean isXfr,boolean isEnd){
		this.isOverDue = isOverDue;
		this.isXfr = isXfr;
		this.isEnd = isEnd;
	}

	public boolean isOverDue() {
		return isOverDue;
	}

	public boolean isXfr() {
		return isXfr;
	}

	public boolean isEnd(){ return isEnd; }

}
