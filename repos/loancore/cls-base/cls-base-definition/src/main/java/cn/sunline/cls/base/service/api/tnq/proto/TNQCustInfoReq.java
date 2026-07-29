package cn.sunline.cls.base.service.api.tnq.proto;

import javax.validation.constraints.Pattern;

import javax.validation.constraints.NotBlank;

import cn.sunline.rpc.common.txn.process.ReqInfo;

import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * 客户信息查询请求体
 * @author chenpengyu 13526652680
 * 2017年3月16日 下午2:41:26
 */
public class TNQCustInfoReq extends ReqInfo {
	private static final long serialVersionUID = 1L;
	
	/**
	 * 客户编号
	 */
	@JsonProperty
	private String custId;
	
	/**
	 * 证件类型
	 */
	@JsonProperty
	private String certType;
	
	/**
	 * 证件号码
	 */
	@JsonProperty
	private String certNo;
	
	/**
	 * 附件类型
	 */
	@NotBlank(message="附件类型不能为空")
	@Pattern(regexp="^[NDRGHC|]+$", message="非法的附件类型:ATTACHMENT")
	@JsonProperty
	private String attachment;
	
	public String getCustId() {
		return custId;
	}

	public void setCustId(String custId) {
		this.custId = custId;
	}

	public String getCertType() {
		return certType;
	}

	public void setCertType(String certType) {
		this.certType = certType;
	}

	public String getCertNo() {
		return certNo;
	}

	public void setCertNo(String certNo) {
		this.certNo = certNo;
	}

	public String getAttachment() {
		return attachment;
	}

	public void setAttachment(String attachment) {
		this.attachment = attachment;
	}
	
}
