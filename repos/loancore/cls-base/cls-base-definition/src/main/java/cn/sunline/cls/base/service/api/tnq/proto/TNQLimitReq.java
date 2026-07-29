package cn.sunline.cls.base.service.api.tnq.proto;

import javax.validation.constraints.NotNull;

import cn.sunline.cls.param.enums.LimitLevel;
import cn.sunline.rpc.common.txn.process.ReqInfo;

import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * 额度查询请求体
 * @author chenpengyu 13526652680
 * 2017年3月16日 下午6:06:14
 */
public class TNQLimitReq extends ReqInfo {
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
	private String certType;
	
	/**
	 * 证件号码
	 */
	@JsonProperty
	private String certNo;
	
	/**
	 * 产品组编号
	 */
	@JsonProperty
	private String productGroupCd;
	
	/**
	 * 产品编号
	 */
	@JsonProperty
	private String productCd;
	
	/**
	 * 额度级别
	 */
	@NotNull(message="额度级别不能为空")
	@JsonProperty
	private LimitLevel limitLevel;
	
	public LimitLevel getLimitLevel() {
		return limitLevel;
	}

	public void setLimitLevel(LimitLevel limitLevel) {
		this.limitLevel = limitLevel;
	}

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

	public String getProductGroupCd() {
		return productGroupCd;
	}

	public void setProductGroupCd(String productGroupCd) {
		this.productGroupCd = productGroupCd;
	}

	public String getProductCd() {
		return productCd;
	}

	public void setProductCd(String productCd) {
		this.productCd = productCd;
	}
	
}
