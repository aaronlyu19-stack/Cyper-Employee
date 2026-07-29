package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 渠道协作方代收费方式
 * 
 * @author yuyang
 */
@EnumInfo({
	"N|不收取",
	"R|按年化费率",
	"P|按固定比例"
})
public enum AgentFeeType{
	
	/**
	 * 不收取
	 */
	N,
	/**
	 * 按年化费率 Rate
	 */
	R,
	/**
	 * 按固定比例 Proportion
	 */
	P
}
