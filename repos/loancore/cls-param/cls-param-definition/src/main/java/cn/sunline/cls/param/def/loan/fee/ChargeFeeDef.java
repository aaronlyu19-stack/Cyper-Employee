package cn.sunline.cls.param.def.loan.fee;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import cn.sunline.cls.param.enums.*;
import cn.sunline.common.annotation.paramdef.PropertyInfo;
import cn.sunline.common.enums.Indicator;

/**
 * 手续费定义
 * 
 * @author yuyang
 */
public class ChargeFeeDef implements Serializable {

	/**
	 * 手续费收取方式
	 */
	@PropertyInfo(name="手续费收取方式", length=1)
	public ChargeFeeMethod chargeFeeMethod;
	
	/**
	 * 按IRR收取
	 */
	@PropertyInfo(name="按IRR收取", length=1)
	public Indicator chargeFeeIRRInd;
	
	/**
	 * 手续费基数
	 */
	@PropertyInfo(name="手续费基数", length=20)
	public BucketRadix chargeFeeRadix;
	
	/**
	 * 手续费比例
	 */
	@PropertyInfo(name="手续费比例", length=12, precision=8)
	public BigDecimal chargeFeeRate;
	
	/**
	 * 手续费附加费
	 */
	@PropertyInfo(name="手续费附加费", length=15, precision=2)
	public BigDecimal chargeFeeVal;
	
	/**
	 * 手续费最大金额
	 */
	@PropertyInfo(name="手续费最大金额", length=15, precision=2)
	public BigDecimal chargeFeeMaxAmt;
	
	/**
	 * 手续费最小金额
	 */
	@PropertyInfo(name="手续费最小金额", length=15, precision=2)
	public BigDecimal chargeFeeMinAmt;

	/**
	 * 结清计算方式
	 */
	@PropertyInfo(name="结清计算方式", length=3)
	public SettlementCalculationMethod settlementCalculationMethod;

	/**
	 * 费用挡板类型
	 */
	@PropertyInfo(name="费用挡板类型", length=3)
	public CostBaffleType costBaffleType;

	/**
	 * 费用挡板上限
	 */
	@PropertyInfo(name="费用挡板上限", length=1)
	public CostBaffleLimit costBaffleLimit;

	/**
	 * 费用挡板费率
	 */
	@PropertyInfo(name="费用挡板费率", length=15, precision=2)
	public BigDecimal costBaffleRate;

	/**
	 * 多收退款
	 */
	@PropertyInfo(name="多收退款", length=1)
	public Indicator overchargeRefund;

	/**
	 * 最低退款金额
	 */
	@PropertyInfo(name="最低退款金额", length=15, precision=2)
	public BigDecimal MinRefundAmount;

	/**
	 * 生效时间
	 */
	@PropertyInfo(name="起始日期", length=14)
	public Date startDate;

	public BigDecimal getChargeFeeMaxAmt() {
		return chargeFeeMaxAmt;
	}

	public void setChargeFeeMaxAmt(BigDecimal chargeFeeMaxAmt) {
		this.chargeFeeMaxAmt = chargeFeeMaxAmt;
	}

	public BigDecimal getChargeFeeMinAmt() {
		return chargeFeeMinAmt;
	}

	public void setChargeFeeMinAmt(BigDecimal chargeFeeMinAmt) {
		this.chargeFeeMinAmt = chargeFeeMinAmt;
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

	public BigDecimal getCostBaffleRate() {
		return costBaffleRate;
	}

	public void setCostBaffleRate(BigDecimal costBaffleRate) {
		this.costBaffleRate = costBaffleRate;
	}

	public Indicator getOverchargeRefund() {
		return overchargeRefund;
	}

	public void setOverchargeRefund(Indicator overchargeRefund) {
		this.overchargeRefund = overchargeRefund;
	}

	public BigDecimal getMinRefundAmount() {
		return MinRefundAmount;
	}

	public void setMinRefundAmount(BigDecimal minRefundAmount) {
		MinRefundAmount = minRefundAmount;
	}

	public Date getStartDate() {
		return startDate;
	}

	public void setStartDate(Date startDate) {
		this.startDate = startDate;
	}

	public Indicator getChargeFeeIRRInd() {
		return chargeFeeIRRInd;
	}

	public void setChargeFeeIRRInd(Indicator chargeFeeIRRInd) {
		this.chargeFeeIRRInd = chargeFeeIRRInd;
	}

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
	
}
