package cn.sunline.cls.base.facility.migrate;


import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

public class LoanLogSpecFiled  implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	private BigDecimal schRefundAmt;
	
	private BigDecimal refundAmt;
	
	private String refundChannel;
	
	private String incomeSerial;
	
	private String batchNo;

	private Date transDate;

	private Integer instantDiscountUse;

	private Integer marketingRefundAmt;

	private String refundType;

	/**
	 * 返现明细
	 */
	private String rebateDetails;
	/**
	 * 资方入账时间
	 */
	private Date dockingIncomeDate;
	/**
	 * 是否支持双担保
	 * true表示支持，false表示不支持
	 */
	private Boolean useDoubleGuarantee;
	/**
	 * 反担保主体
	 */
	private String reverseGuaranteeEntity;
	/**
	 * 联合反担保主体
	 */
	private String unionMasterReverseGuaranteeEntity;
	/**
	 * 联合担保联合反担保主体
	 */
	private String unionUnionReverseGuaranteeEntity;

	public BigDecimal getSchRefundAmt() {
		return schRefundAmt;
	}

	public void setSchRefundAmt(BigDecimal schRefundAmt) {
		this.schRefundAmt = schRefundAmt;
	}

	public BigDecimal getRefundAmt() {
		return refundAmt;
	}

	public void setRefundAmt(BigDecimal refundAmt) {
		this.refundAmt = refundAmt;
	}

	public String getRefundChannel() {
		return refundChannel;
	}

	public void setRefundChannel(String refundChannel) {
		this.refundChannel = refundChannel;
	}

	public String getIncomeSerial() {
		return incomeSerial;
	}

	public void setIncomeSerial(String incomeSerial) {
		this.incomeSerial = incomeSerial;
	}

	public String getBatchNo() {
		return batchNo;
	}

	public void setBatchNo(String batchNo) {
		this.batchNo = batchNo;
	}

	public Date getTransDate() {
		return transDate;
	}

	public void setTransDate(Date transDate) {
		this.transDate = transDate;
	}

	public Integer getInstantDiscountUse() {
		return instantDiscountUse;
	}

	public void setInstantDiscountUse(Integer instantDiscountUse) {
		this.instantDiscountUse = instantDiscountUse;
	}

	public String getRefundType() {
		return refundType;
	}

	public void setRefundType(String refundType) {
		this.refundType = refundType;
	}

	public Integer getMarketingRefundAmt() {
		return marketingRefundAmt;
	}

	public void setMarketingRefundAmt(Integer marketingRefundAmt) {
		this.marketingRefundAmt = marketingRefundAmt;
	}

	public String getRebateDetails() {
		return rebateDetails;
	}

	public void setRebateDetails(String rebateDetails) {
		this.rebateDetails = rebateDetails;
	}

	public Date getDockingIncomeDate() {
		return dockingIncomeDate;
	}

	public void setDockingIncomeDate(Date dockingIncomeDate) {
		this.dockingIncomeDate = dockingIncomeDate;
	}

	public Boolean isUseDoubleGuarantee() {
		return useDoubleGuarantee;
	}

	public void setUseDoubleGuarantee(Boolean useDoubleGuarantee) {
		this.useDoubleGuarantee = useDoubleGuarantee;
	}


	public String getReverseGuaranteeEntity() {
		return reverseGuaranteeEntity;
	}

	public void setReverseGuaranteeEntity(String reverseGuaranteeEntity) {
		this.reverseGuaranteeEntity = reverseGuaranteeEntity;
	}

	public String getUnionMasterReverseGuaranteeEntity() {
		return unionMasterReverseGuaranteeEntity;
	}

	public void setUnionMasterReverseGuaranteeEntity(String unionMasterReverseGuaranteeEntity) {
		this.unionMasterReverseGuaranteeEntity = unionMasterReverseGuaranteeEntity;
	}

	public String getUnionUnionReverseGuaranteeEntity() {
		return unionUnionReverseGuaranteeEntity;
	}

	public void setUnionUnionReverseGuaranteeEntity(String unionUnionReverseGuaranteeEntity) {
		this.unionUnionReverseGuaranteeEntity = unionUnionReverseGuaranteeEntity;
	}
}
