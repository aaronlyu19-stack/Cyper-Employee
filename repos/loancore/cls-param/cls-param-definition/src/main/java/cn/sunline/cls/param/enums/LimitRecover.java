package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 额度恢复类型
 * 
 * @author yuyang
 */
@EnumInfo({
	"S|结清恢复额度",
	"R|还款恢复额度",
	"N|非循环额度"
})
public enum LimitRecover {
	
	/**
	 * 结清恢复额度 Settle
	 */
	S("结清恢复额度"),
	/**
	 * 还款恢复额度 Repay
	 */
	R("还款恢复额度"),
	/**
	 * 非循环额度 Never
	 */
	N("非循环额度");
	private String desc;
	
	private LimitRecover(String desc){
		this.desc = desc;
	}
	
	public String getDesc(){
		return desc;
	}
}
