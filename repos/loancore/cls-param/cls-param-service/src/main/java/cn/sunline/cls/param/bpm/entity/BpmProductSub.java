package cn.sunline.cls.param.bpm.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.enums.RatePeriod;
import cn.sunline.cls.param.enums.RepayMethod;
import cn.sunline.common.annotation.paramdef.PropertyInfo;
import cn.sunline.common.enums.Indicator;

/**
 * 贷款子产品
 *
 * @author yuyang
 */
public class BpmProductSub implements Serializable {
	/******************** 基础信息 ********************/
	public  String advSettleFeeDef_capCharge;

	/**
	 * 子产品编号
	 */
	@PropertyInfo(name="子产品编号", length=8)
	public String productSubCd;

	/**
	 * 子产品名称
	 */
	@PropertyInfo(name="子产品名称", length=40)
	public String productSubName;

	/**
	 * 描述
	 */
	@PropertyInfo(name="描述", length = 40)
	public String description;

	/**
	 * 还款方式
	 */
	@PropertyInfo(name="还款方式", length=2)
	public RepayMethod repayMethod;

	/**
	 * 期数
	 * </br>一个周期由{@link cn.sunline.cls.param.def.Product #cycleType}和{@link Product #cycleInterval} 决定
	 */
	@PropertyInfo(name="期数", length=2)
	public Integer cycleCnt;

	/**
	 * 金额上限
	 * </br>金额区间排他校验
	 */
	@PropertyInfo(name="金额上限", length=15, precision=2)
	public BigDecimal maxAmt;

	/**
	 * 金额下限
	 * </br>金额区间排他校验
	 */
	@PropertyInfo(name="金额下限", length=15, precision=2)
	public BigDecimal minAmt;

	



	/******************** 利率信息 ********************/

	/**
	 * 基准利率单位
	 */
	@PropertyInfo(name="基准利率单位", length=1)
	public RatePeriod interestRatePeriod;

	/**
	 * 默认基准利率
	 */
	@PropertyInfo(name="默认基准利率", length=12, precision=8)
	public BigDecimal interestRate;

	/**
	 * 默认罚息利率
	 */
	@PropertyInfo(name="默认罚息利率", length=12, precision=8)
	public BigDecimal penaltyRate;


	/******************** 费项定价 ********************/

	/**
	 * 提前结清手续费
	 * 若需扩展为每期差异收费, 只需将引用调整为Map
	 */
    @PropertyInfo(name = "advSettleFeeDef")
	public BpmChargeFeeDef advSettleFeeDef;

    /**
     * 产品状态，停用，启用标识
     */
    @PropertyInfo(name = "status")
    public Indicator status;

    /**
     * 还款免息标识
     */
    @PropertyInfo(name="还款免息标识", length=1)
    public Indicator repayFreeIntInd;

    public Indicator getRepayFreeIntInd() {
        return repayFreeIntInd;
    }

    public void setRepayFreeIntInd(Indicator repayFreeIntInd) {
        this.repayFreeIntInd = repayFreeIntInd;
    }

    public Date getStartDate() {
        return startDate;
    }

    public void setStartDate(Date startDate) {
        this.startDate = startDate;
    }

    public Date getEndDate() {
        return endDate;
    }

    public void setEndDate(Date endDate) {
        this.endDate = endDate;
    }

    /**
     * 起始日期(当天有效)
     */
    @PropertyInfo(name="起始日期", length=8)
    public Date startDate;

    /**
     * 截止日期(次日失效)
     */
    @PropertyInfo(name="截止日期", length=8)
    public Date endDate;


    public Indicator getStatus() {
        return status;
    }

    public void setStatus(Indicator status) {
        this.status = status;
    }

    public String getAdvSettleFeeDef_capCharge() {
		return advSettleFeeDef_capCharge;
	}


	public void setAdvSettleFeeDef_capCharge(String advSettleFeeDef_capCharge) {
		this.advSettleFeeDef_capCharge = advSettleFeeDef_capCharge;
	}


	public String getProductSubCd() {
		return productSubCd;
	}


	public void setProductSubCd(String productSubCd) {
		this.productSubCd = productSubCd;
	}


	public String getProductSubName() {
		return productSubName;
	}


	public void setProductSubName(String productSubName) {
		this.productSubName = productSubName;
	}


	public String getDescription() {
		return description;
	}


	public void setDescription(String description) {
		this.description = description;
	}


	public RepayMethod getRepayMethod() {
		return repayMethod;
	}


	public void setRepayMethod(RepayMethod repayMethod) {
		this.repayMethod = repayMethod;
	}


	public Integer getCycleCnt() {
		return cycleCnt;
	}


	public void setCycleCnt(Integer cycleCnt) {
		this.cycleCnt = cycleCnt;
	}


	public BigDecimal getMaxAmt() {
		return maxAmt;
	}


	public void setMaxAmt(BigDecimal maxAmt) {
		this.maxAmt = maxAmt;
	}


	public BigDecimal getMinAmt() {
		return minAmt;
	}


	public void setMinAmt(BigDecimal minAmt) {
		this.minAmt = minAmt;
	}


	public RatePeriod getInterestRatePeriod() {
		return interestRatePeriod;
	}


	public void setInterestRatePeriod(RatePeriod interestRatePeriod) {
		this.interestRatePeriod = interestRatePeriod;
	}


	public BigDecimal getInterestRate() {
		return interestRate;
	}


	public void setInterestRate(BigDecimal interestRate) {
		this.interestRate = interestRate;
	}


	public BigDecimal getPenaltyRate() {
		return penaltyRate;
	}


	public void setPenaltyRate(BigDecimal penaltyRate) {
		this.penaltyRate = penaltyRate;
	}


	public BpmChargeFeeDef getAdvSettleFeeDef() {
		return advSettleFeeDef;
	}


	public void setAdvSettleFeeDef(BpmChargeFeeDef advSettleFeeDef) {
		this.advSettleFeeDef = advSettleFeeDef;
	}

}
