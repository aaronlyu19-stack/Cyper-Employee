package cn.sunline.feignclient.model.yer;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Digits;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import io.swagger.annotations.ApiModelProperty;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.yer.dictionary.api.pp.FieldMapping;

/**
 * 资方还款计划回灌数据
 * </p>
 * 
 * @author yuyang
 */
public class ScheduleReqFeign implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 借据期供编号
	 */
	@NotBlank(message = "借据期供编号[termId]不能为空")
	@JsonProperty
	private String termId;

	/**
	 * 当前期数
	 */
	@NotNull(message = "当前期数[termNo]不能为空")
	@JsonProperty
	private Integer termNo;

	/**
	 * 还款日期
	 */
	@NotNull(message = "还款日期[pmtDueDate]不能为空")
	@JsonProperty
	private Date pmtDueDate;

	/**
	 * 原始应还本金
	 */
	@NotNull(message = "原始应还本金[origSchdPrin]不能为空")
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer origSchdPrin;

	/**
	 * 原始应还利息
	 */
	@NotNull(message = "原始应还利息[origSchdInt]不能为空")
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer origSchdInt;

	/**
	 * 原始应还担保费
	 */
	@NotNull(message = "原始应还担保费[origSchdGuarFee]不能为空")
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer origSchdGuarFee;

	/**
	 * 原始应还资产管理费
	 */
	@ApiModelProperty("原始应还资产管理费")
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer origSchdAmcFee;

	/**
	 * 原始应还金额
	 */
	@NotNull(message = "原始应还金额[origSchdAmt]不能为空")
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer origSchdAmt;

	/**
	 * 应还本金
	 */
	@NotNull(message = "应还本金[schdPrin]不能为空")
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer schdPrin;

	/**
	 * 应还利息
	 */
	@NotNull(message = "应还利息[schdInt]不能为空")
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer schdInt;

	/**
	 * 应还担保费
	 */
	@NotNull(message = "应还担保费[schdGuaranteeFee]不能为空")
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer schdGuaranteeFee;

	/**
	 * 应还资产管理费
	 */
	@ApiModelProperty("应还资产管理费")
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer schdAmcFee;

	/**
	 * 应还总金额
	 */
	@NotNull(message = "应还总金额[schdAmt]不能为空")
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer schdAmt;

	/**
	 * 减免本金
	 */
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer wavPrin;

	/**
	 * 减免利息
	 */
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer wavInt;

	/**
	 * 减免担保费
	 */
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer wavGuaranteeFee;

	/**
	 * 减免金额
	 */
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer wavAmt;

	/**
	 * 优惠本金
	 */
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer coupPrin;

	/**
	 * 优惠利息
	 */
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer coupInt;

	/**
	 * 优惠担保费
	 */
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer coupGuarFee;

	/**
	 * 优惠资产管理费
	 */
	@ApiModelProperty("优惠资产管理费")
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer coupAmcFee;

	/**
	 * 优惠金额
	 */
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer coupAmt;

	/**
	 * 调整本金
	 */
	@FieldMapping(name="调增为负,调减为正")
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer adjPrin;

	/**
	 * 调整利息
	 */
	@FieldMapping(name="调增为负,调减为正")
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer adjInt;

	/**
	 * 调整担保费
	 */
	@FieldMapping(name="调增为负,调减为正")
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer adjGuarFee;

	/**
	 * 调整资产管理费
	 */
	@ApiModelProperty("调整资产管理费")
	@FieldMapping(name="调增为负,调减为正")
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer adjAmcFee;

	/**
	 * 调整金额
	 */
	@FieldMapping(name="调增为负,调减为正")
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer adjAmt;

	/**
	 * 调整罚息
	 */
	@FieldMapping(name="调增为负,调减为正")
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer adjPen;

	/**
	 * 调整复利
	 */
	@FieldMapping(name="调增为负,调减为正")
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer adjComp;

	/**
	 * 调整违约金
	 */
	@FieldMapping(name="调增为负,调减为正")
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer adjLateFee;

	/**
	 * 已还本金
	 */
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer paidPrin;

	/**
	 * 已还利息
	 */
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer paidInt;

	/**
	 * 已还罚息
	 */
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer paidPen;

	/**
	 * 已还复利
	 */
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer paidComp;

	/**
	 * 已还担保费
	 */
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer paidGuaranteeFee;

	/**
	 * 已还资产管理费
	 */
	@ApiModelProperty("已还资产管理费")
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer paidAmcFee;

	/**
	 * 已还滞纳金
	 */
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer paidLateFee;

	/**
	 * 应还本金
	 */
	@NotNull(message = "应还本金[schdTotalPrin]不能为空")
	@DecimalMin(value = "0", inclusive = false, message = "应还本金[schdTotalPrin]必须大于0")
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer schdTotalPrin;

	/**
	 * 应还利息
	 */
	@NotNull(message = "应还利息[schdTotalInt]不能为空")
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer schdTotalInt;

	/**
	 * 应还担保费
	 */
	@NotNull(message = "应还担保费[schdTotalGuarFee]不能为空")
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer schdTotalGuarFee;

	/**
	 * 应还罚息
	 */
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer schdTotalPen;

	/**
	 * 应还复利
	 */
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer schdTotalComp;

	/**
	 * 应还违约金
	 */
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer schdTotalLateFee;

	/**
	 * 应还提前结清手续费
	 */
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer schdTotalPreFee;

	/**
	 * 应还资产管理费
	 */
	@ApiModelProperty("应还资产管理费")
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer schdTotalAmcFee;

	/**
	 * 未还本金
	 */
	@NotNull(message = "未还本金[unpaidPrin]不能为空")
	@DecimalMin(value = "0", inclusive = false, message = "未还本金[unpaidPrin]必须大于0")
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer unpaidPrin;

	/**
	 * 未还利息
	 */
	@NotNull(message = "未还利息[unpaidInt]不能为空")
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer unpaidInt;

	/**
	 * 未还担保费
	 */
	@NotNull(message = "未还担保费[unpaidGuarFee]不能为空")
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer unpaidGuarFee;

	/**
	 * 未还罚息
	 */
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer unpaidPen;

	/**
	 * 未还复利
	 */
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer unpaidComp;

	/**
	 * 未还违约金
	 */
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer unpaidLateFee;

	/**
	 * 未还提前结清手续费
	 */
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer unpaidPreFee;

	/**
	 * 未还资产管理费
	 */
	@ApiModelProperty("未还资产管理费")
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer unpaidAmcFee;

	/**
	 * 返现本金
	 */
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer rebatePrin;
	/**
	 * 返现利息
	 */
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer rebateInt;
	/**
	 * 返现担保费
	 */
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer rebateGuaranteeFee;
	/**
	 * 返现提前结清手续费
	 */
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer rebatePreFee;
	/**
	 * 返现资产管理费
	 */
	@ApiModelProperty("返现资产管理费")
	@JsonProperty
	private Integer rebateAmcFee;
	/**
	 * 原始应还担保费-切点以内
	 */
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer origSchdGuarFeeIn;
	/**
	 * 原始应还担保费-切点以外
	 */
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer origSchdGuarFeeOut;
	/**
	 * 应还担保费-切点以内
	 */
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer schdGuaranteeFeeIn;
	/**
	 * 应还担保费-切点以外
	 */
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer schdGuaranteeFeeOut;
	/**
	 * 应还担保费-切点以内
	 */
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer schdTotalGuarFeeIn;
	/**
	 * 应还担保费-切点以外
	 */
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer schdTotalGuarFeeOut;
	/**
	 * 优惠担保费-切点以内
	 */
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer coupGuarFeeIn;
	/**
	 * 优惠担保费-切点以外
	 */
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer coupGuarFeeOut;
	/**
	 * 调整担保费-切点以内
	 */
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer adjGuarFeeIn;
	/**
	 * 调整担保费-切点以外
	 */
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer adjGuarFeeOut;
	/**
	 * 已还担保费-切点以内
	 */
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer paidGuaranteeFeeIn;
	/**
	 * 已还担保费-切点以外
	 */
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer paidGuaranteeFeeOut;
	/**
	 * 未还担保费-切点以内
	 */
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer unpaidGuarFeeIn;
	/**
	 * 未还担保费-切点以外
	 */
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private Integer unpaidGuarFeeOut;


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

	public Date getPmtDueDate() {
		return pmtDueDate;
	}

	public void setPmtDueDate(Date pmtDueDate) {
		this.pmtDueDate = pmtDueDate;
	}

	public Integer getOrigSchdPrin() {
		return origSchdPrin;
	}

	public void setOrigSchdPrin(Integer origSchdPrin) {
		this.origSchdPrin = origSchdPrin;
	}

	public Integer getOrigSchdInt() {
		return origSchdInt;
	}

	public void setOrigSchdInt(Integer origSchdInt) {
		this.origSchdInt = origSchdInt;
	}

	public Integer getOrigSchdGuarFee() {
		return origSchdGuarFee;
	}

	public void setOrigSchdGuarFee(Integer origSchdGuarFee) {
		this.origSchdGuarFee = origSchdGuarFee;
	}

	public Integer getOrigSchdAmt() {
		return origSchdAmt;
	}

	public void setOrigSchdAmt(Integer origSchdAmt) {
		this.origSchdAmt = origSchdAmt;
	}

	public Integer getSchdPrin() {
		return schdPrin;
	}

	public void setSchdPrin(Integer schdPrin) {
		this.schdPrin = schdPrin;
	}

	public Integer getSchdInt() {
		return schdInt;
	}

	public void setSchdInt(Integer schdInt) {
		this.schdInt = schdInt;
	}

	public Integer getSchdGuaranteeFee() {
		return schdGuaranteeFee;
	}

	public void setSchdGuaranteeFee(Integer schdGuaranteeFee) {
		this.schdGuaranteeFee = schdGuaranteeFee;
	}

	public Integer getSchdAmt() {
		return schdAmt;
	}

	public void setSchdAmt(Integer schdAmt) {
		this.schdAmt = schdAmt;
	}

	public Integer getWavPrin() {
		return wavPrin;
	}

	public void setWavPrin(Integer wavPrin) {
		this.wavPrin = wavPrin;
	}

	public Integer getWavInt() {
		return wavInt;
	}

	public void setWavInt(Integer wavInt) {
		this.wavInt = wavInt;
	}

	public Integer getWavGuaranteeFee() {
		return wavGuaranteeFee;
	}

	public void setWavGuaranteeFee(Integer wavGuaranteeFee) {
		this.wavGuaranteeFee = wavGuaranteeFee;
	}

	public Integer getWavAmt() {
		return wavAmt;
	}

	public void setWavAmt(Integer wavAmt) {
		this.wavAmt = wavAmt;
	}

	public Integer getCoupPrin() {
		return coupPrin;
	}

	public void setCoupPrin(Integer coupPrin) {
		this.coupPrin = coupPrin;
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

	public Integer getCoupAmt() {
		return coupAmt;
	}

	public void setCoupAmt(Integer coupAmt) {
		this.coupAmt = coupAmt;
	}

	public Integer getAdjPrin() {
		return adjPrin;
	}

	public void setAdjPrin(Integer adjPrin) {
		this.adjPrin = adjPrin;
	}

	public Integer getAdjInt() {
		return adjInt;
	}

	public void setAdjInt(Integer adjInt) {
		this.adjInt = adjInt;
	}

	public Integer getAdjGuarFee() {
		return adjGuarFee;
	}

	public void setAdjGuarFee(Integer adjGuarFee) {
		this.adjGuarFee = adjGuarFee;
	}

	public Integer getAdjAmt() {
		return adjAmt;
	}

	public void setAdjAmt(Integer adjAmt) {
		this.adjAmt = adjAmt;
	}

	public Integer getAdjPen() {
		return adjPen;
	}

	public void setAdjPen(Integer adjPen) {
		this.adjPen = adjPen;
	}

	public Integer getAdjComp() {
		return adjComp;
	}

	public void setAdjComp(Integer adjComp) {
		this.adjComp = adjComp;
	}

	public Integer getAdjLateFee() {
		return adjLateFee;
	}

	public void setAdjLateFee(Integer adjLateFee) {
		this.adjLateFee = adjLateFee;
	}

	public Integer getPaidPrin() {
		return paidPrin;
	}

	public void setPaidPrin(Integer paidPrin) {
		this.paidPrin = paidPrin;
	}

	public Integer getPaidInt() {
		return paidInt;
	}

	public void setPaidInt(Integer paidInt) {
		this.paidInt = paidInt;
	}

	public Integer getPaidPen() {
		return paidPen;
	}

	public void setPaidPen(Integer paidPen) {
		this.paidPen = paidPen;
	}

	public Integer getPaidComp() {
		return paidComp;
	}

	public void setPaidComp(Integer paidComp) {
		this.paidComp = paidComp;
	}

	public Integer getPaidGuaranteeFee() {
		return paidGuaranteeFee;
	}

	public void setPaidGuaranteeFee(Integer paidGuaranteeFee) {
		this.paidGuaranteeFee = paidGuaranteeFee;
	}

	public Integer getPaidLateFee() {
		return paidLateFee;
	}

	public void setPaidLateFee(Integer paidLateFee) {
		this.paidLateFee = paidLateFee;
	}

	public Integer getSchdTotalPrin() {
		return schdTotalPrin;
	}

	public void setSchdTotalPrin(Integer schdTotalPrin) {
		this.schdTotalPrin = schdTotalPrin;
	}

	public Integer getSchdTotalInt() {
		return schdTotalInt;
	}

	public void setSchdTotalInt(Integer schdTotalInt) {
		this.schdTotalInt = schdTotalInt;
	}

	public Integer getSchdTotalGuarFee() {
		return schdTotalGuarFee;
	}

	public void setSchdTotalGuarFee(Integer schdTotalGuarFee) {
		this.schdTotalGuarFee = schdTotalGuarFee;
	}

	public Integer getSchdTotalPen() {
		return schdTotalPen;
	}

	public void setSchdTotalPen(Integer schdTotalPen) {
		this.schdTotalPen = schdTotalPen;
	}

	public Integer getSchdTotalComp() {
		return schdTotalComp;
	}

	public void setSchdTotalComp(Integer schdTotalComp) {
		this.schdTotalComp = schdTotalComp;
	}

	public Integer getSchdTotalLateFee() {
		return schdTotalLateFee;
	}

	public void setSchdTotalLateFee(Integer schdTotalLateFee) {
		this.schdTotalLateFee = schdTotalLateFee;
	}

	public Integer getSchdTotalPreFee() {
		return schdTotalPreFee;
	}

	public void setSchdTotalPreFee(Integer schdTotalPreFee) {
		this.schdTotalPreFee = schdTotalPreFee;
	}

	public Integer getUnpaidPrin() {
		return unpaidPrin;
	}

	public void setUnpaidPrin(Integer unpaidPrin) {
		this.unpaidPrin = unpaidPrin;
	}

	public Integer getUnpaidInt() {
		return unpaidInt;
	}

	public void setUnpaidInt(Integer unpaidInt) {
		this.unpaidInt = unpaidInt;
	}

	public Integer getUnpaidGuarFee() {
		return unpaidGuarFee;
	}

	public void setUnpaidGuarFee(Integer unpaidGuarFee) {
		this.unpaidGuarFee = unpaidGuarFee;
	}

	public Integer getUnpaidPen() {
		return unpaidPen;
	}

	public void setUnpaidPen(Integer unpaidPen) {
		this.unpaidPen = unpaidPen;
	}

	public Integer getUnpaidComp() {
		return unpaidComp;
	}

	public void setUnpaidComp(Integer unpaidComp) {
		this.unpaidComp = unpaidComp;
	}

	public Integer getUnpaidLateFee() {
		return unpaidLateFee;
	}

	public void setUnpaidLateFee(Integer unpaidLateFee) {
		this.unpaidLateFee = unpaidLateFee;
	}

	public Integer getUnpaidPreFee() {
		return unpaidPreFee;
	}

	public void setUnpaidPreFee(Integer unpaidPreFee) {
		this.unpaidPreFee = unpaidPreFee;
	}

	public Integer getRebatePrin() {
		return rebatePrin;
	}

	public void setRebatePrin(Integer rebatePrin) {
		this.rebatePrin = rebatePrin;
	}

	public Integer getRebateInt() {
		return rebateInt;
	}

	public void setRebateInt(Integer rebateInt) {
		this.rebateInt = rebateInt;
	}

	public Integer getRebateGuaranteeFee() {
		return rebateGuaranteeFee;
	}

	public void setRebateGuaranteeFee(Integer rebateGuaranteeFee) {
		this.rebateGuaranteeFee = rebateGuaranteeFee;
	}

	public Integer getRebatePreFee() {
		return rebatePreFee;
	}

	public void setRebatePreFee(Integer rebatePreFee) {
		this.rebatePreFee = rebatePreFee;
	}

	public Integer getOrigSchdGuarFeeIn() {
		return origSchdGuarFeeIn;
	}

	public void setOrigSchdGuarFeeIn(Integer origSchdGuarFeeIn) {
		this.origSchdGuarFeeIn = origSchdGuarFeeIn;
	}

	public Integer getOrigSchdGuarFeeOut() {
		return origSchdGuarFeeOut;
	}

	public void setOrigSchdGuarFeeOut(Integer origSchdGuarFeeOut) {
		this.origSchdGuarFeeOut = origSchdGuarFeeOut;
	}

	public Integer getSchdGuaranteeFeeIn() {
		return schdGuaranteeFeeIn;
	}

	public void setSchdGuaranteeFeeIn(Integer schdGuaranteeFeeIn) {
		this.schdGuaranteeFeeIn = schdGuaranteeFeeIn;
	}

	public Integer getSchdGuaranteeFeeOut() {
		return schdGuaranteeFeeOut;
	}

	public void setSchdGuaranteeFeeOut(Integer schdGuaranteeFeeOut) {
		this.schdGuaranteeFeeOut = schdGuaranteeFeeOut;
	}

	public Integer getSchdTotalGuarFeeIn() {
		return schdTotalGuarFeeIn;
	}

	public void setSchdTotalGuarFeeIn(Integer schdTotalGuarFeeIn) {
		this.schdTotalGuarFeeIn = schdTotalGuarFeeIn;
	}

	public Integer getSchdTotalGuarFeeOut() {
		return schdTotalGuarFeeOut;
	}

	public void setSchdTotalGuarFeeOut(Integer schdTotalGuarFeeOut) {
		this.schdTotalGuarFeeOut = schdTotalGuarFeeOut;
	}

	public Integer getCoupGuarFeeIn() {
		return coupGuarFeeIn;
	}

	public void setCoupGuarFeeIn(Integer coupGuarFeeIn) {
		this.coupGuarFeeIn = coupGuarFeeIn;
	}

	public Integer getCoupGuarFeeOut() {
		return coupGuarFeeOut;
	}

	public void setCoupGuarFeeOut(Integer coupGuarFeeOut) {
		this.coupGuarFeeOut = coupGuarFeeOut;
	}

	public Integer getAdjGuarFeeIn() {
		return adjGuarFeeIn;
	}

	public void setAdjGuarFeeIn(Integer adjGuarFeeIn) {
		this.adjGuarFeeIn = adjGuarFeeIn;
	}

	public Integer getAdjGuarFeeOut() {
		return adjGuarFeeOut;
	}

	public void setAdjGuarFeeOut(Integer adjGuarFeeOut) {
		this.adjGuarFeeOut = adjGuarFeeOut;
	}

	public Integer getPaidGuaranteeFeeIn() {
		return paidGuaranteeFeeIn;
	}

	public void setPaidGuaranteeFeeIn(Integer paidGuaranteeFeeIn) {
		this.paidGuaranteeFeeIn = paidGuaranteeFeeIn;
	}

	public Integer getPaidGuaranteeFeeOut() {
		return paidGuaranteeFeeOut;
	}

	public void setPaidGuaranteeFeeOut(Integer paidGuaranteeFeeOut) {
		this.paidGuaranteeFeeOut = paidGuaranteeFeeOut;
	}

	public Integer getUnpaidGuarFeeIn() {
		return unpaidGuarFeeIn;
	}

	public void setUnpaidGuarFeeIn(Integer unpaidGuarFeeIn) {
		this.unpaidGuarFeeIn = unpaidGuarFeeIn;
	}

	public Integer getUnpaidGuarFeeOut() {
		return unpaidGuarFeeOut;
	}

	public void setUnpaidGuarFeeOut(Integer unpaidGuarFeeOut) {
		this.unpaidGuarFeeOut = unpaidGuarFeeOut;
	}

	public Integer getOrigSchdAmcFee() {
		return origSchdAmcFee;
	}

	public void setOrigSchdAmcFee(Integer origSchdAmcFee) {
		this.origSchdAmcFee = origSchdAmcFee;
	}

	public Integer getSchdAmcFee() {
		return schdAmcFee;
	}

	public void setSchdAmcFee(Integer schdAmcFee) {
		this.schdAmcFee = schdAmcFee;
	}

	public Integer getCoupAmcFee() {
		return coupAmcFee;
	}

	public void setCoupAmcFee(Integer coupAmcFee) {
		this.coupAmcFee = coupAmcFee;
	}

	public Integer getAdjAmcFee() {
		return adjAmcFee;
	}

	public void setAdjAmcFee(Integer adjAmcFee) {
		this.adjAmcFee = adjAmcFee;
	}

	public Integer getPaidAmcFee() {
		return paidAmcFee;
	}

	public void setPaidAmcFee(Integer paidAmcFee) {
		this.paidAmcFee = paidAmcFee;
	}

	public Integer getSchdTotalAmcFee() {
		return schdTotalAmcFee;
	}

	public void setSchdTotalAmcFee(Integer schdTotalAmcFee) {
		this.schdTotalAmcFee = schdTotalAmcFee;
	}

	public Integer getUnpaidAmcFee() {
		return unpaidAmcFee;
	}

	public void setUnpaidAmcFee(Integer unpaidAmcFee) {
		this.unpaidAmcFee = unpaidAmcFee;
	}

	public Integer getRebateAmcFee() {
		return rebateAmcFee;
	}

	public void setRebateAmcFee(Integer rebateAmcFee) {
		this.rebateAmcFee = rebateAmcFee;
	}

	@Override
	public String toString() {
		return ToStringBuilder.reflectionToString(this, ToStringStyle.MULTI_LINE_STYLE);
	}

}
