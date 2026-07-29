package cn.sunline.cls.base.service.api.tnm.proto;

import java.math.BigDecimal;

import javax.validation.constraints.NotNull;

import org.hibernate.validator.constraints.Length;

import cn.sunline.rpc.common.txn.process.ReqInfo;
import cn.sunline.yer.dictionary.enums.CertType;

import com.fasterxml.jackson.annotation.JsonProperty;


public class TNMCustFloatRateReq  extends ReqInfo {
	private static final long serialVersionUID = 1L;
	
	/**
	 * 客户编号
	 */
	@Length(max = 32, message = "客户编号[custId]长度不能超过32位")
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
	 * 浮动利率
	 */
	@NotNull(message="浮动利率[floatRate]不能为空")
	@JsonProperty
	private BigDecimal floatRate;
	/**
	 * 调整原因
	 */
	@JsonProperty
	private String optReason;
	/**
	 * 备注
	 */
	@JsonProperty
	private String optMemo;
	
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
	public BigDecimal getFloatRate() {
		return floatRate;
	}
	public void setFloatRate(BigDecimal floatRate) {
		this.floatRate = floatRate;
	}
	public String getOptReason() {
		return optReason;
	}
	public void setOptReason(String optReason) {
		this.optReason = optReason;
	}
	public String getOptMemo() {
		return optMemo;
	}
	public void setOptMemo(String optMemo) {
		this.optMemo = optMemo;
	}
	
	
}
