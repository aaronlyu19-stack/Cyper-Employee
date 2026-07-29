package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 入账日期类型
 * 影响利息回溯
 * @author liruilin
 *
 */
@EnumInfo({
	"P|入账日期",
	"D|交易日期"
})
public enum PostDateType {
	/**
	 * 以入账日入账
	 */
	P(false),
	/**
	 * 以交易日入账
	 * 暂时不支持按交易日入账
	 */
//	T(true),
	;
	
	/**
	 * 是否利息回溯
	 */
	private boolean isBackDate;
	PostDateType(boolean isBackDate){
		this.isBackDate = isBackDate;
	}
	public boolean isBackDate(){
		return isBackDate;
	}
}
