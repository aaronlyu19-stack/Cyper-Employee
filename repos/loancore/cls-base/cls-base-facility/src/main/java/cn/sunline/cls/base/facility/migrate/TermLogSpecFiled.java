package cn.sunline.cls.base.facility.migrate;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

public class TermLogSpecFiled implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	private String tagContent;
	
	private Date tagTime;
	
	private String tagType;
	
	private String batchNo;
	
	private BigDecimal amount;
	
	private BigDecimal refundPrincipal;
	
	private BigDecimal refundFee;
	
	private BigDecimal refundWarrantyFee;
	
	private BigDecimal returnDepositBal;
	
	private BigDecimal adjustCouponFeeReverse;
	
	private BigDecimal adjustCouponWarrantyFeeReverse;
	
	private BigDecimal prepaymentFee;
	
	private String payChannel;

	public String getTagContent() {
		return tagContent;
	}

	public void setTagContent(String tagContent) {
		this.tagContent = tagContent;
	}

	public Date getTagTime() {
		return tagTime;
	}

	public void setTagTime(Date tagTime) {
		this.tagTime = tagTime;
	}

	public String getTagType() {
		return tagType;
	}

	public void setTagType(String tagType) {
		this.tagType = tagType;
	}

	public String getBatchNo() {
		return batchNo;
	}

	public void setBatchNo(String batchNo) {
		this.batchNo = batchNo;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}

	public BigDecimal getRefundPrincipal() {
		return refundPrincipal;
	}

	public void setRefundPrincipal(BigDecimal refundPrincipal) {
		this.refundPrincipal = refundPrincipal;
	}

	public BigDecimal getRefundFee() {
		return refundFee;
	}

	public void setRefundFee(BigDecimal refundFee) {
		this.refundFee = refundFee;
	}

	public BigDecimal getRefundWarrantyFee() {
		return refundWarrantyFee;
	}

	public void setRefundWarrantyFee(BigDecimal refundWarrantyFee) {
		this.refundWarrantyFee = refundWarrantyFee;
	}

	public BigDecimal getReturnDepositBal() {
		return returnDepositBal;
	}

	public void setReturnDepositBal(BigDecimal returnDepositBal) {
		this.returnDepositBal = returnDepositBal;
	}

	public BigDecimal getAdjustCouponFeeReverse() {
		return adjustCouponFeeReverse;
	}

	public void setAdjustCouponFeeReverse(BigDecimal adjustCouponFeeReverse) {
		this.adjustCouponFeeReverse = adjustCouponFeeReverse;
	}

	public BigDecimal getAdjustCouponWarrantyFeeReverse() {
		return adjustCouponWarrantyFeeReverse;
	}

	public void setAdjustCouponWarrantyFeeReverse(BigDecimal adjustCouponWarrantyFeeReverse) {
		this.adjustCouponWarrantyFeeReverse = adjustCouponWarrantyFeeReverse;
	}

	public BigDecimal getPrepaymentFee() {
		return prepaymentFee;
	}

	public void setPrepaymentFee(BigDecimal prepaymentFee) {
		this.prepaymentFee = prepaymentFee;
	}

	public String getPayChannel() {
		return payChannel;
	}

	public void setPayChannel(String payChannel) {
		this.payChannel = payChannel;
	}
	
	
}
