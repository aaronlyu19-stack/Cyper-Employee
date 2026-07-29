package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 账龄提升日类型
 * 
 * @author yuyang
 */
@EnumInfo({
	"C|结息日",
	"P|到期还款日",
	"G|宽限日"
})
public enum AgingType {

	/**
	 * 结息日 Cycle day
	 */
	C("结息日"),
	/**
	 * 到期还款日 Payment due day
	 */
	P("到期还款日"),
	/**
	 * 宽限日 Grace day
	 */
	G("宽限日");
	private String desc;
	
	private AgingType(String desc){
		this.desc = desc;
	}
	
	public String getDesc(){
		return desc;
	}
}
