package cn.sunline.cls.param.proto.tnt;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import cn.sunline.cls.param.enums.LoanStatus;
import cn.sunline.cls.param.enums.RatePeriod;
import cn.sunline.cls.param.enums.RepayMethod;

/**
 * 借据信息
 *  被引用列表:</br>
 *  {@link ContractInfo}</br>
 *  {@link TNTWithdrawResp}</br>
 *  
 * @author chenpengyu 13526652680
 * 2017年3月22日 下午2:20:25
 */
public class LoanItem implements Serializable {
	private static final long serialVersionUID = -8225576735173662825L;
	
	/**
	 * 借据编号
	 */
	private String billNo;
	/**
	 * 合同编号
	 */
	private String contrNo;
	/**
	 * 产品组代码
	 */
	private String productGroupCd;
	/**
	 * 产品代码
	 */
	private String productCd;
	/**
	 * 子产品代码
	 */
	private String productSubCd;
	/**
	 * 贷款期数
	 */
	private Integer loanTerm;
	/**
	 * 贷款本金
	 */
	private BigDecimal loanPrin;
	/**
	 * 未到期本金
	 */
	private BigDecimal xfrOutPrin;
	/**
	 * 还款方式
	 */
	private RepayMethod repayMethod;
	/**
	 * 提款金额
	 */
	private BigDecimal withdrawAmt;
	/**
	 * 提取日期
	 */
	private Date withdrawDate;
	/**
	 * 放款日期
	 */
	private BigDecimal lendingAmt;
	/**
	 * 当前期数
	 */
	private Integer termNo;
	/**
	 * 当前余额
	 */
	private BigDecimal currBal;
	/**
	 * 溢缴款余额
	 */
	private BigDecimal depositBal;
	/**
	 * 下个结息日期
	 */
	private Date nextCycleDate;
	/**
	 * 逾期日期
	 */
	private Date overDueDate;
	/**
	 * 逾期期数
	 */
	private Integer overDueTerm;
	/**
	 * 逾期本金
	 */
	private BigDecimal overDuePrin;
	/**
	 * 逾期利息
	 */
	private BigDecimal overDueInt;
	/**
	 * 逾期罚息
	 */
	private BigDecimal overDuePen;
	/**
	 * 逾期罚金
	 */
	private BigDecimal overDueMulctFee;
	/**
	 * 逾期滞纳金
	 */
	private BigDecimal overDueLateFee;
	/**
	 * 逾期手续费
	 */
	private BigDecimal overDueTxnFee;
	/**
	 * 逾期服务费
	 */
	private BigDecimal overDueServFee;
	/**
	 * 逾期金额
	 */
	private BigDecimal overDueAmt;
	/**
	 * 已还金额
	 */
	private BigDecimal paidAmt;
	/**
	 * 未还金额
	 */
	private BigDecimal unpaidAmt;
	/**
	 * 贷款状态
	 */
	private LoanStatus loanStatus;
	/**
	 * 到期日期
	 */
	private Date expireDate;
	/**
	 * 结清日期
	 */
	private Date paidOutDate;
	/**
	 * 退货金额
	 */
	private BigDecimal returnAmt;
	/**
	 * 退货笔数
	 */
	private Integer returnCnt;
	/**
	 * 合作商户号
	 */
	private String merPartnerCd;
	/**
	 * 资金合作方代码
	 */
	private String fundPartnerCd;
	
	/**
	 * 利率单位
	 */
	private RatePeriod interestRatePeriod;
	/**
	 * 利率
	 */
	private BigDecimal interestRate;
	
	/**
	 * 期供
	 */
	private List<LoanTermItem> termList = new ArrayList<LoanTermItem>();
	
	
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
	public String getMerPartnerCd() {
		return merPartnerCd;
	}
	public void setMerPartnerCd(String merPartnerCd) {
		this.merPartnerCd = merPartnerCd;
	}
	public String getFundPartnerCd() {
		return fundPartnerCd;
	}
	public void setFundPartnerCd(String fundPartnerCd) {
		this.fundPartnerCd = fundPartnerCd;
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

	public BigDecimal getUnpaidAmt() {
		return unpaidAmt;
	}

	public void setUnpaidAmt(BigDecimal unpaidAmt) {
		this.unpaidAmt = unpaidAmt;
	}

	public BigDecimal getLendingAmt() {
		return lendingAmt;
	}

	public void setLendingAmt(BigDecimal lendingAmt) {
		this.lendingAmt = lendingAmt;
	}
}