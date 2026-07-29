package cn.sunline.feignclient.model.tnq;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.cls.param.enums.TermStatus;
import io.swagger.annotations.ApiModelProperty;


/**
 * 期供信息
 * 被引用服务列表:</br>
 * {ContractInfo} 合同详情</br>
 * 
 * @author chenpengyu 13526652680
 * 2017年3月22日 下午2:23:40
 */
public class LoanTermItemFeign implements Serializable {
	private static final long serialVersionUID = -8225576735173662825L;
	
	/**
	 * 期供id
	 */
	@JsonProperty
	private String termId;
	/**
	 * 当前期数
	 */
	@JsonProperty
	private String termNo;
	/**
	 * 账期
	 */
	@JsonProperty
	private String stmtNo;
	/**
	 * 到期还款日
	 */
	@JsonFormat(pattern="yyyy-MM-dd", timezone="GMT+8")
	@JsonProperty
	private Date pmtDueDate;
	/**
	/**
	 * 扣款类型
	 */
	@JsonProperty
	private String deductType;
	/**
	 * 应还金额
	 */
	@JsonProperty
	private Integer schdAmt;
	/**
	 * 已还金额
	 */
	@JsonProperty
	private Integer paidAmt;
	/**
	 * 逾期金额
	 */
	@JsonProperty
	private Integer overDueAmt;
	/**
	 * 减免金额
	 */
	@JsonProperty
	private Integer wavAmt;
	/**
	 * 优惠利息
	 */
	@JsonProperty
	private Integer coupInt;
	/**
	 * 优惠担保费
	 */
	@JsonProperty
	private Integer coupGuarFee;
	/**
	 * 账龄
	 */
	@JsonProperty
	private String ageCd;
	/**
	 * 过程标类型
	 */
	@JsonProperty
	private String processTagType;
	/**
	 * 过程标打标时间
	 */
	@JsonProperty
	private Date processTagTime;
	/**
	 * 过程标出让机构
	 */
	@JsonProperty
	private String processSoldTo;
	
	/**
	 * 过程标内容
	 */
	@JsonProperty
	private String processTagContent;
	
	/**
	 * 处理标类型
	 */
	@JsonProperty
	private String handleTagType;
	/**
	 * 处理标打标时间
	 */
	@JsonProperty
	private Date handleTagTime;
	/**
	 * 处理标出让机构
	 */
	@JsonProperty
	private String handleSoldTo;
	
	/**
	 * 处理标内容
	 */
	@JsonProperty
	private String handleTagContent;
	/**
	 * 结清日期
	 */
    @JsonFormat(pattern="yyyy-MM-dd", timezone="GMT+8")
	@JsonProperty
	private Date paidOutDate;

	/**
	 * 结清时间
	 */
	@JsonProperty
	private Date paidOutTime;

	/**
	 * 期供状态
	 */
	@JsonProperty
	private TermStatus termStatus;
	
	/**
	 * 逾期状态
	 */
	@JsonProperty
	private String exceedStatus;
	
	
	/**
	 * 溢缴款
	 */
	@JsonProperty
	private Integer returnDepositBal;
	
	/**
	 * 支付标识
	 */
	@JsonProperty
	private String payFlag;
	
	
	/**
	 * 创建时间
	 */
	@JsonProperty
	private Date createdAt;
	
	/**
	 * 更新时间
	 */
	@JsonProperty
	private Date updatedAt;
	
	/**
	 * 余额成分
	 */
	@JsonProperty
	private List<LoanBnpItemFeign> bnpList = new ArrayList<LoanBnpItemFeign>();

	/**
	 * 分期应返现总金额
	 */
	@JsonProperty
	@ApiModelProperty(value="分期应返现总金额")
	private Integer schdTotRebateAmt;
	/**
	 * 分期剩余返现总金额
	 */
	@JsonProperty
	@ApiModelProperty(value="分期剩余返现总金额")
	private Integer leftRebateAmt;
	/**
	 * 分期应已返现总金额
	 */
	@JsonProperty
	@ApiModelProperty(value="分期应已返现总金额")
	private Integer rebatedAmt;

	/**
	 * 分期应还资产管理咨询费
	 */
	@JsonProperty
	@ApiModelProperty(value="分期应还资产管理咨询费")
	private Integer schdTotAmcFeeAmt;
	/**
	 * 分期待还资产管理咨询费
	 */
	@JsonProperty
	@ApiModelProperty(value="分期待还资产管理咨询费")
	private Integer unpaidAmcFeeAmt;
	/**
	 * 分期已还资产管理咨询费
	 */
	@JsonProperty
	@ApiModelProperty(value="分期已还资产管理咨询费")
	private Integer paidAmcFeeAmt;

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

	public Integer getSchdAmt() {
		return schdAmt;
	}

	public void setSchdAmt(Integer schdAmt) {
		this.schdAmt = schdAmt;
	}

	public Integer getPaidAmt() {
		return paidAmt;
	}

	public void setPaidAmt(Integer paidAmt) {
		this.paidAmt = paidAmt;
	}

	public Integer getOverDueAmt() {
		return overDueAmt;
	}

	public void setOverDueAmt(Integer overDueAmt) {
		this.overDueAmt = overDueAmt;
	}

	public Integer getWavAmt() {
		return wavAmt;
	}

	public void setWavAmt(Integer wavAmt) {
		this.wavAmt = wavAmt;
	}

	public Integer getCoupInt() {
		return coupInt;
	}

	public void setCoupInt(Integer coupInt) {
		this.coupInt = coupInt;
	}

	public Integer getCoupGuarFee() {
		return coupGuarFee;
	}

	public void setCoupGuarFee(Integer coupGuarFee) {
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

	public List<LoanBnpItemFeign> getBnpList() {
		return bnpList;
	}

	public void setBnpList(List<LoanBnpItemFeign> bnpList) {
		this.bnpList = bnpList;
	}

	public Integer getReturnDepositBal() {
		return returnDepositBal;
	}

	public void setReturnDepositBal(Integer returnDepositBal) {
		this.returnDepositBal = returnDepositBal;
	}
	
	public String getPayFlag() {
		return payFlag;
	}

	public void setPayFlag(String payFlag) {
		this.payFlag = payFlag;
	}

	public Integer getSchdTotRebateAmt() {
		return schdTotRebateAmt;
	}

	public void setSchdTotRebateAmt(Integer schdTotRebateAmt) {
		this.schdTotRebateAmt = schdTotRebateAmt;
	}

	public Integer getLeftRebateAmt() {
		return leftRebateAmt;
	}

	public void setLeftRebateAmt(Integer leftRebateAmt) {
		this.leftRebateAmt = leftRebateAmt;
	}

	public Integer getRebatedAmt() {
		return rebatedAmt;
	}

	public void setRebatedAmt(Integer rebatedAmt) {
		this.rebatedAmt = rebatedAmt;
	}

	public Integer getSchdTotAmcFeeAmt() {
		return schdTotAmcFeeAmt;
	}

	public void setSchdTotAmcFeeAmt(Integer schdTotAmcFeeAmt) {
		this.schdTotAmcFeeAmt = schdTotAmcFeeAmt;
	}

	public Integer getUnpaidAmcFeeAmt() {
		return unpaidAmcFeeAmt;
	}

	public void setUnpaidAmcFeeAmt(Integer unpaidAmcFeeAmt) {
		this.unpaidAmcFeeAmt = unpaidAmcFeeAmt;
	}

	public Integer getPaidAmcFeeAmt() {
		return paidAmcFeeAmt;
	}

	public void setPaidAmcFeeAmt(Integer paidAmcFeeAmt) {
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
}
