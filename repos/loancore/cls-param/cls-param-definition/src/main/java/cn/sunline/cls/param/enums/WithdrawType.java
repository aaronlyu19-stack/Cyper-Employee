package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 用信类型
 * 
 * @author yuyang
 */
@EnumInfo({
	"O|单次用信",
	"M|多次用信",
	"S|逐笔用信"
})
public enum WithdrawType {
	
	/**
	 * 单次用信 Once
	 */
	O("单次用信"),
	/**
	 * 多次用信 More
	 */
	M("多次用信"),
	/**
	 * 逐笔用信 Single
	 */
	S("逐笔用信");
	private String desc;
	
	private WithdrawType(String desc){
		this.desc = desc;
	}
	
	public String getDesc(){
		return desc;
	}
}
