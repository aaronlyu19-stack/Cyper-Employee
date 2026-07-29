package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 到期还款日类型
 * 
 * @author yuyang
 */
@EnumInfo({
	"C|结息日当日"
//	"D|结息日推迟天数"
})
public enum PmtDueDayType {

	/**
	 * 结息日 Cycle day
	 */
	C("结息日当日");
	/**
	 * 结息日推迟天数 Delay
	 */
//	D
	private String desc;
	
	private PmtDueDayType(String desc){
		this.desc = desc;
	}
	
	public String getDesc(){
		return desc;
	}
}
