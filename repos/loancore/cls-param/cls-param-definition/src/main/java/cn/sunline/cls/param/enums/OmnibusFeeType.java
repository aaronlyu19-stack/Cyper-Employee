package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 费用类型
 */
@EnumInfo({
	"FX|罚息",
	"ZH|综合费率",
	"GFD|担保费",
	"ADV|提前结清手续费"
})
public enum OmnibusFeeType {
	/**
	 * 罚息
	 */
	FX,
	/**
	 * 综合费率
	 */
	ZH,
	/**
	 * 担保费
	 */
	GFD,
	/**
	 * 提前结清手续费
	 */
	ADV,
	
}
