/***
 * 
 */
package cn.sunline.feignclient.model.tnq;

import java.math.BigDecimal;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.cls.param.enums.CycleType;
import cn.sunline.cls.param.enums.PenaltyUpType;
import cn.sunline.cls.param.enums.RatePeriod;
import cn.sunline.cls.param.enums.RepayMethod;
import cn.sunline.common.enums.Indicator;


/*** 
 * @author Lisy
 * @date 2017年3月15日
 * @version 1.0 
 */
public class TNQProductRespSubProductFeign {
	/**
	 *子产品编号
	*/
	@JsonProperty
	protected String productSubCd;
	/**
	 *描述
	*/
	@JsonProperty
	protected String description;
	/**
	 * 还款方式
	 */
	@JsonProperty
	protected RepayMethod repayMethod;
	/**
	 *期数
	*/
	@JsonProperty
	protected Integer cycleCnt;
	/**
	 *金额上限
	*/
	@JsonProperty
	protected Integer maxAmt;
	/**
	 *金额下限
	*/
	@JsonProperty
	protected Integer minAmt;
	/**
	 *标签
	*/
	@JsonProperty
	protected String tag;
	/**
     *周期间隔范围下限
    */
	@JsonProperty
    protected Integer cycleIntervalMin;
    /**
     *周期间隔范围上限
    */
	@JsonProperty
    protected Integer cycleIntervalMax;
    /**
     * 周期类型
     */
	@JsonProperty
    protected CycleType cycleType;
    /**
     * 周期间隔值 
     */
	@JsonProperty
    protected Integer cycleInterval;
	/**
	 *基准利率单位 移除 到子产品中
	*/
	@JsonProperty
	protected RatePeriod interestRatePeriod;
	/**
	 *默认基准利率
	*/
	@JsonProperty
	protected BigDecimal interestRate;
	/**
	 * 是否启用升档罚息利率
	 */
	@JsonProperty
	protected Indicator isPenaltyUp;
	/**
	 * 罚息利率单位
	 */
	@JsonProperty
	protected RatePeriod penaltyRatePeriod;
	/**
	 *默认罚息利率
	*/
	@JsonProperty
	protected BigDecimal penaltyRate;
	/**
	 * 罚息利率升档类型
	 */
	@JsonProperty
	protected PenaltyUpType penaltyUpType;
	/**
	 * 罚息利率升档值
	 */
	@JsonProperty
	protected BigDecimal penaltyUpValue;
	/**
	 *升档罚息利率
	*/
	@JsonProperty
	protected BigDecimal penaltyUpRate;
	/**
	 *默认挪用罚息利率
	*/
	@JsonProperty
	protected BigDecimal penaltyPurposeRate;
	/**
	 * 复利利率单位
	 */
	@JsonProperty
	protected RatePeriod compoundRatePeriod;
	/**
	 *默认复利利率
	*/
	@JsonProperty
	protected BigDecimal compoundRate;
	/**
	 *罚金分阶定义
	*/
	@JsonProperty
	protected MulctDefFeign mulctFeeDef;
	/**
	 *滞纳金分阶定义
	*/
	@JsonProperty
	protected LateFeeDefFeign lateFeeDef;
//	/**
//	 *开户手续费定义
//	*/
//	@JsonProperty
//	protected ChargeFeeDefItem setupFeeDef;
	/**
	 *提款提货手续费定义
	*/
	@JsonProperty
	protected ChargeFeeDefItemFeign withdrawFeeDef;
	/**
	 *延期手续费定义
	*/
	@JsonProperty
	protected ChargeFeeDefItemFeign broadenFeeDef;
	/**
	 *还款日变更手续费手续费定义
	*/
	@JsonProperty
	protected ChargeFeeDefItemFeign cycleDayChangeFeeDef;
	/**
	 *展期手续费定义
	*/
	@JsonProperty
	protected ChargeFeeDefItemFeign extendFeeDef;
	/**
	 *缩期手续费定义
	*/
	@JsonProperty
	protected ChargeFeeDefItemFeign shortenFeeDef;
	/**
	 *降额手续费定义
	*/
	@JsonProperty
	protected ChargeFeeDefItemFeign shrinkFeeDef;
	/**
	 *提前结清手续费定义
	*/
	@JsonProperty
	protected ChargeFeeDefItemFeign advSettleFeeDef;
	/**
	 *退货手续费定义
	*/
	@JsonProperty
	protected ChargeFeeDefItemFeign returnFeeDef;
	/**
	 *贷款服务费定义
	*/
	@JsonProperty
	protected ServiceFeeDefItemFeign loanServFeeDef;
	/**
	 *分期服务费定义
	*/
	@JsonProperty
	protected ServiceFeeDefItemFeign termServFeeDef;
	/**
	 *灵活包服务费定义
	*/
	@JsonProperty
	protected FlexServiceFeeDefFeign flexServFeeDef;
	/**
	 *印花税定义
	*/
	@JsonProperty
	protected ServiceFeeDefItemFeign stampTaxDef;
	/**
	 *增值税定义
	*/
	@JsonProperty
	protected ServiceFeeDefItemFeign valueAddTaxDef;
	/**
	 *其他服务费定义
	*/
	@JsonProperty
	protected List<ServiceFeeDefItemFeign> customFeeDefList;
	public String getProductSubCd() {
		return productSubCd;
	}
	public void setProductSubCd(String productSubCd) {
		this.productSubCd = productSubCd;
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
	public Integer getMaxAmt() {
		return maxAmt;
	}
	public void setMaxAmt(Integer maxAmt) {
		this.maxAmt = maxAmt;
	}
	public Integer getMinAmt() {
		return minAmt;
	}
	public void setMinAmt(Integer minAmt) {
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
    public CycleType getCycleType() {
		return cycleType;
	}
	public void setCycleType(CycleType cycleType) {
		this.cycleType = cycleType;
	}
	public Integer getCycleInterval() {
		return cycleInterval;
	}
	public void setCycleInterval(Integer cycleInterval) {
		this.cycleInterval = cycleInterval;
	}
	public BigDecimal getInterestRate() {
		return interestRate;
	}
	public void setInterestRate(BigDecimal interestRate) {
		this.interestRate = interestRate;
	}
	public RatePeriod getPenaltyRatePeriod() {
		return penaltyRatePeriod;
	}
	public void setPenaltyRatePeriod(RatePeriod penaltyRatePeriod) {
		this.penaltyRatePeriod = penaltyRatePeriod;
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
	public PenaltyUpType getPenaltyUpType() {
		return penaltyUpType;
	}
	public void setPenaltyUpType(PenaltyUpType penaltyUpType) {
		this.penaltyUpType = penaltyUpType;
	}
	public BigDecimal getPenaltyUpValue() {
		return penaltyUpValue;
	}
	public void setPenaltyUpValue(BigDecimal penaltyUpValue) {
		this.penaltyUpValue = penaltyUpValue;
	}
	public RatePeriod getCompoundRatePeriod() {
		return compoundRatePeriod;
	}
	public void setCompoundRatePeriod(RatePeriod compoundRatePeriod) {
		this.compoundRatePeriod = compoundRatePeriod;
	}
//	public ChargeFeeDefItem getSetupFeeDef() {
//		return setupFeeDef;
//	}
//	public void setSetupFeeDef(ChargeFeeDefItem setupFeeDef) {
//		this.setupFeeDef = setupFeeDef;
//	}
	public RatePeriod getInterestRatePeriod() {
		return interestRatePeriod;
	}
	public MulctDefFeign getMulctFeeDef() {
		return mulctFeeDef;
	}
	public void setMulctFeeDef(MulctDefFeign mulctFeeDef) {
		this.mulctFeeDef = mulctFeeDef;
	}
	public LateFeeDefFeign getLateFeeDef() {
		return lateFeeDef;
	}
	public void setLateFeeDef(LateFeeDefFeign lateFeeDef) {
		this.lateFeeDef = lateFeeDef;
	}
	public ChargeFeeDefItemFeign getWithdrawFeeDef() {
		return withdrawFeeDef;
	}
	public void setWithdrawFeeDef(ChargeFeeDefItemFeign withdrawFeeDef) {
		this.withdrawFeeDef = withdrawFeeDef;
	}
	public ChargeFeeDefItemFeign getBroadenFeeDef() {
		return broadenFeeDef;
	}
	public void setBroadenFeeDef(ChargeFeeDefItemFeign broadenFeeDef) {
		this.broadenFeeDef = broadenFeeDef;
	}
	public ChargeFeeDefItemFeign getCycleDayChangeFeeDef() {
		return cycleDayChangeFeeDef;
	}
	public void setCycleDayChangeFeeDef(ChargeFeeDefItemFeign cycleDayChangeFeeDef) {
		this.cycleDayChangeFeeDef = cycleDayChangeFeeDef;
	}
	public ChargeFeeDefItemFeign getExtendFeeDef() {
		return extendFeeDef;
	}
	public void setExtendFeeDef(ChargeFeeDefItemFeign extendFeeDef) {
		this.extendFeeDef = extendFeeDef;
	}
	public ChargeFeeDefItemFeign getShortenFeeDef() {
		return shortenFeeDef;
	}
	public void setShortenFeeDef(ChargeFeeDefItemFeign shortenFeeDef) {
		this.shortenFeeDef = shortenFeeDef;
	}
	public ChargeFeeDefItemFeign getShrinkFeeDef() {
		return shrinkFeeDef;
	}
	public void setShrinkFeeDef(ChargeFeeDefItemFeign shrinkFeeDef) {
		this.shrinkFeeDef = shrinkFeeDef;
	}
	public ChargeFeeDefItemFeign getAdvSettleFeeDef() {
		return advSettleFeeDef;
	}
	public void setAdvSettleFeeDef(ChargeFeeDefItemFeign advSettleFeeDef) {
		this.advSettleFeeDef = advSettleFeeDef;
	}
	public ChargeFeeDefItemFeign getReturnFeeDef() {
		return returnFeeDef;
	}
	public void setReturnFeeDef(ChargeFeeDefItemFeign returnFeeDef) {
		this.returnFeeDef = returnFeeDef;
	}
	public ServiceFeeDefItemFeign getLoanServFeeDef() {
		return loanServFeeDef;
	}
	public void setLoanServFeeDef(ServiceFeeDefItemFeign loanServFeeDef) {
		this.loanServFeeDef = loanServFeeDef;
	}
	public ServiceFeeDefItemFeign getTermServFeeDef() {
		return termServFeeDef;
	}
	public void setTermServFeeDef(ServiceFeeDefItemFeign termServFeeDef) {
		this.termServFeeDef = termServFeeDef;
	}
	public FlexServiceFeeDefFeign getFlexServFeeDef() {
		return flexServFeeDef;
	}
	public void setFlexServFeeDef(FlexServiceFeeDefFeign flexServFeeDef) {
		this.flexServFeeDef = flexServFeeDef;
	}
	public ServiceFeeDefItemFeign getStampTaxDef() {
		return stampTaxDef;
	}
	public void setStampTaxDef(ServiceFeeDefItemFeign stampTaxDef) {
		this.stampTaxDef = stampTaxDef;
	}
	public ServiceFeeDefItemFeign getValueAddTaxDef() {
		return valueAddTaxDef;
	}
	public void setValueAddTaxDef(ServiceFeeDefItemFeign valueAddTaxDef) {
		this.valueAddTaxDef = valueAddTaxDef;
	}
	public List<ServiceFeeDefItemFeign> getCustomFeeDefList() {
		return customFeeDefList;
	}
	public void setCustomFeeDefList(List<ServiceFeeDefItemFeign> customFeeDefList) {
		this.customFeeDefList = customFeeDefList;
	}
	public void setInterestRatePeriod(RatePeriod interestRatePeriod) {
		this.interestRatePeriod = interestRatePeriod;
	}
	public Indicator getIsPenaltyUp() {
		return isPenaltyUp;
	}
	public void setIsPenaltyUp(Indicator isPenaltyUp) {
		this.isPenaltyUp = isPenaltyUp;
	}
	
}
