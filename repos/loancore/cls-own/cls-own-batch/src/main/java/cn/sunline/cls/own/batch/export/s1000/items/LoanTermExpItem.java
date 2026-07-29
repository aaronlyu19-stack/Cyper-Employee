package cn.sunline.cls.own.batch.export.s1000.items;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import cn.sunline.common.struct.CChar;

/**
 * 卸数文件接口-期供
 * 
 * @author yuyang
 */
public class LoanTermExpItem implements Serializable {
	private static final long serialVersionUID = 1L;
	
	/**
	 * 期供编号
	 */
	@CChar(value = 32, order = 10)
	public String termId;
	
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
	 * 到期还款日
	 */
	@CChar(value = 32, order = 60, datePattern = "yyyy-MM-dd")
	public Date pmtDueDate;
	
	/**
	 * 应还本金
	 */
	@CChar(value = 32, order = 70)
	public BigDecimal schdPrin;
	
	/**
	 * 剩余本金
	 */
	@CChar(value = 32, order = 80)
	public BigDecimal loanRemainPrin;
	
	/**
	 * 应还利息
	 */
	@CChar(value = 32, order = 90)
	public BigDecimal schdInt;
	
	/**
	 * 应还费用
	 */
	@CChar(value = 32, order = 100)
	public BigDecimal schdServFee;
	
	/**
	 * 应还金额
	 */
	@CChar(value = 32, order = 110)
	public BigDecimal schdAmt;
	
	/**
	 * 当期本金
	 */
	@CChar(value = 32, order = 120)
	public BigDecimal ctdPrin;
	
	/**
	 * 当期利息
	 */
	@CChar(value = 32, order = 130)
	public BigDecimal ctdInt;
	
	/**
	 * 当期罚息
	 */
	@CChar(value = 32, order = 140)
	public BigDecimal ctdPen;
	
	/**
	 * 当期罚金
	 */
	@CChar(value = 32, order = 150)
	public BigDecimal ctdMulctFee;
	
	/**
	 * 当期滞纳金
	 */
	@CChar(value = 32, order = 160)
	public BigDecimal ctdLateFee;
	
	/**
	 * 当期手续费
	 */
	@CChar(value = 32, order = 170)
	public BigDecimal ctdTxnFee;
	
	/**
	 * 当期服务费
	 */
	@CChar(value = 32, order = 180)
	public BigDecimal ctdServFee;
	
	/**
	 * 已还本金
	 */
	@CChar(value = 32, order = 190)
	public BigDecimal paidPrin;
	
	/**
	 * 已还利息
	 */
	@CChar(value = 32, order = 200)
	public BigDecimal paidInt;
	
	/**
	 * 已还罚息
	 */
	@CChar(value = 32, order = 210)
	public BigDecimal paidPen;
	
	/**
	 * 已还罚金
	 */
	@CChar(value = 32, order = 220)
	public BigDecimal paidMulctFee;
	
	/**
	 * 已还滞纳金
	 */
	@CChar(value = 32, order = 230)
	public BigDecimal paidLateFee;
	
	/**
	 * 已还手续费
	 */
	@CChar(value = 32, order = 240)
	public BigDecimal paidTxnFee;
	
	/**
	 * 已还服务费
	 */
	@CChar(value = 32, order = 250)
	public BigDecimal paidServFee;
	
	/**
	 * 已还金额
	 */
	@CChar(value = 32, order = 260)
	public BigDecimal paidAmt;
	
	/**
	 * 减免利息
	 */
	@CChar(value = 32, order = 270)
	public BigDecimal wavInt;
	
	/**
	 * 减免罚息
	 */
	@CChar(value = 32, order = 280)
	public BigDecimal wavPen;
	
	/**
	 * 减免罚金
	 */
	@CChar(value = 32, order = 290)
	public BigDecimal wavMulctFee;
	
	/**
	 * 减免滞纳金
	 */
	@CChar(value = 32, order = 300)
	public BigDecimal wavLateFee;
	
	/**
	 * 减免手续费
	 */
	@CChar(value = 32, order = 310)
	public BigDecimal wavTxnFee;
	
