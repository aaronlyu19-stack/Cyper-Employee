package cn.sunline.cls.param.enums;

import java.util.List;

import com.google.common.collect.Lists;

import cn.sunline.common.annotation.enums.EnumInfo;
import  cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 余额成份基数</p>
 * 
 * <table border>
 * <tr><th>余额成分基数</th><th>趸交</th><th>首期缴</th><th>分期缴</th><th>利息</th><th>罚息</th><th>复利</th><th>罚金</th><th>滞纳金</th><th>开户费</th><th>提款费</th>
 * <tr align=right><td>放款金额</td><td>√</td><td>√</td><td>√</td><td>×</td><td>×</td><td>×</td><td>×</td><td>×</td><td>×</td><td>√</td>
 * <tr align=right><td>总本金</td><td>×</td><td>√</td><td>√</td><td>√</td><td>√</td><td>√</td><td>×</td><td>×</td><td>×</td><td>×</td>
 * <tr align=right><td>未到期本金</td><td>×</td><td>×</td><td>×</td><td>√</td><td>√</td><td>√</td><td>×</td><td>×</td><td>×</td><td>×</td>
 * <tr align=right><td>逾期本金</td><td>×</td><td>×</td><td>×</td><td>×</td><td>√</td><td>√</td><td>√</td><td>√</td><td>×</td><td>×</td>
 * <tr align=right><td>未还总本金</td><td>×</td><td>×</td><td>×</td><td>×</td><td>√</td><td>√</td><td>√</td><td>√</td><td>×</td><td>×</td>
 * <tr align=right><td>当期应还本金</td><td>×</td><td>×</td><td>√</td><td>√</td><td>√</td><td>√</td><td>√</td><td>√</td><td>×</td><td>×</td>
 * <tr align=right><td>当期应还本息</td><td>×</td><td>×</td><td>√</td><td>√</td><td>√</td><td>√</td><td>√</td><td>√</td><td>×</td><td>×</td>
 * <tr align=right><td>当期未还本金</td><td>×</td><td>×</td><td>√</td><td>√</td><td>√</td><td>√</td><td>√</td><td>√</td><td>×</td><td>×</td>
 * <tr align=right><td>当期未还本息</td><td>×</td><td>×</td><td>√</td><td>√</td><td>√</td><td>√</td><td>√</td><td>√</td><td>×</td><td>×</td>
 * <tr align=right><td>无</td><td>√</td><td>√</td><td>√</td><td>√</td><td>√</td><td>√</td><td>√</td><td>√</td><td>√</td><td>√</td>
 * 
 * @author yuyang
 */
@EnumInfo({
	"INIT_PRIN|总本金",
	"REMAIN_PRIN|未到期本金",
	"OVER_DUE_PRIN|逾期本金",
	"UNPAID_PRIN|未还总本金",
	"SCHD_PRIN|当期应还本金",
	"SCHD_PRIN_INT|当期应还本息",
	"CTD_PRIN|当期未还本金",
	"CTD_PRIN_INT|当期未还本息",
	"CTD_PRIN_INT_FEE|当期未还本息费",
	"ZERO|无"
})
public enum BucketRadix {
	
	/**
	 * 提款金额
	 */
	WITHDRAW_AMT(true, true, true, false, false, false, false, false, false, true),
	/**
	 * 放款金额
	 */
	LENDING_AMT(false, true, true, true, true, true, false, false, false, false),
	/**
	 * 总本金
	 */
	INIT_PRIN(false, true, true, true, true, true, false, false, false, false),
	
	/**
	 * 未到期本金(所有未结转的本金)
	 */
	REMAIN_PRIN(false, true, true, true, true, true, false, false, false, false),
	
	/**
	 * 未到期本息(所有未结转的本金+利息)
	 */
	REMAIN_PRIN_INT(false, false, false, false, false, false, false, false, false, false),
	
	/**
	 * 逾期本金
	 */
	OVER_DUE_PRIN(false, false, false, false, true, true, true, true, false, false),
	
	/**
	 * 未还总本金(未到期本金+逾期本金 = 总本金 - 已还本金)
	 */
	UNPAID_PRIN(false, false, false, false, true, true, true, true, false, false),
	
	/**
	 * 当期应还本金
	 */
	SCHD_PRIN(false, false, true, true, true, true, true, true, false, false),
	
	/**
	 * 当期应还本息
	 */
	SCHD_PRIN_INT(false, false, true, true, true, true, true, true, false, false),
	
	/**
	 * 当期未还本金
	 */
	CTD_PRIN(false, false, true, true, true, true, true, true, false, false),
	
	/**
	 * 当期未还本息
	 */
	CTD_PRIN_INT(false, false, true, true, true, true, true, true, false, false),
	
