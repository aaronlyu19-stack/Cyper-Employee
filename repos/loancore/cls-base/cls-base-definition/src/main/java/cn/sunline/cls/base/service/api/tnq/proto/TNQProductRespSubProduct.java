/***
 * 
 */
package cn.sunline.cls.base.service.api.tnq.proto;

import java.math.BigDecimal;
import java.util.List;

import cn.sunline.cls.base.service.api.comm.param.proto.ChargeFeeDefItem;
import cn.sunline.cls.base.service.api.comm.param.proto.FlexServiceFeeDef;
import cn.sunline.cls.base.service.api.comm.param.proto.LateFeeDef;
import cn.sunline.cls.base.service.api.comm.param.proto.MulctDef;
import cn.sunline.cls.base.service.api.comm.param.proto.ServiceFeeDefItem;
import cn.sunline.cls.param.enums.CycleType;
import cn.sunline.cls.param.enums.PenaltyUpType;
import cn.sunline.cls.param.enums.RatePeriod;
import cn.sunline.cls.param.enums.RepayMethod;
import cn.sunline.common.enums.Indicator;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import com.fasterxml.jackson.annotation.JsonProperty;


/*** 
 * @author Lisy
 * @date 2017年3月15日
 * @version 1.0 
 */
@ApiModel("子产品列表请求对象")
public class TNQProductRespSubProduct {
	/**
	 *子产品编号
	*/
	@ApiModelProperty("子产品编号")
	@JsonProperty
	protected String productSubCd;
	/**
	 *描述
	*/
	@ApiModelProperty("描述")
	@JsonProperty
	protected String description;
	/**
	 * 还款方式
	 */
	@ApiModelProperty("还款方式 AP|等额本金 AI|等额本息 XF|等本等费 IF|先息后本 OT|一次性还本付息")
	@JsonProperty
	protected RepayMethod repayMethod;
	/**
	 *期数
	*/
	@ApiModelProperty("期数")
	@JsonProperty
	protected Integer cycleCnt;
	/**
	 *金额上限
	*/
	@JsonProperty
	@ApiModelProperty("金额上限")
	protected BigDecimal maxAmt;
	/**
	 *金额下限
	*/
	@ApiModelProperty("金额下限")
	@JsonProperty
	protected BigDecimal minAmt;
	/**
	 *标签
	*/
	@ApiModelProperty("标签")
	@JsonProperty
	protected String tag;
	/**
     *周期间隔范围下限
    */
	@ApiModelProperty("周期间隔范围下限")
	@JsonProperty
    protected Integer cycleIntervalMin;
    /**
     *周期间隔范围上限
    */
	@ApiModelProperty("周期间隔范围上限")
	@JsonProperty
    protected Integer cycleIntervalMax;
    /**
     * 周期类型
     */
	@ApiModelProperty("周期类型 D|天 M|月 Y|年")
	@JsonProperty
    protected CycleType cycleType;
    /**
     * 周期间隔值 
     */
	@ApiModelProperty("周期间隔值")
	@JsonProperty
    protected Integer cycleInterval;
	/**
	 *基准利率单位 移除 到子产品中
	*/
	@ApiModelProperty("基准利率单位 移除 到子产品中  D|天 M|月 Y|年")
	@JsonProperty
	protected RatePeriod interestRatePeriod;
	/**
	 *默认基准利率
	*/
	@ApiModelProperty("默认基准利率")
	@JsonProperty
	protected BigDecimal interestRate;
	/**
	 * 是否启用升档罚息利率
	 */
	@ApiModelProperty("是否启用升档罚息利率 Y|是 N|否")
	@JsonProperty
	protected Indicator isPenaltyUp;
	/**
	 * 罚息利率单位
	 */
	@ApiModelProperty("罚息利率单位 D|天 M|月 Y|年")
	@JsonProperty
	protected RatePeriod penaltyRatePeriod;
	/**
	 *默认罚息利率
	*/
	@ApiModelProperty("默认罚息利率")
	@JsonProperty
	protected BigDecimal penaltyRate;
	/**
	 * 罚息利率升档类型
	 */
	@ApiModelProperty("罚息利率升档类型 N|不启用 O|逾期天数 C|cpd天数 D|dpd天数")
	@JsonProperty
	protected PenaltyUpType penaltyUpType;
	/**
	 * 罚息利率升档值
	 */
	@ApiModelProperty("罚息利率升档值")
	@JsonProperty
	protected Integer penaltyUpValue;
	/**
	 *升档罚息利率
	*/
	@ApiModelProperty("升档罚息利率")
	@JsonProperty
	protected BigDecimal penaltyUpRate;
	/**
	 *默认挪用罚息利率
	*/
	@ApiModelProperty("默认挪用罚息利率")
	@JsonProperty
	protected BigDecimal penaltyPurposeRate;
	/**
	 * 复利利率单位
	 */
	@ApiModelProperty("复利利率单位 D|天 M|月 Y|年")
	@JsonProperty
	protected RatePeriod compoundRatePeriod;
	/**
	 *默认复利利率
	*/
	@ApiModelProperty("默认复利利率")
	@JsonProperty
	protected BigDecimal compoundRate;
	/**
	 *罚金分阶定义
	*/
	@ApiModelProperty("罚金分阶定义")
	@JsonProperty
	protected MulctDef mulctFeeDef;
	/**
	 *滞纳金分阶定义
	*/
	@ApiModelProperty("滞纳金分阶定义")
	@JsonProperty
	protected LateFeeDef lateFeeDef;
//	/**
//	 *开户手续费定义
//	*/
//	@JsonProperty
//	protected ChargeFeeDefItem setupFeeDef;
	/**
	 *提款提货手续费定义
	*/
	@ApiModelProperty("提款提货手续费定义")
	@JsonProperty
	protected ChargeFeeDefItem withdrawFeeDef;
	/**
	 *延期手续费定义
	*/
	@ApiModelProperty("延期手续费定义")
	@JsonProperty
	protected ChargeFeeDefItem broadenFeeDef;
	/**
	 *还款日变更手续费手续费定义
	*/
	@ApiModelProperty("还款日变更手续费手续费定义")
	@JsonProperty
	protected ChargeFeeDefItem cycleDayChangeFeeDef;
	/**
	 *展期手续费定义
	*/
	@ApiModelProperty("展期手续费定义")
	@JsonProperty
	protected ChargeFeeDefItem extendFeeDef;
	/**
	 *缩期手续费定义
	*/
	@ApiModelProperty("缩期手续费定义")
	@JsonProperty
	protected ChargeFeeDefItem shortenFeeDef;
	/**
	 *降额手续费定义
	*/
	@ApiModelProperty("降额手续费定义")
	@JsonProperty
	protected ChargeFeeDefItem shrinkFeeDef;
	/**
	 *提前结清手续费定义
	*/
	@ApiModelProperty("提前结清手续费定义")
	@JsonProperty
	protected ChargeFeeDefItem advSettleFeeDef;
	/**
	 *退货手续费定义
	*/
	@ApiModelProperty("退货手续费定义")
	@JsonProperty
	protected ChargeFeeDefItem returnFeeDef;
	/**
	 *贷款服务费定义
	*/
	@ApiModelProperty("贷款服务费定义")
	@JsonProperty
	protected ServiceFeeDefItem loanServFeeDef;
	/**
	 *分期服务费定义
	*/
	@ApiModelProperty("分期服务费定义")
	@JsonProperty
	protected ServiceFeeDefItem termServFeeDef;
	/**
	 *灵活包服务费定义
	*/
	@ApiModelProperty("灵活包服务费定义")
	@JsonProperty
	protected FlexServiceFeeDef flexServFeeDef;
	/**
	 *印花税定义
	*/
	@ApiModelProperty("印花税定义")
	@JsonProperty
	protected ServiceFeeDefItem stampTaxDef;
	/**
	 *增值税定义
	*/
	@ApiModelProperty("增值税定义")
	@JsonProperty
	protected ServiceFeeDefItem valueAddTaxDef;
	/**
	 *其他服务费定义
	*/
	@ApiModelProperty("其他服务费定义")
	@JsonProperty
	protected List<ServiceFeeDefItem> customFeeDefList;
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
	public Integer getPenaltyUpValue() {
		return penaltyUpValue;
	}
	public void setPenaltyUpValue(Integer penaltyUpValue) {
		this.penaltyUpValue = penaltyUpValue;
	}
	public RatePeriod getCompoundRatePeriod() {
		return compoundRatePeriod;
	}
	public void setCompoundRatePeriod(RatePeriod compoundRatePeriod) {
		this.compoundRatePeriod = compoundRatePeriod;
	}
	public MulctDef getMulctFeeDef() {
		return mulctFeeDef;
	}
	public void setMulctFeeDef(MulctDef mulctFeeDef) {
		this.mulctFeeDef = mulctFeeDef;
	}
	public LateFeeDef getLateFeeDef() {
		return lateFeeDef;
	}
	public void setLateFeeDef(LateFeeDef lateFeeDef) {
		this.lateFeeDef = lateFeeDef;
	}
//	public ChargeFeeDefItem getSetupFeeDef() {
//		return setupFeeDef;
//	}
//	public void setSetupFeeDef(ChargeFeeDefItem setupFeeDef) {
//		this.setupFeeDef = setupFeeDef;
//	}
	public ChargeFeeDefItem getWithdrawFeeDef() {
		return withdrawFeeDef;
	}
	public void setWithdrawFeeDef(ChargeFeeDefItem withdrawFeeDef) {
		this.withdrawFeeDef = withdrawFeeDef;
	}
	public ChargeFeeDefItem getBroadenFeeDef() {
		return broadenFeeDef;
	}
	public void setBroadenFeeDef(ChargeFeeDefItem broadenFeeDef) {
		this.broadenFeeDef = broadenFeeDef;
	}
	public ChargeFeeDefItem getCycleDayChangeFeeDef() {
		return cycleDayChangeFeeDef;
	}
	public void setCycleDayChangeFeeDef(ChargeFeeDefItem cycleDayChangeFeeDef) {
		this.cycleDayChangeFeeDef = cycleDayChangeFeeDef;
	}
	public ChargeFeeDefItem getExtendFeeDef() {
		return extendFeeDef;
	}
	public void setExtendFeeDef(ChargeFeeDefItem extendFeeDef) {
		this.extendFeeDef = extendFeeDef;
	}
	public ChargeFeeDefItem getShortenFeeDef() {
		return shortenFeeDef;
	}
	public void setShortenFeeDef(ChargeFeeDefItem shortenFeeDef) {
		this.shortenFeeDef = shortenFeeDef;
	}
	public ChargeFeeDefItem getShrinkFeeDef() {
		return shrinkFeeDef;
	}
	public void setShrinkFeeDef(ChargeFeeDefItem shrinkFeeDef) {
		this.shrinkFeeDef = shrinkFeeDef;
	}
	public ChargeFeeDefItem getAdvSettleFeeDef() {
		return advSettleFeeDef;
	}
	public void setAdvSettleFeeDef(ChargeFeeDefItem advSettleFeeDef) {
		this.advSettleFeeDef = advSettleFeeDef;
	}
	public ChargeFeeDefItem getReturnFeeDef() {
		return returnFeeDef;
	}
	public void setReturnFeeDef(ChargeFeeDefItem returnFeeDef) {
		this.returnFeeDef = returnFeeDef;
	}
	public ServiceFeeDefItem getLoanServFeeDef() {
		return loanServFeeDef;
	}
	public void setLoanServFeeDef(ServiceFeeDefItem loanServFeeDef) {
		this.loanServFeeDef = loanServFeeDef;
	}
	public ServiceFeeDefItem getTermServFeeDef() {
		return termServFeeDef;
	}
	public void setTermServFeeDef(ServiceFeeDefItem termServFeeDef) {
		this.termServFeeDef = termServFeeDef;
	}
	
	public FlexServiceFeeDef getFlexServFeeDef() {
		return flexServFeeDef;
	}
	public void setFlexServFeeDef(FlexServiceFeeDef flexServFeeDef) {
		this.flexServFeeDef = flexServFeeDef;
	}
	public ServiceFeeDefItem getStampTaxDef() {
		return stampTaxDef;
	}
	public void setStampTaxDef(ServiceFeeDefItem stampTaxDef) {
		this.stampTaxDef = stampTaxDef;
	}
	public ServiceFeeDefItem getValueAddTaxDef() {
		return valueAddTaxDef;
	}
	public void setValueAddTaxDef(ServiceFeeDefItem valueAddTaxDef) {
		this.valueAddTaxDef = valueAddTaxDef;
	}
	public List<ServiceFeeDefItem> getCustomFeeDefList() {
		return customFeeDefList;
	}
	public void setCustomFeeDefList(List<ServiceFeeDefItem> customFeeDefList) {
		this.customFeeDefList = customFeeDefList;
	}
	public RatePeriod getInterestRatePeriod() {
		return interestRatePeriod;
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
