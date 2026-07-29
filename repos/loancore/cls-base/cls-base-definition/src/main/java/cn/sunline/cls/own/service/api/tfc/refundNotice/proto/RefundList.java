package cn.sunline.cls.own.service.api.tfc.refundNotice.proto;

import java.math.BigDecimal;
import java.util.Date;

import javax.validation.constraints.Digits;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.rpc.common.txn.process.ReqInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

@ApiModel("退货通知请求对象")
public class RefundList extends ReqInfo {

private static final long serialVersionUID = 1L;
	
	/**
	 * 借据期供编号
	 */
	@ApiModelProperty("借据期供编号")	
	@NotBlank(message="借据期供号[termId]不能为空")
	@JsonProperty
	private String termId;
	
	/**
	 * 当前期数
	 */
	@ApiModelProperty("当前期数")	
	@NotNull(message="当前期数[termNo]不能为空")
	@JsonProperty
	private Integer termNo;
	
	/**
	 * 当期退货本金
	 */
	@ApiModelProperty("当期退货本金")	
	@Digits(integer=19, fraction=0)
	@JsonProperty
	private BigDecimal refundPrin = BigDecimal.ZERO;
	
	/**
	 * 当期退货利息
	 */
	@ApiModelProperty("当期退货利息")	
	@Digits(integer=19, fraction=0)
	@JsonProperty
	private BigDecimal refundInt = BigDecimal.ZERO;
	
	/**
	 * 当期退货担保费
	 */
	@ApiModelProperty("当期退货担保费")	
	@Digits(integer=19, fraction=0)
	@JsonProperty
	private BigDecimal refundGuarFee = BigDecimal.ZERO;
	
	/**
	 * 应还本金调整金额		
	 */
	@ApiModelProperty("应还本金调整金额")	
	@Digits(integer=19, fraction=0)
	@JsonProperty
	private BigDecimal schdAdjPrin = BigDecimal.ZERO;
	
	/**
	 * 应还利息调整金额		
	 */
	@ApiModelProperty("应还利息调整金额")	
	@Digits(integer=19, fraction=0)
	@JsonProperty
	private BigDecimal schdAdjInt = BigDecimal.ZERO;
	
	/**
	 * 应还担保费调整金额		
	 */
	@ApiModelProperty("应还担保费调整金额")	
	@Digits(integer=19, fraction=0)
	@JsonProperty
	private BigDecimal schdAdjGuarFee = BigDecimal.ZERO;
	
	/**
	 * 未还本金调整金额		
	 */
	@ApiModelProperty("未还本金调整金额")	
	@Digits(integer=19, fraction=0)
	@JsonProperty
	private BigDecimal unpaidAdjPrin = BigDecimal.ZERO;
	
	/**
	 * 未还利息调整金额
	 */
	@ApiModelProperty("未还利息调整金额")	
	@Digits(integer=19, fraction=0)
	@JsonProperty
	private BigDecimal unpaidAdjInt = BigDecimal.ZERO;
	
	/**
	 * 未还担保费调整金额
	 */
	@ApiModelProperty("未还担保费调整金额")	
	@Digits(integer=19, fraction=0)
	@JsonProperty
	private BigDecimal unpaidAdjGuarFee = BigDecimal.ZERO;
	
	/**
	 * 溢缴款金额
	 */
	@ApiModelProperty("溢缴款金额")	
	@Digits(integer=19, fraction=0)
	@JsonProperty
	private BigDecimal depositBal = BigDecimal.ZERO;
	
	/**
	 * 到期还款日
	 */
	@ApiModelProperty("到期还款日")	
	@JsonProperty
	private Date pmtDueDate;

	/**
	 * 优惠本金调整金额
	 */
	@ApiModelProperty("优惠本金调整金额")
	@Digits(integer=19, fraction=0)
	@JsonProperty
	private BigDecimal coupAdjPrin = BigDecimal.ZERO;

