package cn.sunline.feignclient.model.tnq;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.rpc.common.txn.process.RespInfo;


/**
 * 溢缴款查询响应体
 * 
 * @author gaomeiling
 *
 */
public class TNQDepositRespFeign extends RespInfo {
    private static final long serialVersionUID = 3551099969796345977L;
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
	 * 	溢缴款金额
	 */
	@JsonProperty
	private Integer currBal;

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

	public Integer getCurrBal() {
		return currBal;
	}

	public void setCurrBal(Integer currBal) {
		this.currBal = currBal;
	}
	
    
}
