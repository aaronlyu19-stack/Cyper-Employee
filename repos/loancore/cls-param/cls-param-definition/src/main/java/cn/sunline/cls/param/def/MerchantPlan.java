package cn.sunline.cls.param.def;

import java.io.Serializable;

import cn.sunline.common.annotation.paramdef.PropertyInfo;
import cn.sunline.common.enums.Indicator;

/**
 * 商户计划
 * 
 * @author yuyang
 */
public class MerchantPlan implements Serializable {
	private static final long serialVersionUID = -8273519916561645747L;

	/**
	 * 商户计划代码
	 */
	@PropertyInfo(name = "商户计划代码", length = 20)
	public String merchantPlanCd;

	/**
	 * 商户计划名称
	 */
	@PropertyInfo(name = "商户计划名称", length = 40)
	public String merchantPlanName;

	/**
	 * 描述
	 */
	@PropertyInfo(name = "描述", length = 200)
	public String description;

	/**
	 * 是否启用
	 */
	@PropertyInfo(name = "是否启用", length = 50)
	public Indicator status;

	
	

}
