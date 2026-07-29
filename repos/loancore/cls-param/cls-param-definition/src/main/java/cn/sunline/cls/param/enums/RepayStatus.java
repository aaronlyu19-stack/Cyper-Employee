package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 账单还款状态
 * 
 * @author yuyang
 */
@EnumInfo({
	"U|未结清",
	"S|已结清"
})
public enum RepayStatus {

	/**
	 * 未结清
	 */
	U,
	/**
	 * 已结清
	 */
	S
}
