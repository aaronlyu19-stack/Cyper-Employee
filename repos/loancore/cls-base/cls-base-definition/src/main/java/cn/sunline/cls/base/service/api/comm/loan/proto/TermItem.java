package cn.sunline.cls.base.service.api.comm.loan.proto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.cls.param.enums.TermStatus;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;


/**
 * 期供明细查询ITEM
 * @author admin
 *
 */
@ApiModel(value="期供明细查询ITEM")
public class TermItem implements Serializable {
	private static final long serialVersionUID = -8225576735173662825L;
	
	/**
	 * uid
	 */
	@ApiModelProperty(value="uid")
	@JsonProperty
	private String uid;
	
	/**
	 * 期供id
	 */
	@ApiModelProperty(value="期供id")
	@JsonProperty
	private String termId;
	/**
	 * 当前期数
	 */
	@ApiModelProperty(value="当前期数")
	@JsonProperty
	private String termNo;
	/**
	 * 账期
	 */
	@ApiModelProperty(value="账期")
	@JsonProperty
	private String stmtNo;
	/**
	 * 到期还款日
	 */
	@ApiModelProperty(value="到期还款日")
	@JsonFormat(pattern="yyyy-MM-dd", timezone="GMT+8")
	@JsonProperty
	private Date pmtDueDate;
	/**
	/**
	 * 扣款类型
	 */
	@ApiModelProperty(value="扣款类型")
	@JsonProperty
	private String deductType;
	/**
	 * 应还金额
	 */
	@ApiModelProperty(value="String")
	@JsonProperty
	private BigDecimal schdAmt;
	/**
	 * 已还金额
	 */
	@ApiModelProperty(value="已还金额")
	@JsonProperty
	private BigDecimal paidAmt;
	/**
	 * 逾期金额
	 */
	@ApiModelProperty(value="逾期金额")
	@JsonProperty
	private BigDecimal overDueAmt;
	/**
	 * 减免金额
	 */
	@ApiModelProperty(value="减免金额")
	@JsonProperty
	private BigDecimal wavAmt;
	/**
	 * 优惠利息
	 */
	@ApiModelProperty(value="优惠利息")
	@JsonProperty
	private BigDecimal coupInt;
	/**
	 * 优惠担保费
	 */
	@ApiModelProperty(value="优惠担保费")
	@JsonProperty
	private BigDecimal coupGuarFee;
	/**
	 * 账龄
	 */
	@ApiModelProperty(value="账龄")
	@JsonProperty
	private String ageCd;
	/**
	 * 过程标类型
	 */
	@ApiModelProperty(value="过程标类型")
	@JsonProperty
	private String processTagType;
	/**
	 * 过程标打标时间
	 */
	@ApiModelProperty(value="过程标打标时间")
	@JsonProperty
	private Date processTagTime;
	/**
	 * 过程标出让机构
	 */
	@ApiModelProperty(value="过程标出让机构")
	@JsonProperty
	private String processSoldTo;
	
	/**
	 * 过程标内容
	 */
	@ApiModelProperty(value="过程标内容")
	@JsonProperty
	private String processTagContent;
	
	/**
	 * 处理标类型
	 */
	@ApiModelProperty(value="处理标类")
	@JsonProperty
	private String handleTagType;
	/**
	 * 处理标打标时间
	 */
	@ApiModelProperty(value="处理标打标时间")
	@JsonProperty
	private Date handleTagTime;
	/**
	 * 处理标出让机构
	 */
	@ApiModelProperty(value="处理标出让机构")
	@JsonProperty
	private String handleSoldTo;
	
	/**
	 * 处理标内容
	 */
	@ApiModelProperty(value="处理标内容")
	@JsonProperty
	private String handleTagContent;
	/**
	 * 结清日期
	 */
	@ApiModelProperty(value="结清日期")
    @JsonFormat(pattern="yyyy-MM-dd", timezone="GMT+8")
	@JsonProperty
	private Date paidOutDate;
	/**
	 * 期供状态
	 */
	@ApiModelProperty(value="期供状态 U|未到期 O|已逾期 C|已代偿 S|已还款 X|未到期还款 A|退货结清")
	@JsonProperty
	private TermStatus termStatus;
	
	/**
	 * 逾期状态
	 */
	@ApiModelProperty(value="逾期状态")
	@JsonProperty
	private String exceedStatus;
	
	
	/**
	 * 溢缴款
	 */
	@ApiModelProperty(value="溢缴款")
	@JsonProperty
	private BigDecimal returnDepositBal;
	
	/**
	 * 支付标识
	 */
	@ApiModelProperty(value="支付标识")
	@JsonProperty
	private String payFlag;
	
	
	/**
	 * 创建时间
	 */
	@ApiModelProperty(value="创建时间")
	@JsonProperty
	private Date createdAt;
	
	/**
	 * 更新时间
	 */
	@ApiModelProperty(value="更新时间")
	@JsonProperty
	private Date updatedAt;
	
	/**
	 * 余额成分
	 */
	@ApiModelProperty(value="余额成分")
	@JsonProperty
	private List<LoanBnpItem> bnpList = new ArrayList<LoanBnpItem>();

	public String getUid() {
		return uid;
	}

	public void setUid(String uid) {
		this.uid = uid;
	}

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

	public List<LoanBnpItem> getBnpList() {
		return bnpList;
	}

	public void setBnpList(List<LoanBnpItem> bnpList) {
		this.bnpList = bnpList;
	}
}
