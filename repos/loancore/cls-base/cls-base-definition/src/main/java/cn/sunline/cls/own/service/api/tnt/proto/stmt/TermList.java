package cn.sunline.cls.own.service.api.tnt.proto.stmt;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.rpc.common.txn.process.RespInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.math.BigDecimal;
import java.util.Date;

@ApiModel(value="分期列表")
public class TermList extends RespInfo{

	private static final long serialVersionUID = 1L;
	/**
	 * 借据号
	 */
	@JsonProperty
	@ApiModelProperty(value="借据号")
	private String billNo;
	/**
	 * 分期号
	 */
	@JsonProperty
	@ApiModelProperty(value="分期号")
	private String termId;
	/**
	 * 当前期数
	 */
	@JsonProperty
	@ApiModelProperty(value="当前期数")
	private Integer termNo;
	/**
	 * 总期数
	 */
	@JsonProperty
	@ApiModelProperty(value="总期数")
	private Integer loanTerm;
	/**
	 * 标签类型
	 */
	@JsonProperty
	@ApiModelProperty(value="标签类型")
	private String tagType;
	/**
	 * 优惠券类型
	 */
	@JsonProperty
	@ApiModelProperty(value="优惠券类型")
	private String coupType;
	/**
	 * 业务类型
	 */
	@JsonProperty
	@ApiModelProperty(value="业务类型")
	private String businessType;
	/**
	 * 产品代码
	 */
	@ApiModelProperty(value="产品代码")
	@JsonProperty
	private String productCd;
	/**
	 * 资方
	 */
	@ApiModelProperty(value="资方")
	@JsonProperty
	private String bank;
	/**
	 * 资金包
	 */
	@ApiModelProperty(value="资金包")
	@JsonProperty
	private String assetId;
	/**
	 * 分期状态
	 */
	@JsonProperty
	@ApiModelProperty(value="分期状态")
	private String termStatus;
	/**
	 * 逾期天数
	 */
	@JsonProperty
	@ApiModelProperty(value="逾期天数")
	private Integer overdueDays;
	/**
	 * 是否还款中
	 */
	@ApiModelProperty(value="是否还款中")
	@JsonProperty
	private Boolean thirdPaying;
	/**
	 * 结清时间
	 */
	@ApiModelProperty(value="结清时间")
	@JsonProperty
	private Date paidOutTime;
	/**
	 * 分期应还总金额
	 */
	@ApiModelProperty(value="分期应还总金额")
	@JsonProperty
	private BigDecimal termSchdAmt;
	/**
	 * 分期已还总金额
	 */
	@ApiModelProperty(value="分期已还总金额")
	@JsonProperty
	private BigDecimal termPaidAmt;
	/**
	 * 分期待还总金额
	 */
	@ApiModelProperty(value="分期待还总金额")
	@JsonProperty
	private BigDecimal termLeftAmt;
	/**
	 * 分期应还本金
	 */
	@ApiModelProperty(value="分期应还本金")
	@JsonProperty
	private BigDecimal termSchdPrin;
	/**
	 * 分期已还本金
	 */
	@ApiModelProperty(value="分期已还本金")
	@JsonProperty
	private BigDecimal termPaidPrin;
	/**
	 * 分期未还本金
	 */
	@ApiModelProperty(value="分期未还本金")
	@JsonProperty
	private BigDecimal termLeftPrin;
	/**
	 * 分期应还利息
	 */
	@ApiModelProperty(value="分期应还利息")
	@JsonProperty
	private BigDecimal termSchdInt;
	/**
	 * 分期已还利息
	 */
	@ApiModelProperty(value="分期已还利息")
	@JsonProperty
	private BigDecimal termPaidInt;

	/**
	 * 分期未还利息
	 */
	@ApiModelProperty(value="分期未还利息")
	@JsonProperty
	private BigDecimal termLeftInt;

