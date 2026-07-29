package cn.sunline.cls.param.api.proto.param;

import java.math.BigDecimal;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;

import cn.sunline.cls.param.enums.BucketRadix;
import cn.sunline.cls.param.enums.LoanFeeMethod;

/** 
 * 接口服务费定义
 * 
 * @author Lisy
 * @date 2017年3月15日
 * @version 1.0
 */
public class ServiceFeeDefItem {
	/**
	 * 服务费代码
	 */
	private String serviceFeeCd;
	/**
	 * 服务费名称
	 */
	private String serviceFeeName;
	/**
	 * 服务费收取方式
	 */
	@NotNull(message="服务费收取方式[serviceFeeMethod]不能为空")
	private LoanFeeMethod serviceFeeMethod;
	/**
	 * 服务费基数
	 */
	@NotNull(message="服务费基数[serviceFeeRadix]不能为空")
	private BucketRadix serviceFeeRadix;
	/**
	 * 费率
	 */
	@NotNull(message="费率[serviceFeeRate]不能为空")
	@DecimalMin(value="0", inclusive=true, message="费率[serviceFeeRate]应不小于0")
	private BigDecimal serviceFeeRate;
	/**
	 * 附加费
	 */
	@NotNull(message="附加费[serviceFeeVal]不能为空")
	@DecimalMin(value="0", inclusive=true, message="附加费[serviceFeeVal]应不小于0")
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
	
}
