package cn.sunline.cls.base.service.api.tnm.proto;

import java.math.BigDecimal;
import java.util.Date;

import cn.sunline.rpc.common.txn.process.RespInfo;

import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * 授信接口请求
 * 
 * @author pengjingbei
 */
public class TNMLimitResp extends RespInfo {
	private static final long serialVersionUID = 1L;
	/**
	 * 现有额度有效期
	 */
	@JsonProperty
	private Date limitExpireDate;
	
	/**
	 * 原有额度有效期
	 */
	@JsonProperty
	private Date origLimitExpireDate;
	
	/**
	 * 现有额度
	 */
	@JsonProperty
	private BigDecimal limit;
	
	/**
	 * 原额度
	 */
	@JsonProperty
	private BigDecimal origLimit;
	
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

	public Date getLimitExpireDate() {
		return limitExpireDate;
	}

	public void setLimitExpireDate(Date limitExpireDate) {
		this.limitExpireDate = limitExpireDate;
	}

	public Date getOrigLimitExpireDate() {
		return origLimitExpireDate;
	}

	public void setOrigLimitExpireDate(Date origLimitExpireDate) {
		this.origLimitExpireDate = origLimitExpireDate;
	}

	public BigDecimal getLimit() {
		return limit;
	}

	public void setLimit(BigDecimal limit) {
		this.limit = limit;
	}

	public BigDecimal getOrigLimit() {
		return origLimit;
	}

	public void setOrigLimit(BigDecimal origLimit) {
		this.origLimit = origLimit;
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
	
	
	
}
