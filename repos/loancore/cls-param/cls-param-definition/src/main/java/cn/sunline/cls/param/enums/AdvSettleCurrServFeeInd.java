package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 提前结清当期服务费标准
 * 
 * @author yuyang
 */
@EnumInfo({
	"D|按日收服务费",
	"A|收全额服务费",
	"C|账单日收全额服务费",
	"U|不收服务费"
})
public enum AdvSettleCurrServFeeInd {

	/**
	 * 按日收服务费
	 */
	D,
	/**
	 * 收全额服务费
	 */
	A,
	/**
	 * 账单日收全额服务费
	 */
	C,
	/**
	 * 不收服务费
	 */
	U
}
