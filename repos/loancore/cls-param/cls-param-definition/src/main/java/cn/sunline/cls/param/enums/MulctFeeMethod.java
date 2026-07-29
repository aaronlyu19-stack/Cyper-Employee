package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 罚金收取方式
 * 
 * @author yuyang
 */
@EnumInfo({
	"CPD|按cpd规则收取",
	"DPD|按dpd规则收取"
})
public enum MulctFeeMethod {

	/**
	 * 按CPD规则收取
	 */
	CPD,
	/**
	 * 按DPD规则收取
	 */
	DPD
}
