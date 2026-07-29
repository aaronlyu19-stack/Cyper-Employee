package cn.sunline.cls.base.service.api.tnm.proto;

import javax.validation.constraints.NotNull;

import cn.sunline.rpc.common.txn.process.ReqInfo;
import cn.sunline.yer.dictionary.enums.CertType;

import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * 授信接口请求
 * 
 * @author pengjingbei
 */
public class TNMMobileAdjReq extends ReqInfo {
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
	 * 证件类型
	 */
	@JsonProperty
	private CertType certType;
	
	/**
	 * 证件号码
	 */
	@JsonProperty
	private String certNo;
	/**
	 * 手机号
	 */
	@NotNull(message="手机号不能为空")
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
	public CertType getCertType() {
		return certType;
	}
	public void setCertType(CertType certType) {
		this.certType = certType;
	}
	public String getCertNo() {
		return certNo;
	}
	public void setCertNo(String certNo) {
		this.certNo = certNo;
	}
	public String getMobile() {
		return mobile;
	}
	public void setMobile(String mobile) {
		this.mobile = mobile;
	}

}
