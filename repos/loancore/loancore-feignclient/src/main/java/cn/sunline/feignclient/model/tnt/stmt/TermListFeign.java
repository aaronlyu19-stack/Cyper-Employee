package cn.sunline.feignclient.model.tnt.stmt;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.rpc.common.txn.process.RespInfo;
import io.swagger.annotations.ApiModelProperty;

import java.math.BigDecimal;
import java.util.Date;

public class TermListFeign extends RespInfo{

	private static final long serialVersionUID = 1L;
	/**
	 * 借据号
	 */
	@JsonProperty
	private String billNo;
	/**
	 * 分期号
	 */
	@JsonProperty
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
	private Integer termSchdAmt;
	/**
	 * 分期已还总金额
	 */
	@ApiModelProperty(value="分期已还总金额")
	@JsonProperty
	private Integer termPaidAmt;
	/**
	 * 分期待还总金额
	 */
	@ApiModelProperty(value="分期待还总金额")
	@JsonProperty
	private Integer termLeftAmt;
	/**
	 * 分期应还本金
	 */
	@ApiModelProperty(value="分期应还本金")
	@JsonProperty
	private Integer termSchdPrin;
	/**
	 * 分期已还本金
	 */
	@ApiModelProperty(value="分期已还本金")
	@JsonProperty
	private Integer termPaidPrin;
	/**
	 * 分期未还本金
	 */
	@ApiModelProperty(value="分期未还本金")
	@JsonProperty
	private Integer termLeftPrin;
	/**
	 * 分期应还利息
	 */
	@ApiModelProperty(value="分期应还利息")
	@JsonProperty
	private Integer termSchdInt;
	/**
	 * 分期已还利息
	 */
	@ApiModelProperty(value="分期已还利息")
	@JsonProperty
	private Integer termPaidInt;

	/**
	 * 分期未还利息
	 */
	@ApiModelProperty(value="分期未还利息")
	@JsonProperty
	private Integer termLeftInt;

	/**
	 * 分期应还担保费
	 */
	@ApiModelProperty(value="分期应还担保费")
	@JsonProperty
	private Integer termSchdGuaranteeFee;

	/**
	 * 分期已还担保费
	 */
	@ApiModelProperty(value="分期已还担保费")
	@JsonProperty
	private Integer termPaidGuaranteeFee;

	/**
	 * 分期未还担保费
	 */
	@ApiModelProperty(value="分期未还担保费")
	@JsonProperty
	private Integer termLeftGuaranteeFee;

	/**
	 * 分期应还提前结清手续费
	 */
	@ApiModelProperty(value="分期应还提前结清手续费")
	@JsonProperty
	private Integer termSchdPreFee;

	/**
	 * 分期已还提前结清手续费
	 */
	@ApiModelProperty(value="分期已还提前结清手续费")
	@JsonProperty
	private Integer termPaidPreFee;

	/**
	 * 分期未还提前结清手续费
	 */
	@ApiModelProperty(value="分期未还提前结清手续费")
	@JsonProperty
	private Integer termLeftPreFee;

	/**
	 * 分期应还罚息
	 */
	@ApiModelProperty(value="分期应还罚息")
	@JsonProperty
	private Integer termSchdPen;
	/**
	 * 分期已还罚息
	 */
	@ApiModelProperty(value="分期已还罚息")
	@JsonProperty
	private Integer termPaidPen;
	/**
	 * 分期未还罚息
	 */
	@ApiModelProperty(value="分期未还罚息")
	@JsonProperty
	private Integer termLeftPen;
	/**
	 * 分期应还滞纳金
	 */
	@ApiModelProperty(value="分期应还滞纳金")
	@JsonProperty
	private Integer termSchdLateFee;
	/**
	 * 分期已还滞纳金
	 */
	@ApiModelProperty(value="分期已还滞纳金")
	@JsonProperty
	private Integer termPaidLateFee;
	/**
	 * 分期未还滞纳金
	 */
	@ApiModelProperty(value="分期未还滞纳金")
	@JsonProperty
	private Integer termLeftLateFee;
	/**
	 * 分期应还复利
	 */
	@ApiModelProperty(value="分期应还复利")
	@JsonProperty
	private Integer termSchdComp;
	/**
	 * 分期已还复利
	 */
	@ApiModelProperty(value="分期已还复利")
	@JsonProperty
	private Integer termPaidComp;
	/**
	 * 分期未还复利
	 */
	@ApiModelProperty(value="分期未还复利")
	@JsonProperty
	private Integer termLeftComp;
	/**
	 * 分期退货
	 */
	@ApiModelProperty(value="分期退货")
	@JsonProperty
	private Integer termReturn;
	/**
	 * 分期优惠券减免金额
	 */
	@ApiModelProperty(value="分期优惠券减免金额")
	@JsonProperty
	private Integer termCoup;
	/**
	 * 分期优惠券应返现金额
	 */
	@ApiModelProperty(value="分期优惠券应返现金额")
	@JsonProperty
	private Integer termRebate;
	/**
	 * 分期优惠券已返现金额
	 */
	@ApiModelProperty(value="分期优惠券已返现金额")
	@JsonProperty
	private Integer termRebated;
	/**
	 * 分期优惠券待返现金额
	 */
	@ApiModelProperty(value="分期优惠券待返现金额")
	@JsonProperty
	private Integer termLeftRebate;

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

	public String getBusinessType() {
		return businessType;
	}

