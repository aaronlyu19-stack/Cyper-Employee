package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/** 
 * 抵质押类型
 * 
 * @author Lisy
 * @date 2017年5月8日
 * @version 1.0 
 */
@EnumInfo({
	"C|车抵押",
	"H|房抵押",
	"B|票据抵押"
})
public enum MortgageType {
	/**
	 * 车抵押-car
	 */
	C,
	/**
	 * 房抵押-house
	 */
	H,
	/**
	 * 票据抵押-bill
	 */
	B;
}
