package cn.sunline.feignclient.model.tnq;

import java.math.BigDecimal;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.cls.param.enums.BucketRadix;
import cn.sunline.cls.param.enums.LoanFeeMethod;


/** 
 * 接口服务费定义
 * 
 * @author Lisy
 * @date 2017年3月15日
 * @version 1.0
 */
public class ServiceFeeDefItemFeign {
	/**
	 * 服务费代码
	 */
	@JsonProperty
	private String serviceFeeCd;
	/**
	 * 服务费描述
	 */
	@JsonProperty
	private String serviceFeeDescription;
	/**
	 * 服务费名称
	 */
	@JsonProperty
	private String serviceFeeName;
	/**
	 * 服务费收取方式
	 */
	@NotNull(message="服务费收取方式[serviceFeeMethod]不能为空")
	@JsonProperty
	private LoanFeeMethod serviceFeeMethod;
	/**
	 * 服务费基数
	 */
	@NotNull(message="服务费基数[serviceFeeRadix]不能为空")
	@JsonProperty
	private BucketRadix serviceFeeRadix;
	/**
	 * 费率
	 */
	@NotNull(message="费率[serviceFeeRate]不能为空")
	@DecimalMin(value="0", inclusive=true, message="费率[serviceFeeRate]应不小于0")
	@JsonProperty
	private BigDecimal serviceFeeRate;
	/**
	 * 附加费
	 */
	@NotNull(message="附加费[serviceFeeVal]不能为空")
	@DecimalMin(value="0", inclusive=true, message="附加费[serviceFeeVal]应不小于0")
	@JsonProperty
	private Integer serviceFeeVal;
	
	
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
	public Integer getServiceFeeVal() {
		return serviceFeeVal;
	}
	public void setServiceFeeVal(Integer serviceFeeVal) {
		this.serviceFeeVal = serviceFeeVal;
	}
	public String getServiceFeeDescription() {
		return serviceFeeDescription;
	}
	public void setServiceFeeDescription(String serviceFeeDescription) {
		this.serviceFeeDescription = serviceFeeDescription;
	}
	
}
