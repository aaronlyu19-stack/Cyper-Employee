package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 费率计算标准
 * 
 * @author tzx
 */
@EnumInfo({
	"APR|APR",
	"IRR|IRR"
})
public enum RateCalculationStandard {

	/**
	 * APR
	 */
	APR,
	/**
	 * IRR
	 */
	IRR
}
