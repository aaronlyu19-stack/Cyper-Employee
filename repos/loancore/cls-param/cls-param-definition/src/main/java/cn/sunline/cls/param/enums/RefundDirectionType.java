package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 退款放心
 * @author Lenovo
 *
 */
@EnumInfo({
	"RY|进溢缴款",
    "RF|向客户打款"
})
public enum RefundDirectionType {

	/**
	 * 进溢缴款
	 */
	RY("进溢缴款"),
	/**
	 * 向客户打款
	 */
	RF("向客户打款");
	
private String desc;
	
	private RefundDirectionType(String desc){
		this.desc = desc;
	}
	
	public String getDesc(){
		return desc;
	}
}
