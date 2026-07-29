package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 催收原因
 * 
 * @author yuyang
 */
@EnumInfo({
	"B|锁定码入催",
	"A|账龄拖欠入催",
	"E|外部入催"
})
public enum CollectionReason {

	/**
	 * 锁定码入催
	 */
	B("锁定码入催"),
	/**
	 * 账龄拖欠入催
	 */
	A("账龄拖欠入催"),
	/**
	 * 外部入催
	 */
	E("外部入催");
	
	private String desc;
	
	private CollectionReason(String desc){
		this.desc = desc;
	}
	
	public String getDesc(){
		return desc;
	}
}
