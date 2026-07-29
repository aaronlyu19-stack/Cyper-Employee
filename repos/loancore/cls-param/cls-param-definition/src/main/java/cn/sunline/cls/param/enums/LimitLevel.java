package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 额度级别
 * 
 * @author yuyang
 */
@EnumInfo({
	"U|客户",
	"G|产品组",
	"P|产品",
	"C|合同"
})
public enum LimitLevel {
	
	/**
	 * 客户额度cUst
	 */
	U,
	/**
	 * 产品组额度productGroup
	 */
	G,
	/**
	 * 产品额度Product
	 */
	P,
	/**
	 * 合同额度Contract
	 */
	C;

}
