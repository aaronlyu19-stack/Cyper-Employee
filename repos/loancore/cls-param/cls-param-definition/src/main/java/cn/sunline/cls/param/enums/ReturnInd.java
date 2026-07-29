package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 退货标识
 * 
 * @author yuyang
 */
@EnumInfo({
	"N|正常退货",
	"F|全额退货",
	"R|不允许退货"
})
public enum ReturnInd {

	/**
	 * 正常退货 Normal
	 */
	N,
	/**
	 * 全额退货 Full
	 */
	F,
	/**
	 * 不允许退货 Refused
	 */
	R
}
