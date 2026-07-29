/**
 * 
 */
package cn.sunline.cls.param.def;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import cn.sunline.common.annotation.paramdef.PropertyInfo;

/**
 * @author niuxiwei
 * 
 *
 */
public class CustomerRiskPricing implements Serializable {

	private static final long serialVersionUID = 1744924748894347849L;
	
	/**
	 * 用户利率等级
	 */
	@PropertyInfo(name="用户利率等级", length=18)
	public String userLevel;
	
	/**
	 * 产品代码
	 */
	@PropertyInfo(name="产品代码", length=2)
	public List<String> productCd;
	
	/**
	 * 期数
	 */
	@PropertyInfo(name="期数", length= 2)
	public List<Integer> termNo;
	
	/**
	 * 年化利率即客户风险定价
	 * 
	 * key: productCd|cycleCnt|riskLv
	 * val: riskIntRate
	 */
	@PropertyInfo(name = "年化利率", length = 2)
	public Map<String, BigDecimal> productRiskLvMap;
	/**
	 * 期利率
	 */
	@PropertyInfo(name="期利率", length=2)
	public BigDecimal termIntRate;
	
	/**
	 * 折扣
	 */
	@PropertyInfo(name="折扣", length=2)
	public BigDecimal discount;
	
	/**
	 * 调整原因
	 */
	@PropertyInfo(name="调整原因", length=64)
	public String adjReason;
	
}
