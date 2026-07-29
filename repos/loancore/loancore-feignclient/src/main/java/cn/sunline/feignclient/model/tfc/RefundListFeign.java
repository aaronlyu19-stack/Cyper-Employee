package cn.sunline.feignclient.model.tfc;

import java.math.BigDecimal;
import java.util.Date;

import javax.validation.constraints.Digits;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.rpc.common.txn.process.ReqInfo;
import io.swagger.annotations.ApiModelProperty;

public class RefundListFeign extends ReqInfo {

private static final long serialVersionUID = 1L;
	
	/**
	 * 借据期供编号
	 */
	@NotBlank(message="借据期供号[termId]不能为空")
	@JsonProperty
	private String termId;
	
	/**
	 * 当前期数
	 */
	@NotNull(message="当前期数[termNo]不能为空")
	@JsonProperty
	private Integer termNo;
	
	/**
	 * 当期退货本金
	 */
	@Digits(integer=19, fraction=0)
	@JsonProperty
	private Integer refundPrin = 0;
	
	/**
	 * 当期退货利息
	 */
	@Digits(integer=19, fraction=0)
	@JsonProperty
	private Integer refundInt = 0;
	
	/**
	 * 当期退货担保费
	 */
	@Digits(integer=19, fraction=0)
	@JsonProperty
	private Integer refundGuarFee = 0;
	
	/**
	 * 应还本金调整金额		
	 */
	@Digits(integer=19, fraction=0)
	@JsonProperty
	private Integer schdAdjPrin = 0;
	
	/**
	 * 应还利息调整金额		
	 */
	@Digits(integer=19, fraction=0)
	@JsonProperty
	private Integer schdAdjInt = 0;
	
	/**
	 * 应还担保费调整金额		
	 */
	@Digits(integer=19, fraction=0)
	@JsonProperty
	private Integer schdAdjGuarFee = 0;
	
	/**
	 * 未还本金调整金额		
	 */
	@Digits(integer=19, fraction=0)
	@JsonProperty
	private Integer unpaidAdjPrin = 0;
	
	/**
	 * 未还利息调整金额
	 */
	@Digits(integer=19, fraction=0)
	@JsonProperty
	private Integer unpaidAdjInt = 0;
	
	/**
	 * 未还担保费调整金额
	 */
	@Digits(integer=19, fraction=0)
	@JsonProperty
	private Integer unpaidAdjGuarFee = 0;
	
	/**
	 * 溢缴款金额
	 */
	@Digits(integer=19, fraction=0)
	@JsonProperty
	private Integer depositBal = 0;
	
	/**
	 * 到期还款日
	 */
	@JsonProperty
	private Date pmtDueDate;

	/**
	 * 优惠本金调整金额
	 */
	@JsonProperty
	private Integer coupAdjPrin;

	/**
	 * 优惠利息调整金额
	 */
	@JsonProperty
	private Integer coupAdjInt;

	/**
	 * 优惠担保费调整金额
	 */
	@JsonProperty
	private Integer coupAdjGuarFee;

	/**
	 * 返现本金调整金额
	 */
	@JsonProperty
	private Integer rebateAdjPrin;

	/**
	 * 返现利息调整金额
	 */
	@JsonProperty
	private Integer rebateAdjInt;

	/**
	 * 返现担保费调整金额
	 */
	@JsonProperty
	private Integer rebateAdjGuarFee;

	public String getTermId() {
		return termId;
	}

	public void setTermId(String termId) {
		this.termId = termId;
	}

	public Integer getTermNo() {
		return termNo;
	}

	public void setTermNo(Integer termNo) {
		this.termNo = termNo;
	}

	public Integer getRefundPrin() {
		return refundPrin;
	}

	public void setRefundPrin(Integer refundPrin) {
		this.refundPrin = refundPrin;
	}

	public Integer getRefundInt() {
		return refundInt;
	}

	public void setRefundInt(Integer refundInt) {
		this.refundInt = refundInt;
	}

	public Integer getRefundGuarFee() {
		return refundGuarFee;
	}

	public void setRefundGuarFee(Integer refundGuarFee) {
		this.refundGuarFee = refundGuarFee;
	}

	public Integer getSchdAdjPrin() {
		return schdAdjPrin;
	}

	public void setSchdAdjPrin(Integer schdAdjPrin) {
		this.schdAdjPrin = schdAdjPrin;
	}

	public Integer getSchdAdjInt() {
		return schdAdjInt;
	}

	public void setSchdAdjInt(Integer schdAdjInt) {
		this.schdAdjInt = schdAdjInt;
	}

	public Integer getSchdAdjGuarFee() {
		return schdAdjGuarFee;
	}

	public void setSchdAdjGuarFee(Integer schdAdjGuarFee) {
		this.schdAdjGuarFee = schdAdjGuarFee;
	}

	public Integer getUnpaidAdjPrin() {
		return unpaidAdjPrin;
	}

	public void setUnpaidAdjPrin(Integer unpaidAdjPrin) {
		this.unpaidAdjPrin = unpaidAdjPrin;
	}

	public Integer getUnpaidAdjInt() {
		return unpaidAdjInt;
	}

	public void setUnpaidAdjInt(Integer unpaidAdjInt) {
		this.unpaidAdjInt = unpaidAdjInt;
	}

	public Integer getUnpaidAdjGuarFee() {
		return unpaidAdjGuarFee;
	}

	public void setUnpaidAdjGuarFee(Integer unpaidAdjGuarFee) {
		this.unpaidAdjGuarFee = unpaidAdjGuarFee;
	}

	public Integer getDepositBal() {
		return depositBal;
	}

	public void setDepositBal(Integer depositBal) {
		this.depositBal = depositBal;
	}

	public Date getPmtDueDate() {
		return pmtDueDate;
	}

	public void setPmtDueDate(Date pmtDueDate) {
		this.pmtDueDate = pmtDueDate;
	}

	public Integer getCoupAdjPrin() {
		return coupAdjPrin;
	}

	public void setCoupAdjPrin(Integer coupAdjPrin) {
		this.coupAdjPrin = coupAdjPrin;
	}

	public Integer getCoupAdjInt() {
		return coupAdjInt;
	}

	public void setCoupAdjInt(Integer coupAdjInt) {
		this.coupAdjInt = coupAdjInt;
	}

	public Integer getCoupAdjGuarFee() {
		return coupAdjGuarFee;
	}

	public void setCoupAdjGuarFee(Integer coupAdjGuarFee) {
		this.coupAdjGuarFee = coupAdjGuarFee;
	}

	public Integer getRebateAdjPrin() {
		return rebateAdjPrin;
	}

	public void setRebateAdjPrin(Integer rebateAdjPrin) {
		this.rebateAdjPrin = rebateAdjPrin;
	}

	public Integer getRebateAdjInt() {
		return rebateAdjInt;
	}

	public void setRebateAdjInt(Integer rebateAdjInt) {
		this.rebateAdjInt = rebateAdjInt;
	}

	public Integer getRebateAdjGuarFee() {
		return rebateAdjGuarFee;
	}

	public void setRebateAdjGuarFee(Integer rebateAdjGuarFee) {
		this.rebateAdjGuarFee = rebateAdjGuarFee;
	}

}
