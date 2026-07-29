package cn.sunline.cls.param.def;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import cn.sunline.cls.param.enums.CostBaffleLimit;
import cn.sunline.cls.param.enums.CostBaffleType;
import cn.sunline.cls.param.enums.OmnibusFeeType;
import cn.sunline.cls.param.enums.RateCalculationStandard;
import cn.sunline.cls.param.enums.SettlementCalculationMethod;
import cn.sunline.cls.param.enums.UpperLimitOfRate;
import cn.sunline.common.annotation.paramdef.PropertyInfo;
import cn.sunline.common.enums.Indicator;

/**
 * 综合费用详情
 * 
 * @author tzx
 */
public class OmnibusFeeDetails implements Serializable {
	private static final long serialVersionUID = -7173329801729058383L;

	/**
	 * 费用类型
	 */
	@PropertyInfo(name="费用类型", length=15)
	public OmnibusFeeType omnibusFeeType;

	/**
	 * 费率上限
	 */
	@PropertyInfo(name = "费率上限", length = 12)
	public UpperLimitOfRate upperLimitOfRate;

	/**
	 * 费率计算标准
	 */
	@PropertyInfo(name = "费率计算标准", length = 12)
	public RateCalculationStandard rateCalculationStandard;

	/**
	 * 结清计算方式
	 */
	@PropertyInfo(name = "结清计算方式", length = 12)
	public SettlementCalculationMethod settlementCalculationMethod;

	/**
	 * 挡板类型
	 */
	@PropertyInfo(name = "挡板类型", length = 12)
	public CostBaffleType costBaffleType;

	/**
	 * 挡板上限
	 */
	@PropertyInfo(name = "挡板上限", length = 12)
	public CostBaffleLimit costBaffleLimit;

	/**
	 * 每期费率
	 */
	@PropertyInfo(name="费率", length=12, precision=8)
	public BigDecimal serviceFeeRate;

	/**
	 * 多收退款
	 */
	@PropertyInfo(name="多收退款", length=1)
	public Indicator overchargeRefund;

	/**
	 * 最低退款金额
	 */
	@PropertyInfo(name="最低退款金额", length=15, precision=2)
	public BigDecimal minRefundAmount;

	/**
	 * 生效时间
	 */
	@PropertyInfo(name = "生效时间", length = 12)
	public Date startDate;

	public OmnibusFeeType getOmnibusFeeType() {
		return omnibusFeeType;
	}

	public void setOmnibusFeeType(OmnibusFeeType omnibusFeeType) {
		this.omnibusFeeType = omnibusFeeType;
	}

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

	public SettlementCalculationMethod getSettlementCalculationMethod() {
		return settlementCalculationMethod;
	}

	public void setSettlementCalculationMethod(SettlementCalculationMethod settlementCalculationMethod) {
		this.settlementCalculationMethod = settlementCalculationMethod;
	}

	public CostBaffleType getCostBaffleType() {
		return costBaffleType;
	}

	public void setCostBaffleType(CostBaffleType costBaffleType) {
		this.costBaffleType = costBaffleType;
	}

	public CostBaffleLimit getCostBaffleLimit() {
		return costBaffleLimit;
	}

	public void setCostBaffleLimit(CostBaffleLimit costBaffleLimit) {
		this.costBaffleLimit = costBaffleLimit;
	}

	public BigDecimal getServiceFeeRate() {
		return serviceFeeRate;
	}

	public void setServiceFeeRate(BigDecimal serviceFeeRate) {
		this.serviceFeeRate = serviceFeeRate;
	}

	public Indicator getOverchargeRefund() {
		return overchargeRefund;
	}

	public void setOverchargeRefund(Indicator overchargeRefund) {
		this.overchargeRefund = overchargeRefund;
	}

	public BigDecimal getMinRefundAmount() {
		return minRefundAmount;
	}

	public void setMinRefundAmount(BigDecimal minRefundAmount) {
		this.minRefundAmount = minRefundAmount;
	}

	public Date getStartDate() {
		return startDate;
	}

	public void setStartDate(Date startDate) {
		this.startDate = startDate;
	}
}
