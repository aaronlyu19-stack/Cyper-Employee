package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 贷款注册状态
 * 
 * @author yuyang
 */
@EnumInfo({
	"U|未审核",
	"P|执行中",
	"S|已完成",
	"C|已撤消",
	"V|已失效",
		"F|失败待重提"
})
public enum LoanRegStatus {

	/**
	 * 未审核
	 */
	U,
	/**
	 * 执行中 Processing
	 */
	P,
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
	 * 失败待重提 Failed
	 */
	F
}
