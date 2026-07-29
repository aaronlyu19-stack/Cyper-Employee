package cn.sunline.cls.base.service.api.tnq.proto;

import java.math.BigDecimal;

import cn.sunline.rpc.common.txn.process.RespInfo;

import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * 额度查询返回体
 * @author chenpengyu 13526652680
 * 2017年3月16日 下午6:08:24
 */
public class TNQLimitResp extends RespInfo {
	private static final long serialVersionUID = 1L;
	
	/**
	 * 总额度
	 */
	@JsonProperty
	private BigDecimal totLimit;
	
	/**
	 * 可用额度
	 */
	@JsonProperty
	private BigDecimal otbLimit;
	
	/**
	 * 冻结额度
	 */
	@JsonProperty
	private BigDecimal frozenLimit;
	
	/**
	 * 额度有效期
	 */
	@JsonProperty
	private String limitExpireDate;
	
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
	 * 产品组编号
	 */
	@JsonProperty
	private String productGroupCd;
	
	/**
	 * 产品编号
	 */
	@JsonProperty
	private String productCd;

	public BigDecimal getTotLimit() {
		return totLimit;
	}

	public void setTotLimit(BigDecimal totLimit) {
		this.totLimit = totLimit;
	}

	public BigDecimal getOtbLimit() {
		return otbLimit;
	}

	public void setOtbLimit(BigDecimal otbLimit) {
		this.otbLimit = otbLimit;
	}

	public BigDecimal getFrozenLimit() {
		return frozenLimit;
	}

	public void setFrozenLimit(BigDecimal frozenLimit) {
		this.frozenLimit = frozenLimit;
	}

	public String getLimitExpireDate() {
		return limitExpireDate;
	}

	public void setLimitExpireDate(String limitExpireDate) {
		this.limitExpireDate = limitExpireDate;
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
