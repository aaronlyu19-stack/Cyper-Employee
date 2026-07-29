package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 放款审核类型
 * 
 * @author yuyang
 */
@EnumInfo({
	"A|纯自动审核",
	"M|纯人工审核",
	"B|大于阈值转人工"
})
public enum WithdrawAuditType {

	/**
	 * 自动审核 Auto
	 */
	A("纯自动审核"),
	/**
	 * 人工审核 Manual
	 */
	M("纯人工审核"),
	/**
	 * 大于阈值转人工 Both
	 */
	B("大于阈值转人工");
	private String desc;
	
	private WithdrawAuditType(String desc){
		this.desc = desc;
	}
	
	public String getDesc(){
		return desc;
	}
}
