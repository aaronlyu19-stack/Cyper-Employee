package cn.sunline.cls.own.batch.export.s1000.items;

import java.io.Serializable;
import java.math.BigDecimal;

import cn.sunline.common.struct.CChar;

/**
 * 卸数文件接口-服务费
 * 
 * @author yuyang
 */
public class LoanTermFeeExpItem implements Serializable {
	private static final long serialVersionUID = 1L;
	
	/**
	 * 服务费编号
	 */
	@CChar(value = 32, order = 10)
	public String termFeeId;
	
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
	 * 期供编号
	 */
	@CChar(value = 8, order = 50)
	public String termId;
	
	/**
	 * 当前期数
	 */
	@CChar(value = 8, order = 60)
	public String termNo;
	
	/**
	 * 服务费代码
	 */
	@CChar(value = 32, order = 70)
	public String loanFeeCd;
	
	/**
	 * 服务费名称
	 */
	@CChar(value = 64, order = 80)
	public String loanFeeName;
	
	/**
	 * 应还金额
	 */
	@CChar(value = 32, order = 90)
	public BigDecimal schdAmt;
	
	/**
	 * 当前余额
	 */
	@CChar(value = 32, order = 100)
	public BigDecimal ctdAmt;
	
	/**
	 * 已还金额
	 */
	@CChar(value = 32, order = 110)
	public BigDecimal paidAmt;
	
	/**
	 * 减免金额
	 */
	@CChar(value = 32, order = 120)
	public BigDecimal wavAmt;
	
	public String getTermFeeId() {
		return termFeeId;
	}
	public void setTermFeeId(String termFeeId) {
		this.termFeeId = termFeeId;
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
	public String getTermId() {
		return termId;
	}
	public void setTermId(String termId) {
		this.termId = termId;
	}
	public String getTermNo() {
		return termNo;
	}
	public void setTermNo(String termNo) {
		this.termNo = termNo;
	}
	public String getLoanFeeCd() {
		return loanFeeCd;
	}
	public void setLoanFeeCd(String loanFeeCd) {
		this.loanFeeCd = loanFeeCd;
	}
	public String getLoanFeeName() {
		return loanFeeName;
	}
	public void setLoanFeeName(String loanFeeName) {
		this.loanFeeName = loanFeeName;
	}
	public BigDecimal getSchdAmt() {
		return schdAmt;
	}
	public void setSchdAmt(BigDecimal schdAmt) {
		this.schdAmt = schdAmt;
	}
	public BigDecimal getCtdAmt() {
		return ctdAmt;
	}
	public void setCtdAmt(BigDecimal ctdAmt) {
		this.ctdAmt = ctdAmt;
	}
	public BigDecimal getPaidAmt() {
		return paidAmt;
	}
	public void setPaidAmt(BigDecimal paidAmt) {
		this.paidAmt = paidAmt;
	}
	public BigDecimal getWavAmt() {
		return wavAmt;
	}
	public void setWavAmt(BigDecimal wavAmt) {
		this.wavAmt = wavAmt;
	}
}