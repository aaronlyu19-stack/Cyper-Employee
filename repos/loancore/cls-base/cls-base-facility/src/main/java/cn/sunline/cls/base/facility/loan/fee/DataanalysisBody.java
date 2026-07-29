package cn.sunline.cls.base.facility.loan.fee;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

public class DataanalysisBody implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	private String uid;
	
	private String orderNo;
	
	private String bank;
	
	private String assetId;
	
	private String calculationMethod;
	
	private BigDecimal annualFeeRate;
	
	private Integer stage;
	
	private String stagePlanNo;
	
	private Date repaymentDate;
	
	private BigDecimal principal;
	
	private BigDecimal fee;
	
	private Integer exceedDays;
	
	private BigDecimal exceedPrincipal;
	
	private BigDecimal exceedFee;
	
	private BigDecimal lateFee;
	
	private BigDecimal interest;
	
	private BigDecimal leftPrincipal;
	
	private BigDecimal leftFee;
	
	private String businessType;

	public String getUid() {
		return uid;
	}

	public void setUid(String uid) {
		this.uid = uid;
	}

	public String getOrderNo() {
		return orderNo;
	}

	public void setOrderNo(String orderNo) {
		this.orderNo = orderNo;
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

	public String getCalculationMethod() {
		return calculationMethod;
	}

	public void setCalculationMethod(String calculationMethod) {
		this.calculationMethod = calculationMethod;
	}

	public BigDecimal getAnnualFeeRate() {
		return annualFeeRate;
	}

	public void setAnnualFeeRate(BigDecimal annualFeeRate) {
		this.annualFeeRate = annualFeeRate;
	}

	public Integer getStage() {
		return stage;
	}

	public void setStage(Integer stage) {
		this.stage = stage;
	}

	public String getStagePlanNo() {
		return stagePlanNo;
	}

	public void setStagePlanNo(String stagePlanNo) {
		this.stagePlanNo = stagePlanNo;
	}

	public Date getRepaymentDate() {
		return repaymentDate;
	}

	public void setRepaymentDate(Date repaymentDate) {
		this.repaymentDate = repaymentDate;
	}

	public BigDecimal getPrincipal() {
		return principal;
	}

	public void setPrincipal(BigDecimal principal) {
		this.principal = principal;
	}

	public BigDecimal getFee() {
		return fee;
	}

	public void setFee(BigDecimal fee) {
		this.fee = fee;
	}

	public Integer getExceedDays() {
		return exceedDays;
	}

	public void setExceedDays(Integer exceedDays) {
		this.exceedDays = exceedDays;
	}

	public BigDecimal getExceedPrincipal() {
		return exceedPrincipal;
	}

	public void setExceedPrincipal(BigDecimal exceedPrincipal) {
		this.exceedPrincipal = exceedPrincipal;
	}

	public BigDecimal getExceedFee() {
		return exceedFee;
	}

	public void setExceedFee(BigDecimal exceedFee) {
		this.exceedFee = exceedFee;
	}

	public BigDecimal getLateFee() {
		return lateFee;
	}

	public void setLateFee(BigDecimal lateFee) {
		this.lateFee = lateFee;
	}

	public BigDecimal getInterest() {
		return interest;
	}

	public void setInterest(BigDecimal interest) {
		this.interest = interest;
	}

	public BigDecimal getLeftPrincipal() {
		return leftPrincipal;
	}

	public void setLeftPrincipal(BigDecimal leftPrincipal) {
		this.leftPrincipal = leftPrincipal;
	}

	public BigDecimal getLeftFee() {
		return leftFee;
	}

	public void setLeftFee(BigDecimal leftFee) {
		this.leftFee = leftFee;
	}

	public String getBusinessType() {
		return businessType;
	}

	public void setBusinessType(String businessType) {
		this.businessType = businessType;
	}

}