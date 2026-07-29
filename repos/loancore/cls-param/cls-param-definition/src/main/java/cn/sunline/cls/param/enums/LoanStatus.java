package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;
import com.google.common.collect.Lists;

import java.util.List;

/**
 * 贷款状态
 * 
 * @author yuyang
 */
@EnumInfo({
	"N|正常",
	"O|已逾期",
	"C|代偿结清",
	"T|已终止",
	"W|已核销",
	"S|已结清",
	"R|撤单退汇",
	"I|补息退汇",
	"E|资金已出让",
	"A|退货结清"
})
public enum LoanStatus {

	/**
	 * 正常 Normal 
	 */
	N(false, false),
	/**
	 * 已逾期 Overdue
	 */
	O(true, false),
	/**
	 * 代偿结清 Compensatory claim
	 */
	C(false, true),
	/**
	 * 已终止 Terminate
	 */
	T(true, false),
	/**
	 * 已核销 Write off
	 */
	W(true, false),
	/**
	 * 已结清 Settle 
	 */
	S(false, true),
	/**
	 * 撤单退汇
	 */
	R(false, true),
	/**
	 * 补息退汇
	 */
	I(false, true),
	/**
	 * 资金已出让
	 */
	E(true, true),
	/**
	 * 退货结清
	 */
	A(true, true);
	
	private boolean isOverDue;
	private boolean isEnd;
	
	LoanStatus(boolean isOverDue, boolean isEnd){
		this.isOverDue = isOverDue;
		this.isEnd = isEnd;
	}

	public boolean isOverDue() {
		return isOverDue;
	}
	
	public boolean isEnd() {
		return isEnd;
	}

	public static List<LoanStatus> canRepayStatus() {
		return Lists.newArrayList(N, O, T);
	}

	public static List<LoanStatus> unEndLoanStatus(){
		return Lists.newArrayList(N,O,T,W);
	}
}
