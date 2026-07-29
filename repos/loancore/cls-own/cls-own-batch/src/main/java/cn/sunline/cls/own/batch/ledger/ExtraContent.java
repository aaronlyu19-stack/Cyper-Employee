package cn.sunline.cls.own.batch.ledger;

import cn.caijiajia.loancore.common.type.LoanTypeEnum;
import com.alibaba.fastjson.JSONObject;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 台账请求报文拓展信息
 * 
 * @author Lenovo
 *
 */
public class ExtraContent implements Serializable {

	private static final long serialVersionUID = 1L;

	// 放款
	private BigDecimal limit;

	private String assetId;

	private int auditSubDay;

	private String overdueStage;

	private BigDecimal availableLimit;

	private String creationSerial;

	private Date orderCreateTime;

	private Date firstInterestDate;

	private String lendFundCode;

	private String overPaymentPrincipal;
	private String adjustId;
	// 退款成功
	private BigDecimal refundedAmount;
	// 退款
	private BigDecimal refundAmount;

	// 还款
	private String channel;

	private String incomeSerial;

	private BigDecimal repayAmount;

	private String workOrderType;

	private String refundChannel;
	
	private JSONObject coupon;

	/**
	 * 上游流水号
	 */
	private String transSerial;

	/**
	 * 营销立减金额
	 */
	private Integer instantDiscountUse;
	/**
	 * 营销立减冲销金额
	 */
	private Integer instantDiscountReverse;
	/**
	 * 退货类
	 */
	private ExtraRefundContent refund;
	/**
	 * 退款类型
	 */
	private String refundType;
	/**
	 * 返现明细
	 */
	private String rebateDetails;
	/**
	 * 退款流水号
	 */
	private String refundSerial;
	/**
	 * 是否支持双担保
	 * true表示支持，false表示不支持
	 */
	private Boolean useDoubleGuarantee;
	/**
	 * 入账场景下，还款维度订单最终状态
	 */
	private String finalOrderRepaymentStatus;

	/**
	 * 合作主体
	 */
	private String collaborativeEntity;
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

	/**
	 * 借据类型
	 */
	private LoanTypeEnum loanType;
	/**
	 * 主借据号
	 */
	private String mainOrderNo;
	/**
	 * AMC新增amcFlag,Y代表AMC类型,N或者null为非AMC类型
	 */
	private String amcFlag;
	/**
	 * amc主体
	 */
	private String amcCompany;



	public String getFinalOrderRepaymentStatus() {
		return finalOrderRepaymentStatus;
	}

	public void setFinalOrderRepaymentStatus(String finalOrderRepaymentStatus) {
		this.finalOrderRepaymentStatus = finalOrderRepaymentStatus;
	}

	public String getAdjustId() {
		return adjustId;
	}

	public void setAdjustId(String adjustId) {
		this.adjustId = adjustId;
	}

	public BigDecimal getLimit() {
		return limit;
	}

	public void setLimit(BigDecimal limit) {
		this.limit = limit;
	}

	public String getAssetId() {
		return assetId;
	}

	public void setAssetId(String assetId) {
		this.assetId = assetId;
	}

	public int getAuditSubDay() {
		return auditSubDay;
	}

	public void setAuditSubDay(int auditSubDay) {
		this.auditSubDay = auditSubDay;
	}

	public String getOverdueStage() {
		return overdueStage;
	}

	public void setOverdueStage(String overdueStage) {
		this.overdueStage = overdueStage;
	}

	public BigDecimal getAvailableLimit() {
		return availableLimit;
	}

	public void setAvailableLimit(BigDecimal availableLimit) {
		this.availableLimit = availableLimit;
	}

	public String getCreationSerial() {
		return creationSerial;
	}

	public void setCreationSerial(String creationSerial) {
		this.creationSerial = creationSerial;
	}

	public Date getOrderCreateTime() {
		return orderCreateTime;
	}

	public void setOrderCreateTime(Date orderCreateTime) {
		this.orderCreateTime = orderCreateTime;
	}

	public Date getFirstInterestDate() {
		return firstInterestDate;
	}

	public void setFirstInterestDate(Date firstInterestDate) {
		this.firstInterestDate = firstInterestDate;
	}

