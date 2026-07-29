package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 贷款终止标识
 * 
 * @author yuyang
 */
@EnumInfo({
	"N|不停计",
	"A|按账龄",
	"D|按逾期天数"
})
public enum TerminateInd {

	/**
	 * 不终止 Never
	 */
	N("不停计"),
	/**
	 * 按账龄终止 Age code 
	 */
	A("按账龄"),
	/**
	 * 按逾期天数终止 over due Days 
	 */
	D("按逾期天数");
	private String desc;
	
	private TerminateInd(String desc){
		this.desc = desc;
	}
	
	public String getDesc(){
		return desc;
	}
}
