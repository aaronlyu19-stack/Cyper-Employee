package cn.sunline.cls.base.service.api.comm.loan.proto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.cls.base.service.api.comm.cust.proto.ShoppingList;
import cn.sunline.cls.param.enums.AcctingMode;
import cn.sunline.cls.param.enums.LoanStatus;
import cn.sunline.cls.param.enums.RatePeriod;
import cn.sunline.cls.param.enums.RepayMethod;


/**
 * 借据信息
 *  被引用列表:</br>
 *  {ContractInfo}</br>
 *  {TNTWithdrawResp}</br>
 *  
 * @author chenpengyu 13526652680
 * 2017年3月22日 下午2:20:25
 */
public class LoanItem implements Serializable {
	private static final long serialVersionUID = -8225576735173662825L;
	
	/**
	 * 借据编号
	 */
	@JsonProperty
	private String billNo;
	/**
	 * 合同编号
	 */
	@JsonProperty
	private String contrNo;
	/**
	 * 产品组代码
	 */
	@JsonProperty
	private String productGroupCd;
	/**
	 * 产品代码
	 */
	@JsonProperty
	private String productCd;
	/**
	 * 子产品代码
	 */
	@JsonProperty
	private String productSubCd;
	/**
	 * 贷款期数
	 */
	@JsonProperty
	private Integer loanTerm;
	/**
	 * 贷款本金
	 */
	@JsonProperty
	private BigDecimal loanPrin;
	/**
	 * 未到期本金
	 */
	@JsonProperty
	private BigDecimal xfrOutPrin;
	/**
	 * 还款方式
	 */
	@JsonProperty
	private RepayMethod repayMethod;
	/**
	 * 提款金额
	 */
	@JsonProperty
	private BigDecimal withdrawAmt;
	/**
	 * 提取日期
	 */
	@JsonProperty
	private Date withdrawDate;
	/**
	 * 放款日期
	 */
	@JsonProperty
	private BigDecimal lendingAmt;
	/**
	 * 当前期数
	 */
	@JsonProperty
	private Integer termNo;
	/**
	 * 当前余额
	 */
	@JsonProperty
	private BigDecimal currBal;
	/**
	 * 溢缴款余额
	 */
	@JsonProperty
	private BigDecimal depositBal;
	/**
	 * 下个结息日期
	 */
	@JsonProperty
	private Date nextCycleDate;
	/**
	 * 逾期日期
	 */
	@JsonProperty
	private Date overDueDate;
	/**
	 * 逾期期数
	 */
	@JsonProperty
	private Integer overDueTerm;
	/**
	 * 逾期本金
	 */
	@JsonProperty
	private BigDecimal overDuePrin;
	/**
	 * 逾期利息
	 */
	@JsonProperty
	private BigDecimal overDueInt;
	/**
	 * 逾期罚息
	 */
	@JsonProperty
	private BigDecimal overDuePen;
	/**
	 * 逾期罚金
	 */
	@JsonProperty
	private BigDecimal overDueMulctFee;
	/**
	 * 逾期滞纳金
	 */
	@JsonProperty
	private BigDecimal overDueLateFee;
	/**
	 * 逾期手续费
	 */
	@JsonProperty
	private BigDecimal overDueTxnFee;
	/**
	 * 逾期服务费
	 */
	@JsonProperty
	private BigDecimal overDueServFee;
	/**
	 * 逾期金额
	 */
	@JsonProperty
	private BigDecimal overDueAmt;
	/**
	 * 已还金额
	 */
	@JsonProperty
	private BigDecimal paidAmt;
	/**
	 * 未还金额
	 */
	// private BigDecimal unpaidAmt;
	/**
	 * 贷款状态
	 */
	@JsonProperty
	private LoanStatus loanStatus;
	/**
	 * 资金合作方代码
	 */
	@JsonProperty
	private String fundsPlanCd;
	/**
	 * 资金方编号
	 */
	@JsonProperty
	private String fundsCd;
	/**
	 * 资金方名称
	 */
	@JsonProperty
	private String fundsName;
	/**
	 * 资金方占比
	 */
	@JsonProperty
	private BigDecimal fundsProportion;
	/**
	 * 核算方式
	 */
	@JsonProperty
	private AcctingMode acctingMode;
	/**
	 * 到期日期
	 */
	@JsonProperty
	private Date expireDate;
	/**
	 * 结清日期
	 */
	@JsonProperty
	private Date paidOutDate;
	/**
	 * 退货金额
	 */
	@JsonProperty
	private BigDecimal returnAmt;
	/**
	 * 退货笔数
	 */
	@JsonProperty
	private Integer returnCnt;
	/**
	 * 合作商户号
	 */
	@JsonProperty
	private String merPartnerCd;

