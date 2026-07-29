package cn.sunline.cls.own.service.api.tnt.proto.stmt;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.cls.param.enums.StmtStatus;
import cn.sunline.rpc.common.txn.process.RespInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 账单查询响应体stmtList
 * @author gaomeiling
 *
 */
@ApiModel(value="账期集合")
public class StmtList extends RespInfo {
	private static final long serialVersionUID = 1L;
	/**
	 * 借款账户
	 */
	@ApiModelProperty(value="借款账户")
	@JsonProperty
	private String loanAcctNo;
	/**
	 * 账期
	 */
	@ApiModelProperty(value="账期")
	@JsonProperty
	private String stmtNo;
	/**
	 * 账单日
	 */
	@ApiModelProperty(value="账单日")
	@JsonProperty
	private Date stmtDate;
	/**
	 * 到期还款日
	 */
	@ApiModelProperty(value="到期还款日")
	@JsonProperty
	private Date pmtDueDate;
	/**
	 * 账单状态
	 */
	@ApiModelProperty(value="账单状态 U|未出账单 N|已出账单 D|逾期账单")
	@JsonProperty
	private StmtStatus stmtStatus;
	/**
	 * 还款状态
	 */
	@ApiModelProperty(value="还款状态")
	@JsonProperty
	private String repayStatus;
	/**
	 * 逾期天数
	 */
	@ApiModelProperty(value="逾期天数")
	@JsonProperty
	private Integer overdueDays;
	/**
	 * 是否还款中
	 */
	@ApiModelProperty(value="是否还款中")
	@JsonProperty
	private Boolean thirdPaying;
	/**
	 * 账单应还总金额
	 */
	@ApiModelProperty(value="账单应还总金额")
	@JsonProperty
	private BigDecimal stmtSchdAmt;
	/**
	 * 账单已还总金额
	 */
	@ApiModelProperty(value="账单已还总金额")
	@JsonProperty
	private BigDecimal stmtPaidAmt;
	/**
	 * 账单待还总金额
	 */
	@ApiModelProperty(value="账单待还总金额")
	@JsonProperty
	private BigDecimal stmtLeftAmt;
	/**
	 * 账单应还本金
	 */
	@ApiModelProperty(value="账单应还本金")
	@JsonProperty
	private BigDecimal stmtSchdPrin;
	/**
	 * 账单已还本金
	 */
	@ApiModelProperty(value="账单已还本金")
	@JsonProperty
	private BigDecimal stmtPaidPrin;
	/**
	 * 账单未还本金
	 */
	@ApiModelProperty(value="账单未还本金")
	@JsonProperty
	private BigDecimal stmtLeftPrin;
	/**
	 * 账单应还利息
	 */
	@ApiModelProperty(value="账单应还利息")
	@JsonProperty
	private BigDecimal stmtSchdInt;
	/**
	 * 账单已还利息
	 */
	@ApiModelProperty(value="账单已还利息")
	@JsonProperty
	private BigDecimal stmtPaidInt;
	
	/**
	 * 账单未还利息
	 */
	@ApiModelProperty(value="账单未还利息")
	@JsonProperty
	private BigDecimal stmtLeftInt;
	
	/**
	 * 账单应还担保费
	 */
	@ApiModelProperty(value="账单应还担保费")
	@JsonProperty
	private BigDecimal stmtSchdGuaranteeFee;
	
	/**
	 * 账单已还担保费
	 */
	@ApiModelProperty(value="账单已还担保费")
	@JsonProperty
	private BigDecimal stmtPaidGuaranteeFee;
	
	/**
	 * 账单未还担保费
	 */
	@ApiModelProperty(value="账单未还担保费")
	@JsonProperty
	private BigDecimal stmtLeftGuaranteeFee;
	
	/**
	 * 账单应还提前结清手续费
	 */
	@ApiModelProperty(value="账单应还提前结清手续费")
	@JsonProperty
	private BigDecimal stmtSchdPreFee;
	
