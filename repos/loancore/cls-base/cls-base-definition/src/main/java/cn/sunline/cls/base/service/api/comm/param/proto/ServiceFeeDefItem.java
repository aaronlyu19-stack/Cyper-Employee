package cn.sunline.cls.base.service.api.comm.param.proto;

import java.math.BigDecimal;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.cls.param.enums.BucketRadix;
import cn.sunline.cls.param.enums.LoanFeeMethod;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;


/** 
 * 接口服务费定义
 * 
 * @author Lisy
 * @date 2017年3月15日
 * @version 1.0
 */
@ApiModel(value="贷款服务费定义")
public class ServiceFeeDefItem {
	/**
	 * 服务费代码
	 */
	@ApiModelProperty(value="服务费代码")
	@JsonProperty
	private String serviceFeeCd;
	/**
	 * 服务费描述
	 */
	@ApiModelProperty(value="服务费描述")
	@JsonProperty
	private String serviceFeeDescription;
	/**
	 * 服务费名称
	 */
	@ApiModelProperty(value="服务费名称")
	@JsonProperty
	private String serviceFeeName;
	/**
	 * 服务费收取方式
	 */
	@ApiModelProperty(value="服务费收取方式 F|首期收取 T|每期收取")
	@NotNull(message="服务费收取方式[serviceFeeMethod]不能为空")
	@JsonProperty
	private LoanFeeMethod serviceFeeMethod;
	/**
	 * 服务费基数
	 */
	@ApiModelProperty(value="服务费基数 INIT_PRIN|总本金 REMAIN_PRIN|未到期本金 OVER_DUE_PRIN|逾期本金 UNPAID_PRIN|未还总本金 SCHD_PRIN|当期应还本金 SCHD_PRIN_INT|当期应还本息 CTD_PRIN|当期未还本金 CTD_PRIN_INT|当期未还本息 CTD_PRIN_INT_FEE|当期未还本息费 ZERO|无")
	@NotNull(message="服务费基数[serviceFeeRadix]不能为空")
	@JsonProperty
	private BucketRadix serviceFeeRadix;
	/**
	 * 费率
	 */
	@ApiModelProperty(value="费率")
	@NotNull(message="费率[serviceFeeRate]不能为空")
	@DecimalMin(value="0", inclusive=true, message="费率[serviceFeeRate]应不小于0")
	@JsonProperty
	private BigDecimal serviceFeeRate;
	/**
	 * 附加费
	 */
	@ApiModelProperty(value="附加费")
	@NotNull(message="附加费[serviceFeeVal]不能为空")
	@DecimalMin(value="0", inclusive=true, message="附加费[serviceFeeVal]应不小于0")
	@JsonProperty
	private BigDecimal serviceFeeVal;
	
	
	public String getServiceFeeCd() {
		return serviceFeeCd;
	}
	public void setServiceFeeCd(String serviceFeeCd) {
		this.serviceFeeCd = serviceFeeCd;
	}
	public String getServiceFeeName() {
		return serviceFeeName;
	}
	public void setServiceFeeName(String serviceFeeName) {
		this.serviceFeeName = serviceFeeName;
	}
	public LoanFeeMethod getServiceFeeMethod() {
		return serviceFeeMethod;
	}
	public void setServiceFeeMethod(LoanFeeMethod serviceFeeMethod) {
		this.serviceFeeMethod = serviceFeeMethod;
	}
	public BucketRadix getServiceFeeRadix() {
		return serviceFeeRadix;
	}
	public void setServiceFeeRadix(BucketRadix serviceFeeRadix) {
		this.serviceFeeRadix = serviceFeeRadix;
	}
	public BigDecimal getServiceFeeRate() {
		return serviceFeeRate;
	}
	public void setServiceFeeRate(BigDecimal serviceFeeRate) {
		this.serviceFeeRate = serviceFeeRate;
	}
	public BigDecimal getServiceFeeVal() {
		return serviceFeeVal;
	}
	public void setServiceFeeVal(BigDecimal serviceFeeVal) {
		this.serviceFeeVal = serviceFeeVal;
	}
	public String getServiceFeeDescription() {
		return serviceFeeDescription;
	}
	public void setServiceFeeDescription(String serviceFeeDescription) {
		this.serviceFeeDescription = serviceFeeDescription;
	}
	
}
