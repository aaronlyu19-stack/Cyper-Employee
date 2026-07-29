package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 审核结果
 * 
 * @author yuyang
 */
@EnumInfo({
	"U|未审核",
	"S|通过",
	"F|拒绝",
})
public enum AuditResult{
	
	/**
	 * 未审核
	 */
	U("未审核"),
	/**
	 * 已通过 Success
	 */
	S("已通过"),
	/**
	 * 已拒绝 Failed
	 */
	F("已拒绝");
private String desc;
	
	private AuditResult(String desc){
		this.desc = desc;
	}
	
	public String getDesc(){
		return desc;
	}
	
}
