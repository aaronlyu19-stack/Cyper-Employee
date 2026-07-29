package cn.sunline.cls.param.bpm.entity;

import java.io.Serializable;
import java.math.BigDecimal;

import cn.sunline.cls.param.enums.BucketRadix;
import cn.sunline.cls.param.enums.ChargeFeeMethod;
import cn.sunline.common.annotation.paramdef.PropertyInfo;
import cn.sunline.common.enums.Indicator;

/**
 * 手续费定义
 * 
 * @author yuyang
 */
public class BpmChargeFeeDef implements Serializable {

	/**
	 * 手续费收取方式
	 */
	@PropertyInfo(name="手续费收取方式", length=1)
	public ChargeFeeMethod chargeFeeMethod;
	
	/**
	 * 按IRR收取bpm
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


}
