package cn.sunline.cls.base.service.api.tnm.proto;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

import cn.sunline.cls.param.enums.LimitAdjType;
import cn.sunline.cls.param.enums.LimitLevel;
import cn.sunline.rpc.common.txn.process.ReqInfo;
import cn.sunline.yer.dictionary.enums.CertType;

import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * 授信接口请求
 * 
 * @author pengjingbei
 */
public class TNMLimitReq extends ReqInfo {
	private static final long serialVersionUID = 1L;
		
	@JsonProperty
	private String clsLimitId;
	/**
	 * 额度调整类型
	 */
	@NotNull(message="额度调整类型不能为空")
	@JsonProperty
	private LimitAdjType limitAdjType;
	/**
	 * 调整值
	 */
	@NotNull(message="额度调整值不能为空")
    @Min(value=1, message="调整值必须大于等于1！")
	@JsonProperty
	private int limitAdjValue;
	
	/**
	 * 额度级别
	 */
	@JsonProperty
	private LimitLevel lmtLv;
	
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
	 * 产品组编号
	 */
	@JsonProperty
	private String productGroupCd; 
	
	/**
	 * 产品编号
	 */
	@JsonProperty
	private String productCd;

	public String getClsLimitId() {
		return clsLimitId;
	}

	public void setClsLimitId(String clsLimitId) {
		this.clsLimitId = clsLimitId;
	}

	public LimitAdjType getLimitAdjType() {
		return limitAdjType;
	}

	public void setLimitAdjType(LimitAdjType limitAdjType) {
		this.limitAdjType = limitAdjType;
	}

	public int getLimitAdjValue() {
		return limitAdjValue;
	}

	public void setLimitAdjValue(int limitAdjValue) {
		this.limitAdjValue = limitAdjValue;
	}

	public LimitLevel getLmtLv() {
		return lmtLv;
	}

	public void setLmtLv(LimitLevel lmtLv) {
		this.lmtLv = lmtLv;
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