	/**
	 * 利率单位
	 */
	@JsonProperty
	private RatePeriod interestRatePeriod;
	/**
	 * 利率
	 */
	@JsonProperty
	private BigDecimal interestRate;
	
	/**
	 * 期供
	 */
	@JsonProperty
	private List<LoanTermItem> termList = new ArrayList<LoanTermItem>();
	/**
	 * 商品订单信息
	 */
	@JsonProperty
	private List<ShoppingList> shoppingList = new ArrayList<ShoppingList>();
	
	
	public Date getPaidOutDate() {
		return paidOutDate;
	}
	public void setPaidOutDate(Date paidOutDate) {
		this.paidOutDate = paidOutDate;
	}
	public String getBillNo() {
		return billNo;
	}
	public void setBillNo(String billNo) {
		this.billNo = billNo;
	}
	public String getContrNo() {
		return contrNo;
	}
	public void setContrNo(String contrNo) {
		this.contrNo = contrNo;
	}
	public String getProductGroupCd() {
		return productGroupCd;
	}
	public void setProductGroupCd(String productGroupCd) {
		this.productGroupCd = productGroupCd;
	}
	public String getProductCd() {
		return productCd;
	}
	public void setProductCd(String productCd) {
		this.productCd = productCd;
	}
	public String getProductSubCd() {
		return productSubCd;
	}
	public void setProductSubCd(String productSubCd) {
		this.productSubCd = productSubCd;
	}
	public Integer getLoanTerm() {
		return loanTerm;
	}
	public void setLoanTerm(Integer loanTerm) {
		this.loanTerm = loanTerm;
	}
	public BigDecimal getLoanPrin() {
		return loanPrin;
	}
	public void setLoanPrin(BigDecimal loanPrin) {
		this.loanPrin = loanPrin;
	}
	public RepayMethod getRepayMethod() {
		return repayMethod;
	}
	public void setRepayMethod(RepayMethod repayMethod) {
		this.repayMethod = repayMethod;
	}
	public BigDecimal getWithdrawAmt() {
		return withdrawAmt;
	}
	public void setWithdrawAmt(BigDecimal withdrawAmt) {
		this.withdrawAmt = withdrawAmt;
	}
	public Date getWithdrawDate() {
		return withdrawDate;
	}
	public void setWithdrawDate(Date withdrawDate) {
		this.withdrawDate = withdrawDate;
	}
	public Integer getTermNo() {
		return termNo;
	}
	public void setTermNo(Integer termNo) {
		this.termNo = termNo;
	}
	public BigDecimal getDueBal() {
		return currBal;
	}
	public void setDueBal(BigDecimal currBal) {
		this.currBal = currBal;
	}
	public BigDecimal getDepositBal() {
		return depositBal;
	}
	public void setDepositBal(BigDecimal depositBal) {
		this.depositBal = depositBal;
	}
	public Date getNextCycleDate() {
		return nextCycleDate;
	}
	public void setNextCycleDate(Date nextCycleDate) {
		this.nextCycleDate = nextCycleDate;
	}
	public Date getOverDueDate() {
		return overDueDate;
	}
	public void setOverDueDate(Date overDueDate) {
		this.overDueDate = overDueDate;
	}
	public Integer getOverDueTerm() {
		return overDueTerm;
	}
	public void setOverDueTerm(Integer overDueTerm) {
		this.overDueTerm = overDueTerm;
	}
	public BigDecimal getOverDueAmt() {
		return overDueAmt;
	}
	public void setOverDueAmt(BigDecimal overDueAmt) {
		this.overDueAmt = overDueAmt;
	}
	public BigDecimal getPaidAmt() {
		return paidAmt;
	}
	public void setPaidAmt(BigDecimal paidAmt) {
		this.paidAmt = paidAmt;
	}
	public LoanStatus getLoanStatus() {
		return loanStatus;
	}
	public void setLoanStatus(LoanStatus loanStatus) {
		this.loanStatus = loanStatus;
	}
	public String getFundsCd() {
		return fundsCd;
	}

	public void setFundsCd(String fundsCd) {
		this.fundsCd = fundsCd;
	}

	public String getFundsName() {
		return fundsName;
	}

