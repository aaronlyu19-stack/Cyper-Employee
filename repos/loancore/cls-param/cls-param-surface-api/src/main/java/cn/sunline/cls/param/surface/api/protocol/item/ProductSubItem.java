package cn.sunline.cls.param.surface.api.protocol.item;

import java.io.Serializable;
import java.util.Date;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonFormat;

import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.enums.RepayMethod;
import cn.sunline.common.annotation.paramdef.PropertyInfo;
import cn.sunline.common.enums.Indicator;

/**
 * 产品定义
 * 
 * @author chenyy
 */
public class ProductSubItem implements Serializable {
	public static final long serialVersionUID=9132406689211709311L;
	
/******************** 基础信息 ********************/
    private Boolean  advSettleFeeDef_capCharge;


    public Boolean getAdvSettleFeeDef_capCharge() {
        return advSettleFeeDef_capCharge;
    }

    public void setAdvSettleFeeDef_capCharge(Boolean advSettleFeeDef_capCharge) {
        this.advSettleFeeDef_capCharge = advSettleFeeDef_capCharge;
    }

    private String productCd;
	
	/**
	 * 子产品编号
	 */
	@PropertyInfo(name="子产品编号", length=8)
	private String productSubCd;
	
	/**
	 * 子产品名称
	 */
	@PropertyInfo(name="子产品名称", length=40)
	private String productSubName;
	/**
	 * 周期还本比例
	 * 分期还本 {@link cn.sunline.cls.param.enums.RepayMethod}
	 */
	@PropertyInfo(name="周期还本比例")
	public String cyclePrinRateMaps;
	/**
	 * 描述
	 */
	@PropertyInfo(name="描述", length = 40)
	private String description;
	
	/**
	 * 还款方式
	 */
	public String repayMethod;

	/**
	 * 还款免息标识
	 */
	@PropertyInfo(name="还款免息标识", length = 2)
	private Indicator repayFreeIntInd;

	//优惠期限类型")
	private String repFreePeriodType;
	//优惠期限期数")
	private Integer repFreePeriodValue;

	public Indicator getRepayFreeIntInd() {
		return repayFreeIntInd;
	}

	public void setRepayFreeIntInd(Indicator repayFreeIntInd) {
		this.repayFreeIntInd = repayFreeIntInd;
	}

	public String getRepFreePeriodType() {
		return repFreePeriodType;
	}

	public void setRepFreePeriodType(String repFreePeriodType) {
		this.repFreePeriodType = repFreePeriodType;
	}

	public Integer getRepFreePeriodValue() {
		return repFreePeriodValue;
	}

	public void setRepFreePeriodValue(Integer repFreePeriodValue) {
		this.repFreePeriodValue = repFreePeriodValue;
	}

	/**
	 * 期数
	 * </br>一个周期由{@link Product #cycleType}和{@link Product #cycleInterval} 决定
	 */
	@PropertyInfo(name="期数", length=2)
	private Integer cycleCnt;

	/**
	 * 周期间隔
	 * 周期间隔类型是子产品自定义时
	 */
	@PropertyInfo(name="周期间隔", length=2)
	public Integer cycleIntervalValue;


	/**
	 * 金额上限
	 * </br>金额区间排他校验
	 */
	@PropertyInfo(name="金额上限", length=15, precision=2)
	private String maxAmt;
	
	/**
	 * 金额下限
	 * </br>金额区间排他校验
	 */
	@PropertyInfo(name="金额下限", length=15, precision=2)
	private String minAmt;
	
	/**
	 * 标签
	 */
	@PropertyInfo(name="标签", length=40)
	private String tag;
	
	/**
     * 周期间隔范围
     * 一次性还本付息 {@link #repayMethod}
     */
    @PropertyInfo(name="周期间隔范围下限", length=2)
    public Integer cycleIntervalMin;
    
    /**
     * 周期间隔范围
     * 一次性还本付息 {@link #repayMethod}
     */
    @PropertyInfo(name="周期间隔范围上限", length=2)
    public Integer cycleIntervalMax;
	
	/******************** 使用门槛 ********************/
	/**
	 * 是否启用
	 */
	@PropertyInfo(name="是否启用", length=1)
	public String status;
	
	/**
	 * 起始日期(当天有效)
	 */
	@PropertyInfo(name="起始日期", length=8)
	private String startDate;
	
	/**
	 * 截止日期(次日失效)
	 */
	@PropertyInfo(name="截止日期", length=8)
	private String endDate;
	
	/******************** 利率信息 ********************/

	/**
	 * 基准利率单位
	 */
	@PropertyInfo(name="基准利率单位", length=1)
	private String interestRatePeriod;
	/**
	 * 默认基准利率
	 */
	@PropertyInfo(name="默认基准利率", length=12, precision=8)
	private String interestRate;
	
	/**
	 * 默认罚息利率
	 */
	@PropertyInfo(name="默认罚息利率", length=12, precision=8)
	private String penaltyRate;
	
	/**
	 * 升档罚息利率
	 */
	@PropertyInfo(name="升档罚息利率", length=12, precision=8)
	private String penaltyUpRate;
	
	/**
	 * 罚息升档利率
	 */
	@PropertyInfo(name="升档罚息利率", length=12, precision=8)
	private String penaltyUpValue;
	
	/**
	 * 默认挪用罚息利率
	 */
	@PropertyInfo(name="默认挪用罚息利率", length=12, precision=8)
	private String penaltyPurposeRate;
	
