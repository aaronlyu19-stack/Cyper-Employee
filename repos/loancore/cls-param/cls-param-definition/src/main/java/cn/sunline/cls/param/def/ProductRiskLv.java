package cn.sunline.cls.param.def;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Map;

import cn.sunline.common.annotation.paramdef.PropertyInfo;

/**
 * 产品风险定价
 * 
 * @author yuyang
 */
public class ProductRiskLv implements Serializable {
	private static final long serialVersionUID = -8273519916561645747L;

	/**
	 * 产品风险定价
	 * 
	 * key: productCd|cycleCnt|riskLv
	 * val: riskIntRate
	 */
	@PropertyInfo(name = "产品风险定价", length = 2)
	public Map<String, BigDecimal> productRiskLvMap;


}