	public String getLendFundCode() {
		return lendFundCode;
	}

	public void setLendFundCode(String lendFundCode) {
		this.lendFundCode = lendFundCode;
	}

	public String getChannel() {
		return channel;
	}

	public void setChannel(String channel) {
		this.channel = channel;
	}

	public String getOverPaymentPrincipal() {
		return overPaymentPrincipal;
	}

	public void setOverPaymentPrincipal(String overPaymentPrincipal) {
		this.overPaymentPrincipal = overPaymentPrincipal;
	}

	public BigDecimal getRefundedAmount() {
		return refundedAmount;
	}

	public void setRefundedAmount(BigDecimal refundedAmount) {
		this.refundedAmount = refundedAmount;
	}

	public String getIncomeSerial() {
		return incomeSerial;
	}

	public void setIncomeSerial(String incomeSerial) {
		this.incomeSerial = incomeSerial;
	}

	public BigDecimal getRepayAmount() {
		return repayAmount;
	}

	public void setRepayAmount(BigDecimal repayAmount) {
		this.repayAmount = repayAmount;
	}

	public static long getSerialversionuid() {
		return serialVersionUID;
	}

	public String getWorkOrderType() {
		return workOrderType;
	}

	public void setWorkOrderType(String workOrderType) {
		this.workOrderType = workOrderType;
	}

	public String getRefundChannel() {
		return refundChannel;
	}

	public void setRefundChannel(String refundChannel) {
		this.refundChannel = refundChannel;
	}

	public BigDecimal getRefundAmount() {
		return refundAmount;
	}

	public void setRefundAmount(BigDecimal refundAmount) {
		this.refundAmount = refundAmount;
	}

	public JSONObject getCoupon() {
		return coupon;
	}

	public void setCoupon(JSONObject coupon) {
		this.coupon = coupon;
	}

	public String getTransSerial() {
		return transSerial;
	}

	public void setTransSerial(String transSerial) {
		this.transSerial = transSerial;
	}

	public Integer getInstantDiscountUse() {
		return instantDiscountUse;
	}

	public void setInstantDiscountUse(Integer instantDiscountUse) {
		this.instantDiscountUse = instantDiscountUse;
	}

	public Integer getInstantDiscountReverse() {
		return instantDiscountReverse;
	}

	public void setInstantDiscountReverse(Integer instantDiscountReverse) {
		this.instantDiscountReverse = instantDiscountReverse;
	}

	public ExtraRefundContent getRefund() {
		return refund;
	}

	public void setRefund(ExtraRefundContent refund) {
		this.refund = refund;
	}

	public String getRefundType() {
		return refundType;
	}

	public void setRefundType(String refundType) {
		this.refundType = refundType;
	}

	public String getRebateDetails() {
		return rebateDetails;
	}

	public void setRebateDetails(String rebateDetails) {
		this.rebateDetails = rebateDetails;
	}

	public String getRefundSerial() {
		return refundSerial;
	}

	public void setRefundSerial(String refundSerial) {
		this.refundSerial = refundSerial;
	}

	public Boolean getUseDoubleGuarantee() {
		return useDoubleGuarantee;
	}

	public void setUseDoubleGuarantee(Boolean useDoubleGuarantee) {
		this.useDoubleGuarantee = useDoubleGuarantee;
	}

	public String getCollaborativeEntity() {
		return collaborativeEntity;
	}

	public void setCollaborativeEntity(String collaborativeEntity) {
		this.collaborativeEntity = collaborativeEntity;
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

    public LoanTypeEnum getLoanType() {
        return loanType;
    }

    public void setLoanType(LoanTypeEnum loanType) {
        this.loanType = loanType;
    }

    public String getMainOrderNo() {
        return mainOrderNo;
    }

    public void setMainOrderNo(String mainOrderNo) {
        this.mainOrderNo = mainOrderNo;
    }

	public String getAmcFlag() {
		return amcFlag;
	}

	public void setAmcFlag(String amcFlag) {
		this.amcFlag = amcFlag;
	}

	public String getAmcCompany() {
		return amcCompany;
	}

	public void setAmcCompany(String amcCompany) {
		this.amcCompany = amcCompany;
	}
}
