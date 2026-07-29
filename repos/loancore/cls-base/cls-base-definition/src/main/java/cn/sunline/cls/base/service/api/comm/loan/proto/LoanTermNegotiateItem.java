package cn.sunline.cls.base.service.api.comm.loan.proto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import java.util.Date;


/**
 * 协商还款期供信息
 * 被引用服务列表:</br>
 * {LoanInfo} 订单详情</br>
 * 
 */
@ApiModel(value="协商还款期供信息")
public class LoanTermNegotiateItem implements Serializable {

	private static final long serialVersionUID = -8271485101926461851L;
	/**
	 * 当前期数
	 */
	@JsonProperty
	@ApiModelProperty(value="当前期数")
	private Integer termNo;
	/**
	 * 期供状态
	 */
	@JsonProperty
	@ApiModelProperty(value="期供状态 U|未到期 O|已逾期 C|已代偿 S|已还款 X|未到期还款 A|退货结清")
	private String termStatus;
	/**
	 * 到期还款日
	 */
	@JsonProperty
	@ApiModelProperty(value="到期还款日")
	private Date pmtDueDate;
	/**
	 * 应还总金额
	 */
	@JsonProperty
	@ApiModelProperty(value="应还总金额")
	private Integer schdTotalAmt;
	/**
	 * 已还金额
	 */
	@JsonProperty
	@ApiModelProperty(value="已还金额")
	private Integer paidAmt;
	/**
	 * 未还金额
	 */
	@JsonProperty
	@ApiModelProperty(value="未还金额")
	private Integer unPaidAmt;
	/**
	 * 结清时间
	 */
	@JsonProperty
	@ApiModelProperty(value="结清时间")
	private Date paidOutTime;
	/**
	 * 支付标识
	 */
	@JsonProperty
	@ApiModelProperty(value="支付标识")
	private String payFlag;

	public Integer getTermNo() {
		return termNo;
	}

	public void setTermNo(Integer termNo) {
		this.termNo = termNo;
	}

	public String getTermStatus() {
		return termStatus;
	}

	public void setTermStatus(String termStatus) {
		this.termStatus = termStatus;
	}

	public Date getPmtDueDate() {
		return pmtDueDate;
	}

	public void setPmtDueDate(Date pmtDueDate) {
		this.pmtDueDate = pmtDueDate;
	}

	public Integer getSchdTotalAmt() {
		return schdTotalAmt;
	}

	public void setSchdTotalAmt(Integer schdTotalAmt) {
		this.schdTotalAmt = schdTotalAmt;
	}

	public Integer getPaidAmt() {
		return paidAmt;
	}

	public void setPaidAmt(Integer paidAmt) {
		this.paidAmt = paidAmt;
	}

	public Integer getUnPaidAmt() {
		return unPaidAmt;
	}

	public void setUnPaidAmt(Integer unPaidAmt) {
		this.unPaidAmt = unPaidAmt;
	}

	public Date getPaidOutTime() {
		return paidOutTime;
	}

	public void setPaidOutTime(Date paidOutTime) {
		this.paidOutTime = paidOutTime;
	}

	public String getPayFlag() {
		return payFlag;
	}

	public void setPayFlag(String payFlag) {
		this.payFlag = payFlag;
	}
}
