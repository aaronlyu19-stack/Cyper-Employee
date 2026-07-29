package cn.sunline.cls.base.service.api.comm.loan.proto;

import cn.sunline.cls.param.enums.TermStatus;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;


/**
 * 期供信息
 * 被引用服务列表:</br>
 * {ContractInfo} 合同详情</br>
 * 
 * @author chenpengyu 13526652680
 * 2017年3月22日 下午2:23:40
 */
@ApiModel(value="期供信息")
public class LoanTermNewItem implements Serializable {
	private static final long serialVersionUID = -8225576735173662825L;
	
	/**
	 * 期供id
	 */
	@JsonProperty
	@ApiModelProperty(value="期供id")
	private String termId;
	/**
	 * 当前期数
	 */
	@JsonProperty
	@ApiModelProperty(value="当前期数")
	private String termNo;
	/**
	 * 账期
	 */
	@JsonProperty
	@ApiModelProperty(value="账期")
	private String stmtNo;
	/**
	 * 到期还款日
	 */
	@JsonFormat(pattern="yyyy-MM-dd", timezone="GMT+8")
	@JsonProperty
	@ApiModelProperty(value="到期还款日")
	private Date pmtDueDate;
	/**
	/**
	 * 扣款类型
	 */
	@JsonProperty
	@ApiModelProperty(value="扣款类型")
	private String deductType;
	/**
	 * 应还金额
	 */
	@JsonProperty
	@ApiModelProperty(value="应还金额")
	private BigDecimal schdAmt;
	/**
	 * 已还金额
	 */
	@JsonProperty
	@ApiModelProperty(value="已还金额")
	private BigDecimal paidAmt;
	/**
	 * 逾期金额
	 */
	@JsonProperty
	@ApiModelProperty(value="逾期金额")
	private BigDecimal overDueAmt;
	/**
	 * 减免金额
	 */
	@JsonProperty
	@ApiModelProperty(value="减免金额")
	private BigDecimal wavAmt;
	/**
	 * 优惠利息
	 */
	@JsonProperty
	@ApiModelProperty(value="优惠利息")
	private BigDecimal coupInt;
	/**
	 * 优惠担保费
	 */
	@JsonProperty
	@ApiModelProperty(value="优惠担保费")
	private BigDecimal coupGuarFee;
	/**
	 * 账龄
	 */
	@JsonProperty
	@ApiModelProperty(value="账龄")
	private String ageCd;
	/**
	 * 过程标类型
	 */
	@JsonProperty
	@ApiModelProperty(value="过程标类型")
	private String processTagType;
	/**
	 * 过程标打标时间
	 */
	@JsonProperty
	@ApiModelProperty(value="过程标打标时间")
	private Date processTagTime;
	/**
	 * 过程标出让机构
	 */
	@JsonProperty
	@ApiModelProperty(value="过程标出让机构")
	private String processSoldTo;
	
	/**
	 * 过程标内容
	 */
	@JsonProperty
	@ApiModelProperty(value="过程标内容")
	private String processTagContent;
	
	/**
	 * 处理标类型
	 */
	@JsonProperty
	@ApiModelProperty(value="处理标类型")
	private String handleTagType;
	/**
	 * 处理标打标时间
	 */
	@JsonProperty
	@ApiModelProperty(value="处理标打标时间")
	private Date handleTagTime;
	/**
	 * 处理标出让机构
	 */
	@JsonProperty
	@ApiModelProperty(value="处理标出让机构")
	private String handleSoldTo;
	
	/**
	 * 处理标内容
	 */
	@JsonProperty
	@ApiModelProperty(value="处理标内容")
	private String handleTagContent;
	/**
	 * 结清日期
	 */
    @JsonFormat(pattern="yyyy-MM-dd", timezone="GMT+8")
	@JsonProperty
	@ApiModelProperty(value="结清日期")
	private Date paidOutDate;

	/**
	 * 结清时间
	 */
	@JsonProperty
	@ApiModelProperty(value="结清时间")
	private Date paidOutTime;
	/**
	 * 期供状态
	 */
	@JsonProperty
	@ApiModelProperty(value="期供状态 U|未到期 O|已逾期 C|已代偿 S|已还款 X|未到期还款 A|退货结清")
	private TermStatus termStatus;
	
