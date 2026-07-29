package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 交易调整状态
 * 
 * @author yuyang
 */
@EnumInfo({
	"U|未生效",
	"S|已生效",
	"V|已失效"
})
public enum TxnAdjStatus {

	/**
	 * 未生效
	 */
	U,
	/**
	 * 已生效
	 */
	S,
	/**
	 * 已失效 Void
	 */
	V
}
