package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;


/**
 * 非应计状态
 *
 */
@EnumInfo({
	"Y|非应计",
	"N|应计",
	"R|非应计转回应计"
})
public enum UnmemoStatus {
	Y(true),
	N(false),
	R(false),
	;
	boolean isOffSheet;
	UnmemoStatus(boolean isOffSheet){
		this.isOffSheet = isOffSheet;
	}
	
	public boolean isOffSheet() {
		return this.isOffSheet;
	}

}