	/**
	 * 逾期状态
	 */
	@JsonProperty
	@ApiModelProperty(value="逾期状态")
	private String exceedStatus;
	/**
	 * 逾期天数
	 */
	@JsonProperty
	@ApiModelProperty(value="逾期天数")
	private Integer overDueDays;
	
	/**
	 * 溢缴款
	 */
	@JsonProperty
	@ApiModelProperty(value="溢缴款")
	private BigDecimal returnDepositBal;
	
	/**
	 * 支付标识
	 */
	@JsonProperty
	@ApiModelProperty(value="支付标识")
	private String payFlag;
	
	/**
	 * 创建时间
	 */
	@JsonProperty
	@ApiModelProperty(value="创建时间")
	private Date createdAt;
	
	/**
	 * 更新时间
	 */
	@JsonProperty
	@ApiModelProperty(value="更新时间")
	private Date updatedAt;
	
	/**
	 * 余额成分
	 */
	@JsonProperty
	@ApiModelProperty(value="余额成分")
	private List<LoanBnpNewItem> bnpList;

	/**
	 * 分期应返现总金额
	 */
	@JsonProperty
	@ApiModelProperty(value="分期应返现总金额")
	private BigDecimal schdTotRebateAmt;
	/**
	 * 分期剩余返现总金额
	 */
	@JsonProperty
	@ApiModelProperty(value="分期剩余返现总金额")
	private BigDecimal leftRebateAmt;
	/**
	 * 分期应已返现总金额
	 */
	@JsonProperty
	@ApiModelProperty(value="分期应已返现总金额")
	private BigDecimal rebatedAmt;
	/**
	 * 分期工单调减标识
	 * 有调减返回Y
	 * 默认返回N
	 */
	@JsonProperty
	@ApiModelProperty(value="分期工单调减标识")
	private String termReduceAdjust;

	/**
	 * 余额子成分
	 */
	@JsonProperty
	@ApiModelProperty(value="余额子成分")
	private List<LoanSubBnpNewItem> subBnpList;

	/**
	 * 是否出让后结清
	 */
	@JsonProperty
	@ApiModelProperty(value="是否出让后结清")
	private String soldPayoff;
	/**
	 * 出让后结清时间
	 */
	@JsonProperty
	@ApiModelProperty(value="出让后结清时间")
	private Date soldPayoffTime;

	/**
	 * 分期应还资产管理咨询费
	 */
	@JsonProperty
	@ApiModelProperty(value="分期应还资产管理咨询费")
	private BigDecimal schdTotAmcFeeAmt;
	/**
	 * 分期待还资产管理咨询费
	 */
	@JsonProperty
	@ApiModelProperty(value="分期待还资产管理咨询费")
	private BigDecimal unpaidAmcFeeAmt;
	/**
	 * 分期已还资产管理咨询费
	 */
	@JsonProperty
	@ApiModelProperty(value="分期已还资产管理咨询费")
	private BigDecimal paidAmcFeeAmt;

	/**
	 * 分期应返现资产管理咨询费
	 */
	@JsonProperty
	@ApiModelProperty(value="分期应返现资产管理咨询费")
	private Integer schdTotRebateAmcFee;
	/**
	 * 分期剩余返现资产管理咨询费
	 */
	@JsonProperty
	@ApiModelProperty(value="分期剩余返现资产管理咨询费")
	private Integer leftRebateAmcFee;
	/**
	 * 分期应已返现资产管理咨询费
	 */
	@JsonProperty
	@ApiModelProperty(value="分期应已返现资产管理咨询费")
	private Integer rebatedAmcFee;
	/**
	 * 优惠资产管理咨询费
	 */
	@JsonProperty
	@ApiModelProperty(value="优惠资产管理咨询费")
	private BigDecimal coupAmcFee;

	public String getTermId() {
		return termId;
	}

	public void setTermId(String termId) {
		this.termId = termId;
	}

	public String getTermNo() {
		return termNo;
	}

	public void setTermNo(String termNo) {
		this.termNo = termNo;
	}