	/**
	 * 分期应还担保费
	 */
	@ApiModelProperty(value="分期应还担保费")
	@JsonProperty
	private BigDecimal termSchdGuaranteeFee;

	/**
	 * 分期已还担保费
	 */
	@ApiModelProperty(value="分期已还担保费")
	@JsonProperty
	private BigDecimal termPaidGuaranteeFee;

	/**
	 * 分期未还担保费
	 */
	@ApiModelProperty(value="分期未还担保费")
	@JsonProperty
	private BigDecimal termLeftGuaranteeFee;

	/**
	 * 分期应还提前结清手续费
	 */
	@ApiModelProperty(value="分期应还提前结清手续费")
	@JsonProperty
	private BigDecimal termSchdPreFee;

	/**
	 * 分期已还提前结清手续费
	 */
	@ApiModelProperty(value="分期已还提前结清手续费")
	@JsonProperty
	private BigDecimal termPaidPreFee;

	/**
	 * 分期未还提前结清手续费
	 */
	@ApiModelProperty(value="分期未还提前结清手续费")
	@JsonProperty
	private BigDecimal termLeftPreFee;

	/**
	 * 分期应还罚息
	 */
	@ApiModelProperty(value="分期应还罚息")
	@JsonProperty
	private BigDecimal termSchdPen;
	/**
	 * 分期已还罚息
	 */
	@ApiModelProperty(value="分期已还罚息")
	@JsonProperty
	private BigDecimal termPaidPen;
	/**
	 * 分期未还罚息
	 */
	@ApiModelProperty(value="分期未还罚息")
	@JsonProperty
	private BigDecimal termLeftPen;
	/**
	 * 分期应还滞纳金
	 */
	@ApiModelProperty(value="分期应还滞纳金")
	@JsonProperty
	private BigDecimal termSchdLateFee;
	/**
	 * 分期已还滞纳金
	 */
	@ApiModelProperty(value="分期已还滞纳金")
	@JsonProperty
	private BigDecimal termPaidLateFee;
	/**
	 * 分期未还滞纳金
	 */
	@ApiModelProperty(value="分期未还滞纳金")
	@JsonProperty
	private BigDecimal termLeftLateFee;
	/**
	 * 分期应还复利
	 */
	@ApiModelProperty(value="分期应还复利")
	@JsonProperty
	private BigDecimal termSchdComp;
	/**
	 * 分期已还复利
	 */
	@ApiModelProperty(value="分期已还复利")
	@JsonProperty
	private BigDecimal termPaidComp;
	/**
	 * 分期未还复利
	 */
	@ApiModelProperty(value="分期未还复利")
	@JsonProperty
	private BigDecimal termLeftComp;
	/**
	 * 分期退货
	 */
	@ApiModelProperty(value="分期退货")
	@JsonProperty
	private BigDecimal termReturn;
	/**
	 * 分期优惠券减免金额
	 */
	@ApiModelProperty(value="分期优惠券减免金额")
	@JsonProperty
	private BigDecimal termCoup;
	/**
	 * 分期优惠券应返现金额
	 */
	@ApiModelProperty(value="分期优惠券应返现金额")
	@JsonProperty
	private BigDecimal termRebate;
	/**
	 * 分期优惠券已返现金额
	 */
	@ApiModelProperty(value="分期优惠券已返现金额")
	@JsonProperty
	private BigDecimal termRebated;
	/**
	 * 分期优惠券待返现金额
	 */
	@ApiModelProperty(value="分期优惠券待返现金额")
	@JsonProperty
	private BigDecimal termLeftRebate;


	public String getBillNo() {
		return billNo;
	}
	public void setBillNo(String billNo) {
		this.billNo = billNo;
	}
	public String getTermId() {
		return termId;
	}
	public void setTermId(String termId) {
		this.termId = termId;
	}

	public String getTagType() {
		return tagType;
	}

	public void setTagType(String tagType) {
		this.tagType = tagType;
	}

	public String getCoupType() {
		return coupType;
	}