	/**
	 * 账单已还提前结清手续费
	 */
	@ApiModelProperty(value="账单已还提前结清手续费")
	@JsonProperty
	private BigDecimal stmtPaidPreFee;
	
	/**
	 * 账单未还提前结清手续费
	 */
	@ApiModelProperty(value="账单未还提前结清手续费")
	@JsonProperty
	private BigDecimal stmtLeftPreFee;
	
	/**
	 * 账单应还罚息
	 */
	@ApiModelProperty(value="账单应还罚息")
	@JsonProperty
	private BigDecimal stmtSchdPen;
	/**
	 * 账单已还罚息
	 */
	@ApiModelProperty(value="账单已还罚息")
	@JsonProperty
	private BigDecimal stmtPaidPen;
	/**
	 * 账单未还罚息
	 */
	@ApiModelProperty(value="账单未还罚息")
	@JsonProperty
	private BigDecimal stmtLeftPen;
	/**
	 * 账单应还滞纳金
	 */
	@ApiModelProperty(value="账单应还滞纳金")
	@JsonProperty
	private BigDecimal stmtSchdLateFee;
	/**
	 * 账单已还滞纳金
	 */
	@ApiModelProperty(value="账单已还滞纳金")
	@JsonProperty
	private BigDecimal stmtPaidLateFee;
	/**
	 * 账单未还滞纳金
	 */
	@ApiModelProperty(value="账单未还滞纳金")
	@JsonProperty
	private BigDecimal stmtLeftLateFee;
	/**
	 * 账单应还复利
	 */
	@ApiModelProperty(value="账单应还复利")
	@JsonProperty
	private BigDecimal stmtSchdComp;
	/**
	 * 账单已还复利
	 */
	@ApiModelProperty(value="账单已还复利")
	@JsonProperty
	private BigDecimal stmtPaidComp;
	/**
	 * 账单未还复利
	 */
	@ApiModelProperty(value="账单未还复利")
	@JsonProperty
	private BigDecimal stmtLeftComp;
	/**
	 * 账单退款
	 */
	@ApiModelProperty(value="账单退款")
	@JsonProperty
	private BigDecimal stmtReturn;
	/**
	 * 账单优惠券减免金额
	 */
	@ApiModelProperty(value="账单优惠券减免金额")
	@JsonProperty
	private BigDecimal stmtCoup;
	/**
	 * 账单优惠券应返现金额
	 */
	@ApiModelProperty(value="账单优惠券应返现金额")
	@JsonProperty
	private BigDecimal stmtRebate;
	/**
	 * 账单优惠券已返现金额
	 */
	@ApiModelProperty(value="账单优惠券已返现金额")
	@JsonProperty
	private BigDecimal stmtRebated;
	/**
	 * 账单优惠券待返现金额
	 */
	@ApiModelProperty(value="账单优惠券待返现金额")
	@JsonProperty
	private BigDecimal stmtLeftRebate;
	/**
	 * 上一个账单状态
	 */
	@ApiModelProperty(value="上一个账单状态 U|未出账单 N|已出账单 D|逾期账单")
	@JsonProperty
	private StmtStatus lastStmtStatus;
	/**
	 * 分期列表
	 */
	@ApiModelProperty(value="分期列表")
	@JsonProperty
	private List<TermList> termList;


