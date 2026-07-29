package cn.sunline.feignReq;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.rpc.common.txn.process.ReqInfo;


/**
 * 锁定码请求体
 * @author gaomeiling
 *
 */
public class LockCodeReq extends ReqInfo {
	private static final long serialVersionUID = 1L;
	
	/**
	 * 借据号
	 */
	@JsonProperty
	private String billNo;
	/**
	 * 期供号
	 */
	@JsonProperty
	private String termId;
	/**
	 * 合同锁定码拼接
	 */
	@JsonProperty
	private String contrLockCode;
	/**
	 * 借据锁定码拼接
	 */
	@JsonProperty
	private String billLockCode;
	/**
	 * 证件号码
	 */
	@JsonProperty
	private String card;
	/**
	 * 用户uid
	 */
	@JsonProperty
	private String uid;
	/**
	 * 手机号
	 */
	@JsonProperty
	private String phone;
	/**
	 * 合同编号
	 */
	@JsonProperty
	private String loanAcctNo;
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

	public String getContrLockCode() {
		return contrLockCode;
	}

	public void setContrLockCode(String contrLockCode) {
		this.contrLockCode = contrLockCode;
	}

	public String getBillLockCode() {
		return billLockCode;
	}

	public void setBillLockCode(String billLockCode) {
		this.billLockCode = billLockCode;
	}

	public String getCard() {
		return card;
	}

	public void setCard(String card) {
		this.card = card;
	}

	public String getUid() {
		return uid;
	}

	public void setUid(String uid) {
		this.uid = uid;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public String getLoanAcctNo() {
		return loanAcctNo;
	}

	public void setLoanAcctNo(String loanAcctNo) {
		this.loanAcctNo = loanAcctNo;
	}
	
	

	
}
