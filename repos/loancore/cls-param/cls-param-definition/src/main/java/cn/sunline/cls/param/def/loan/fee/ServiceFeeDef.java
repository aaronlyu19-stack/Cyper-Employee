package cn.sunline.cls.param.def.loan.fee;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import cn.sunline.cls.param.enums.*;
import cn.sunline.common.annotation.paramdef.PropertyInfo;
import cn.sunline.common.enums.Indicator;

/**
 * 服务费定义
 * 
 * @author yuyang
 */
public class ServiceFeeDef implements Serializable {
	private static final long serialVersionUID = -2512274553302129422L;
	
	/**
	 * 服务费代码
	 */
	@PropertyInfo(name = "服务费代码", length = 40)
	public String serviceFeeCd;
	
	/**
	 * 服务费名称
	 */
	@PropertyInfo(name = "服务费名称", length = 40)
	public String serviceFeeName;
	
	/**
	 * 描述
	 */
	@PropertyInfo(name = "描述", length = 40)
	public String description;
	
	/**
	 * 服务费收取方式
	 */
	@PropertyInfo(name="服务费收取方式", length=1)
	public LoanFeeMethod serviceFeeMethod;
	
	/**
	 * 按差额收取
	 */
	@PropertyInfo(name="按差额收取", length=1)
	public Indicator isNetting;
	
	/**
	 * 按实际天数计算费用
	 */
	@PropertyInfo(name="按实际天数计算费用", length=1)
	public Indicator isActualDaysServiceFee;
	
	/**
	 * 每期服务费基数
	 */
	@PropertyInfo(name="服务费基数", length=20)
	public BucketRadix serviceFeeRadix;
	
	/**
	 * 每期费率
	 */
	@PropertyInfo(name="费率", length=12, precision=8)
	public BigDecimal serviceFeeRate;
	
	/**
	 * 每期附加费
	 */
	@PropertyInfo(name="附加费", length=15, precision=2)
	public BigDecimal serviceFeeVal;

    public String getChargeByDifference() {
        return chargeByDifference;
    }

    public void setChargeByDifference(String chargeByDifference) {
        this.chargeByDifference = chargeByDifference;
    }

    @PropertyInfo(name="按差价抽取")
	public String chargeByDifference;

	/**
	 * 担保费率上限
	 */
	@PropertyInfo(name="担保费率上限", length=1)
	public UpperLimitOfRate upperLimitOfRate;

	/**
	 * 担保费计算标准
	 */
	@PropertyInfo(name="担保费计算标准", length=3)
	public RateCalculationStandard rateCalculationStandard;

	/**
	 * 生效时间
	 */
	@PropertyInfo(name="起始日期", length=14)
	public Date startDate;

	public UpperLimitOfRate getUpperLimitOfRate() {
		return upperLimitOfRate;
	}

	public void setUpperLimitOfRate(UpperLimitOfRate upperLimitOfRate) {
		this.upperLimitOfRate = upperLimitOfRate;
	}

	public RateCalculationStandard getRateCalculationStandard() {
		return rateCalculationStandard;
	}

	public void setRateCalculationStandard(RateCalculationStandard rateCalculationStandard) {
		this.rateCalculationStandard = rateCalculationStandard;
	}

	public Date getStartDate() {
		return startDate;
	}

	public void setStartDate(Date startDate) {
		this.startDate = startDate;
	}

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

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public LoanFeeMethod getServiceFeeMethod() {
		return serviceFeeMethod;
	}

	public void setServiceFeeMethod(LoanFeeMethod serviceFeeMethod) {
		this.serviceFeeMethod = serviceFeeMethod;
	}

	public Indicator getIsNetting() {
		return isNetting;
	}

	public void setIsNetting(Indicator isNetting) {
		this.isNetting = isNetting;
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

	public Indicator getIsActualDaysServiceFee() {
		return isActualDaysServiceFee;
	}

	public void setIsActualDaysServiceFee(Indicator isActualDaysServiceFee) {
		this.isActualDaysServiceFee = isActualDaysServiceFee;
	}
	
}
