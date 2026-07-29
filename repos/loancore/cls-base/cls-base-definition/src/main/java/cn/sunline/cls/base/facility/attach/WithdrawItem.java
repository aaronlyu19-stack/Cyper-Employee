package cn.sunline.cls.base.facility.attach;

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
	private String bank;
	private String assetId;
	private String lendFundCode;
	private String bankCardId;
	private String businessType;
	private String channel;
	private String couponInfo;
	
	/**
	 * 客户基准利率
	 */
	private BigDecimal interestRate;
	
	/**
	 * 客户风险定价
	 */
	private BigDecimal riskIntRate;
	
	/**
	 * 资金方靠档利率
	 */
	private BigDecimal fundDepIntRate;
	
	/**
	 * 资金方成本利率
	 */
	private BigDecimal fundCostIntRate;

	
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
	public String getBank() {
		return bank;
	}
	public void setBank(String bank) {
		this.bank = bank;
	}
	public String getAssetId() {
		return assetId;
	}
	public void setAssetId(String assetId) {
		this.assetId = assetId;
	}
	public String getLendFundCode() {
		return lendFundCode;
	}
	public void setLendFundCode(String lendFundCode) {
		this.lendFundCode = lendFundCode;
	}
	public String getBankCardId() {
		return bankCardId;
	}
	public void setBankCardId(String bankCardId) {
		this.bankCardId = bankCardId;
	}
	public String getBusinessType() {
		return businessType;
	}
	public void setBusinessType(String businessType) {
		this.businessType = businessType;
	}
	public BigDecimal getRiskIntRate() {
		return riskIntRate;
	}
	public void setRiskIntRate(BigDecimal riskIntRate) {
		this.riskIntRate = riskIntRate;
	}
	public BigDecimal getFundDepIntRate() {
		return fundDepIntRate;
	}
	public void setFundDepIntRate(BigDecimal fundDepIntRate) {
		this.fundDepIntRate = fundDepIntRate;
	}
	public BigDecimal getFundCostIntRate() {
		return fundCostIntRate;
	}
	public void setFundCostIntRate(BigDecimal fundCostIntRate) {
		this.fundCostIntRate = fundCostIntRate;
	}
	public String getChannel() {
		return channel;
	}
	public void setChannel(String channel) {
		this.channel = channel;
	}
	public String getCouponInfo() {
		return couponInfo;
	}
	public void setCouponInfo(String couponInfo) {
		this.couponInfo = couponInfo;
	}
	public BigDecimal getInterestRate() {
		return interestRate;
	}
	public void setInterestRate(BigDecimal interestRate) {
		this.interestRate = interestRate;
	}
	
}
