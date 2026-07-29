package cn.sunline.feignclient.model.tfd;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.rpc.common.txn.process.RespInfo;


/**
 * 溢缴款转出响应体
 * @author gaomeiling
 *
 */
public class TFDOverPayOutRespFeign extends RespInfo {
	private static final long serialVersionUID = 1L;
	/**
	 * 客户唯一标识
	 */
	@JsonProperty
	private String uid;
	
	/**
	 * 溢缴款账户号
	 */
	@JsonProperty
	private String acctNo;
	
	/**
	 * 	溢缴款转出金额
	 */
	@JsonProperty
	private Integer depositAmt;

	public String getUid() {
		return uid;
	}

	public void setUid(String uid) {
		this.uid = uid;
	}

	public String getAcctNo() {
		return acctNo;
	}

	public void setAcctNo(String acctNo) {
		this.acctNo = acctNo;
	}

	public Integer getDepositAmt() {
		return depositAmt;
	}

	public void setDepositAmt(Integer depositAmt) {
		this.depositAmt = depositAmt;
	}
	
	
	
}