	public void setFundsName(String fundsName) {
		this.fundsName = fundsName;
	}

	public BigDecimal getFundsProportion() {
		return fundsProportion;
	}

	public void setFundsProportion(BigDecimal fundsProportion) {
		this.fundsProportion = fundsProportion;
	}

	public AcctingMode getAcctingMode() {
		return acctingMode;
	}

	public void setAcctingMode(AcctingMode acctingMode) {
		this.acctingMode = acctingMode;
	}

	public Date getExpireDate() {
		return expireDate;
	}
	public void setExpireDate(Date expireDate) {
		this.expireDate = expireDate;
	}
	public BigDecimal getReturnAmt() {
		return returnAmt;
	}
	public void setReturnAmt(BigDecimal returnAmt) {
		this.returnAmt = returnAmt;
	}
	public Integer getReturnCnt() {
		return returnCnt;
	}
	public void setReturnCnt(Integer returnCnt) {
		this.returnCnt = returnCnt;
	}
	public List<LoanTermItem> getTermList() {
		return termList;
	}
	public void setTermList(List<LoanTermItem> termList) {
		this.termList = termList;
	}
	public List<ShoppingList> getShoppingList() {
		return shoppingList;
	}
	public void setShoppingList(List<ShoppingList> shoppingList) {
		this.shoppingList = shoppingList;
	}
	public String getMerPartnerCd() {
		return merPartnerCd;
	}
	public void setMerPartnerCd(String merPartnerCd) {
		this.merPartnerCd = merPartnerCd;
	}
	public String getFundsPlanCd() {
		return fundsPlanCd;
	}
	public void setFundsPlanCd(String fundsPlanCd) {
		this.fundsPlanCd = fundsPlanCd;
	}
	public BigDecimal getOverDuePrin() {
		return overDuePrin;
	}
	public void setOverDuePrin(BigDecimal overDuePrin) {
		this.overDuePrin = overDuePrin;
	}
	public BigDecimal getOverDueInt() {
		return overDueInt;
	}
	public void setOverDueInt(BigDecimal overDueInt) {
		this.overDueInt = overDueInt;
	}
	public BigDecimal getOverDuePen() {
		return overDuePen;
	}
	public void setOverDuePen(BigDecimal overDuePen) {
		this.overDuePen = overDuePen;
	}
	public BigDecimal getOverDueMulctFee() {
		return overDueMulctFee;
	}
	public void setOverDueMulctFee(BigDecimal overDueMulctFee) {
		this.overDueMulctFee = overDueMulctFee;
	}
	public BigDecimal getOverDueLateFee() {
		return overDueLateFee;
	}
	public void setOverDueLateFee(BigDecimal overDueLateFee) {
		this.overDueLateFee = overDueLateFee;
	}
	public BigDecimal getOverDueTxnFee() {
		return overDueTxnFee;
	}
	public void setOverDueTxnFee(BigDecimal overDueTxnFee) {
		this.overDueTxnFee = overDueTxnFee;
	}
	public BigDecimal getOverDueServFee() {
		return overDueServFee;
	}
	public void setOverDueServFee(BigDecimal overDueServFee) {
		this.overDueServFee = overDueServFee;
	}
	public BigDecimal getXfrOutPrin() {
		return xfrOutPrin;
	}
	public void setXfrOutPrin(BigDecimal xfrOutPrin) {
		this.xfrOutPrin = xfrOutPrin;
	}
	public BigDecimal getCurrBal() {
		return currBal;
	}
	public void setCurrBal(BigDecimal currBal) {
		this.currBal = currBal;
	}
	public RatePeriod getInterestRatePeriod() {
		return interestRatePeriod;
	}
	public void setInterestRatePeriod(RatePeriod interestRatePeriod) {
		this.interestRatePeriod = interestRatePeriod;
	}
	public BigDecimal getInterestRate() {
		return interestRate;
	}
	public void setInterestRate(BigDecimal interestRate) {
		this.interestRate = interestRate;
	}

	// public BigDecimal getUnpaidAmt() {
	// 	return unpaidAmt;
	// }
	//
	// public void setUnpaidAmt(BigDecimal unpaidAmt) {
	// 	this.unpaidAmt = unpaidAmt;
	// }

	public BigDecimal getLendingAmt() {
		return lendingAmt;
	}

	public void setLendingAmt(BigDecimal lendingAmt) {
		this.lendingAmt = lendingAmt;
	}
}
