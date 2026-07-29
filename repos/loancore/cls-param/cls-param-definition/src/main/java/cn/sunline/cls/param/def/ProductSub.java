package cn.sunline.cls.param.def;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

import cn.sunline.cls.param.def.loan.fee.*;
import cn.sunline.cls.param.enums.ApprovalStatus;
import cn.sunline.cls.param.enums.CostBaffleLimit;
import cn.sunline.cls.param.enums.RatePeriod;
import cn.sunline.cls.param.enums.RepayMethod;
import cn.sunline.common.annotation.paramdef.PropertyInfo;
import cn.sunline.common.enums.Indicator;

/**
 * 贷款子产品
 *
 * @author yuyang
 */
public class ProductSub implements Serializable {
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
	 * </br>一个周期由{@link Product #cycleType}和{@link Product #cycleInterval} 决定
	 */
	@PropertyInfo(name="期数", length=2)
	public Integer cycleCnt;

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
	public BigDecimal maxAmt;

	/**
	 * 金额下限
	 * </br>金额区间排他校验
	 */
	@PropertyInfo(name="金额下限", length=15, precision=2)
	public BigDecimal minAmt;

	/**
	 * 标签
	 */
	@PropertyInfo(name="标签", length=40)
	public String tag;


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

	/**
	 * 周期还本比例
	 * 分期还本 {@link cn.sunline.cls.param.enums.RepayMethod}
	 */
	@PropertyInfo(name="周期还本比例", length=2)
	public Map<Integer, BigDecimal> cyclePrinRateMap;

	/******************** 使用门槛 ********************/
	/**
	 * 是否启用
	 */
	@PropertyInfo(name="是否启用", length=1)
	public Indicator status;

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
	 * 罚息费率
	 */
	@PropertyInfo(name="罚息费率", length=1)
	public CostBaffleLimit penaltyRateType;

	/**
	 * 罚息费率生效时间
	 */
	@PropertyInfo(name="起始日期", length=14)
	public Date penaltyRateStartDate;

	public CostBaffleLimit getPenaltyRateType() {
		return penaltyRateType;
	}

	public void setPenaltyRateType(CostBaffleLimit penaltyRateType) {
		this.penaltyRateType = penaltyRateType;
	}

	public Date getPenaltyRatestartDate() {
		return penaltyRateStartDate;
	}

	public void setPenaltyRatestartDate(Date penaltyRatestartDate) {
		this.penaltyRateStartDate = penaltyRatestartDate;
	}

	/**
	 * 默认罚息利率
	 */
	@PropertyInfo(name="默认罚息利率", length=12, precision=8)
	public BigDecimal penaltyRate;

	/**
	 * 升档罚息利率
	 */
	@PropertyInfo(name="升档罚息利率", length=12, precision=8)
	public BigDecimal penaltyUpRate;

	/**
	 * 默认挪用罚息利率
	 */
	@PropertyInfo(name="默认挪用罚息利率", length=12, precision=8)
	public BigDecimal penaltyPurposeRate;

	/**
	 * 默认复利利率
	 */
	@PropertyInfo(name="默认复利利率", length=12, precision=8)
	public BigDecimal compoundRate;



	/******************** 费项定价 ********************/

	/**
	 * 提款提货手续费
	 */
	public ChargeFeeDef withdrawFeeDef;

	/**
	 * 贷款服务费
	 */
	public ServiceFeeDef loanServFeeDef;

	/**
	 * 分期服务费
	 */
	public ServiceFeeDef termServFeeDef;

	/**
	 * 担保费
	 */
	public ServiceFeeDef guaranteeFeeDef;

	/**
	 * 灵活包折扣比率
	 * 必输
	 * 0 不收取，1 不打折扣
	 */
	@PropertyInfo(name="灵活包折扣比率", length=12, precision=8)
	public BigDecimal GuaranteeFeeRate;

	/**
	 * 其他服务费定价
	 * {@link Product #serviceFeeDeclare}每个声明的自定义服务费的定价
	 */

	public List<ServiceFeeDef> serviceFeeList;
	/**
	 * 滞纳金
	 */
	public LateFeeDef lateFeeDef;

	/**
	 * 罚金表
	 * {@link /MulctTable}
	 */
	@PropertyInfo(name="罚金表", length=1)
	public String mulctTableCd;

	/**
	 * 印花税
	 */
	public StampTaxDef stampTaxDef;

	/**
	 * 增值税
	 */
	public ValueAddTaxDef valueAddTaxDef;

	/**
	 * 延期手续费
	 * 若需扩展为每期差异收费, 只需将引用调整为Map
	 */
	public ChargeFeeDef broadenFeeDef;

	/**
	 * 延付手续费
	 * 若需扩展为每期差异收费, 只需将引用调整为Map
	 */
//	public ChargeFeeDef deferPmtFeeDef;

	/**
	 * 还款日变更手续费
	 * 若需扩展为每期差异收费, 只需将引用调整为Map
	 */
	public ChargeFeeDef cycleDayChangeFeeDef;

	/**
	 * 展期手续费
	 * 若需扩展为每期差异收费, 只需将引用调整为Map
	 */
	public ChargeFeeDef extendFeeDef;

	/**
	 * 缩期手续费
	 * 若需扩展为每期差异收费, 只需将引用调整为Map
	 */
	public ChargeFeeDef shortenFeeDef;

	/**
	 * 降额手续费
	 * 若需扩展为每期差异收费, 只需将引用调整为Map
	 */
	public ChargeFeeDef shrinkFeeDef;

	/**
	 * 提前结清手续费
	 * 若需扩展为每期差异收费, 只需将引用调整为Map
	 */
	public ChargeFeeDef advSettleFeeDef;

	/**
	 * 退货手续费
	 * 若需扩展为每期差异收费, 只需将引用调整为Map
	 */
	public ChargeFeeDef returnFeeDef;

	/******************** 贷款重组 ********************/
	/**
	 * 还款免息标识
	 */
	@PropertyInfo(name="还款免息标识", length=1)
	public Indicator repayFreeIntInd;

	//优惠期限类型")
	private String repFreePeriodType;
	//优惠期限期数")
	private Integer repFreePeriodValue;

	//提前结清是否追回免息金额
	private String retrieveAfterAdvSettle;

	//逾期是否追回
	private String retrieveAfterOverDueInd;

	public String getRetrieveAfterAdvSettle() {
		return retrieveAfterAdvSettle;
	}

	public void setRetrieveAfterAdvSettle(String retrieveAfterAdvSettle) {
		this.retrieveAfterAdvSettle = retrieveAfterAdvSettle;
	}

	public String getRetrieveAfterOverDueInd() {
		return retrieveAfterOverDueInd;
	}

	public void setRetrieveAfterOverDueInd(String retrieveAfterOverDueInd) {
		this.retrieveAfterOverDueInd = retrieveAfterOverDueInd;
	}

	public Date getPenaltyRateStartDate() {
		return penaltyRateStartDate;
	}

	public void setPenaltyRateStartDate(Date penaltyRateStartDate) {
		this.penaltyRateStartDate = penaltyRateStartDate;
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

	public String getTag() {
		return tag;
	}

	public void setTag(String tag) {
		this.tag = tag;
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

	public Map<Integer, BigDecimal> getCyclePrinRateMap() {
		return cyclePrinRateMap;
	}

	public void setCyclePrinRateMap(Map<Integer, BigDecimal> cyclePrinRateMap) {
		this.cyclePrinRateMap = cyclePrinRateMap;
	}

	public Indicator getStatus() {
		return status;
	}

	public void setStatus(Indicator status) {
		this.status = status;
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

	public BigDecimal getPenaltyUpRate() {
		return penaltyUpRate;
	}

	public void setPenaltyUpRate(BigDecimal penaltyUpRate) {
		this.penaltyUpRate = penaltyUpRate;
	}

	public BigDecimal getPenaltyPurposeRate() {
		return penaltyPurposeRate;
	}

	public void setPenaltyPurposeRate(BigDecimal penaltyPurposeRate) {
		this.penaltyPurposeRate = penaltyPurposeRate;
	}

	public BigDecimal getCompoundRate() {
		return compoundRate;
	}

	public void setCompoundRate(BigDecimal compoundRate) {
		this.compoundRate = compoundRate;
	}

	public ChargeFeeDef getWithdrawFeeDef() {
		return withdrawFeeDef;
	}

	public void setWithdrawFeeDef(ChargeFeeDef withdrawFeeDef) {
		this.withdrawFeeDef = withdrawFeeDef;
	}

	public ServiceFeeDef getLoanServFeeDef() {
		return loanServFeeDef;
	}

	public void setLoanServFeeDef(ServiceFeeDef loanServFeeDef) {
		this.loanServFeeDef = loanServFeeDef;
	}

	public ServiceFeeDef getTermServFeeDef() {
		return termServFeeDef;
	}

	public void setTermServFeeDef(ServiceFeeDef termServFeeDef) {
		this.termServFeeDef = termServFeeDef;
	}

	public ServiceFeeDef getGuaranteeFeeDef() {
		return guaranteeFeeDef;
	}

	public void setGuaranteeFeeDef(ServiceFeeDef guaranteeFeeDef) {
		this.guaranteeFeeDef = guaranteeFeeDef;
	}

	public BigDecimal getGuaranteeFeeRate() {
		return GuaranteeFeeRate;
	}

	public void setGuaranteeFeeRate(BigDecimal guaranteeFeeRate) {
		GuaranteeFeeRate = guaranteeFeeRate;
	}

	public List<ServiceFeeDef> getServiceFeeList() {
		return serviceFeeList;
	}

	public void setServiceFeeList(List<ServiceFeeDef> serviceFeeList) {
		this.serviceFeeList = serviceFeeList;
	}

	public LateFeeDef getLateFeeDef() {
		return lateFeeDef;
	}

	public void setLateFeeDef(LateFeeDef lateFeeDef) {
		this.lateFeeDef = lateFeeDef;
	}

	public String getMulctTableCd() {
		return mulctTableCd;
	}

	public void setMulctTableCd(String mulctTableCd) {
		this.mulctTableCd = mulctTableCd;
	}

	public StampTaxDef getStampTaxDef() {
		return stampTaxDef;
	}

	public void setStampTaxDef(StampTaxDef stampTaxDef) {
		this.stampTaxDef = stampTaxDef;
	}

	public ValueAddTaxDef getValueAddTaxDef() {
		return valueAddTaxDef;
	}

	public void setValueAddTaxDef(ValueAddTaxDef valueAddTaxDef) {
		this.valueAddTaxDef = valueAddTaxDef;
	}

	public ChargeFeeDef getBroadenFeeDef() {
		return broadenFeeDef;
	}

	public void setBroadenFeeDef(ChargeFeeDef broadenFeeDef) {
		this.broadenFeeDef = broadenFeeDef;
	}

	public ChargeFeeDef getCycleDayChangeFeeDef() {
		return cycleDayChangeFeeDef;
	}

	public void setCycleDayChangeFeeDef(ChargeFeeDef cycleDayChangeFeeDef) {
		this.cycleDayChangeFeeDef = cycleDayChangeFeeDef;
	}

	public ChargeFeeDef getExtendFeeDef() {
		return extendFeeDef;
	}

	public void setExtendFeeDef(ChargeFeeDef extendFeeDef) {
		this.extendFeeDef = extendFeeDef;
	}

	public ChargeFeeDef getShortenFeeDef() {
		return shortenFeeDef;
	}

	public void setShortenFeeDef(ChargeFeeDef shortenFeeDef) {
		this.shortenFeeDef = shortenFeeDef;
	}

	public ChargeFeeDef getShrinkFeeDef() {
		return shrinkFeeDef;
	}

	public void setShrinkFeeDef(ChargeFeeDef shrinkFeeDef) {
		this.shrinkFeeDef = shrinkFeeDef;
	}

	public ChargeFeeDef getAdvSettleFeeDef() {
		return advSettleFeeDef;
	}

	public void setAdvSettleFeeDef(ChargeFeeDef advSettleFeeDef) {
		this.advSettleFeeDef = advSettleFeeDef;
	}

	public ChargeFeeDef getReturnFeeDef() {
		return returnFeeDef;
	}

	public void setReturnFeeDef(ChargeFeeDef returnFeeDef) {
		this.returnFeeDef = returnFeeDef;
	}

	public Indicator getRepayFreeIntInd() {
		return repayFreeIntInd;
	}

	public void setRepayFreeIntInd(Indicator repayFreeIntInd) {
		this.repayFreeIntInd = repayFreeIntInd;
	}
	

    /******************** bpm相关 ********************/
    @PropertyInfo(name = "审批状态", length = 2)
	public ApprovalStatus approvalStatus;

    @PropertyInfo(name = "审批订单号",length = 100)
	public String orderNo ;

    public ApprovalStatus getApprovalStatus() {
        return approvalStatus;
    }

    public void setApprovalStatus(ApprovalStatus approvalStatus) {
        this.approvalStatus = approvalStatus;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

	/******************** 新增息费参数 ********************/

	public String zHupperLimitOfRate;
	public String zHrateCalculationStandard;
	public Date zHinterestRateStartDate;
	public String fXcostBaffleLimit;
	public Date fXpenaltyRateStartDate;
	public String guaranteeFeeDef_upperLimitOfRate;
	public BigDecimal guaranteeFeeDef_rate;
	public String rateCalculationStandard;
	public Date GuaranteeFeeDef_startDate;
	public String rateCalculationType;
	public String advSettleFeeDef_costBaffleType;
	public String advSettleFeeDef_CostBaffleLimit;
	public BigDecimal advSettleFeeDef_rate;
	public String advSettleFeeDef_refund;
	public String lowestRefund;
	public Date advSettleFeeDef_startDate;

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

	public Date getzHinterestRateStartDate() {
		return zHinterestRateStartDate;
	}

	public void setzHinterestRateStartDate(Date zHinterestRateStartDate) {
		this.zHinterestRateStartDate = zHinterestRateStartDate;
	}

	public String getfXcostBaffleLimit() {
		return fXcostBaffleLimit;
	}

	public void setfXcostBaffleLimit(String fXcostBaffleLimit) {
		this.fXcostBaffleLimit = fXcostBaffleLimit;
	}

	public Date getfXpenaltyRateStartDate() {
		return fXpenaltyRateStartDate;
	}

	public void setfXpenaltyRateStartDate(Date fXpenaltyRateStartDate) {
		this.fXpenaltyRateStartDate = fXpenaltyRateStartDate;
	}

	public String getGuaranteeFeeDef_upperLimitOfRate() {
		return guaranteeFeeDef_upperLimitOfRate;
	}

	public void setGuaranteeFeeDef_upperLimitOfRate(String guaranteeFeeDef_upperLimitOfRate) {
		this.guaranteeFeeDef_upperLimitOfRate = guaranteeFeeDef_upperLimitOfRate;
	}

	public BigDecimal getGuaranteeFeeDef_rate() {
		return guaranteeFeeDef_rate;
	}

	public void setGuaranteeFeeDef_rate(BigDecimal guaranteeFeeDef_rate) {
		this.guaranteeFeeDef_rate = guaranteeFeeDef_rate;
	}

	public String getRateCalculationStandard() {
		return rateCalculationStandard;
	}

	public void setRateCalculationStandard(String rateCalculationStandard) {
		this.rateCalculationStandard = rateCalculationStandard;
	}

	public Date getGuaranteeFeeDef_startDate() {
		return GuaranteeFeeDef_startDate;
	}

	public void setGuaranteeFeeDef_startDate(Date guaranteeFeeDef_startDate) {
		GuaranteeFeeDef_startDate = guaranteeFeeDef_startDate;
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

	public BigDecimal getAdvSettleFeeDef_rate() {
		return advSettleFeeDef_rate;
	}

	public void setAdvSettleFeeDef_rate(BigDecimal advSettleFeeDef_rate) {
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

	public Date getAdvSettleFeeDef_startDate() {
		return advSettleFeeDef_startDate;
	}

	public void setAdvSettleFeeDef_startDate(Date advSettleFeeDef_startDate) {
		this.advSettleFeeDef_startDate = advSettleFeeDef_startDate;
	}

	public Integer getCycleIntervalValue() {
		return cycleIntervalValue;
	}

	public void setCycleIntervalValue(Integer cycleIntervalValue) {
		this.cycleIntervalValue = cycleIntervalValue;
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
}
