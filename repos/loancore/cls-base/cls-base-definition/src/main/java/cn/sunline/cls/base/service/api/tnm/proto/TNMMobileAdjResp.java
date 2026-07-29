package cn.sunline.cls.base.service.api.tnm.proto;

import cn.sunline.rpc.common.txn.process.RespInfo;

import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * 授信接口请求
 * 
 * @author pengjingbei
 */
public class TNMMobileAdjResp extends RespInfo {
	private static final long serialVersionUID = 1L;

	
	/**
	 * 合同编号
	 */
	@JsonProperty
	private String contrNo;
	
	/**
	 * 客户号
	 */
	@JsonProperty
	private String custId;
	
	/**
	 * 原有手机号
	 */
	@JsonProperty
	private String origMobile;
	
	/**
	 *修改后手机号 
	 */
	@JsonProperty
	private String mobile;

	public String getContrNo() {
		return contrNo;
	}

	public void setContrNo(String contrNo) {
		this.contrNo = contrNo;
	}

	public String getCustId() {
		return custId;
	}

	public void setCustId(String custId) {
		this.custId = custId;
	}

	public String getOrigMobile() {
		return origMobile;
	}

	public void setOrigMobile(String origMobile) {
		this.origMobile = origMobile;
	}

	public String getMobile() {
		return mobile;
	}

	public void setMobile(String mobile) {
		this.mobile = mobile;
	}
	

	
	
	
}