	/**
	 * 按实际天数计算利息
	 */
	@PropertyInfo(name="按实际天数计算利息", length=1)
	public Map<RepayMethod, Indicator> isActualDaysInterestMap;
	
	public Map<RepayMethod, Indicator> getIsActualDaysInterestMap() {
		return isActualDaysInterestMap;
	}

	public void setIsActualDaysInterestMap(Map<RepayMethod, Indicator> isActualDaysInterestMap) {
		this.isActualDaysInterestMap = isActualDaysInterestMap;
	}

	/**
	 * 灵活包折扣比率
	 * 必输
	 * 0 不收取，1 不打折扣
	 */
	public String GuaranteeFeeRate;

    public Boolean getChargeByDifference() {
        return chargeByDifference;
    }

    public void setChargeByDifference(Boolean chargeByDifference) {
        this.chargeByDifference = chargeByDifference;
    }

    @PropertyInfo(name="按差价抽取")
    public Boolean chargeByDifference;
	/**
	 * 默认复利利率
	 */
	private String compoundRate;


	private String proflag;

	public String getProflag() {
		return proflag;
	}

	public void setProflag(String proflag) {
		this.proflag = proflag;
	}

	/*private String setupFeeDef_chargeFeeMethod;
	
	private String setupFeeDef_chargeFeeRadix;
	
	private String setupFeeDef_chargeFeeRate;
	
	private String setupFeeDef_chargeFeeVal;*/
	
	private String withdrawFeeDef_chargeFeeMethod;
	
	private String withdrawFeeDef_chargeFeeRadix;
	
	private String withdrawFeeDef_chargeFeeRate;
	
	private String withdrawFeeDef_chargeFeeVal;	
	
	private String broadenFeeDef_chargeFeeMethod;
	
	private String broadenFeeDef_chargeFeeRadix;
	
	private String broadenFeeDef_chargeFeeRate;
	
	private String broadenFeeDef_chargeFeeVal;
	
	private String cycleDayChangeFeeDef_chargeFeeMethod;
	
	private String cycleDayChangeFeeDef_chargeFeeRadix;
	
	private String cycleDayChangeFeeDef_chargeFeeRate;
	
	private String cycleDayChangeFeeDef_chargeFeeVal;
	
	private String extendFeeDef_chargeFeeMethod;
	
	private String extendFeeDef_chargeFeeRadix;
	
	private String extendFeeDef_chargeFeeRate;
	
	private String extendFeeDef_chargeFeeVal;
	
	private String shortenFeeDef_chargeFeeMethod;
	
	private String shortenFeeDef_chargeFeeRadix;
	
	private String shortenFeeDef_chargeFeeRate;
	
	private String shortenFeeDef_chargeFeeVal;
	
	private String shrinkFeeDef_chargeFeeMethod;
	
	private String shrinkFeeDef_chargeFeeRadix;
	
	private String shrinkFeeDef_chargeFeeRate;
	
	private String shrinkFeeDef_chargeFeeVal;
	
	private String advSettleFeeDef_chargeFeeMethod;
	
	private String advSettleFeeDef_chargeFeeRadix;
	
	private String advSettleFeeDef_chargeFeeRate;
	
	private String advSettleFeeDef_chargeFeeVal;
	
	private String returnFeeDef_chargeFeeMethod;
	
	private String returnFeeDef_chargeFeeRadix;
	
	private String returnFeeDef_chargeFeeRate;
	
	private String returnFeeDef_chargeFeeVal;
	
	private String loanServFeeDef_serviceFeeCd;

	private String loanServFeeDef_description;

	private String loanServFeeDef_serviceFeeMethod;

	private String loanServFeeDef_serviceFeeRadix;
	
	private String loanServFeeDef_serviceFeeRate;

	private String loanServFeeDef_serviceFeeVal;
	
	private String termServFeeDef_serviceFeeCd;

	private String termServFeeDef_description;	

	private String termServFeeDef_serviceFeeMethod;

	private String termServFeeDef_serviceFeeRadix;
	
	private String termServFeeDef_serviceFeeRate;
	
	private String termServFeeDef_serviceFeeVal;
	
	private String GuaranteeFeeDef_serviceFeeCd;

	private String GuaranteeFeeDef_description;	

	private String GuaranteeFeeDef_serviceFeeMethod;

	private String GuaranteeFeeDef_serviceFeeRadix;
	
	private String GuaranteeFeeDef_serviceFeeRate;
	
	private String GuaranteeFeeDef_serviceFeeVal;
	
	private String lateFeeDef_tolerAmt;

	private String lateFeeDef_lateFeeRadix;
	
	private String lateFeeDef_lateFeeRate;
	
	private String lateFeeDef_lateFeeVal;
	
	private String lateFeeDef_maxAmt;
	
	private String lateFeeDef_minAmt;
	//罚金
	private String mulctTableCd;
	
	private String stampTaxDef_serviceFeeCd;
	
	private String stampTaxDef_description;
	
	private String stampTaxDef_serviceFeeMethod;
	
	private String stampTaxDef_serviceFeeRadix;

	private String stampTaxDef_serviceFeeRate;
	
	private String stampTaxDef_serviceFeeVal;
	
	private String valueAddTaxDef_serviceFeeCd;
	
	private String valueAddTaxDef_description;
	
	private String valueAddTaxDef_serviceFeeMethod;
	
	private String valueAddTaxDef_serviceFeeRadix;

