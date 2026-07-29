package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 减免类型
 * 
 * @author yuyang
 */
@EnumInfo({
	"F|全额减免罚滞余额",
	"C|自定义减免金额"
})
public enum WaiveType {
	
	/**
	 * 全额减免罚滞余额 Full balance waive
	 */
	F,
	/**
	 * 自定义减免金额 Custom waive
	 */
	C
}
