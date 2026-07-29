package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 还款登记状态
 * 
 * @author yuyang
 */
@EnumInfo({
	"U|未审核",
	"S|已完成",
	"C|已撤消",
	"V|已失效",
	"P|已入账"
})
public enum RepayRegStatus {

	/**
	 * 已申请
	 */
	U,
	/**
	 * 已完成 Success
	 */
	S,
	/**
	 * 已撤消 Cancel
	 */
	C,
	/**
	 * 已失效 Void
	 */
	V,
	/**
	 * 已入账
	 */
	P
}
