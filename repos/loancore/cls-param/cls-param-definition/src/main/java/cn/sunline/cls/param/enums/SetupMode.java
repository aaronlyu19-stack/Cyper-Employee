package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 开户模式
 * 
 * @author yuyang
 */
@EnumInfo({
	"C|仅开户",
	"L|开户放款"
})
public enum SetupMode {
	
	/**
	 * 仅开户 sign Contract only (建contr不loan)
	 */
	C("仅开户"),
	/**
	 * 开户放款 sign contract setup Loan (建contr建loan建order)
	 */
	L("开户放款");
	private String desc;
	
	private SetupMode(String desc){
		this.desc = desc;
	}
	
	public String getDesc(){
		return desc;
	}
}
