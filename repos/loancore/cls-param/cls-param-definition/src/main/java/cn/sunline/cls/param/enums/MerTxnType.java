package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 商户交易类型
 * 
 * @author yuyang
 */
@EnumInfo({
	"S|销售",
	"R|退货"
})
public enum MerTxnType {

	/**
	 * 销售 Sale 
	 */
	S,
	
	/**
	 * 退货 Return
	 */
	R
}
