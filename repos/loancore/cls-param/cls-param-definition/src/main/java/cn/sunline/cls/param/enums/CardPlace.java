package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 银行卡存放位置
 * 
 * @author yuyang
 */
@EnumInfo({
	"C|合同",
	"H|卡包"
})
public enum CardPlace {

	/**
	 * 合同 Contract
	 */
	C("合同"),
	/**
	 * 卡包 card Holder
	 */
	H("卡包");
	private String desc;
	
	private CardPlace(String desc){
		this.desc = desc;
	}
	
	public String getDesc(){
		return desc;
	}

}
