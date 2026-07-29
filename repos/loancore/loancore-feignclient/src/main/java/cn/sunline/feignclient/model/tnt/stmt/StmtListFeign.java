package cn.sunline.feignclient.model.tnt.stmt;

import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.cls.param.enums.StmtStatus;
import cn.sunline.rpc.common.txn.process.RespInfo;
import io.swagger.annotations.ApiModelProperty;

/**
 * 账单查询响应体stmtList
 * @author gaomeiling
 *
 */
public class StmtListFeign extends RespInfo {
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
	@JsonProperty
	private String stmtNo;
	/**
	 * 账单日
	 */
	@JsonProperty
	private Date stmtDate;
	/**
	 * 到期还款日
	 */
	@JsonProperty
	private Date pmtDueDate;
	/**
	 * 账单状态
	 */
	@JsonProperty
	private StmtStatus stmtStatus;

	/**
	 * 还款状态
	 */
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
	@JsonProperty
	private Integer stmtSchdAmt;
	/**
	 * 账单已还总金额
	 */
	@JsonProperty
	private Integer stmtPaidAmt;
	/**
	 * 账单待还总金额
	 */
	@JsonProperty
	private Integer stmtLeftAmt;
	/**
	 * 账单应还本金
	 */
	@JsonProperty
	private Integer stmtSchdPrin;
	/**
	 * 账单已还本金
	 */
	@JsonProperty
	private Integer stmtPaidPrin;
	/**
	 * 账单未还本金
	 */
	@JsonProperty
	private Integer stmtLeftPrin;
	/**
	 * 账单应还利息
	 */
	@JsonProperty
	private Integer stmtSchdInt;
	/**
	 * 账单已还利息
	 */
	@JsonProperty
	private Integer stmtPaidInt;

	/**
	 * 账单未还利息
	 */
	@JsonProperty
	private Integer stmtLeftInt;

	/**
	 * 账单应还担保费
	 */
	@JsonProperty
	private Integer stmtSchdGuaranteeFee;

	/**
	 * 账单已还担保费
	 */
	@JsonProperty
	private Integer stmtPaidGuaranteeFee;

	/**
	 * 账单未还担保费
	 */
	@JsonProperty
	private Integer stmtLeftGuaranteeFee;

	/**
	 * 账单应还提前结清手续费
	 */
	@JsonProperty
	private Integer stmtSchdPreFee;

	/**
	 * 账单已还提前结清手续费
	 */
	@JsonProperty
	private Integer stmtPaidPreFee;

	/**
	 * 账单未还提前结清手续费
	 */
	@JsonProperty
	private Integer stmtLeftPreFee;

