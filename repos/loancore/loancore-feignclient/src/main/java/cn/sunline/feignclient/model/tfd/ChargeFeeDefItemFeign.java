package cn.sunline.feignclient.model.tfd;

import java.math.BigDecimal;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.cls.param.enums.BucketRadix;
import cn.sunline.cls.param.enums.ChargeFeeMethod;


/** 
 * 接口手续费定义
 * 
 * @author Lisy
 * @date 2017年3月15日
 * @version 1.0 
 */
public class ChargeFeeDefItemFeign {
	
	/**
	 * 手续费代码
	 */
	@JsonProperty
	private String chargeFeeCd;
	
	/**
	 * 手续费收取方式
	 */
	@NotNull(message="手续费收取方式[chargeFeeMethod]不能为空")
	@JsonProperty
	private ChargeFeeMethod chargeFeeMethod;
	/**
	 * 手续费基数
	 */
	@NotNull(message="手续费基数[chargeFeeRadix]不能为空")
	@JsonProperty
	private BucketRadix chargeFeeRadix;
	/**
	 * 手续费率
	 */
	@NotNull(message="手续费率[chargeFeeRate]不能为空")
	@DecimalMin(value="0", inclusive=true, message="手续费率[chargeFeeRate]应不小于0")
	@JsonProperty
	private BigDecimal chargeFeeRate;
	/**
	 * 手续费附加费
	 */
	@NotNull(message="手续费附加费[chargeFeeVal]不能为空")
	@DecimalMin(value="0", inclusive=true, message="手续费附加费[chargeFeeVal]应不小于0")
	@JsonProperty
	private Integer chargeFeeVal;
	
	
	public ChargeFeeMethod getChargeFeeMethod() {
		return chargeFeeMethod;
	}
	public void setChargeFeeMethod(ChargeFeeMethod chargeFeeMethod) {
		this.chargeFeeMethod = chargeFeeMethod;
	}
	public BucketRadix getChargeFeeRadix() {
		return chargeFeeRadix;
	}
	public void setChargeFeeRadix(BucketRadix chargeFeeRadix) {
		this.chargeFeeRadix = chargeFeeRadix;
	}
	public BigDecimal getChargeFeeRate() {
		return chargeFeeRate;
	}
	public void setChargeFeeRate(BigDecimal chargeFeeRate) {
		this.chargeFeeRate = chargeFeeRate;
	}
	public Integer getChargeFeeVal() {
		return chargeFeeVal;
	}
	public void setChargeFeeVal(Integer chargeFeeVal) {
		this.chargeFeeVal = chargeFeeVal;
	}
	public String getChargeFeeCd() {
		return chargeFeeCd;
	}
	public void setChargeFeeCd(String chargeFeeCd) {
		this.chargeFeeCd = chargeFeeCd;
	}
}
