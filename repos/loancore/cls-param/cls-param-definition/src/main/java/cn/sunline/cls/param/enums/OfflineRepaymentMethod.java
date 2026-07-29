package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;
/**
 * 离线还款方式
 */
@EnumInfo({
	"Y|提前结清",
	"N|离线还款"
})
public enum OfflineRepaymentMethod {
	/**
	 * 提前结清
	 */
	Y("提前结清"),
	/**
	 * 离线还款
	 */
	N("离线还款");

	private String desc;

	private OfflineRepaymentMethod(String desc){
		this.desc = desc;
	}

	public String getDesc(){
		return desc;
	}
}