	/**
	 * 当期未还本息费
	 */
	CTD_PRIN_INT_FEE(false, false, false, false, true, false, false, false, false, false),

    ZERO(true, true, true, true, true, true, true, true, true, true);

	private boolean isSingleSupport; //是否支持趸交
	private boolean isFirstSupport; //是否支持首期缴
	private boolean isTermSupport; //是否支持分期缴
	
	private boolean isInterestSupport;
	private boolean isPenaltySupport;
	private boolean isCompoundSupport;
	private boolean isLateFeeSupport;
	private boolean isMulctFeeSupport;
	
	private boolean isContrSetupSupport;
	private boolean isLoanSetupSupport;
	
	/**
	 * 是否支持
	 * @param termNo
	 * @return
	 */
	public boolean isSupport(LoanFeeMethod loanFeeMethod){
		switch (loanFeeMethod) {
		case F: return this.isFirstSupport();
		case T: return this.isTermSupport();
		default: 
			RespCode.E_002.exception("未知的贷款费用收取方式" + loanFeeMethod);
		}
		return false;
	}
	
	/**
	 * 提供给页面组装select框的filter
	 * 
	 * @param loanFeeMethodStr
	 * @return
	 */
	public String[] selectMap(String loanFeeMethodStr){
		List<String> selectFilter = Lists.newArrayList();
		LoanFeeMethod loanFeeMethod = LoanFeeMethod.valueOf(loanFeeMethodStr);
		for (BucketRadix bucketRadix : BucketRadix.values()) {
			if(bucketRadix.isSupport(loanFeeMethod)){
				selectFilter.add(bucketRadix.name());
			}
		}
		return selectFilter.toArray(new String[selectFilter.size()]);
	}
	
	
	BucketRadix(boolean isSingleSupport, boolean isFirstSupport, boolean isTermSupport,
			boolean isInterestSupport, boolean isPenaltySupport, boolean isCompoundSupport, boolean isLateFeeSupport, boolean isMulctFeeSupport,
			boolean isContrSetupSupport, boolean isLoanSetupSupport){
		this.isSingleSupport = isSingleSupport;
		this.isFirstSupport = isFirstSupport;
		this.isTermSupport = isTermSupport;
		
		this.isInterestSupport = isInterestSupport;
		this.isPenaltySupport = isPenaltySupport;
		this.isCompoundSupport = isCompoundSupport;
		this.isLateFeeSupport = isLateFeeSupport;
		this.isMulctFeeSupport = isMulctFeeSupport;
		
		this.isContrSetupSupport = isContrSetupSupport;
		this.isLoanSetupSupport = isLoanSetupSupport;
	}

	
	
	public boolean isSingleSupport() {
		return isSingleSupport;
	}

	public void setSingleSupport(boolean isSingleSupport) {
		this.isSingleSupport = isSingleSupport;
	}

	public boolean isFirstSupport() {
		return isFirstSupport;
	}

	public void setFirstSupport(boolean isFirstSupport) {
		this.isFirstSupport = isFirstSupport;
	}

	public boolean isTermSupport() {
		return isTermSupport;
	}

	public void setTermSupport(boolean isTermSupport) {
		this.isTermSupport = isTermSupport;
	}

	public boolean isInterestSupport() {
		return isInterestSupport;
	}

	public void setInterestSupport(boolean isInterestSupport) {
		this.isInterestSupport = isInterestSupport;
	}

	public boolean isPenaltySupport() {
		return isPenaltySupport;
	}

	public void setPenaltySupport(boolean isPenaltySupport) {
		this.isPenaltySupport = isPenaltySupport;
	}

	public boolean isCompoundSupport() {
		return isCompoundSupport;
	}

	public void setCompoundSupport(boolean isCompoundSupport) {
		this.isCompoundSupport = isCompoundSupport;
	}

	public boolean isLateFeeSupport() {
		return isLateFeeSupport;
	}

	public void setLateFeeSupport(boolean isLateFeeSupport) {
		this.isLateFeeSupport = isLateFeeSupport;
	}

	public boolean isMulctFeeSupport() {
		return isMulctFeeSupport;
	}

	public void setMulctFeeSupport(boolean isMulctFeeSupport) {
		this.isMulctFeeSupport = isMulctFeeSupport;
	}

	public boolean isContrSetupSupport() {
		return isContrSetupSupport;
	}

	public void setContrSetupSupport(boolean isContrSetupSupport) {
		this.isContrSetupSupport = isContrSetupSupport;
	}

	public boolean isLoanSetupSupport() {
		return isLoanSetupSupport;
	}

	public void setLoanSetupSupport(boolean isLoanSetupSupport) {
		this.isLoanSetupSupport = isLoanSetupSupport;
	}
	
}

