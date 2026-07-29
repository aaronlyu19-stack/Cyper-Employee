package cn.sunline.feignReq;

import java.math.BigDecimal;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.cls.param.enums.TermDealType;
import cn.sunline.rpc.common.txn.process.RespInfo;


/**
 * 锁定码响应体
 * @author gaomeiling
 *
 */
public class LockCodeResp extends RespInfo {
	private static final long serialVersionUID = 1L;
	/**
	 * 借据编号
	 */
	@JsonProperty
	private String billNo;
	/**
	 * 期供编号
	 */
	@JsonProperty
	private String termId;
	/**
	 * 期数
	 */
	@JsonProperty
	private Integer termNo;
	/**
	 * 到期还款日
	 */
	@JsonProperty
	private Date pmtDueDate;
	/**
	 * 应还本金
	 */
	@JsonProperty
	private BigDecimal schdPrin;
	/**
	 * 应还利息
	 */
	@JsonProperty
	private BigDecimal schdInt;
	/**
	 * 应还担保费
	 */
	@JsonProperty
	private BigDecimal schdGuaranteeFee;
	/**
	 * 应还罚息
	 */
	@JsonProperty
	private BigDecimal schdTotalPen;
	/**
	 * 应还复利
	 */
	@JsonProperty
	private BigDecimal schdTotalComp;
	/**
	 * 应还违约金
	 */
	@JsonProperty
	private BigDecimal schdTotalLateFee;
	/**
	 * 停息停费状态
	 */
	@JsonProperty
	private TermDealType termDealType;
	/**
	 * 合同锁定码
	 */
	@JsonProperty
	private String  contrLockCode;
	/**
	 * 借据锁定码
	 */
	@JsonProperty
	private String  lockCode;
	public String getContrLockCode() {
		return contrLockCode;
	}
	public void setContrLockCode(String contrLockCode) {
		this.contrLockCode = contrLockCode;
	}
	public String getLockCode() {
		return lockCode;
	}
	public void setLockCode(String lockCode) {
		this.lockCode = lockCode;
	}
	public String getTermId() {
		return termId;
	}
	public void setTermId(String termId) {
		this.termId = termId;
	}
	public Integer getTermNo() {
		return termNo;
	}
	public void setTermNo(Integer termNo) {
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
	public BigDecimal getSchdInt() {
		return schdInt;
	}
	public void setSchdInt(BigDecimal schdInt) {
		this.schdInt = schdInt;
	}
	public BigDecimal getSchdGuaranteeFee() {
		return schdGuaranteeFee;
	}
	public void setSchdGuaranteeFee(BigDecimal schdGuaranteeFee) {
		this.schdGuaranteeFee = schdGuaranteeFee;
	}
	public BigDecimal getSchdTotalPen() {
		return schdTotalPen;
	}
	public void setSchdTotalPen(BigDecimal schdTotalPen) {
		this.schdTotalPen = schdTotalPen;
	}
	public BigDecimal getSchdTotalComp() {
		return schdTotalComp;
	}
	public void setSchdTotalComp(BigDecimal schdTotalComp) {
		this.schdTotalComp = schdTotalComp;
	}
	public BigDecimal getSchdTotalLateFee() {
		return schdTotalLateFee;
	}
	public void setSchdTotalLateFee(BigDecimal schdTotalLateFee) {
		this.schdTotalLateFee = schdTotalLateFee;
	}
	public TermDealType getTermDealType() {
		return termDealType;
	}
	public void setTermDealType(TermDealType termDealType) {
		this.termDealType = termDealType;
	}
	public String getBillNo() {
		return billNo;
	}
	public void setBillNo(String billNo) {
		this.billNo = billNo;
	}
	
	
	
}