	public void setCoupType(String coupType) {
		this.coupType = coupType;
	}

	public String getBusinessType() {
		return businessType;
	}

	public void setBusinessType(String businessType) {
		this.businessType = businessType;
	}

	public String getTermStatus() {
		return termStatus;
	}

	public void setTermStatus(String termStatus) {
		this.termStatus = termStatus;
	}

	public BigDecimal getTermSchdAmt() {
		return termSchdAmt;
	}

	public void setTermSchdAmt(BigDecimal termSchdAmt) {
		this.termSchdAmt = termSchdAmt;
	}

	public BigDecimal getTermPaidAmt() {
		return termPaidAmt;
	}

	public void setTermPaidAmt(BigDecimal termPaidAmt) {
		this.termPaidAmt = termPaidAmt;
	}

	public BigDecimal getTermLeftAmt() {
		return termLeftAmt;
	}

	public void setTermLeftAmt(BigDecimal termLeftAmt) {
		this.termLeftAmt = termLeftAmt;
	}

	public BigDecimal getTermSchdPrin() {
		return termSchdPrin;
	}

	public void setTermSchdPrin(BigDecimal termSchdPrin) {
		this.termSchdPrin = termSchdPrin;
	}

	public BigDecimal getTermPaidPrin() {
		return termPaidPrin;
	}

	public void setTermPaidPrin(BigDecimal termPaidPrin) {
		this.termPaidPrin = termPaidPrin;
	}

	public BigDecimal getTermLeftPrin() {
		return termLeftPrin;
	}

	public void setTermLeftPrin(BigDecimal termLeftPrin) {
		this.termLeftPrin = termLeftPrin;
	}

	public BigDecimal getTermSchdInt() {
		return termSchdInt;
	}

	public void setTermSchdInt(BigDecimal termSchdInt) {
		this.termSchdInt = termSchdInt;
	}

	public BigDecimal getTermPaidInt() {
		return termPaidInt;
	}

	public void setTermPaidInt(BigDecimal termPaidInt) {
		this.termPaidInt = termPaidInt;
	}

	public BigDecimal getTermLeftInt() {
		return termLeftInt;
	}

	public void setTermLeftInt(BigDecimal termLeftInt) {
		this.termLeftInt = termLeftInt;
	}

	public BigDecimal getTermSchdGuaranteeFee() {
		return termSchdGuaranteeFee;
	}

	public void setTermSchdGuaranteeFee(BigDecimal termSchdGuaranteeFee) {
		this.termSchdGuaranteeFee = termSchdGuaranteeFee;
	}

	public BigDecimal getTermPaidGuaranteeFee() {
		return termPaidGuaranteeFee;
	}

	public void setTermPaidGuaranteeFee(BigDecimal termPaidGuaranteeFee) {
		this.termPaidGuaranteeFee = termPaidGuaranteeFee;
	}

	public BigDecimal getTermLeftGuaranteeFee() {
		return termLeftGuaranteeFee;
	}

	public void setTermLeftGuaranteeFee(BigDecimal termLeftGuaranteeFee) {
		this.termLeftGuaranteeFee = termLeftGuaranteeFee;
	}

	public BigDecimal getTermSchdPreFee() {
		return termSchdPreFee;
	}

	public void setTermSchdPreFee(BigDecimal termSchdPreFee) {
		this.termSchdPreFee = termSchdPreFee;
	}

	public BigDecimal getTermPaidPreFee() {
		return termPaidPreFee;
	}

	public void setTermPaidPreFee(BigDecimal termPaidPreFee) {
		this.termPaidPreFee = termPaidPreFee;
	}

	public BigDecimal getTermLeftPreFee() {
		return termLeftPreFee;
	}

	public void setTermLeftPreFee(BigDecimal termLeftPreFee) {
		this.termLeftPreFee = termLeftPreFee;
	}

	public BigDecimal getTermSchdPen() {
		return termSchdPen;
	}

