package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 商品状态
 * 
 * @author yuyang
 */
@EnumInfo({
	"B|已购买",
	"R|已退货",
})
public enum ItemStatus{
	
	/**
	 * 已购买 Buy
	 */
	B,
	/**
	 * 已退货 Return
	 */
	R;
	
}
