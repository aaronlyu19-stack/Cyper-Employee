package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 代偿原因
 * 
 * @author yuyang
 */
@EnumInfo({
	"B|锁定码代偿",
	"D|逾期天数代偿",
	"A|账龄代偿",
	"C|累计代偿次数",
	"R|主动回购"
})
public enum CompenReason {

	/**
	 * 锁定码代偿
	 */
	B("锁定码代偿"),
	/**
	 * 逾期天数代偿
	 */
	D("逾期天数代偿"),
	/**
	 * 账龄代偿
	 */
	A("账龄代偿"),
	/**
	 * 累计代偿次数
	 */
	C("累计代偿次数"),
	/**
	 * 主动回购
	 */
	R("主动回购")
	;
	
	private String desc;
	
	private CompenReason(String desc){
		this.desc = desc;
	}
	
	public String getDesc(){
		return desc;
	}
}
