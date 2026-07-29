package cn.sunline.cls.base.service.api.comm.param.proto;

import cn.sunline.cls.param.enums.BucketRadix;
import cn.sunline.cls.param.enums.ChargeFeeMethod;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonProperty;


/** 
 * 接口手续费定义
 * 
 * @author Lisy
 * @date 2017年3月15日
 * @version 1.0 
 */
@ApiModel(value="接口手续费定义")
public class ChargeFeeDefItem {
	
	/**
	 * 手续费代码
	 */
	@ApiModelProperty(value="手续费代码")
	@JsonProperty
	private String chargeFeeCd;
	
	/**
	 * 手续费收取方式
	 */
	@ApiModelProperty(value="手续费收取方式 S|生效时收取")
	@NotNull(message="手续费收取方式[chargeFeeMethod]不能为空")
	@JsonProperty
	private ChargeFeeMethod chargeFeeMethod;
	/**
	 * 手续费基数
	 */
	@ApiModelProperty(value="手续费基数 INIT_PRIN|总本金 REMAIN_PRIN|未到期本金 OVER_DUE_PRIN|逾期本金 UNPAID_PRIN|未还总本金 SCHD_PRIN|当期应还本金 SCHD_PRIN_INT|当期应还本息 CTD_PRIN|当期未还本金 CTD_PRIN_INT|当期未还本息 CTD_PRIN_INT_FEE|当期未还本息费 ZERO|无")
	@NotNull(message="手续费基数[chargeFeeRadix]不能为空")
	@JsonProperty
	private BucketRadix chargeFeeRadix;
	/**
	 * 手续费率
	 */
	@ApiModelProperty(value="手续费率")
	@NotNull(message="手续费率[chargeFeeRate]不能为空")
	@DecimalMin(value="0", inclusive=true, message="手续费率[chargeFeeRate]应不小于0")
	@JsonProperty
	private BigDecimal chargeFeeRate;
	/**
	 * 手续费附加费
	 */
	@ApiModelProperty(value="手续费附加费")
	@NotNull(message="手续费附加费[chargeFeeVal]不能为空")
	@DecimalMin(value="0", inclusive=true, message="手续费附加费[chargeFeeVal]应不小于0")
	@JsonProperty
	private BigDecimal chargeFeeVal;
	
	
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
	public BigDecimal getChargeFeeVal() {
		return chargeFeeVal;
	}
	public void setChargeFeeVal(BigDecimal chargeFeeVal) {
		this.chargeFeeVal = chargeFeeVal;
	}
	public String getChargeFeeCd() {
		return chargeFeeCd;
	}
	public void setChargeFeeCd(String chargeFeeCd) {
		this.chargeFeeCd = chargeFeeCd;
	}
}