	/**
	 * 减免金额
	 */
	@CChar(value = 32, order = 320)
	public BigDecimal wavAmt;
	
	/**
	 * 累计利息
	 */
	@CChar(value = 32, order = 330)
	public BigDecimal totInt;
	
	/**
	 * 累计罚息
	 */
	@CChar(value = 32, order = 340)
	public BigDecimal totPen;
	
	/**
	 * 累计罚金
	 */
	@CChar(value = 32, order = 350)
	public BigDecimal totMulctFee;
	
	/**
	 * 累计滞纳金
	 */
	@CChar(value = 32, order = 360)
	public BigDecimal totLateFee;
	
	/**
	 * 累计手续费
	 */
	@CChar(value = 32, order = 370)
	public BigDecimal totTxnFee;
	
	/**
	 * 当前余额
	 */
	@CChar(value = 32, order = 380)
	public BigDecimal currBal;
	
	/**
	 * 期供状态
	 */
	@CChar(value = 32, order = 390)
	public String termStatus;
	
	/**
	 * 账龄
	 */
	@CChar(value = 8, order = 400)
	public String ageCd;
	
	/**
	 * 结清日期
	 */
	@CChar(value = 32, order = 410, datePattern = "yyyy-MM-dd")
	public Date paidOutDate;
	