	public void setBusinessType(String businessType) {
		this.businessType = businessType;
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

	public String getTermStatus() {
		return termStatus;
	}

	public void setTermStatus(String termStatus) {
		this.termStatus = termStatus;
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

	public Integer getTermSchdAmt() {
		return termSchdAmt;
	}

	public void setTermSchdAmt(Integer termSchdAmt) {
		this.termSchdAmt = termSchdAmt;
	}

	public Integer getTermPaidAmt() {
		return termPaidAmt;
	}

	public void setTermPaidAmt(Integer termPaidAmt) {
		this.termPaidAmt = termPaidAmt;
	}

	public Integer getTermLeftAmt() {
		return termLeftAmt;
	}

	public void setTermLeftAmt(Integer termLeftAmt) {
		this.termLeftAmt = termLeftAmt;
	}

	public Integer getTermSchdPrin() {
		return termSchdPrin;
	}

	public void setTermSchdPrin(Integer termSchdPrin) {
		this.termSchdPrin = termSchdPrin;
	}

	public Integer getTermPaidPrin() {
		return termPaidPrin;
	}

	public void setTermPaidPrin(Integer termPaidPrin) {
		this.termPaidPrin = termPaidPrin;
	}

	public Integer getTermLeftPrin() {
		return termLeftPrin;
	}

	public void setTermLeftPrin(Integer termLeftPrin) {
		this.termLeftPrin = termLeftPrin;
	}

	public Integer getTermSchdInt() {
		return termSchdInt;
	}

	public void setTermSchdInt(Integer termSchdInt) {
		this.termSchdInt = termSchdInt;
	}

	public Integer getTermPaidInt() {
		return termPaidInt;
	}

	public void setTermPaidInt(Integer termPaidInt) {
		this.termPaidInt = termPaidInt;
	}

	public Integer getTermLeftInt() {
		return termLeftInt;
	}

	public void setTermLeftInt(Integer termLeftInt) {
		this.termLeftInt = termLeftInt;
	}

	public Integer getTermSchdGuaranteeFee() {
		return termSchdGuaranteeFee;
	}

	public void setTermSchdGuaranteeFee(Integer termSchdGuaranteeFee) {
		this.termSchdGuaranteeFee = termSchdGuaranteeFee;
	}

	public Integer getTermPaidGuaranteeFee() {
		return termPaidGuaranteeFee;
	}

	public void setTermPaidGuaranteeFee(Integer termPaidGuaranteeFee) {
		this.termPaidGuaranteeFee = termPaidGuaranteeFee;
	}

	public Integer getTermLeftGuaranteeFee() {
		return termLeftGuaranteeFee;
	}

	public void setTermLeftGuaranteeFee(Integer termLeftGuaranteeFee) {
		this.termLeftGuaranteeFee = termLeftGuaranteeFee;
	}

	public Integer getTermSchdPreFee() {
		return termSchdPreFee;
	}

	public void setTermSchdPreFee(Integer termSchdPreFee) {
		this.termSchdPreFee = termSchdPreFee;
	}

	public Integer getTermPaidPreFee() {
		return termPaidPreFee;
	}

	public void setTermPaidPreFee(Integer termPaidPreFee) {
		this.termPaidPreFee = termPaidPreFee;
	}

	public Integer getTermLeftPreFee() {
		return termLeftPreFee;
	}

	public void setTermLeftPreFee(Integer termLeftPreFee) {
		this.termLeftPreFee = termLeftPreFee;
	}

	public Integer getTermSchdPen() {
		return termSchdPen;
	}

	public void setTermSchdPen(Integer termSchdPen) {
		this.termSchdPen = termSchdPen;
	}

	public Integer getTermPaidPen() {
		return termPaidPen;
	}

	public void setTermPaidPen(Integer termPaidPen) {
		this.termPaidPen = termPaidPen;
	}

	public Integer getTermLeftPen() {
		return termLeftPen;
	}

	public void setTermLeftPen(Integer termLeftPen) {
		this.termLeftPen = termLeftPen;
	}

	public Integer getTermSchdLateFee() {
		return termSchdLateFee;
	}

	public void setTermSchdLateFee(Integer termSchdLateFee) {
		this.termSchdLateFee = termSchdLateFee;
	}

	public Integer getTermPaidLateFee() {
		return termPaidLateFee;
	}

	public void setTermPaidLateFee(Integer termPaidLateFee) {
		this.termPaidLateFee = termPaidLateFee;
	}

	public Integer getTermLeftLateFee() {
		return termLeftLateFee;
	}

	public void setTermLeftLateFee(Integer termLeftLateFee) {
		this.termLeftLateFee = termLeftLateFee;
	}

	public Integer getTermSchdComp() {
		return termSchdComp;
	}

	public void setTermSchdComp(Integer termSchdComp) {
		this.termSchdComp = termSchdComp;
	}

	public Integer getTermPaidComp() {
		return termPaidComp;
	}

	public void setTermPaidComp(Integer termPaidComp) {
		this.termPaidComp = termPaidComp;
	}

	public Integer getTermLeftComp() {
		return termLeftComp;
	}

	public void setTermLeftComp(Integer termLeftComp) {
		this.termLeftComp = termLeftComp;
	}

	public Integer getTermReturn() {
		return termReturn;
	}

	public void setTermReturn(Integer termReturn) {
		this.termReturn = termReturn;
	}

	public Integer getTermCoup() {
		return termCoup;
	}

	public void setTermCoup(Integer termCoup) {
		this.termCoup = termCoup;
	}

	public Integer getTermRebate() {
		return termRebate;
	}

	public void setTermRebate(Integer termRebate) {
		this.termRebate = termRebate;
	}

	public Integer getTermRebated() {
		return termRebated;
	}

	public void setTermRebated(Integer termRebated) {
		this.termRebated = termRebated;
	}

	public Integer getTermLeftRebate() {
		return termLeftRebate;
	}

	public void setTermLeftRebate(Integer termLeftRebate) {
		this.termLeftRebate = termLeftRebate;
	}
}
