package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 订单对账状态
 * 
 * @author yuyang
 */
@EnumInfo({
	"N|不对账",
	"U|未对账",
	"S|已对账",
	"F|对账失败"
})
public enum ClearStatus {

	/**
	 * 不对账
	 */
	N,
	/**
	 * 未对账 Un-clear
	 */
	U,
	/**
	 * 已对账 clear Success
	 */
	S,
	/**
	 * 对账失败 clear Failed
	 */
	F
}
