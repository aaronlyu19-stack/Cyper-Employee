package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 提前结清标识
 * 
 * @author yuyang
 */
@EnumInfo({
	"S|允许提前结清",
	"B|预约提前结清",
	"R|不允许提前结清"
})
public enum AdvSettleInd {

	/**
	 * 允许提前结清 advSettle
	 */
	S,
	/**
	 * 预约提前结清 advSettle Booking
	 */
	B,
	/**
	 * 不允许提前结清 Refused
	 */
	R
}
