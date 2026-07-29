package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 产品组类型
 * 
 * @author yuyang
 */
@EnumInfo({
	"D|订单制", 
	"Z|账单制"
})
public enum ProductGroupType{
	
	/**
	 * 订单制
	 */
	D,
	/**
	 * 账单制
	 */
	Z
}
