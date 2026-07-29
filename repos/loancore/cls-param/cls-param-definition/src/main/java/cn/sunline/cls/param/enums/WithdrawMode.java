package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 放款模式
 * 
 * @author yuyang
 */
@EnumInfo({
	"L|放款到客户",
	"M|结算到商户",
	"P|放款到客户不记账",
	"N|结算到商户不记账",
	"W|重分期"
})
public enum WithdrawMode {
	
	/**
	 * 放款到客户 Lending (建contr建loan建order)
	 */
	L("放款到客户"),
	/**
	 * 结算到商户 Merchant (建contr建loan不order)
	 */
	M("结算到商户"),
	/**
	 * 放款到客户不记账
	 */
	P("放款到客户不记账"),
	/**
	 * 结算到商户不记账
	 */
	N("结算到商户不记账"),
	/**
	 * 重分期
	 */
	W("重分期");

	private String desc;
	
	private WithdrawMode(String desc){
		this.desc = desc;
	}
	
	public String getDesc(){
		return desc;
	}
}
