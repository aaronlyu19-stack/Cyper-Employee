package cn.sunline.cls.param.def;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Map;

import cn.sunline.cls.param.enums.FiveTier;
import cn.sunline.common.annotation.paramdef.PropertyInfo;

/**
 * 贷款减值准备金设置
 * 
 * @author yuyang
 */
public class FiveTierAccting implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 减值准备金计提比例
	 */
	@PropertyInfo(name="减值准备金计提比例")
	public Map<FiveTier, BigDecimal> fiveTierAcctingRateMap;
	
}