	/**
	 * 优惠利息调整金额
	 */
	@ApiModelProperty("优惠利息调整金额")
	@Digits(integer=19, fraction=0)
	@JsonProperty
	private BigDecimal coupAdjInt = BigDecimal.ZERO;

	/**
	 * 优惠担保费调整金额
	 */
	@ApiModelProperty("优惠担保费调整金额")
	@Digits(integer=19, fraction=0)
	@JsonProperty
	private BigDecimal coupAdjGuarFee = BigDecimal.ZERO;

	/**
	 * 返现本金调整金额
	 */
	@ApiModelProperty("返现本金调整金额")
	@JsonProperty
	private Integer rebateAdjPrin;

	/**
	 * 返现利息调整金额
	 */
	@ApiModelProperty("返现利息调整金额")
	@JsonProperty
	private Integer rebateAdjInt;

	/**
	 * 返现担保费调整金额
	 */
	@ApiModelProperty("返现担保费调整金额")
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

	public BigDecimal getRefundPrin() {
		return refundPrin;
	}

	public void setRefundPrin(BigDecimal refundPrin) {
		this.refundPrin = refundPrin;
	}

	public BigDecimal getRefundInt() {
		return refundInt;
	}

	public void setRefundInt(BigDecimal refundInt) {
		this.refundInt = refundInt;
	}

	public BigDecimal getRefundGuarFee() {
		return refundGuarFee;
	}

	public void setRefundGuarFee(BigDecimal refundGuarFee) {
		this.refundGuarFee = refundGuarFee;
	}

	public BigDecimal getSchdAdjPrin() {
		return schdAdjPrin;
	}

	public void setSchdAdjPrin(BigDecimal schdAdjPrin) {
		this.schdAdjPrin = schdAdjPrin;
	}

	public BigDecimal getSchdAdjInt() {
		return schdAdjInt;
	}

	public void setSchdAdjInt(BigDecimal schdAdjInt) {
		this.schdAdjInt = schdAdjInt;
	}

	public BigDecimal getSchdAdjGuarFee() {
		return schdAdjGuarFee;
	}

	public void setSchdAdjGuarFee(BigDecimal schdAdjGuarFee) {
		this.schdAdjGuarFee = schdAdjGuarFee;
	}

	public BigDecimal getUnpaidAdjPrin() {
		return unpaidAdjPrin;
	}

	public void setUnpaidAdjPrin(BigDecimal unpaidAdjPrin) {
		this.unpaidAdjPrin = unpaidAdjPrin;
	}

	public BigDecimal getUnpaidAdjInt() {
		return unpaidAdjInt;
	}

	public void setUnpaidAdjInt(BigDecimal unpaidAdjInt) {
		this.unpaidAdjInt = unpaidAdjInt;
	}

	public BigDecimal getUnpaidAdjGuarFee() {
		return unpaidAdjGuarFee;
	}

	public void setUnpaidAdjGuarFee(BigDecimal unpaidAdjGuarFee) {
		this.unpaidAdjGuarFee = unpaidAdjGuarFee;
	}

	public BigDecimal getDepositBal() {
		return depositBal;
	}

	public void setDepositBal(BigDecimal depositBal) {
		this.depositBal = depositBal;
	}

	public Date getPmtDueDate() {
		return pmtDueDate;
	}

	public void setPmtDueDate(Date pmtDueDate) {
		this.pmtDueDate = pmtDueDate;
	}

	public BigDecimal getCoupAdjPrin() {
		return coupAdjPrin;
	}

	public void setCoupAdjPrin(BigDecimal coupAdjPrin) {
		this.coupAdjPrin = coupAdjPrin;
	}

	public BigDecimal getCoupAdjInt() {
		return coupAdjInt;
	}

	public void setCoupAdjInt(BigDecimal coupAdjInt) {
		this.coupAdjInt = coupAdjInt;
	}

	public BigDecimal getCoupAdjGuarFee() {
		return coupAdjGuarFee;
	}

	public void setCoupAdjGuarFee(BigDecimal coupAdjGuarFee) {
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
