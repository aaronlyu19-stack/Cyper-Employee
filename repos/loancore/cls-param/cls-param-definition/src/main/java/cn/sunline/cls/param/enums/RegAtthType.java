package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 提前结清标识
 * 
 * @author yuyang
 */
@EnumInfo({
	"W|减免",
	"R|退还",
	"S|快照",
	"C|收费"
})
public enum RegAtthType {

	/**
	 * 减免 waive
	 */
	W,
	/**
	 * 退还 Refund
	 */
	R,
	/**
	 * 快照 Snapshoot
	 */
	S,
	/**
	 * 收费 Charge
	 */
	C,
	
	
	;
}
