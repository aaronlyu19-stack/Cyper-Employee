package cn.sunline.feignclient.model.tnq;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.rpc.common.txn.process.RespInfo;


/**
 *  默认分期期数响应体
 * @author gaomeiling
 *
 */
public class TNQDefaultLoanTermRespFeign extends RespInfo {
	private static final long serialVersionUID = 1L;
	/**
	 * 用户id
	 */
	@JsonProperty
	private String uid;
	/**
	 * 借款账户编号
	 */
	@JsonProperty
	private String loanAcctNo;
	/**
	 * 默认分期期数
	 */
	@JsonProperty
	private String defaultLoanTerm;
	public String getUid() {
		return uid;
	}
	public void setUid(String uid) {
		this.uid = uid;
	}
	public String getLoanAcctNo() {
		return loanAcctNo;
	}
	public void setLoanAcctNo(String loanAcctNo) {
		this.loanAcctNo = loanAcctNo;
	}
	public String getDefaultLoanTerm() {
		return defaultLoanTerm;
	}
	public void setDefaultLoanTerm(String defaultLoanTerm) {
		this.defaultLoanTerm = defaultLoanTerm;
	}
	
}
