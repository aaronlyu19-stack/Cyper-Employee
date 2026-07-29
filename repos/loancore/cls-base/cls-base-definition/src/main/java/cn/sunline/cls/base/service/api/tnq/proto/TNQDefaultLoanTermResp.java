package cn.sunline.cls.base.service.api.tnq.proto;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.rpc.common.txn.process.RespInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;


/**
 *  默认分期期数响应体
 * @author gaomeiling
 *
 */
@ApiModel(value="默认分期期数响应体")
public class TNQDefaultLoanTermResp extends RespInfo {
	private static final long serialVersionUID = 1L;
	/**
	 * 用户id
	 */
	@ApiModelProperty(value="用户id")
	@JsonProperty
	private String uid;
	/**
	 * 借款账户编号
	 */
	@ApiModelProperty(value="借款账户编号")
	@JsonProperty
	private String loanAcctNo;
	/**
	 * 默认分期期数
	 */
	@ApiModelProperty(value="默认分期期数")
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