	public String getTermId() {
		return termId;
	}
	public void setTermId(String termId) {
		this.termId = termId;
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
	public Date getPmtDueDate() {
		return pmtDueDate;
	}
	public void setPmtDueDate(Date pmtDueDate) {
		this.pmtDueDate = pmtDueDate;
	}
	public BigDecimal getSchdPrin() {
		return schdPrin;
	}
	public void setSchdPrin(BigDecimal schdPrin) {
		this.schdPrin = schdPrin;
	}
	public BigDecimal getLoanRemainPrin() {
		return loanRemainPrin;
	}
	public void setLoanRemainPrin(BigDecimal loanRemainPrin) {
		this.loanRemainPrin = loanRemainPrin;
	}
	public BigDecimal getSchdInt() {
		return schdInt;
	}
	public void setSchdInt(BigDecimal schdInt) {
		this.schdInt = schdInt;
	}
	public BigDecimal getSchdServFee() {
		return schdServFee;
	}
	public void setSchdServFee(BigDecimal schdServFee) {
		this.schdServFee = schdServFee;
	}
	public BigDecimal getSchdAmt() {
		return schdAmt;
	}
	public void setSchdAmt(BigDecimal schdAmt) {
		this.schdAmt = schdAmt;
	}
	public BigDecimal getCtdPrin() {
		return ctdPrin;
	}
	public void setCtdPrin(BigDecimal ctdPrin) {
		this.ctdPrin = ctdPrin;
	}
	public BigDecimal getCtdInt() {
		return ctdInt;
	}
	public void setCtdInt(BigDecimal ctdInt) {
		this.ctdInt = ctdInt;
	}
	public BigDecimal getCtdPen() {
		return ctdPen;
	}
	public void setCtdPen(BigDecimal ctdPen) {
		this.ctdPen = ctdPen;
	}
	public BigDecimal getCtdMulctFee() {
		return ctdMulctFee;
	}
	public void setCtdMulctFee(BigDecimal ctdMulctFee) {
		this.ctdMulctFee = ctdMulctFee;
	}
	public BigDecimal getCtdLateFee() {
		return ctdLateFee;
	}
	public void setCtdLateFee(BigDecimal ctdLateFee) {
		this.ctdLateFee = ctdLateFee;
	}
	public BigDecimal getCtdTxnFee() {
		return ctdTxnFee;
	}
	public void setCtdTxnFee(BigDecimal ctdTxnFee) {
		this.ctdTxnFee = ctdTxnFee;
	}
	public BigDecimal getCtdServFee() {
		return ctdServFee;
	}
	public void setCtdServFee(BigDecimal ctdServFee) {
		this.ctdServFee = ctdServFee;
	}
	public BigDecimal getPaidPrin() {
		return paidPrin;
	}
	public void setPaidPrin(BigDecimal paidPrin) {
		this.paidPrin = paidPrin;
	}
	public BigDecimal getPaidInt() {
		return paidInt;
	}
	public void setPaidInt(BigDecimal paidInt) {
		this.paidInt = paidInt;
	}
	public BigDecimal getPaidPen() {
		return paidPen;
	}
	public void setPaidPen(BigDecimal paidPen) {
		this.paidPen = paidPen;
	}
	public BigDecimal getPaidMulctFee() {
		return paidMulctFee;
	}
	public void setPaidMulctFee(BigDecimal paidMulctFee) {
		this.paidMulctFee = paidMulctFee;
	}
	public BigDecimal getPaidLateFee() {
		return paidLateFee;
	}
	public void setPaidLateFee(BigDecimal paidLateFee) {
		this.paidLateFee = paidLateFee;
	}
	public BigDecimal getPaidTxnFee() {
		return paidTxnFee;
	}
	public void setPaidTxnFee(BigDecimal paidTxnFee) {
		this.paidTxnFee = paidTxnFee;
	}
	public BigDecimal getPaidServFee() {
		return paidServFee;
	}
	public void setPaidServFee(BigDecimal paidServFee) {
		this.paidServFee = paidServFee;
	}
	public BigDecimal getPaidAmt() {
		return paidAmt;
	}
	public void setPaidAmt(BigDecimal paidAmt) {
		this.paidAmt = paidAmt;
	}
	public BigDecimal getWavInt() {
		return wavInt;
	}
	public void setWavInt(BigDecimal wavInt) {
		this.wavInt = wavInt;
	}
	public BigDecimal getWavPen() {
		return wavPen;
	}
	public void setWavPen(BigDecimal wavPen) {
		this.wavPen = wavPen;
	}
	public BigDecimal getWavMulctFee() {
		return wavMulctFee;
	}
	public void setWavMulctFee(BigDecimal wavMulctFee) {
		this.wavMulctFee = wavMulctFee;
	}
	public BigDecimal getWavLateFee() {
		return wavLateFee;
	}
	public void setWavLateFee(BigDecimal wavLateFee) {
		this.wavLateFee = wavLateFee;
	}
	public BigDecimal getWavTxnFee() {
		return wavTxnFee;
	}
	public void setWavTxnFee(BigDecimal wavTxnFee) {
		this.wavTxnFee = wavTxnFee;
	}
	public BigDecimal getWavAmt() {
		return wavAmt;
	}
	public void setWavAmt(BigDecimal wavAmt) {
		this.wavAmt = wavAmt;
	}
	public BigDecimal getTotInt() {
		return totInt;
	}
	public void setTotInt(BigDecimal totInt) {
		this.totInt = totInt;
	}
	public BigDecimal getTotPen() {
		return totPen;
	}
	public void setTotPen(BigDecimal totPen) {
		this.totPen = totPen;
	}
	public BigDecimal getTotMulctFee() {
		return totMulctFee;
	}
	public void setTotMulctFee(BigDecimal totMulctFee) {
		this.totMulctFee = totMulctFee;
	}
	public BigDecimal getTotLateFee() {
		return totLateFee;
	}
	public void setTotLateFee(BigDecimal totLateFee) {
		this.totLateFee = totLateFee;
	}
	public BigDecimal getTotTxnFee() {
		return totTxnFee;
	}
	public void setTotTxnFee(BigDecimal totTxnFee) {
		this.totTxnFee = totTxnFee;
	}
	public BigDecimal getCurrBal() {
		return currBal;
	}
	public void setCurrBal(BigDecimal currBal) {
		this.currBal = currBal;
	}
	public String getTermStatus() {
		return termStatus;
	}
	public void setTermStatus(String termStatus) {
		this.termStatus = termStatus;
	}
	public String getAgeCd() {
		return ageCd;
	}
	public void setAgeCd(String ageCd) {
		this.ageCd = ageCd;
	}
	public Date getPaidOutDate() {
		return paidOutDate;
	}
	public void setPaidOutDate(Date paidOutDate) {
		this.paidOutDate = paidOutDate;
	}
	
}
