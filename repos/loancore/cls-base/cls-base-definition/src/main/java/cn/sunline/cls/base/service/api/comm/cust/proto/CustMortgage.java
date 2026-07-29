package cn.sunline.cls.base.service.api.comm.cust.proto;

import cn.sunline.cls.param.enums.MortgageType;

import javax.validation.constraints.Digits;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * 抵质押信息
 * 
 * @author Lisy
 * @date 2017年5月8日
 * @version 1.0
 */
public class CustMortgage implements Serializable{
	private static final long serialVersionUID = 1L;
	/**
	 * 抵押物类型
	 */
	@JsonProperty
	protected MortgageType mortType;
	/**
	 * 抵质押方式
	 */
	@JsonProperty
	protected String mortMethod;
	/**
	 * 抵质押性质
	 */
	@JsonProperty
	protected String mortProperty;
	/**
	 * 抵押状态
	 */
	@JsonProperty
	protected String mortStauts;
	/**
	 * 抵质押有效期
	 */
	@JsonProperty
	protected Date mortValidDate;
	/**
	 * 资产名称
	 */
	@JsonProperty
	protected String assetName;
	/**
	 * 资产权证编号
	 */
	@JsonProperty
	protected String assetId;
	/**
	 * 资产估值
	 */
	@JsonProperty
	protected BigDecimal assetValuation;
	/**
	 * 授权比例
	 */
	@Digits(integer = 10, fraction = 6)
	@JsonProperty
	protected BigDecimal authRate;
	/**
	 * 服务网点编号
	 */
	@JsonProperty
	protected String serveId;
	/**
	 * 服务网点名称
	 */
	@JsonProperty
	protected String serveName;
	public MortgageType getMortType() {
		return mortType;
	}
	public String getMortMethod() {
		return mortMethod;
	}
	public String getMortProperty() {
		return mortProperty;
	}
	public String getMortStauts() {
		return mortStauts;
	}
	public Date getMortValidDate() {
		return mortValidDate;
	}
	public String getAssetName() {
		return assetName;
	}
	public String getAssetId() {
		return assetId;
	}
	public BigDecimal getAssetValuation() {
		return assetValuation;
	}
	public BigDecimal getAuthRate() {
		return authRate;
	}
	public String getServeId() {
		return serveId;
	}
	public String getServeName() {
		return serveName;
	}
	public void setMortType(MortgageType mortType) {
		this.mortType = mortType;
	}
	public void setMortMethod(String mortMethod) {
		this.mortMethod = mortMethod;
	}
	public void setMortProperty(String mortProperty) {
		this.mortProperty = mortProperty;
	}
	public void setMortStauts(String mortStauts) {
		this.mortStauts = mortStauts;
	}
	public void setMortValidDate(Date mortValidDate) {
		this.mortValidDate = mortValidDate;
	}
	public void setAssetName(String assetName) {
		this.assetName = assetName;
	}
	public void setAssetId(String assetId) {
		this.assetId = assetId;
	}
	public void setAssetValuation(BigDecimal assetValuation) {
		this.assetValuation = assetValuation;
	}
	public void setAuthRate(BigDecimal authRate) {
		this.authRate = authRate;
	}
	public void setServeId(String serveId) {
		this.serveId = serveId;
	}
	public void setServeName(String serveName) {
		this.serveName = serveName;
	}
}
