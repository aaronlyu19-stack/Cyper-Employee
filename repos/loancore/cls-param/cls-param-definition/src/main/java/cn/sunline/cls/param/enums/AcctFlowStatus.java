package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 账户流水状态
 * 
 * @author yuyang
 */
@EnumInfo({
	"J|支付中",
	"S|已支付",
	"F|支付失败"
})
public enum AcctFlowStatus {

	/**
	 * 支付中
	 */
	J,
	/**
	 * 已支付
	 */
	S,
	/**
	 * 支付失败
	 */
	F
}