	public String getStmtNo() {
		return stmtNo;
	}
	public void setStmtNo(String stmtNo) {
		this.stmtNo = stmtNo;
	}
	public Date getStmtDate() {
		return stmtDate;
	}
	public void setStmtDate(Date stmtDate) {
		this.stmtDate = stmtDate;
	}
	public Date getPmtDueDate() {
		return pmtDueDate;
	}
	public void setPmtDueDate(Date pmtDueDate) {
		this.pmtDueDate = pmtDueDate;
	}
	public StmtStatus getStmtStatus() {
		return stmtStatus;
	}
	public void setStmtStatus(StmtStatus stmtStatus) {
		this.stmtStatus = stmtStatus;
	}
	public String getRepayStatus() {
		return repayStatus;
	}
	public void setRepayStatus(String repayStatus) {
		this.repayStatus = repayStatus;
	}
	public BigDecimal getStmtSchdAmt() {
		return stmtSchdAmt;
	}
	public void setStmtSchdAmt(BigDecimal stmtSchdAmt) {
		this.stmtSchdAmt = stmtSchdAmt;
	}
	public BigDecimal getStmtPaidAmt() {
		return stmtPaidAmt;
	}
	public void setStmtPaidAmt(BigDecimal stmtPaidAmt) {
		this.stmtPaidAmt = stmtPaidAmt;
	}
	public BigDecimal getStmtLeftAmt() {
		return stmtLeftAmt;
	}
	public void setStmtLeftAmt(BigDecimal stmtLeftAmt) {
		this.stmtLeftAmt = stmtLeftAmt;
	}
	public BigDecimal getStmtSchdPrin() {
		return stmtSchdPrin;
	}
	public void setStmtSchdPrin(BigDecimal stmtSchdPrin) {
		this.stmtSchdPrin = stmtSchdPrin;
	}
	public BigDecimal getStmtPaidPrin() {
		return stmtPaidPrin;
	}
	public void setStmtPaidPrin(BigDecimal stmtPaidPrin) {
		this.stmtPaidPrin = stmtPaidPrin;
	}
	public BigDecimal getStmtLeftPrin() {
		return stmtLeftPrin;
	}
	public void setStmtLeftPrin(BigDecimal stmtLeftPrin) {
		this.stmtLeftPrin = stmtLeftPrin;
	}
	public BigDecimal getStmtSchdInt() {
		return stmtSchdInt;
	}
	public void setStmtSchdInt(BigDecimal stmtSchdInt) {
		this.stmtSchdInt = stmtSchdInt;
	}
	public BigDecimal getStmtPaidInt() {
		return stmtPaidInt;
	}
	public void setStmtPaidInt(BigDecimal stmtPaidInt) {
		this.stmtPaidInt = stmtPaidInt;
	}
	public BigDecimal getStmtLeftInt() {
		return stmtLeftInt;
	}
	public void setStmtLeftInt(BigDecimal stmtLeftInt) {
		this.stmtLeftInt = stmtLeftInt;
	}
	public BigDecimal getStmtSchdPen() {
		return stmtSchdPen;
	}
	public void setStmtSchdPen(BigDecimal stmtSchdPen) {
		this.stmtSchdPen = stmtSchdPen;
	}
	public BigDecimal getStmtPaidPen() {
		return stmtPaidPen;
	}
	public void setStmtPaidPen(BigDecimal stmtPaidPen) {
		this.stmtPaidPen = stmtPaidPen;
	}
	public BigDecimal getStmtLeftPen() {
		return stmtLeftPen;
	}
	public void setStmtLeftPen(BigDecimal stmtLeftPen) {
		this.stmtLeftPen = stmtLeftPen;
	}
	public BigDecimal getStmtSchdLateFee() {
		return stmtSchdLateFee;
	}
	public void setStmtSchdLateFee(BigDecimal stmtSchdLateFee) {
		this.stmtSchdLateFee = stmtSchdLateFee;
	}
	public BigDecimal getStmtPaidLateFee() {
		return stmtPaidLateFee;
	}
	public void setStmtPaidLateFee(BigDecimal stmtPaidLateFee) {
		this.stmtPaidLateFee = stmtPaidLateFee;
	}
	public BigDecimal getStmtLeftLateFee() {
		return stmtLeftLateFee;
	}
	public void setStmtLeftLateFee(BigDecimal stmtLeftLateFee) {
		this.stmtLeftLateFee = stmtLeftLateFee;
	}
	public BigDecimal getStmtReturn() {
		return stmtReturn;
	}
	public void setStmtReturn(BigDecimal stmtReturn) {
		this.stmtReturn = stmtReturn;
	}
	public StmtStatus getLastStmtStatus() {
		return lastStmtStatus;
	}
	public void setLastStmtStatus(StmtStatus lastStmtStatus) {
		this.lastStmtStatus = lastStmtStatus;
	}
	public List<TermList> getTermList() {
		return termList;
	}
	public void setTermList(List<TermList> termList) {
		this.termList = termList;
	}
	public BigDecimal getStmtSchdGuaranteeFee() {
		return stmtSchdGuaranteeFee;
	}
	public void setStmtSchdGuaranteeFee(BigDecimal stmtSchdGuaranteeFee) {
		this.stmtSchdGuaranteeFee = stmtSchdGuaranteeFee;
	}
	public BigDecimal getStmtPaidGuaranteeFee() {
		return stmtPaidGuaranteeFee;
	}
	public void setStmtPaidGuaranteeFee(BigDecimal stmtPaidGuaranteeFee) {
		this.stmtPaidGuaranteeFee = stmtPaidGuaranteeFee;
	}
	public BigDecimal getStmtLeftGuaranteeFee() {
		return stmtLeftGuaranteeFee;
	}
	public void setStmtLeftGuaranteeFee(BigDecimal stmtLeftGuaranteeFee) {
		this.stmtLeftGuaranteeFee = stmtLeftGuaranteeFee;
	}
	public BigDecimal getStmtSchdPreFee() {
		return stmtSchdPreFee;
	}
	public void setStmtSchdPreFee(BigDecimal stmtSchdPreFee) {
		this.stmtSchdPreFee = stmtSchdPreFee;
	}
	public BigDecimal getStmtPaidPreFee() {
		return stmtPaidPreFee;
	}
	public void setStmtPaidPreFee(BigDecimal stmtPaidPreFee) {
		this.stmtPaidPreFee = stmtPaidPreFee;
	}
	public BigDecimal getStmtLeftPreFee() {
		return stmtLeftPreFee;
	}
	public void setStmtLeftPreFee(BigDecimal stmtLeftPreFee) {
		this.stmtLeftPreFee = stmtLeftPreFee;
	}

