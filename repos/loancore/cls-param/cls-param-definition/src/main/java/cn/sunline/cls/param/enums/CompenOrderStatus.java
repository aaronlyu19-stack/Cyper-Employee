package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 代偿订单状态
 * 
 * @author yuyang
 */
@EnumInfo({
	"U|未代偿",
	"J|代偿中",
	"S|已代偿",
	"F|代偿失败",
	"C|已撤销",
	"V|已失效"
})
public enum CompenOrderStatus {
	/**
	 * 未代偿Un-Compen
	 */
	U("未代偿"),
	/**
	 * 代偿中Journey
	 */
	J("代偿中"),
	/**
	 * 已代偿Success
	 */
	S("已代偿"),
	/**
	 * 代偿失败Failed
	 */
	F("代偿失败"),
	/**
	 * 已撤销Cancel
	 */
	C("已撤销"),
	/**
	 * 已失效Void
	 */
	V("已失效");
	
	
	private String desc;
	
	CompenOrderStatus (String desc){
		this.desc = desc;
	}
	
	public String getDesc() {
		return desc;
	}
	
}
