package cn.sunline.cls.own.batch.export.s1000.items;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import cn.sunline.common.struct.CChar;

/**
 * 卸数文件接口-交易
 * 
 * @author yuyang
 */
public class LoanTxnExpItem implements Serializable {
	private static final long serialVersionUID = 1L;
	
	/**
	 * 交易流水号
	 */
	@CChar(value = 32, order = 10)
	public String txnSeq;
	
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
	 * 借据编号
	 */
	@CChar(value = 32, order = 40)
	public String billNo;
	
	/**
	 * 当前期数
	 */
	@CChar(value = 8, order = 50)
	public String termNo;
	
	/**
	 * 交易码
	 */
	@CChar(value = 16, order = 60)
	public String txnCode;
	
	/**
	 * 交易描述
	 */
	@CChar(value = 80, order = 70)
	public String txnStmtDesc;
	
	/**
	 * 借贷标识
	 */
	@CChar(value = 32, order = 80)
	public String dbCrInd;
	
	/**
	 * 交易金额
	 */
	@CChar(value = 32, order = 90)
	public BigDecimal txnAmt;
	
	/**
	 * 交易日期
	 */
	@CChar(value = 32, order = 100, datePattern = "yyyy-MM-dd")
	public Date txnDate;
	
	/**
	 * 入账金额
	 */
	@CChar(value = 32, order = 110)
	public BigDecimal postAmt;
	
	/**
	 * 入账日期
	 */
	@CChar(value = 32, order = 120, datePattern = "yyyy-MM-dd")
	public Date postDate;
	
	public String getTxnSeq() {
		return txnSeq;
	}
	public void setTxnSeq(String txnSeq) {
		this.txnSeq = txnSeq;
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
	public String getBillNo() {
		return billNo;
	}
	public void setBillNo(String billNo) {
		this.billNo = billNo;
	}
	public String getTermNo() {
		return termNo;
	}
	public void setTermNo(String termNo) {
		this.termNo = termNo;
	}
	public String getTxnCode() {
		return txnCode;
	}
	public void setTxnCode(String txnCode) {
		this.txnCode = txnCode;
	}
	public String getTxnStmtDesc() {
		return txnStmtDesc;
	}
	public void setTxnStmtDesc(String txnStmtDesc) {
		this.txnStmtDesc = txnStmtDesc;
	}
	public String getDbCrInd() {
		return dbCrInd;
	}
	public void setDbCrInd(String dbCrInd) {
		this.dbCrInd = dbCrInd;
	}
	public BigDecimal getTxnAmt() {
		return txnAmt;
	}
	public void setTxnAmt(BigDecimal txnAmt) {
		this.txnAmt = txnAmt;
	}
	public Date getTxnDate() {
		return txnDate;
	}
	public void setTxnDate(Date txnDate) {
		this.txnDate = txnDate;
	}
	public BigDecimal getPostAmt() {
		return postAmt;
	}
	public void setPostAmt(BigDecimal postAmt) {
		this.postAmt = postAmt;
	}
	public Date getPostDate() {
		return postDate;
	}
	public void setPostDate(Date postDate) {
		this.postDate = postDate;
	}
}