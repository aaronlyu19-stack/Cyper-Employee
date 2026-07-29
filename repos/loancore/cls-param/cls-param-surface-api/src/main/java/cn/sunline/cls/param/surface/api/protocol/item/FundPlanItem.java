package cn.sunline.cls.param.surface.api.protocol.item;

import cn.sunline.common.annotation.paramdef.PropertyInfo;

import java.io.Serializable;

/**
 * 资金计划
 * 
 * @author houhuabing
 */
public class FundPlanItem implements Serializable {
	

	/**
	 * 
	 */
	private static final long serialVersionUID = 5939172348999009150L;

	/**
	 * 资金计划代码
	 */
	@PropertyInfo(name="资金计划代码", length=20)
	private String fundPlanCd;
	
	/**
	 * 资金计划名称
	 */
	@PropertyInfo(name="资金计划名称", length=40)
	private String fundPlanName;
	
	/**
     * 资金合作模式
     */
    @PropertyInfo(name = "资金合作模式", length = 40)
    private String cooperationMode;
	
	/**
	 * 描述
	 */
	@PropertyInfo(name="描述", length=200)
	private String description;
	
//	/**
//	 * 资金合作方代码
//	 * {@link FundPartner #fundPartnerCd}
//	 */
//	@PropertyInfo(name="资金合作方代码", length=20)
//	private String fundPartnerCd;
//	
//	/**
//	 * 优先级
//	 */
//	@PropertyInfo(name="优先级", length=3)
//	private Integer priority;
//	
//	/**
//	 * 单笔金额上限
//	 */
//	@PropertyInfo(name="单笔金额上限", length=15, precision=2)
//	private Double singleMaxAmt;
//	
//	/**
//	 * 单笔金额下限
//	 */
//	@PropertyInfo(name="单笔金额下限", length=15, precision=2)
//	private Double singleMinAmt;
//	
//	/**
//	 * 单日金额上限
//	 */
//	@PropertyInfo(name="单日金额上限", length=15, precision=2)
//	private Double dayMaxAmt;
//	
//	/**
//	 * 年化利率上限
//	 */
//	@PropertyInfo(name="年化利率上限", length=16, precision=8)
//	private Double maxYearRate;
//	
//	/**
//	 * 年化利率下限
//	 */
//	@PropertyInfo(name="年化利率下限", length=16, precision=8)
//	private Double minYearRate;
//	
//	/**
//	 * 评分上限
//	 */
//	@PropertyInfo(name="评分上限", length=9)
//	private Integer maxScore;
//	
//	/**
//	 * 评分下限
//	 */
//	@PropertyInfo(name="评分下限", length=9)
//	private Integer minScore;
//	
//	/**
//	 * 标签
//	 *  人群(学生,白领...)
//	 *  行业(医疗,农业...)
//	 *  地区(北京,天津...)
//	 *  
//	 *  key - tagType - 数据字典类型
//	 *  value - tagTypeVal - 数据字典值
//	 */
//	private String tag;
//	
//	/**
//	 * 是否启用
//	 */
//	@PropertyInfo(name="是否启用", length=50)
//	private String status;

	public static final  String P_FUND_PLAN_CD="fundPlanCd";
	public static final  String P_FUND_PLAN_NAME="fundPlanName";

	public String getFundPlanCd() {
		return fundPlanCd;
	}

	public void setFundPlanCd(String fundPlanCd) {
		this.fundPlanCd = fundPlanCd;
	}

	public String getFundPlanName() {
		return fundPlanName;
	}

	public void setFundPlanName(String fundPlanName) {
		this.fundPlanName = fundPlanName;
	}

    public String getCooperationMode() {
        return cooperationMode;
    }

    public void setCooperationMode(String cooperationMode) {
        this.cooperationMode = cooperationMode;
    }

    public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

//	public String getFundPartnerCd() {
//		return fundPartnerCd;
//	}
//
//	public void setFundPartnerCd(String fundPartnerCd) {
//		this.fundPartnerCd = fundPartnerCd;
//	}
//
//	public Integer getPriority() {
//		return priority;
//	}
//
//	public void setPriority(Integer priority) {
//		this.priority = priority;
//	}
//
//	public Double getSingleMaxAmt() {
//		return singleMaxAmt;
//	}
//
//	public void setSingleMaxAmt(Double singleMaxAmt) {
//		this.singleMaxAmt = singleMaxAmt;
//	}
//
//	public Double getSingleMinAmt() {
//		return singleMinAmt;
//	}
//
//	public void setSingleMinAmt(Double singleMinAmt) {
//		this.singleMinAmt = singleMinAmt;
//	}
//
//	public Double getDayMaxAmt() {
//		return dayMaxAmt;
//	}
//
//	public void setDayMaxAmt(Double dayMaxAmt) {
//		this.dayMaxAmt = dayMaxAmt;
//	}
//
//	public Double getMaxYearRate() {
//		return maxYearRate;
//	}
//
//	public void setMaxYearRate(Double maxYearRate) {
//		this.maxYearRate = maxYearRate;
//	}
//
//	public Double getMinYearRate() {
//		return minYearRate;
//	}
//
//	public void setMinYearRate(Double minYearRate) {
//		this.minYearRate = minYearRate;
//	}
//
//	public Integer getMaxScore() {
//		return maxScore;
//	}
//
//	public void setMaxScore(Integer maxScore) {
//		this.maxScore = maxScore;
//	}
//
//	public Integer getMinScore() {
//		return minScore;
//	}
//
//	public void setMinScore(Integer minScore) {
//		this.minScore = minScore;
//	}
//
//	public String getTag() {
//		return tag;
//	}
//
//	public void setTag(String tag) {
//		this.tag = tag;
//	}
//
//	public String getStatus() {
//		return status;
//	}
//
//	public void setStatus(String status) {
//		this.status = status;
//	}

	
}
