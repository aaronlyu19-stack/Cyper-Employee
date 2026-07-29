package cn.sunline.cls.param.def;

import java.io.Serializable;

import cn.sunline.common.annotation.paramdef.PropertyInfo;

/**
 * 资金计划
 * 
 * @author yuyang
 */
public class FundPlan implements Serializable {
	private static final long serialVersionUID = -8273519916561645747L;

	/**
	 * 资金计划代码
	 */
	@PropertyInfo(name = "资金计划代码", length = 20)
	public String fundPlanCd;

	/**
	 * 资金计划名称
	 */
	@PropertyInfo(name = "资金计划名称", length = 40)
	public String fundPlanName;
	
	/**
     * 资金合作模式
     */
    @PropertyInfo(name = "资金合作模式", length = 40)
    public String cooperationMode;
	
	/**
	 * 描述
	 */
	@PropertyInfo(name = "描述", length = 200)
	public String description;
	
//	/**
//	 * 机构类型
//	 */
//	@PropertyInfo(name = "机构类型", length = 20)
//	public String orgType;
//	/**
//	 * 合作状态
//	 */
//	@PropertyInfo(name = "合作状态", length = 20)
//	public String cooperateState;

//	/**
//	 * 资金合作方代码 {@link FundPartner #fundPartnerCd}
//	 */
//	@PropertyInfo(name = "资金合作方代码", length = 20)
//	public String fundPartnerCd;
//
//	/**
//	 * 优先级
//	 */
//	@PropertyInfo(name = "优先级", length = 3)
//	public Integer priority;
//
//	/**
//	 * 单笔金额上限
//	 */
//	@PropertyInfo(name = "单笔金额上限", length = 15, precision = 2)
//	public BigDecimal singleMaxAmt;
//
//	/**
//	 * 单笔金额下限
//	 */
//	@PropertyInfo(name = "单笔金额下限", length = 15, precision = 2)
//	public BigDecimal singleMinAmt;
//
//	/**
//	 * 单日金额上限
//	 */
//	@PropertyInfo(name = "单日金额上限", length = 15, precision = 2)
//	public BigDecimal dayMaxAmt;
//
//	/**
//	 * 年化利率上限
//	 */
//	@PropertyInfo(name = "年化利率上限", length = 16, precision = 8)
//	public BigDecimal maxYearRate;
//
//	/**
//	 * 年化利率下限
//	 */
//	@PropertyInfo(name = "年化利率下限", length = 16, precision = 8)
//	public BigDecimal minYearRate;
//
//	/**
//	 * 评分上限
//	 */
//	@PropertyInfo(name = "评分上限", length = 9)
//	public Integer maxScore;
//
//	/**
//	 * 评分下限
//	 */
//	@PropertyInfo(name = "评分下限", length = 9)
//	public Integer minScore;
//
//	/**
//	 * 标签 人群(学生,白领...) 行业(医疗,农业...) 地区(北京,天津...)
//	 * 
//	 * key - tagType - 数据字典类型 value - tagTypeVal - 数据字典值
//	 */
//	public Map<String, List<String>> tag;
//
//	/**
//	 * 是否启用
//	 */
//	@PropertyInfo(name = "是否启用", length = 50)
//	public Indicator status;

}