	/**
	 * 账单应还罚息
	 */
	@JsonProperty
	private Integer stmtSchdPen;
	/**
	 * 账单已还罚息
	 */
	@JsonProperty
	private Integer stmtPaidPen;
	/**
	 * 账单未还罚息
	 */
	@JsonProperty
	private Integer stmtLeftPen;
	/**
	 * 账单应还滞纳金
	 */
	@JsonProperty
	private Integer stmtSchdLateFee;
	/**
	 * 账单已还滞纳金
	 */
	@JsonProperty
	private Integer stmtPaidLateFee;
	/**
	 * 账单未还滞纳金
	 */
	@JsonProperty
	private Integer stmtLeftLateFee;
	/**
	 * 账单退款
	 */
	@JsonProperty
	private Integer stmtReturn;
	/**
	 * 上一个账单状态
	 */
	@JsonProperty
	private StmtStatus lastStmtStatus;
	/**
	 * 账单应还复利
	 */
	@JsonProperty
	private Integer stmtSchdComp;
	/**
	 * 账单已还复利
	 */
	@JsonProperty
	private Integer stmtPaidComp;
	/**
	 * 账单未还复利
	 */
	@JsonProperty
	private Integer stmtLeftComp;
	/**
	 * 账单优惠券减免金额
	 */
	@JsonProperty
	private Integer stmtCoup;
	/**
	 * 账单优惠券应返现金额
	 */
	@JsonProperty
	private Integer stmtRebate;
	/**
	 * 账单优惠券已返现金额
	 */
	@JsonProperty
	private Integer stmtRebated;
	/**
	 * 账单优惠券待返现金额
	 */
	@JsonProperty
	private Integer stmtLeftRebate;
	/**
	 * 分期列表
	 */
	@JsonProperty
	private List<TermListFeign> termList;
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
	public Integer getStmtSchdAmt() {
		return stmtSchdAmt;
	}
	public void setStmtSchdAmt(Integer stmtSchdAmt) {
		this.stmtSchdAmt = stmtSchdAmt;
	}
	public Integer getStmtPaidAmt() {
		return stmtPaidAmt;
	}
	public void setStmtPaidAmt(Integer stmtPaidAmt) {
		this.stmtPaidAmt = stmtPaidAmt;
	}
	public Integer getStmtLeftAmt() {
		return stmtLeftAmt;
	}
	public void setStmtLeftAmt(Integer stmtLeftAmt) {
		this.stmtLeftAmt = stmtLeftAmt;
	}
	public Integer getStmtSchdPrin() {
		return stmtSchdPrin;
	}
	public void setStmtSchdPrin(Integer stmtSchdPrin) {
		this.stmtSchdPrin = stmtSchdPrin;
	}
	public Integer getStmtPaidPrin() {
		return stmtPaidPrin;
	}
	public void setStmtPaidPrin(Integer stmtPaidPrin) {
		this.stmtPaidPrin = stmtPaidPrin;
	}
	public Integer getStmtLeftPrin() {
		return stmtLeftPrin;
	}
	public void setStmtLeftPrin(Integer stmtLeftPrin) {
		this.stmtLeftPrin = stmtLeftPrin;
	}
	public Integer getStmtSchdInt() {
		return stmtSchdInt;
	}
	public void setStmtSchdInt(Integer stmtSchdInt) {
		this.stmtSchdInt = stmtSchdInt;
	}
	public Integer getStmtPaidInt() {
		return stmtPaidInt;
	}
	public void setStmtPaidInt(Integer stmtPaidInt) {
		this.stmtPaidInt = stmtPaidInt;
	}
	public Integer getStmtLeftInt() {
		return stmtLeftInt;
	}
	public void setStmtLeftInt(Integer stmtLeftInt) {
		this.stmtLeftInt = stmtLeftInt;
	}
	public Integer getStmtSchdPen() {
		return stmtSchdPen;
	}
	public void setStmtSchdPen(Integer stmtSchdPen) {
		this.stmtSchdPen = stmtSchdPen;
	}
	public Integer getStmtPaidPen() {
		return stmtPaidPen;
	}
	public void setStmtPaidPen(Integer stmtPaidPen) {
		this.stmtPaidPen = stmtPaidPen;
	}
	public Integer getStmtLeftPen() {
		return stmtLeftPen;
	}
	public void setStmtLeftPen(Integer stmtLeftPen) {
		this.stmtLeftPen = stmtLeftPen;
	}
	public Integer getStmtSchdLateFee() {
		return stmtSchdLateFee;
	}
	public void setStmtSchdLateFee(Integer stmtSchdLateFee) {
		this.stmtSchdLateFee = stmtSchdLateFee;
	}
	public Integer getStmtPaidLateFee() {
		return stmtPaidLateFee;
	}
	public void setStmtPaidLateFee(Integer stmtPaidLateFee) {
		this.stmtPaidLateFee = stmtPaidLateFee;
	}
	public Integer getStmtLeftLateFee() {
		return stmtLeftLateFee;
	}
	public void setStmtLeftLateFee(Integer stmtLeftLateFee) {
		this.stmtLeftLateFee = stmtLeftLateFee;
	}
	public Integer getStmtReturn() {
		return stmtReturn;
	}
	public void setStmtReturn(Integer stmtReturn) {
		this.stmtReturn = stmtReturn;
	}
	public StmtStatus getLastStmtStatus() {
		return lastStmtStatus;
	}
	public void setLastStmtStatus(StmtStatus lastStmtStatus) {
		this.lastStmtStatus = lastStmtStatus;
	}
	public List<TermListFeign> getTermList() {
		return termList;
	}
	public void setTermList(List<TermListFeign> termList) {
		this.termList = termList;
	}
	public Integer getStmtSchdGuaranteeFee() {
		return stmtSchdGuaranteeFee;
	}
	public void setStmtSchdGuaranteeFee(Integer stmtSchdGuaranteeFee) {
		this.stmtSchdGuaranteeFee = stmtSchdGuaranteeFee;
	}
	public Integer getStmtPaidGuaranteeFee() {
		return stmtPaidGuaranteeFee;
	}
	public void setStmtPaidGuaranteeFee(Integer stmtPaidGuaranteeFee) {
		this.stmtPaidGuaranteeFee = stmtPaidGuaranteeFee;
	}
	public Integer getStmtLeftGuaranteeFee() {
		return stmtLeftGuaranteeFee;
	}
	public void setStmtLeftGuaranteeFee(Integer stmtLeftGuaranteeFee) {
		this.stmtLeftGuaranteeFee = stmtLeftGuaranteeFee;
	}
	public Integer getStmtSchdPreFee() {
		return stmtSchdPreFee;
	}
	public void setStmtSchdPreFee(Integer stmtSchdPreFee) {
		this.stmtSchdPreFee = stmtSchdPreFee;
	}
	public Integer getStmtPaidPreFee() {
		return stmtPaidPreFee;
	}
	public void setStmtPaidPreFee(Integer stmtPaidPreFee) {
		this.stmtPaidPreFee = stmtPaidPreFee;
	}
	public Integer getStmtLeftPreFee() {
		return stmtLeftPreFee;
	}
	public void setStmtLeftPreFee(Integer stmtLeftPreFee) {
		this.stmtLeftPreFee = stmtLeftPreFee;
	}

	public Integer getStmtSchdComp() {
		return stmtSchdComp;
	}

	public void setStmtSchdComp(Integer stmtSchdComp) {
		this.stmtSchdComp = stmtSchdComp;
	}

	public Integer getStmtPaidComp() {
		return stmtPaidComp;
	}

	public void setStmtPaidComp(Integer stmtPaidComp) {
		this.stmtPaidComp = stmtPaidComp;
	}

	public Integer getStmtLeftComp() {
		return stmtLeftComp;
	}

	public void setStmtLeftComp(Integer stmtLeftComp) {
		this.stmtLeftComp = stmtLeftComp;
	}

	public Integer getStmtCoup() {
		return stmtCoup;
	}

	public void setStmtCoup(Integer stmtCoup) {
		this.stmtCoup = stmtCoup;
	}

	public Integer getStmtRebate() {
		return stmtRebate;
	}

	public void setStmtRebate(Integer stmtRebate) {
		this.stmtRebate = stmtRebate;
	}

	public Integer getStmtRebated() {
		return stmtRebated;
	}

	public void setStmtRebated(Integer stmtRebated) {
		this.stmtRebated = stmtRebated;
	}

	public Integer getStmtLeftRebate() {
		return stmtLeftRebate;
	}

	public void setStmtLeftRebate(Integer stmtLeftRebate) {
		this.stmtLeftRebate = stmtLeftRebate;
	}

	public String getLoanAcctNo() {
		return loanAcctNo;
	}

	public void setLoanAcctNo(String loanAcctNo) {
		this.loanAcctNo = loanAcctNo;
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
}
