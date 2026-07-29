package cn.sunline.cls.own.batch.export.s1000.items;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import cn.sunline.common.struct.CChar;

/**
 * 催收卸数文件接口-借据
 *
 * @author yuyang
 */
public class LoanExpItem implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 借据编号
	 */
	@CChar(value = 32, order = 10)
	public String billNo;

	/**
	 * 客户编号
	 */
	@CChar(value = 32, order = 20)
	public String custId;

	/**
	 * 合同编号
	 */
	@CChar(value = 32, order = 30)
	public String contrNo;

	/**
	 * 产品组代码
	 */
	@CChar(value = 8, order = 40)
	public String productGroupCd;

	/**
	 * 产品代码
	 */
	@CChar(value = 8, order = 50)
	public String productCd;

	/**
	 * 子产品代码
	 */
	@CChar(value = 24, order = 60)
	public String productSubCd;

	/**
	 * 贷款期数
	 */
	@CChar(value = 32, order = 70)
	public Integer loanTerm;

	/**
	 * 贷款本金
	 */
	@CChar(value = 32, order = 80)
	public BigDecimal loanPrin;

	/**
	 * 还款方式
	 */
	@CChar(value = 16, order = 90)
	public String repayMethod;

	/**
	 * 当前期数
	 */
	@CChar(value = 8, order = 100)
	public Integer termNo;

	/**
	 * 还清期数
	 */
	@CChar(value = 8, order = 110)
	public Integer paidOutTermNo;

	/**
	 * 当前余额
	 */
	@CChar(value = 16, order = 120)
	public BigDecimal currBal;

	/**
	 * 逾期日期
	 */
	@CChar(value = 32, order = 130, datePattern = "yyyy-MM-dd")
	public Date overDueDate;

	/**
	 * 逾期天数
	 */
	@CChar(value = 8, order = 140)
	public Integer overDueDays;

	/**
	 * 逾期期数
	 */
	@CChar(value = 8, order = 150)
	public Integer overDueTerm;

	/**
	 * 逾期金额
	 */
	@CChar(value = 16, order = 160)
	public BigDecimal overDueAmt;

	/**
	 * 逾期本金
	 */
	@CChar(value = 16, order = 161)
	public BigDecimal overDuePrin;

	/**
	 * 逾期利息
	 */
	@CChar(value = 16, order = 162)
	public BigDecimal overDueInt;
	/**
	 * 逾期费用
	 */
	@CChar(value = 16, order = 163)
	public BigDecimal overDueFee;

	/**
	 * 逾期罚息
	 */
	@CChar(value = 16, order = 164)
	public BigDecimal overDuePen;
	/**
	 * 逾期复利（默认0）
	 */
	@CChar(value = 16, order = 165)
	public BigDecimal overDueComp;

	/**
	 * 逾期罚金
	 */
	@CChar(value = 16, order = 166)
	public BigDecimal overDueMulct;

	/**
	 * 逾期滞纳金
	 */
	@CChar(value = 16, order = 167)
	public BigDecimal overDueLate;

	/**
	 * 已还金额
	 */
	@CChar(value = 16, order = 170)
	public BigDecimal paidAmt;

	/**
	 * 贷款状态
	 */
	@CChar(value = 8, order = 180)
	public String loanStatus;

	/**
	 * 账龄
	 */
	@CChar(value = 8, order = 190)
	public String ageCd;

	/**
	 * 锁定码
	 */
	@CChar(value = 16, order = 200)
	public String blockCode;

	/**
	 * 生效日期
	 */
	@CChar(value = 32, order = 210, datePattern = "yyyy-MM-dd")
	public Date setupDate;

	/**
	 * 到期日期
	 */
	@CChar(value = 32, order = 220, datePattern = "yyyy-MM-dd")
	public Date expireDate;

	/**
	 * 上次还款日期
	 */
	@CChar(value = 32, order = 230, datePattern = "yyyy-MM-dd")
	public Date lastRepayDate;

	/**
	 * 结清日期
	 */
	@CChar(value = 32, order = 240, datePattern = "yyyy-MM-dd")
	public Date paidOutDate;

	/**
	 * 五级分类
	 */
	@CChar(value = 16, order = 250)
	public String fiveTier;

	/**
	 * 系统五级分类
	 */
	@CChar(value = 16, order = 260)
	public String fiveTierAuto;

	/**
	 * 人工五级分类
	 */
	@CChar(value = 16, order = 270)
	public String fiveTierManual;

	/**
	 * 所属机构
	 */
	@CChar(value = 32, order = 280)
	public String owningBranch;

	/**
	 * 所属机构名称
	 */
	@CChar(value = 32, order = 290)
	public String owningBranchName;

	/**
	 * 所属机构路径
	 */
	@CChar(value = 32, order = 300)
	public String owningBranchPath;

	/**
	 * 入催原因
	 */
	@CChar(value = 16, order = 310)
	public String collectReason;

	/**
	 * 入催日期
	 */
	@CChar(value = 32, order = 320, datePattern = "yyyy-MM-dd")
	public Date collectBegDate;

	/**
	 * 出催日期
	 */
	@CChar(value = 32, order = 330, datePattern = "yyyy-MM-dd")
	public Date collectEndDate;

	/**
	 * 入催次数
	 */
	@CChar(value = 8, order = 340)
	public Integer collectCnt;

	public String getBillNo() {
		return billNo;
	}

	public void setBillNo(String billNo) {
		this.billNo = billNo;
	}

	public String getCustId() {
		return custId;
	}

	public void setCustId(String custId) {
		this.custId = custId;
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

	public String getRepayMethod() {
		return repayMethod;
	}

	public void setRepayMethod(String repayMethod) {
		this.repayMethod = repayMethod;
	}

	public Integer getTermNo() {
		return termNo;
	}

	public void setTermNo(Integer termNo) {
		this.termNo = termNo;
	}

	public Integer getPaidOutTermNo() {
		return paidOutTermNo;
	}

	public void setPaidOutTermNo(Integer paidOutTermNo) {
		this.paidOutTermNo = paidOutTermNo;
	}

	public BigDecimal getCurrBal() {
		return currBal;
	}

	public void setCurrBal(BigDecimal currBal) {
		this.currBal = currBal;
	}

	public Date getOverDueDate() {
		return overDueDate;
	}

	public void setOverDueDate(Date overDueDate) {
		this.overDueDate = overDueDate;
	}

	public Integer getOverDueDays() {
		return overDueDays;
	}

	public void setOverDueDays(Integer overDueDays) {
		this.overDueDays = overDueDays;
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

	public String getLoanStatus() {
		return loanStatus;
	}

	public void setLoanStatus(String loanStatus) {
		this.loanStatus = loanStatus;
	}

	public String getAgeCd() {
		return ageCd;
	}

	public void setAgeCd(String ageCd) {
		this.ageCd = ageCd;
	}

	public String getBlockCode() {
		return blockCode;
	}

	public void setBlockCode(String blockCode) {
		this.blockCode = blockCode;
	}

	public Date getSetupDate() {
		return setupDate;
	}

	public void setSetupDate(Date setupDate) {
		this.setupDate = setupDate;
	}

	public Date getExpireDate() {
		return expireDate;
	}

	public void setExpireDate(Date expireDate) {
		this.expireDate = expireDate;
	}

	public Date getLastRepayDate() {
		return lastRepayDate;
	}

	public void setLastRepayDate(Date lastRepayDate) {
		this.lastRepayDate = lastRepayDate;
	}

	public Date getPaidOutDate() {
		return paidOutDate;
	}

	public void setPaidOutDate(Date paidOutDate) {
		this.paidOutDate = paidOutDate;
	}

	public String getFiveTier() {
		return fiveTier;
	}

	public void setFiveTier(String fiveTier) {
		this.fiveTier = fiveTier;
	}

	public String getFiveTierAuto() {
		return fiveTierAuto;
	}

	public void setFiveTierAuto(String fiveTierAuto) {
		this.fiveTierAuto = fiveTierAuto;
	}

	public String getFiveTierManual() {
		return fiveTierManual;
	}

	public void setFiveTierManual(String fiveTierManual) {
		this.fiveTierManual = fiveTierManual;
	}

	public String getOwningBranch() {
		return owningBranch;
	}

	public void setOwningBranch(String owningBranch) {
		this.owningBranch = owningBranch;
	}

	public String getOwningBranchName() {
		return owningBranchName;
	}

	public void setOwningBranchName(String owningBranchName) {
		this.owningBranchName = owningBranchName;
	}

	public String getOwningBranchPath() {
		return owningBranchPath;
	}

	public void setOwningBranchPath(String owningBranchPath) {
		this.owningBranchPath = owningBranchPath;
	}

	public String getCollectReason() {
		return collectReason;
	}

	public void setCollectReason(String collectReason) {
		this.collectReason = collectReason;
	}

	public Date getCollectBegDate() {
		return collectBegDate;
	}

	public void setCollectBegDate(Date collectBegDate) {
		this.collectBegDate = collectBegDate;
	}

	public Date getCollectEndDate() {
		return collectEndDate;
	}

	public void setCollectEndDate(Date collectEndDate) {
		this.collectEndDate = collectEndDate;
	}

	public Integer getCollectCnt() {
		return collectCnt;
	}

	public void setCollectCnt(Integer collectCnt) {
		this.collectCnt = collectCnt;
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

	public BigDecimal getOverDueFee() {
		return overDueFee;
	}

	public void setOverDueFee(BigDecimal overDueFee) {
		this.overDueFee = overDueFee;
	}

	public BigDecimal getOverDuePen() {
		return overDuePen;
	}

	public void setOverDuePen(BigDecimal overDuePen) {
		this.overDuePen = overDuePen;
	}

	public BigDecimal getOverDueComp() {
		return overDueComp;
	}

	public void setOverDueComp(BigDecimal overDueComp) {
		this.overDueComp = overDueComp;
	}

	public BigDecimal getOverDueMulct() {
		return overDueMulct;
	}

	public void setOverDueMulct(BigDecimal overDueMulct) {
		this.overDueMulct = overDueMulct;
	}

	public BigDecimal getOverDueLate() {
		return overDueLate;
	}

	public void setOverDueLate(BigDecimal overDueLate) {
		this.overDueLate = overDueLate;
	}

}