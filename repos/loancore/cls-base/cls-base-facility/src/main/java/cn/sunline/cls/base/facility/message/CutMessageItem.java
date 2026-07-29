package cn.sunline.cls.base.facility.message;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 发消息数据准备
 * 
 * @author wangtaotao
 */
public class CutMessageItem implements Serializable{
	

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	private String uid;
	
	private String businessType;
	
	private String maxExceedStatus;
	private String bank;
	private String product;
	private Date repayTime;
	private String orderNo;
	private List<Object> stageList;
	private String stageOrderNo;
	private String stagePlanNo;
	private String calculationMethod;
	private BigDecimal annualFeeRate;
	private String stage;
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
	private String assetId;
	private Long sendTime;

	private String channel;
	private Integer maxExceedDays;
	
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

	public String getStage() {
		return stage;
	}

	public void setStage(String stage) {
		this.stage = stage;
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

	public String getStageOrderNo() {
		return stageOrderNo;
	}

	public void setStageOrderNo(String stageOrderNo) {
		this.stageOrderNo = stageOrderNo;
	}

	public String getStagePlanNo() {
		return stagePlanNo;
	}

	public void setStagePlanNo(String stagePlanNo) {
		this.stagePlanNo = stagePlanNo;
	}

	public List<Object> getStageList() {
		return stageList;
	}

	public void setStageList(List<Object> stageList) {
		this.stageList = stageList;
	}

	public String getBank() {
		return bank;
	}

	public void setBank(String bank) {
		this.bank = bank;
	}

	public String getProduct() {
		return product;
	}

	public void setProduct(String product) {
		this.product = product;
	}

	public Date getRepayTime() {
		return repayTime;
	}

	public void setRepayTime(Date repayTime) {
		this.repayTime = repayTime;
	}

	public String getOrderNo() {
		return orderNo;
	}

	public void setOrderNo(String orderNo) {
		this.orderNo = orderNo;
	}

	public String getUid() {
		return uid;
	}

	public void setUid(String uid) {
		this.uid = uid;
	}

	public String getBusinessType() {
		return businessType;
	}

	public void setBusinessType(String businessType) {
		this.businessType = businessType;
	}

	public String getMaxExceedStatus() {
		return maxExceedStatus;
	}

	public void setMaxExceedStatus(String maxExceedStatus) {
		this.maxExceedStatus = maxExceedStatus;
	}

	public Long getSendTime() {
		return sendTime;
	}

	public void setSendTime(Long sendTime) {
		this.sendTime = sendTime;
	}

	public String getChannel() {
		return channel;
	}

	public void setChannel(String channel) {
		this.channel = channel;
	}

	public Integer getMaxExceedDays() {
		return maxExceedDays;
	}

	public void setMaxExceedDays(Integer maxExceedDays) {
		this.maxExceedDays = maxExceedDays;
	}

	@Override
	public String toString() {
		return "CutMessageItem [uid=" + uid + ", businessType=" + businessType + ", maxExceedStatus=" + maxExceedStatus
				+ ", channel="+channel+"]";
	}



}