	public String getStmtNo() {
		return stmtNo;
	}

	public void setStmtNo(String stmtNo) {
		this.stmtNo = stmtNo;
	}

	public Date getPmtDueDate() {
		return pmtDueDate;
	}

	public void setPmtDueDate(Date pmtDueDate) {
		this.pmtDueDate = pmtDueDate;
	}

	public String getDeductType() {
		return deductType;
	}

	public void setDeductType(String deductType) {
		this.deductType = deductType;
	}

	public BigDecimal getSchdAmt() {
		return schdAmt;
	}

	public void setSchdAmt(BigDecimal schdAmt) {
		this.schdAmt = schdAmt;
	}

	public BigDecimal getPaidAmt() {
		return paidAmt;
	}

	public void setPaidAmt(BigDecimal paidAmt) {
		this.paidAmt = paidAmt;
	}

	public BigDecimal getOverDueAmt() {
		return overDueAmt;
	}

	public void setOverDueAmt(BigDecimal overDueAmt) {
		this.overDueAmt = overDueAmt;
	}

	public BigDecimal getWavAmt() {
		return wavAmt;
	}

	public void setWavAmt(BigDecimal wavAmt) {
		this.wavAmt = wavAmt;
	}

	public BigDecimal getCoupInt() {
		return coupInt;
	}

	public void setCoupInt(BigDecimal coupInt) {
		this.coupInt = coupInt;
	}

	public BigDecimal getCoupGuarFee() {
		return coupGuarFee;
	}

	public void setCoupGuarFee(BigDecimal coupGuarFee) {
		this.coupGuarFee = coupGuarFee;
	}

	public String getAgeCd() {
		return ageCd;
	}

	public void setAgeCd(String ageCd) {
		this.ageCd = ageCd;
	}

	public String getProcessTagType() {
		return processTagType;
	}

	public void setProcessTagType(String processTagType) {
		this.processTagType = processTagType;
	}

	public Date getProcessTagTime() {
		return processTagTime;
	}

	public void setProcessTagTime(Date processTagTime) {
		this.processTagTime = processTagTime;
	}

	public String getProcessSoldTo() {
		return processSoldTo;
	}

	public void setProcessSoldTo(String processSoldTo) {
		this.processSoldTo = processSoldTo;
	}

	public String getProcessTagContent() {
		return processTagContent;
	}

	public void setProcessTagContent(String processTagContent) {
		this.processTagContent = processTagContent;
	}

	public String getHandleTagType() {
		return handleTagType;
	}

	public void setHandleTagType(String handleTagType) {
		this.handleTagType = handleTagType;
	}

	public Date getHandleTagTime() {
		return handleTagTime;
	}

	public void setHandleTagTime(Date handleTagTime) {
		this.handleTagTime = handleTagTime;
	}

	public String getHandleSoldTo() {
		return handleSoldTo;
	}

	public void setHandleSoldTo(String handleSoldTo) {
		this.handleSoldTo = handleSoldTo;
	}

	public String getHandleTagContent() {
		return handleTagContent;
	}

	public void setHandleTagContent(String handleTagContent) {
		this.handleTagContent = handleTagContent;
	}

	public Date getPaidOutDate() {
		return paidOutDate;
	}

	public void setPaidOutDate(Date paidOutDate) {
		this.paidOutDate = paidOutDate;
	}

	public Date getPaidOutTime() {
		return paidOutTime;
	}

	public void setPaidOutTime(Date paidOutTime) {
		this.paidOutTime = paidOutTime;
	}

	public TermStatus getTermStatus() {
		return termStatus;
	}

	public void setTermStatus(TermStatus termStatus) {
		this.termStatus = termStatus;
	}

	public String getExceedStatus() {
		return exceedStatus;
	}

	public void setExceedStatus(String exceedStatus) {
		this.exceedStatus = exceedStatus;
	}

	public Date getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(Date createdAt) {
		this.createdAt = createdAt;
	}

	public Date getUpdatedAt() {
		return updatedAt;
	}

	public void setUpdatedAt(Date updatedAt) {
		this.updatedAt = updatedAt;
	}

