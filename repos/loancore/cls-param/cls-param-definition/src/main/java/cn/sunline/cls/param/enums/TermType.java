package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 期供类型
 * 
 * @author yuyang
 */
@EnumInfo({
	"D|溢缴款",
	"J|随借随还转出",
	"L|随借随还转入",
	"P|固定期限趸交",
	"Q|固定期限转入"
})
public enum TermType {
  
	/**
	 * 溢缴款标记, 不实际产生term
	 */
	D(false,false),
	/**
	 * 随借随还转出
	 */
	J(true,false),
	/**
	 * 随借随还转入
	 */
	L(false,true),
	/**
	 * 固定期限趸交
	 */
	P(false,false),
	/**
	 * 固定期限转入
	 */
	Q(false,true)
	;
	
	boolean isXfrOut;
	boolean isXfrIn;
	
	TermType(boolean isXfrOut, boolean isXfrIn){
		this.isXfrOut = isXfrOut;
		this.isXfrIn = isXfrIn;
	}
	
	public boolean isXfrOut(){
		return isXfrOut;
	}
	public boolean isXfrIn(){
		return isXfrIn;
	}
}