	public void setTermSchdPen(BigDecimal termSchdPen) {
		this.termSchdPen = termSchdPen;
	}

	public BigDecimal getTermPaidPen() {
		return termPaidPen;
	}

	public void setTermPaidPen(BigDecimal termPaidPen) {
		this.termPaidPen = termPaidPen;
	}

	public BigDecimal getTermLeftPen() {
		return termLeftPen;
	}

	public void setTermLeftPen(BigDecimal termLeftPen) {
		this.termLeftPen = termLeftPen;
	}

	public BigDecimal getTermSchdLateFee() {
		return termSchdLateFee;
	}

	public void setTermSchdLateFee(BigDecimal termSchdLateFee) {
		this.termSchdLateFee = termSchdLateFee;
	}

	public BigDecimal getTermPaidLateFee() {
		return termPaidLateFee;
	}

	public void setTermPaidLateFee(BigDecimal termPaidLateFee) {
		this.termPaidLateFee = termPaidLateFee;
	}

	public BigDecimal getTermLeftLateFee() {
		return termLeftLateFee;
	}

	public void setTermLeftLateFee(BigDecimal termLeftLateFee) {
		this.termLeftLateFee = termLeftLateFee;
	}

	public BigDecimal getTermSchdComp() {
		return termSchdComp;
	}

	public void setTermSchdComp(BigDecimal termSchdComp) {
		this.termSchdComp = termSchdComp;
	}

	public BigDecimal getTermPaidComp() {
		return termPaidComp;
	}

	public void setTermPaidComp(BigDecimal termPaidComp) {
		this.termPaidComp = termPaidComp;
	}

	public BigDecimal getTermLeftComp() {
		return termLeftComp;
	}

	public void setTermLeftComp(BigDecimal termLeftComp) {
		this.termLeftComp = termLeftComp;
	}

	public BigDecimal getTermReturn() {
		return termReturn;
	}

	public void setTermReturn(BigDecimal termReturn) {
		this.termReturn = termReturn;
	}

	public BigDecimal getTermCoup() {
		return termCoup;
	}

	public void setTermCoup(BigDecimal termCoup) {
		this.termCoup = termCoup;
	}

	public BigDecimal getTermRebate() {
		return termRebate;
	}

	public void setTermRebate(BigDecimal termRebate) {
		this.termRebate = termRebate;
	}

	public BigDecimal getTermRebated() {
		return termRebated;
	}

	public void setTermRebated(BigDecimal termRebated) {
		this.termRebated = termRebated;
	}

	public BigDecimal getTermLeftRebate() {
		return termLeftRebate;
	}

	public void setTermLeftRebate(BigDecimal termLeftRebate) {
		this.termLeftRebate = termLeftRebate;
	}

	public Integer getTermNo() {
		return termNo;
	}

	public void setTermNo(Integer termNo) {
		this.termNo = termNo;
	}

	public Integer getLoanTerm() {
		return loanTerm;
	}

	public void setLoanTerm(Integer loanTerm) {
		this.loanTerm = loanTerm;
	}

	public Integer getOverdueDays() {
		return overdueDays;
	}

	public void setOverdueDays(Integer overdueDays) {
		this.overdueDays = overdueDays;
	}

	public Boolean getThirdPaying() {
		return thirdPaying;
	}

	public void setThirdPaying(Boolean thirdPaying) {
		this.thirdPaying = thirdPaying;
	}

	public Date getPaidOutTime() {
		return paidOutTime;
	}

	public void setPaidOutTime(Date paidOutTime) {
		this.paidOutTime = paidOutTime;
	}

	public String getProductCd() {
		return productCd;
	}

	public void setProductCd(String productCd) {
		this.productCd = productCd;
	}

	public String getBank() {
		return bank;
	}

	public void setBank(String bank) {
		this.bank = bank;
	}

	public String getAssetId() {
		return assetId;
	}

	public void setAssetId(String assetId) {
		this.assetId = assetId;
	}
}