	public BigDecimal getStmtSchdComp() {
		return stmtSchdComp;
	}

	public void setStmtSchdComp(BigDecimal stmtSchdComp) {
		this.stmtSchdComp = stmtSchdComp;
	}

	public BigDecimal getStmtPaidComp() {
		return stmtPaidComp;
	}

	public void setStmtPaidComp(BigDecimal stmtPaidComp) {
		this.stmtPaidComp = stmtPaidComp;
	}

	public BigDecimal getStmtLeftComp() {
		return stmtLeftComp;
	}

	public void setStmtLeftComp(BigDecimal stmtLeftComp) {
		this.stmtLeftComp = stmtLeftComp;
	}

	public BigDecimal getStmtCoup() {
		return stmtCoup;
	}

	public void setStmtCoup(BigDecimal stmtCoup) {
		this.stmtCoup = stmtCoup;
	}

	public BigDecimal getStmtRebate() {
		return stmtRebate;
	}

	public void setStmtRebate(BigDecimal stmtRebate) {
		this.stmtRebate = stmtRebate;
	}

	public BigDecimal getStmtRebated() {
		return stmtRebated;
	}

	public void setStmtRebated(BigDecimal stmtRebated) {
		this.stmtRebated = stmtRebated;
	}

	public BigDecimal getStmtLeftRebate() {
		return stmtLeftRebate;
	}

	public void setStmtLeftRebate(BigDecimal stmtLeftRebate) {
		this.stmtLeftRebate = stmtLeftRebate;
	}

	public Integer getOverdueDays() {
		return overdueDays;
	}

	public void setOverdueDays(Integer overdueDays) {
		this.overdueDays = overdueDays;
	}

	public String getLoanAcctNo() {
		return loanAcctNo;
	}

	public void setLoanAcctNo(String loanAcctNo) {
		this.loanAcctNo = loanAcctNo;
	}

	public Boolean getThirdPaying() {
		return thirdPaying;
	}

	public void setThirdPaying(Boolean thirdPaying) {
		this.thirdPaying = thirdPaying;
	}
}
