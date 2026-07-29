package cn.sunline.cls.base.service.api.tnp.proto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;

import cn.sunline.cls.base.service.api.comm.loan.proto.LoanTermItem;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanTxnItem;
import cn.sunline.cls.param.enums.LoanRegStatus;
import cn.sunline.cls.param.enums.LoanStatus;


import com.fasterxml.jackson.annotation.JsonProperty;


/** 
 * <p>提前结清结果请求</p>
 * @version 1.0 2017年7月10日 Zcoup 修改内容:初版
 */
public class TNPAdvSettleReq implements Serializable {
	private static final long serialVersionUID = -2435099795341606913L;
	/**
	 * 申请件编号
	 */
	@JsonProperty
	private String applyNo;
	/** 
	 * 借据号
	 */  
	@JsonProperty
	private String billNo;
	
	/** 
	 * 合同号
	 */  
	@JsonProperty
	private String contrNo;
	
	/** 
	 * 外部业务订单号
	 */  
	@JsonProperty
	private String exBizOrderId;
	
	/** 
	 * 外部系统
	 */  
	@JsonProperty
	private String exSystem;
	
	/** 
	 * 结清金额
	 */  
	@JsonProperty
	private BigDecimal txnAmt;
	
	/** 
	 * 结清日期
	 */  
	@JsonFormat(pattern="yyyy-MM-dd", timezone="GMT+8")
	@JsonProperty
	private Date paidOutDate;
	
	/** 
	 * 可用额度
	 */  
	@JsonProperty
	private BigDecimal contrOtb;
	
	/** 
	 * 结清申请状态
	 */  
	@JsonProperty
	private LoanRegStatus loanRegStatus;
	
	/** 
	 * 借据状态
	 */  
	@JsonProperty
	private LoanStatus loanStatus;
	
	/** 
	 * 推送时间
	 */  
	@JsonProperty
	private Date pushTime;
	
	/** 
	 * 期供信息
	 */  
	@JsonProperty
	private List<LoanTermItem> termList;
	
	/** 
	 * 交易列表
	 */  
	@JsonProperty
	private List<LoanTxnItem> txnList;
	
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
	
	public String getExBizOrderId() {
		return exBizOrderId;
	}
	
	public void setExBizOrderId(String exBizOrderId) {
		this.exBizOrderId = exBizOrderId;
	}
	
	public String getExSystem() {
		return exSystem;
	}
	
	public void setExSystem(String exSystem) {
		this.exSystem = exSystem;
	}
	
	public BigDecimal getTxnAmt() {
		return txnAmt;
	}
	
	public void setTxnAmt(BigDecimal txnAmt) {
		this.txnAmt = txnAmt;
	}
	
	public Date getPaidOutDate() {
		return paidOutDate;
	}
	
	public void setPaidOutDate(Date paidOutDate) {
		this.paidOutDate = paidOutDate;
	}
	
	public BigDecimal getContrOtb() {
		return contrOtb;
	}
	
	public void setContrOtb(BigDecimal contrOtb) {
		this.contrOtb = contrOtb;
	}
	
	public LoanRegStatus getLoanRegStatus() {
		return loanRegStatus;
	}
	
	public void setLoanRegStatus(LoanRegStatus loanRegStatus) {
		this.loanRegStatus = loanRegStatus;
	}
	
	public Date getPushTime() {
		return pushTime;
	}
	
	public void setPushTime(Date pushTime) {
		this.pushTime = pushTime;
	}
	
	public List<LoanTermItem> getTermList() {
		return termList;
	}
	
	public void setTermList(List<LoanTermItem> termList) {
		this.termList = termList;
	}
	
	public List<LoanTxnItem> getTxnList() {
		return txnList;
	}
	
	public void setTxnList(List<LoanTxnItem> txnList) {
		this.txnList = txnList;
	}
	
	public String getApplyNo() {
		return applyNo;
	}
	
	public void setApplyNo(String applyNo) {
		this.applyNo = applyNo;
	}
	
	public LoanStatus getLoanStatus() {
		return loanStatus;
	}
	
	public void setLoanStatus(LoanStatus loanStatus) {
		this.loanStatus = loanStatus;
	}
}
