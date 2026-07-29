package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 费用挡板上限
 * 
 * @author tzx
 */
@EnumInfo({
	"F|LPR4倍",
	"S|自定义固定值",
	"L|按费用上限组合",
})
public enum CostBaffleLimit {

	/**
	 * LPR4倍
	 */
	F,
	/**
	 * 自定义固定值
	 */
	S,
	/**
	 * 按费用上限组合
	 */
	L
}
