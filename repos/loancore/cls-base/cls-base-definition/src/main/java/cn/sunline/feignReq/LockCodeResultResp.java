package cn.sunline.feignReq;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.rpc.common.txn.process.RespInfo;


/**
 * 锁定码响应体
 * @author gaomeiling
 *
 */
public class LockCodeResultResp extends RespInfo {
	private static final long serialVersionUID = 1L;
	/**
	 * 合同编号
	 */
	@JsonProperty
	private String loanAcctNo;
	/**
	 * 借据编号
	 */
	@JsonProperty
	private String billNo;
	/**
	 * 期供集合
	 */
	@JsonProperty
	private List<LockCodeResp> termList;
	/**
	 * 客户名称
	 */
	@JsonProperty
	private String custName;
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
	 * 合同锁定码
	 */
	@JsonProperty
	private String  contrLockCode;
	/**
	 * 借据锁定码
	 */
	@JsonProperty
	private String  lockCode;
	public List<LockCodeResp> getTermList() {
		return termList;
	}
	public void setTermList(List<LockCodeResp> termList) {
		this.termList = termList;
	}
	public String getLoanAcctNo() {
		return loanAcctNo;
	}
	public void setLoanAcctNo(String loanAcctNo) {
		this.loanAcctNo = loanAcctNo;
	}
	public String getBillNo() {
		return billNo;
	}
	public void setBillNo(String billNo) {
		this.billNo = billNo;
	}
	public String getCustName() {
		return custName;
	}
	public void setCustName(String custName) {
		this.custName = custName;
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
	
	
}
