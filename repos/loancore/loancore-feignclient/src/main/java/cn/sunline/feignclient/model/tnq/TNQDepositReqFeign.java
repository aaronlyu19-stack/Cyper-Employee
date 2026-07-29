package cn.sunline.feignclient.model.tnq;

import javax.validation.constraints.NotBlank;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.rpc.common.txn.process.ReqInfo;

/**
 * 溢缴款查询请求体
 * 
 * @author gaomeiling
 *
 */
public class TNQDepositReqFeign extends ReqInfo {
	private static final long serialVersionUID = 6551306829813418149L;

	/**
	 * 客户唯一标识
	 */
	@NotBlank(message = "客户唯一标识不能为空")
	@JsonProperty
	private String uid;

	/**
	 * 溢缴款账户号
	 */
	@JsonProperty
	private String acctNo;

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

}