	private String valueAddTaxDef_serviceFeeRate;
	
	private String valueAddTaxDef_serviceFeeVal;
	/**
	 * 子产品自定义费项
	 */
	private String serviceFeeList;

	public String getServiceFeeList() {
		return serviceFeeList;
	}

    /******************** 新增参数 ********************/

	public String GuaranteeFeeDef_upperLimitOfRate;
	public String GuaranteeFeeDef_rate;
	@JsonFormat(pattern="yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
	public Date GuaranteeFeeDef_startDate;
	public String rateCalculationStandard;
	public String rateCalculationType;
	public String advSettleFeeDef_costBaffleType;
	public String advSettleFeeDef_CostBaffleLimit;
	public String advSettleFeeDef_rate;
	public String advSettleFeeDef_refund;
	public String lowestRefund;
	@JsonFormat(pattern="yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
	public Date advSettleFeeDef_startDate;
	public String zHupperLimitOfRate;
	public String zHrateCalculationStandard;
	@JsonFormat(pattern="yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
	public Date zHinterestRateStartDate;
	public String fXcostBaffleLimit;
	@JsonFormat(pattern="yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
	public Date fXpenaltyRateStartDate;

	public Date getGuaranteeFeeDef_startDate() {
		return GuaranteeFeeDef_startDate;
	}

	public void setGuaranteeFeeDef_startDate(Date guaranteeFeeDef_startDate) {
		GuaranteeFeeDef_startDate = guaranteeFeeDef_startDate;
	}

	public Date getAdvSettleFeeDef_startDate() {
		return advSettleFeeDef_startDate;
	}

	public void setAdvSettleFeeDef_startDate(Date advSettleFeeDef_startDate) {
		this.advSettleFeeDef_startDate = advSettleFeeDef_startDate;
	}

	public Date getzHinterestRateStartDate() {
		return zHinterestRateStartDate;
	}

	public void setzHinterestRateStartDate(Date zHinterestRateStartDate) {
		this.zHinterestRateStartDate = zHinterestRateStartDate;
	}

	public Date getfXpenaltyRateStartDate() {
		return fXpenaltyRateStartDate;
	}

	public void setfXpenaltyRateStartDate(Date fXpenaltyRateStartDate) {
		this.fXpenaltyRateStartDate = fXpenaltyRateStartDate;
	}

	public String getGuaranteeFeeDef_upperLimitOfRate() {
		return GuaranteeFeeDef_upperLimitOfRate;
	}

	public void setGuaranteeFeeDef_upperLimitOfRate(String guaranteeFeeDef_upperLimitOfRate) {
		GuaranteeFeeDef_upperLimitOfRate = guaranteeFeeDef_upperLimitOfRate;
	}

	public String getGuaranteeFeeDef_rate() {
		return GuaranteeFeeDef_rate;
	}

	public void setGuaranteeFeeDef_rate(String guaranteeFeeDef_rate) {
		GuaranteeFeeDef_rate = guaranteeFeeDef_rate;
	}

	public String getRateCalculationStandard() {
		return rateCalculationStandard;
	}

	public void setRateCalculationStandard(String rateCalculationStandard) {
		this.rateCalculationStandard = rateCalculationStandard;
	}

	public String getRateCalculationType() {
		return rateCalculationType;
	}

	public void setRateCalculationType(String rateCalculationType) {
		this.rateCalculationType = rateCalculationType;
	}

	public String getAdvSettleFeeDef_costBaffleType() {
		return advSettleFeeDef_costBaffleType;
	}

	public void setAdvSettleFeeDef_costBaffleType(String advSettleFeeDef_costBaffleType) {
		this.advSettleFeeDef_costBaffleType = advSettleFeeDef_costBaffleType;
	}

	public String getAdvSettleFeeDef_CostBaffleLimit() {
		return advSettleFeeDef_CostBaffleLimit;
	}

	public void setAdvSettleFeeDef_CostBaffleLimit(String advSettleFeeDef_CostBaffleLimit) {
		this.advSettleFeeDef_CostBaffleLimit = advSettleFeeDef_CostBaffleLimit;
	}

	public String getAdvSettleFeeDef_rate() {
		return advSettleFeeDef_rate;
	}

	public void setAdvSettleFeeDef_rate(String advSettleFeeDef_rate) {
		this.advSettleFeeDef_rate = advSettleFeeDef_rate;
	}

	public String getAdvSettleFeeDef_refund() {
		return advSettleFeeDef_refund;
	}

	public void setAdvSettleFeeDef_refund(String advSettleFeeDef_refund) {
		this.advSettleFeeDef_refund = advSettleFeeDef_refund;
	}

	public String getLowestRefund() {
		return lowestRefund;
	}

	public void setLowestRefund(String lowestRefund) {
		this.lowestRefund = lowestRefund;
	}

	public String getzHupperLimitOfRate() {
		return zHupperLimitOfRate;
	}

	public void setzHupperLimitOfRate(String zHupperLimitOfRate) {
		this.zHupperLimitOfRate = zHupperLimitOfRate;
	}

	public String getzHrateCalculationStandard() {
		return zHrateCalculationStandard;
	}

	public void setzHrateCalculationStandard(String zHrateCalculationStandard) {
		this.zHrateCalculationStandard = zHrateCalculationStandard;
	}

	public String getfXcostBaffleLimit() {
		return fXcostBaffleLimit;
	}

	public void setfXcostBaffleLimit(String fXcostBaffleLimit) {
		this.fXcostBaffleLimit = fXcostBaffleLimit;
	}

	/******************** 新增参数 end ********************/

    public void setServiceFeeList(String serviceFeeList) {
		this.serviceFeeList = serviceFeeList;
	}

	public String getValueAddTaxDef_serviceFeeCd() {
		return valueAddTaxDef_serviceFeeCd;
	}

	public void setValueAddTaxDef_serviceFeeCd(String valueAddTaxDef_serviceFeeCd) {
		this.valueAddTaxDef_serviceFeeCd = valueAddTaxDef_serviceFeeCd;
	}

	public String getValueAddTaxDef_description() {
		return valueAddTaxDef_description;
	}

	public void setValueAddTaxDef_description(String valueAddTaxDef_description) {
		this.valueAddTaxDef_description = valueAddTaxDef_description;
	}

	public String getValueAddTaxDef_serviceFeeMethod() {
		return valueAddTaxDef_serviceFeeMethod;
	}

	public void setValueAddTaxDef_serviceFeeMethod(String valueAddTaxDef_serviceFeeMethod) {
		this.valueAddTaxDef_serviceFeeMethod = valueAddTaxDef_serviceFeeMethod;
	}

	public String getValueAddTaxDef_serviceFeeRadix() {
		return valueAddTaxDef_serviceFeeRadix;
	}

	public String getCyclePrinRateMaps() {
		return cyclePrinRateMaps;
	}

	public void setCyclePrinRateMaps(String cyclePrinRateMaps) {
		this.cyclePrinRateMaps = cyclePrinRateMaps;
	}


	public void setValueAddTaxDef_serviceFeeRadix(String valueAddTaxDef_serviceFeeRadix) {
		this.valueAddTaxDef_serviceFeeRadix = valueAddTaxDef_serviceFeeRadix;
	}

	public String getValueAddTaxDef_serviceFeeRate() {
		return valueAddTaxDef_serviceFeeRate;
	}

	public void setValueAddTaxDef_serviceFeeRate(String valueAddTaxDef_serviceFeeRate) {
		this.valueAddTaxDef_serviceFeeRate = valueAddTaxDef_serviceFeeRate;
	}

	public String getValueAddTaxDef_serviceFeeVal() {
		return valueAddTaxDef_serviceFeeVal;
	}

	public void setValueAddTaxDef_serviceFeeVal(String valueAddTaxDef_serviceFeeVal) {
		this.valueAddTaxDef_serviceFeeVal = valueAddTaxDef_serviceFeeVal;
	}

	public String getStampTaxDef_serviceFeeCd() {
		return stampTaxDef_serviceFeeCd;
	}

	public void setStampTaxDef_serviceFeeCd(String stampTaxDef_serviceFeeCd) {
		this.stampTaxDef_serviceFeeCd = stampTaxDef_serviceFeeCd;
	}

	public String getStampTaxDef_description() {
		return stampTaxDef_description;
	}

	public void setStampTaxDef_description(String stampTaxDef_description) {
		this.stampTaxDef_description = stampTaxDef_description;
	}

	public String getStampTaxDef_serviceFeeMethod() {
		return stampTaxDef_serviceFeeMethod;
	}

	public void setStampTaxDef_serviceFeeMethod(String stampTaxDef_serviceFeeMethod) {
		this.stampTaxDef_serviceFeeMethod = stampTaxDef_serviceFeeMethod;
	}

	public String getStampTaxDef_serviceFeeRadix() {
		return stampTaxDef_serviceFeeRadix;
	}

	public void setStampTaxDef_serviceFeeRadix(String stampTaxDef_serviceFeeRadix) {
		this.stampTaxDef_serviceFeeRadix = stampTaxDef_serviceFeeRadix;
	}

	public String getStampTaxDef_serviceFeeRate() {
		return stampTaxDef_serviceFeeRate;
	}

	public void setStampTaxDef_serviceFeeRate(String stampTaxDef_serviceFeeRate) {
		this.stampTaxDef_serviceFeeRate = stampTaxDef_serviceFeeRate;
	}

	public String getStampTaxDef_serviceFeeVal() {
		return stampTaxDef_serviceFeeVal;
	}

	public void setStampTaxDef_serviceFeeVal(String stampTaxDef_serviceFeeVal) {
		this.stampTaxDef_serviceFeeVal = stampTaxDef_serviceFeeVal;
	}
	
	public String getMulctTableCd() {
		return mulctTableCd;
	}

	public void setMulctTableCd(String mulctTableCd) {
		this.mulctTableCd = mulctTableCd;
	}

	public String getLateFeeDef_tolerAmt() {
		return lateFeeDef_tolerAmt;
	}

	public void setLateFeeDef_tolerAmt(String lateFeeDef_tolerAmt) {
		this.lateFeeDef_tolerAmt = lateFeeDef_tolerAmt;
	}

	public String getLateFeeDef_lateFeeRadix() {
		return lateFeeDef_lateFeeRadix;
	}

	public void setLateFeeDef_lateFeeRadix(String lateFeeDef_lateFeeRadix) {
		this.lateFeeDef_lateFeeRadix = lateFeeDef_lateFeeRadix;
	}

	public String getLateFeeDef_lateFeeRate() {
		return lateFeeDef_lateFeeRate;
	}

	public void setLateFeeDef_lateFeeRate(String lateFeeDef_lateFeeRate) {
		this.lateFeeDef_lateFeeRate = lateFeeDef_lateFeeRate;
	}

	public String getLateFeeDef_lateFeeVal() {
		return lateFeeDef_lateFeeVal;
	}

	public void setLateFeeDef_lateFeeVal(String lateFeeDef_lateFeeVal) {
		this.lateFeeDef_lateFeeVal = lateFeeDef_lateFeeVal;
	}

	
	public String getLateFeeDef_maxAmt() {
		return lateFeeDef_maxAmt;
	}

	public void setLateFeeDef_maxAmt(String lateFeeDef_maxAmt) {
		this.lateFeeDef_maxAmt = lateFeeDef_maxAmt;
	}

	public String getLateFeeDef_minAmt() {
		return lateFeeDef_minAmt;
	}

	public void setLateFeeDef_minAmt(String lateFeeDef_minAmt) {
		this.lateFeeDef_minAmt = lateFeeDef_minAmt;
	}

	public String getGuaranteeFeeDef_serviceFeeCd() {
		return GuaranteeFeeDef_serviceFeeCd;
	}

	public void setGuaranteeFeeDef_serviceFeeCd(String GuaranteeFeeDef_serviceFeeCd) {
		this.GuaranteeFeeDef_serviceFeeCd = GuaranteeFeeDef_serviceFeeCd;
	}

	public String getGuaranteeFeeDef_description() {
		return GuaranteeFeeDef_description;
	}

	public void setGuaranteeFeeDef_description(String GuaranteeFeeDef_description) {
		this.GuaranteeFeeDef_description = GuaranteeFeeDef_description;
	}

	public String getGuaranteeFeeDef_serviceFeeMethod() {
		return GuaranteeFeeDef_serviceFeeMethod;
	}

	public void setGuaranteeFeeDef_serviceFeeMethod(String GuaranteeFeeDef_serviceFeeMethod) {
		this.GuaranteeFeeDef_serviceFeeMethod = GuaranteeFeeDef_serviceFeeMethod;
	}

	public String getGuaranteeFeeDef_serviceFeeRadix() {
		return GuaranteeFeeDef_serviceFeeRadix;
	}

	public void setGuaranteeFeeDef_serviceFeeRadix(String GuaranteeFeeDef_serviceFeeRadix) {
		this.GuaranteeFeeDef_serviceFeeRadix = GuaranteeFeeDef_serviceFeeRadix;
	}

	public String getGuaranteeFeeDef_serviceFeeRate() {
		return GuaranteeFeeDef_serviceFeeRate;
	}

	public void setGuaranteeFeeDef_serviceFeeRate(String GuaranteeFeeDef_serviceFeeRate) {
		this.GuaranteeFeeDef_serviceFeeRate = GuaranteeFeeDef_serviceFeeRate;
	}

	public String getGuaranteeFeeDef_serviceFeeVal() {
		return GuaranteeFeeDef_serviceFeeVal;
	}

	public void setGuaranteeFeeDef_serviceFeeVal(String GuaranteeFeeDef_serviceFeeVal) {
		this.GuaranteeFeeDef_serviceFeeVal = GuaranteeFeeDef_serviceFeeVal;
	}

	public String getTermServFeeDef_serviceFeeCd() {
		return termServFeeDef_serviceFeeCd;
	}

	public void setTermServFeeDef_serviceFeeCd(String termServFeeDef_serviceFeeCd) {
		this.termServFeeDef_serviceFeeCd = termServFeeDef_serviceFeeCd;
	}

	public String getTermServFeeDef_description() {
		return termServFeeDef_description;
	}

	public void setTermServFeeDef_description(String termServFeeDef_description) {
		this.termServFeeDef_description = termServFeeDef_description;
	}

	public String getTermServFeeDef_serviceFeeMethod() {
		return termServFeeDef_serviceFeeMethod;
	}

	public void setTermServFeeDef_serviceFeeMethod(String termServFeeDef_serviceFeeMethod) {
		this.termServFeeDef_serviceFeeMethod = termServFeeDef_serviceFeeMethod;
	}

	public String getTermServFeeDef_serviceFeeRadix() {
		return termServFeeDef_serviceFeeRadix;
	}

	public void setTermServFeeDef_serviceFeeRadix(String termServFeeDef_serviceFeeRadix) {
		this.termServFeeDef_serviceFeeRadix = termServFeeDef_serviceFeeRadix;
	}

	public String getTermServFeeDef_serviceFeeRate() {
		return termServFeeDef_serviceFeeRate;
	}

	public void setTermServFeeDef_serviceFeeRate(String termServFeeDef_serviceFeeRate) {
		this.termServFeeDef_serviceFeeRate = termServFeeDef_serviceFeeRate;
	}

	public String getTermServFeeDef_serviceFeeVal() {
		return termServFeeDef_serviceFeeVal;
	}

	public void setTermServFeeDef_serviceFeeVal(String termServFeeDef_serviceFeeVal) {
		this.termServFeeDef_serviceFeeVal = termServFeeDef_serviceFeeVal;
	}

	public String getLoanServFeeDef_serviceFeeCd() {
		return loanServFeeDef_serviceFeeCd;
	}

	public void setLoanServFeeDef_serviceFeeCd(String loanServFeeDef_serviceFeeCd) {
		this.loanServFeeDef_serviceFeeCd = loanServFeeDef_serviceFeeCd;
	}

	public String getLoanServFeeDef_description() {
		return loanServFeeDef_description;
	}

	public void setLoanServFeeDef_description(String loanServFeeDef_description) {
		this.loanServFeeDef_description = loanServFeeDef_description;
	}

	public String getLoanServFeeDef_serviceFeeMethod() {
		return loanServFeeDef_serviceFeeMethod;
	}

	public void setLoanServFeeDef_serviceFeeMethod(String loanServFeeDef_serviceFeeMethod) {
		this.loanServFeeDef_serviceFeeMethod = loanServFeeDef_serviceFeeMethod;
	}

	public String getLoanServFeeDef_serviceFeeRadix() {
		return loanServFeeDef_serviceFeeRadix;
	}

	public void setLoanServFeeDef_serviceFeeRadix(String loanServFeeDef_serviceFeeRadix) {
		this.loanServFeeDef_serviceFeeRadix = loanServFeeDef_serviceFeeRadix;
	}

	public String getLoanServFeeDef_serviceFeeRate() {
		return loanServFeeDef_serviceFeeRate;
	}

	public void setLoanServFeeDef_serviceFeeRate(String loanServFeeDef_serviceFeeRate) {
		this.loanServFeeDef_serviceFeeRate = loanServFeeDef_serviceFeeRate;
	}

	public String getLoanServFeeDef_serviceFeeVal() {
		return loanServFeeDef_serviceFeeVal;
	}

	public void setLoanServFeeDef_serviceFeeVal(String loanServFeeDef_serviceFeeVal) {
		this.loanServFeeDef_serviceFeeVal = loanServFeeDef_serviceFeeVal;
	}

	public String getWithdrawFeeDef_chargeFeeMethod() {
		return withdrawFeeDef_chargeFeeMethod;
	}

	public void setWithdrawFeeDef_chargeFeeMethod(String withdrawFeeDef_chargeFeeMethod) {
		this.withdrawFeeDef_chargeFeeMethod = withdrawFeeDef_chargeFeeMethod;
	}

	public String getWithdrawFeeDef_chargeFeeRadix() {
		return withdrawFeeDef_chargeFeeRadix;
	}

	public void setWithdrawFeeDef_chargeFeeRadix(String withdrawFeeDef_chargeFeeRadix) {
		this.withdrawFeeDef_chargeFeeRadix = withdrawFeeDef_chargeFeeRadix;
	}

	public String getWithdrawFeeDef_chargeFeeRate() {
		return withdrawFeeDef_chargeFeeRate;
	}

	public void setWithdrawFeeDef_chargeFeeRate(String withdrawFeeDef_chargeFeeRate) {
		this.withdrawFeeDef_chargeFeeRate = withdrawFeeDef_chargeFeeRate;
	}

	public String getWithdrawFeeDef_chargeFeeVal() {
		return withdrawFeeDef_chargeFeeVal;
	}

	public void setWithdrawFeeDef_chargeFeeVal(String withdrawFeeDef_chargeFeeVal) {
		this.withdrawFeeDef_chargeFeeVal = withdrawFeeDef_chargeFeeVal;
	}

	public String getBroadenFeeDef_chargeFeeMethod() {
		return broadenFeeDef_chargeFeeMethod;
	}

	public void setBroadenFeeDef_chargeFeeMethod(String broadenFeeDef_chargeFeeMethod) {
		this.broadenFeeDef_chargeFeeMethod = broadenFeeDef_chargeFeeMethod;
	}

	public String getBroadenFeeDef_chargeFeeRadix() {
		return broadenFeeDef_chargeFeeRadix;
	}

	public void setBroadenFeeDef_chargeFeeRadix(String broadenFeeDef_chargeFeeRadix) {
		this.broadenFeeDef_chargeFeeRadix = broadenFeeDef_chargeFeeRadix;
	}

	public String getBroadenFeeDef_chargeFeeRate() {
		return broadenFeeDef_chargeFeeRate;
	}

	public void setBroadenFeeDef_chargeFeeRate(String broadenFeeDef_chargeFeeRate) {
		this.broadenFeeDef_chargeFeeRate = broadenFeeDef_chargeFeeRate;
	}

	public String getBroadenFeeDef_chargeFeeVal() {
		return broadenFeeDef_chargeFeeVal;
	}

	public void setBroadenFeeDef_chargeFeeVal(String broadenFeeDef_chargeFeeVal) {
		this.broadenFeeDef_chargeFeeVal = broadenFeeDef_chargeFeeVal;
	}

	public String getCycleDayChangeFeeDef_chargeFeeMethod() {
		return cycleDayChangeFeeDef_chargeFeeMethod;
	}

	public void setCycleDayChangeFeeDef_chargeFeeMethod(String cycleDayChangeFeeDef_chargeFeeMethod) {
		this.cycleDayChangeFeeDef_chargeFeeMethod = cycleDayChangeFeeDef_chargeFeeMethod;
	}

	public String getCycleDayChangeFeeDef_chargeFeeRadix() {
		return cycleDayChangeFeeDef_chargeFeeRadix;
	}

	public void setCycleDayChangeFeeDef_chargeFeeRadix(String cycleDayChangeFeeDef_chargeFeeRadix) {
		this.cycleDayChangeFeeDef_chargeFeeRadix = cycleDayChangeFeeDef_chargeFeeRadix;
	}

	public String getCycleDayChangeFeeDef_chargeFeeRate() {
		return cycleDayChangeFeeDef_chargeFeeRate;
	}

	public void setCycleDayChangeFeeDef_chargeFeeRate(String cycleDayChangeFeeDef_chargeFeeRate) {
		this.cycleDayChangeFeeDef_chargeFeeRate = cycleDayChangeFeeDef_chargeFeeRate;
	}

	public String getCycleDayChangeFeeDef_chargeFeeVal() {
		return cycleDayChangeFeeDef_chargeFeeVal;
	}

	public void setCycleDayChangeFeeDef_chargeFeeVal(String cycleDayChangeFeeDef_chargeFeeVal) {
		this.cycleDayChangeFeeDef_chargeFeeVal = cycleDayChangeFeeDef_chargeFeeVal;
	}

	public String getExtendFeeDef_chargeFeeMethod() {
		return extendFeeDef_chargeFeeMethod;
	}

	public void setExtendFeeDef_chargeFeeMethod(String extendFeeDef_chargeFeeMethod) {
		this.extendFeeDef_chargeFeeMethod = extendFeeDef_chargeFeeMethod;
	}

	public String getExtendFeeDef_chargeFeeRadix() {
		return extendFeeDef_chargeFeeRadix;
	}

	public void setExtendFeeDef_chargeFeeRadix(String extendFeeDef_chargeFeeRadix) {
		this.extendFeeDef_chargeFeeRadix = extendFeeDef_chargeFeeRadix;
	}

	public String getExtendFeeDef_chargeFeeRate() {
		return extendFeeDef_chargeFeeRate;
	}

	public void setExtendFeeDef_chargeFeeRate(String extendFeeDef_chargeFeeRate) {
		this.extendFeeDef_chargeFeeRate = extendFeeDef_chargeFeeRate;
	}

	public String getExtendFeeDef_chargeFeeVal() {
		return extendFeeDef_chargeFeeVal;
	}

	public void setExtendFeeDef_chargeFeeVal(String extendFeeDef_chargeFeeVal) {
		this.extendFeeDef_chargeFeeVal = extendFeeDef_chargeFeeVal;
	}

	public String getShortenFeeDef_chargeFeeMethod() {
		return shortenFeeDef_chargeFeeMethod;
	}

	public void setShortenFeeDef_chargeFeeMethod(String shortenFeeDef_chargeFeeMethod) {
		this.shortenFeeDef_chargeFeeMethod = shortenFeeDef_chargeFeeMethod;
	}

	public String getShortenFeeDef_chargeFeeRadix() {
		return shortenFeeDef_chargeFeeRadix;
	}

	public void setShortenFeeDef_chargeFeeRadix(String shortenFeeDef_chargeFeeRadix) {
		this.shortenFeeDef_chargeFeeRadix = shortenFeeDef_chargeFeeRadix;
	}

	public String getShortenFeeDef_chargeFeeRate() {
		return shortenFeeDef_chargeFeeRate;
	}

	public void setShortenFeeDef_chargeFeeRate(String shortenFeeDef_chargeFeeRate) {
		this.shortenFeeDef_chargeFeeRate = shortenFeeDef_chargeFeeRate;
	}

	public String getShortenFeeDef_chargeFeeVal() {
		return shortenFeeDef_chargeFeeVal;
	}

	public void setShortenFeeDef_chargeFeeVal(String shortenFeeDef_chargeFeeVal) {
		this.shortenFeeDef_chargeFeeVal = shortenFeeDef_chargeFeeVal;
	}

	public String getShrinkFeeDef_chargeFeeMethod() {
		return shrinkFeeDef_chargeFeeMethod;
	}

	public void setShrinkFeeDef_chargeFeeMethod(String shrinkFeeDef_chargeFeeMethod) {
		this.shrinkFeeDef_chargeFeeMethod = shrinkFeeDef_chargeFeeMethod;
	}

	public String getShrinkFeeDef_chargeFeeRadix() {
		return shrinkFeeDef_chargeFeeRadix;
	}

	public void setShrinkFeeDef_chargeFeeRadix(String shrinkFeeDef_chargeFeeRadix) {
		this.shrinkFeeDef_chargeFeeRadix = shrinkFeeDef_chargeFeeRadix;
	}

	public String getShrinkFeeDef_chargeFeeRate() {
		return shrinkFeeDef_chargeFeeRate;
	}

	public void setShrinkFeeDef_chargeFeeRate(String shrinkFeeDef_chargeFeeRate) {
		this.shrinkFeeDef_chargeFeeRate = shrinkFeeDef_chargeFeeRate;
	}

	public String getShrinkFeeDef_chargeFeeVal() {
		return shrinkFeeDef_chargeFeeVal;
	}

	public void setShrinkFeeDef_chargeFeeVal(String shrinkFeeDef_chargeFeeVal) {
		this.shrinkFeeDef_chargeFeeVal = shrinkFeeDef_chargeFeeVal;
	}

	public String getAdvSettleFeeDef_chargeFeeMethod() {
		return advSettleFeeDef_chargeFeeMethod;
	}

	public void setAdvSettleFeeDef_chargeFeeMethod(String advSettleFeeDef_chargeFeeMethod) {
		this.advSettleFeeDef_chargeFeeMethod = advSettleFeeDef_chargeFeeMethod;
	}

	public String getAdvSettleFeeDef_chargeFeeRadix() {
		return advSettleFeeDef_chargeFeeRadix;
	}

	public void setAdvSettleFeeDef_chargeFeeRadix(String advSettleFeeDef_chargeFeeRadix) {
		this.advSettleFeeDef_chargeFeeRadix = advSettleFeeDef_chargeFeeRadix;
	}

	public String getAdvSettleFeeDef_chargeFeeRate() {
		return advSettleFeeDef_chargeFeeRate;
	}

	public void setAdvSettleFeeDef_chargeFeeRate(String advSettleFeeDef_chargeFeeRate) {
		this.advSettleFeeDef_chargeFeeRate = advSettleFeeDef_chargeFeeRate;
	}

	public String getAdvSettleFeeDef_chargeFeeVal() {
		return advSettleFeeDef_chargeFeeVal;
	}

	public void setAdvSettleFeeDef_chargeFeeVal(String advSettleFeeDef_chargeFeeVal) {
		this.advSettleFeeDef_chargeFeeVal = advSettleFeeDef_chargeFeeVal;
	}

	public String getReturnFeeDef_chargeFeeMethod() {
		return returnFeeDef_chargeFeeMethod;
	}

	public void setReturnFeeDef_chargeFeeMethod(String returnFeeDef_chargeFeeMethod) {
		this.returnFeeDef_chargeFeeMethod = returnFeeDef_chargeFeeMethod;
	}

	public String getReturnFeeDef_chargeFeeRadix() {
		return returnFeeDef_chargeFeeRadix;
	}

	public void setReturnFeeDef_chargeFeeRadix(String returnFeeDef_chargeFeeRadix) {
		this.returnFeeDef_chargeFeeRadix = returnFeeDef_chargeFeeRadix;
	}

	public String getReturnFeeDef_chargeFeeRate() {
		return returnFeeDef_chargeFeeRate;
	}

	public void setReturnFeeDef_chargeFeeRate(String returnFeeDef_chargeFeeRate) {
		this.returnFeeDef_chargeFeeRate = returnFeeDef_chargeFeeRate;
	}

	public String getReturnFeeDef_chargeFeeVal() {
		return returnFeeDef_chargeFeeVal;
	}

	public void setReturnFeeDef_chargeFeeVal(String returnFeeDef_chargeFeeVal) {
		this.returnFeeDef_chargeFeeVal = returnFeeDef_chargeFeeVal;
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

	public Integer getCycleCnt() {
		return cycleCnt;
	}

	public void setCycleCnt(Integer cycleCnt) {
		this.cycleCnt = cycleCnt;
	}

	public String getMaxAmt() {
		return maxAmt;
	}

	public void setMaxAmt(String maxAmt) {
		this.maxAmt = maxAmt;
	}

	public String getMinAmt() {
		return minAmt;
	}

	public void setMinAmt(String minAmt) {
		this.minAmt = minAmt;
	}

	public String getTag() {
		return tag;
	}

    public Integer getCycleIntervalMin() {
        return cycleIntervalMin;
    }
    
    public void setCycleIntervalMin(Integer cycleIntervalMin) {
        this.cycleIntervalMin = cycleIntervalMin;
    }

    
    public Integer getCycleIntervalMax() {
        return cycleIntervalMax;
    }

    
    public void setCycleIntervalMax(Integer cycleIntervalMax) {
        this.cycleIntervalMax = cycleIntervalMax;
    }

    public void setTag(String tag) {
		this.tag = tag;
	}

	public String getInterestRate() {
		return interestRate;
	}

	public void setInterestRate(String interestRate) {
		this.interestRate = interestRate;
	}

	public String getPenaltyRate() {
		return penaltyRate;
	}

	public void setPenaltyRate(String penaltyRate) {
		this.penaltyRate = penaltyRate;
	}

	public String getPenaltyUpRate() {
		return penaltyUpRate;
	}

	public void setPenaltyUpRate(String penaltyUpRate) {
		this.penaltyUpRate = penaltyUpRate;
	}

	public String getPenaltyUpValue() {
		return penaltyUpValue;
	}

	public void setPenaltyUpValue(String penaltyUpValue) {
		this.penaltyUpValue = penaltyUpValue;
	}

	public String getPenaltyPurposeRate() {
		return penaltyPurposeRate;
	}

	public void setPenaltyPurposeRate(String penaltyPurposeRate) {
		this.penaltyPurposeRate = penaltyPurposeRate;
	}

	
	public String getGuaranteeFeeRate() {
		return GuaranteeFeeRate;
	}

	public void setGuaranteeFeeRate(String GuaranteeFeeRate) {
		this.GuaranteeFeeRate = GuaranteeFeeRate;
	}

	public String getCompoundRate() {
		return compoundRate;
	}

	public void setCompoundRate(String compoundRate) {
		this.compoundRate = compoundRate;
	}

	public String getProductCd() {
		return productCd;
	}

	public void setProductCd(String productCd) {
		this.productCd = productCd;
	}

	public String getStartDate() {
		return startDate;
	}

	public void setStartDate(String startDate) {
		this.startDate = startDate;
	}

	public String getEndDate() {
		return endDate;
	}

	public void setEndDate(String endDate) {
		this.endDate = endDate;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getInterestRatePeriod() {
		return interestRatePeriod;
	}

	public void setInterestRatePeriod(String interestRatePeriod) {
		this.interestRatePeriod = interestRatePeriod;
	}

	public String getRepayMethod() {
		return repayMethod;
	}

	public void setRepayMethod(String repayMethod) {
		this.repayMethod = repayMethod;
	}

	public Integer getCycleIntervalValue() {
		return cycleIntervalValue;
	}

	public void setCycleIntervalValue(Integer cycleIntervalValue) {
		this.cycleIntervalValue = cycleIntervalValue;
	}
}
