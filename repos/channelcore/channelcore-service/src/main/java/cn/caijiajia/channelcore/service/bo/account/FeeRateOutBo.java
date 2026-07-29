package cn.caijiajia.channelcore.service.bo.account;

import cn.caijiajia.channelcore.facade.AbstractSerializable;

public class FeeRateOutBo extends AbstractSerializable{
	private static final long serialVersionUID = 374863498492408809L;
	/** 期数 **/
	private Integer stage ;
	/** <strong>实际月费率</strong>
	 *  * 月费率是通过 excel pmt公式计算得来
	 *  * 月费率不适用于对客展示
	 *  * 实际年化费率 = 实际月费率 * 12 * 1.8
	 *  **/
	private float feeRate;
	/** <strong>实际日费率</strong>
	 *  * 实际日费率 = 实际月费率 / 30
	 *  **/
	private float dayFeeRate;
	/** <strong>名义年化费率</strong>
	 *  * 对客展示年化费率
	 *  * 除以12展示月费率
	 *  **/
	private float annualFeeRate;
	
	public Integer getStage() {
		return stage;
	}
	public void setStage(Integer stage) {
		this.stage = stage;
	}
	public float getFeeRate() {
		return feeRate;
	}
	public void setFeeRate(float feeRate) {
		this.feeRate = feeRate;
	}
	public float getAnnualFeeRate() {
		return annualFeeRate;
	}
	public void setAnnualFeeRate(float annualFeeRate) {
		this.annualFeeRate = annualFeeRate;
	}
	public float getDayFeeRate() {
		return dayFeeRate;
	}
	public void setDayFeeRate(float dayFeeRate) {
		this.dayFeeRate = dayFeeRate;
	}
	public FeeRateOutBo(Integer stage, float feeRate, float dayFeeRate, float annualFeeRate) {
		super();
		this.stage = stage;
		this.feeRate = feeRate;
		this.dayFeeRate = dayFeeRate;
		this.annualFeeRate = annualFeeRate;
	}
	public FeeRateOutBo() {
		super();
	}
}
