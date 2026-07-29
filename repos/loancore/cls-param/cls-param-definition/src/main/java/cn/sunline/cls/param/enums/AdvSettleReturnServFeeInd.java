package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 提前结清退还服务费标准
 * 
 * @author yuyang
 */
@EnumInfo({
	"U|不退费",
	"P|退还剩余期费",
	"D|退还剩余天费"
})
public enum AdvSettleReturnServFeeInd {

	/**
	 * 不退费
	 */
	U,
	/**
	 * 退还剩余期费
	 */
	P,
	/**
	 * 退还剩余天费
	 */
	D
}