	public List<LoanBnpNewItem> getBnpList() {
		return bnpList;
	}

	public void setBnpList(List<LoanBnpNewItem> bnpList) {
		this.bnpList = bnpList;
	}

	public BigDecimal getReturnDepositBal() {
		return returnDepositBal;
	}

	public void setReturnDepositBal(BigDecimal returnDepositBal) {
		this.returnDepositBal = returnDepositBal;
	}

	public String getPayFlag() {
		return payFlag;
	}

	public void setPayFlag(String payFlag) {
		this.payFlag = payFlag;
	}

	public Integer getOverDueDays() {
		return overDueDays;
	}

	public void setOverDueDays(Integer overDueDays) {
		this.overDueDays = overDueDays;
	}

	public BigDecimal getSchdTotRebateAmt() {
		return schdTotRebateAmt;
	}

	public void setSchdTotRebateAmt(BigDecimal schdTotRebateAmt) {
		this.schdTotRebateAmt = schdTotRebateAmt;
	}

	public BigDecimal getLeftRebateAmt() {
		return leftRebateAmt;
	}

	public void setLeftRebateAmt(BigDecimal leftRebateAmt) {
		this.leftRebateAmt = leftRebateAmt;
	}

	public BigDecimal getRebatedAmt() {
		return rebatedAmt;
	}

	public void setRebatedAmt(BigDecimal rebatedAmt) {
		this.rebatedAmt = rebatedAmt;
	}

	public List<LoanSubBnpNewItem> getSubBnpList() {
		return subBnpList;
	}

	public void setSubBnpList(List<LoanSubBnpNewItem> subBnpList) {
		this.subBnpList = subBnpList;
	}

	public String getTermReduceAdjust() {
		return termReduceAdjust;
	}

	public void setTermReduceAdjust(String termReduceAdjust) {
		this.termReduceAdjust = termReduceAdjust;
	}

	public String getSoldPayoff() {
		return soldPayoff;
	}

	public void setSoldPayoff(String soldPayoff) {
		this.soldPayoff = soldPayoff;
	}

	public Date getSoldPayoffTime() {
		return soldPayoffTime;
	}

	public void setSoldPayoffTime(Date soldPayoffTime) {
		this.soldPayoffTime = soldPayoffTime;
	}

	public BigDecimal getSchdTotAmcFeeAmt() {
		return schdTotAmcFeeAmt;
	}

	public void setSchdTotAmcFeeAmt(BigDecimal schdTotAmcFeeAmt) {
		this.schdTotAmcFeeAmt = schdTotAmcFeeAmt;
	}

	public BigDecimal getUnpaidAmcFeeAmt() {
		return unpaidAmcFeeAmt;
	}

	public void setUnpaidAmcFeeAmt(BigDecimal unpaidAmcFeeAmt) {
		this.unpaidAmcFeeAmt = unpaidAmcFeeAmt;
	}

	public BigDecimal getPaidAmcFeeAmt() {
		return paidAmcFeeAmt;
	}

	public void setPaidAmcFeeAmt(BigDecimal paidAmcFeeAmt) {
		this.paidAmcFeeAmt = paidAmcFeeAmt;
	}

	public Integer getSchdTotRebateAmcFee() {
		return schdTotRebateAmcFee;
	}

	public void setSchdTotRebateAmcFee(Integer schdTotRebateAmcFee) {
		this.schdTotRebateAmcFee = schdTotRebateAmcFee;
	}

	public Integer getLeftRebateAmcFee() {
		return leftRebateAmcFee;
	}

	public void setLeftRebateAmcFee(Integer leftRebateAmcFee) {
		this.leftRebateAmcFee = leftRebateAmcFee;
	}

	public Integer getRebatedAmcFee() {
		return rebatedAmcFee;
	}

	public void setRebatedAmcFee(Integer rebatedAmcFee) {
		this.rebatedAmcFee = rebatedAmcFee;
	}

	public BigDecimal getCoupAmcFee() {
		return coupAmcFee;
	}

	public void setCoupAmcFee(BigDecimal coupAmcFee) {
		this.coupAmcFee = coupAmcFee;
	}
}
