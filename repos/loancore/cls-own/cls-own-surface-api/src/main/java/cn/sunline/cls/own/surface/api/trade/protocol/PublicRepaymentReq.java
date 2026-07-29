package cn.sunline.cls.own.surface.api.trade.protocol;

import java.io.Serializable;

public class PublicRepaymentReq implements Serializable {

	private static final long serialVersionUID = 2900411223342839791L;

	// private String xfrBankCode;

	/**
	 * 对方账户
	 */
	private String xfrAcctNo;

	/**
	 * 对方账户名
	 * 
	 */
	private String xfrAcctName;

	/**
	 * 承诺还款金额
	 */
	private String promiseAmt;

	/**
	 * 还款登记Id
	 */
	private String repayRegId;

	/**
	 * 客户姓名
	 */
	private String custName;

	/**
	 * 客户ID
	 */
	private String custId;

	/**
	 * 外部交易流水号
	 */
	private String exBankFlowNo;

	/**
	 * 交易流水号
	 */
	private String bankFlowNo;

	/**
	 * 合同号
	 */
	private String contrNo;

	/**
	 * 借据号
	 */
	private String billNo;

	/**
	 * 交易金额（对公还款金额）
	 */
	private String txnAmt;

	/**
	 * 入账金额（流水文件字段）
	 */
	private String postAmt;

	/**
	 * 证件号码
	 */
	private String certNo;

	/**
	 * 减免类型
	 */
	private String reduceType;

	/**
	 * 减免罚息
	 */
	private String reducePenalty;

	/**
	 * 减免滞纳金
	 */
	private String reduceLateFee;

	/**
	 * 减免罚金
	 */
	private String reduceMulct;

	/**
	 * 提前结清标识
	 */
	private String flag;
	// public String getXfrBankCode() {
	// return xfrBankCode;
	// }
	//
	//
	// public void setXfrBankCode(String xfrBankCode) {
	// this.xfrBankCode = xfrBankCode;
	// }

	public String getXfrAcctNo() {
		return xfrAcctNo;
	}

	public void setXfrAcctNo(String xfrAcctNo) {
		this.xfrAcctNo = xfrAcctNo;
	}

	public String getXfrAcctName() {
		return xfrAcctName;
	}

	public void setXfrAcctName(String xfrAcctName) {
		this.xfrAcctName = xfrAcctName;
	}

	public String getPromiseAmt() {
		return promiseAmt;
	}

	public void setPromiseAmt(String promiseAmt) {
		this.promiseAmt = promiseAmt;
	}

	public String getCustName() {
		return custName;
	}

	public void setCustName(String custName) {
		this.custName = custName;
	}

	public String getExBankFlowNo() {
		return exBankFlowNo;
	}

	public void setExBankFlowNo(String exBankFlowNo) {
		this.exBankFlowNo = exBankFlowNo;
	}

	public String getContrNo() {
		return contrNo;
	}

	public void setContrNo(String contrNo) {
		this.contrNo = contrNo;
	}

	public String getBillNo() {
		return billNo;
	}

	public void setBillNo(String billNo) {
		this.billNo = billNo;
	}

	public String getTxnAmt() {
		return txnAmt;
	}

	public void setTxnAmt(String txnAmt) {
		this.txnAmt = txnAmt;
	}

	public String getPostAmt() {
		return postAmt;
	}

	public void setPostAmt(String postAmt) {
		this.postAmt = postAmt;
	}

	public String getCertNo() {
		return certNo;
	}

	public void setCertNo(String certNo) {
		this.certNo = certNo;
	}

	public String getCustId() {
		return custId;
	}

	public String getFlag() {
		return flag;
	}

	public void setFlag(String flag) {
		this.flag = flag;
	}

	public void setCustId(String custId) {
		this.custId = custId;
	}

	public String getReduceType() {
		return reduceType;
	}

	public void setReduceType(String reduceType) {
		this.reduceType = reduceType;
	}

	public String getReducePenalty() {
		return reducePenalty;
	}

	public void setReducePenalty(String reducePenalty) {
		this.reducePenalty = reducePenalty;
	}

	public String getReduceLateFee() {
		return reduceLateFee;
	}

	public void setReduceLateFee(String reduceLateFee) {
		this.reduceLateFee = reduceLateFee;
	}

	public String getReduceMulct() {
		return reduceMulct;
	}

	public void setReduceMulct(String reduceMulct) {
		this.reduceMulct = reduceMulct;
	}

	public String getRepayRegId() {
		return repayRegId;
	}

	public void setRepayRegId(String repayRegId) {
		this.repayRegId = repayRegId;
	}

	public String getBankFlowNo() {
		return bankFlowNo;
	}

	public void setBankFlowNo(String bankFlowNo) {
		this.bankFlowNo = bankFlowNo;
	}

}
