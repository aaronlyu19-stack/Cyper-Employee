package cn.sunline.cls.base.facility.loan.attach;

import java.math.BigDecimal;
import java.util.Map;

public class WithdrawItem {
	private BigDecimal withdrawAmt;
	private BigDecimal lendingAmt;
	private BigDecimal loanPrin;
	private Integer loanTerm;
	private String exSystem;
	private String exMerTxnSeq;
	private String terminalType;
	private String fundPartnerCd;
	private String merPartnerCd;

	
	/**
	 * 趸交费map
	 */
	private Map<String, BigDecimal> singleFeeMap;
	
	
	public BigDecimal getWithdrawAmt() {
		return withdrawAmt;
	}
	public void setWithdrawAmt(BigDecimal withdrawAmt) {
		this.withdrawAmt = withdrawAmt;
	}
	public Integer getLoanTerm() {
		return loanTerm;
	}
	public void setLoanTerm(Integer loanTerm) {
		this.loanTerm = loanTerm;
	}
	public String getExSystem() {
		return exSystem;
	}
	public void setExSystem(String exSystem) {
		this.exSystem = exSystem;
	}
	public String getExMerTxnSeq() {
		return exMerTxnSeq;
	}
	public void setExMerTxnSeq(String exMerTxnSeq) {
		this.exMerTxnSeq = exMerTxnSeq;
	}
	public String getTerminalType() {
		return terminalType;
	}
	public void setTerminalType(String terminalType) {
		this.terminalType = terminalType;
	}
	public BigDecimal getLendingAmt() {
		return lendingAmt;
	}
	public void setLendingAmt(BigDecimal lendingAmt) {
		this.lendingAmt = lendingAmt;
	}
	public BigDecimal getLoanPrin() {
		return loanPrin;
	}
	public void setLoanPrin(BigDecimal loanPrin) {
		this.loanPrin = loanPrin;
	}
	public Map<String, BigDecimal> getSingleFeeMap() {
		return singleFeeMap;
	}
	public void setSingleFeeMap(Map<String, BigDecimal> singleFeeMap) {
		this.singleFeeMap = singleFeeMap;
	}
	public String getFundPartnerCd() {
		return fundPartnerCd;
	}
	public void setFundPartnerCd(String fundPartnerCd) {
		this.fundPartnerCd = fundPartnerCd;
	}
	public String getMerPartnerCd() {
		return merPartnerCd;
	}
	public void setMerPartnerCd(String merPartnerCd) {
		this.merPartnerCd = merPartnerCd;
	}
}
