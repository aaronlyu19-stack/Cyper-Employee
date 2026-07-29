package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 资产证券化状态
 * @author liqingfeng	
 * @Date 2019年7月18日
 */
@EnumInfo({ 
	"MK|封包",
	"RL|解包",
	"RP|替包",
	"DL|交割",
	"AD|交割后",
	"BB|回购",
	"TM|终止"
})
public enum AbsStatus {

	/**
	 * 封包 MARK
	 */
	MK("封包"),
	/**
	 * 解包RELIEVE
	 */
	RL("解包"),

	/**
	 * 替包REPLACE
	 */
	RP("替包"),

	/**
	 * 交割DEAL
	 */
	DL("交割"),
	/**
	 *AfterDeal
	 */
	AD("交割后"),

	/**
	 * 回购BUY_BACK
	 */
	BB("回购"),

	/**
	 * 终止TERMINATE
	 */
	TM("终止");

	private String desc;
	
	AbsStatus(String desc) {
		this.desc = desc;
	}
	
	public String getDesc() {
		return desc;
	}
}

