package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 代偿订单类型
 * 
 * @author yuyang
 */
@EnumInfo({
	"LC|全额代偿",
	"TC|按期代偿",
	"LR|全额回购"
//	"TR|按期回购"
})
public enum CompenType {

	/**
	 * 全额代偿 Loan Compensatory
	 */
	LC,
	/**
	 * 按期代偿 Term Compensatory
	 */
	TC,
	/**
	 * 全额回购 Loan Redeem
	 */
	LR
	/**
	 * 按期回购 Term Redeem
	 */
//	TR
}
