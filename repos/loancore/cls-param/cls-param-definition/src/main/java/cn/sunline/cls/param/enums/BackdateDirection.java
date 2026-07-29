package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 回溯方向
 * 
 * @author yuyang
 */
@EnumInfo({
	"A|回溯补偿",
	"B|息费回溯"
})
public enum BackdateDirection {

	/**
	 * 回溯补偿 backdate Acru
	 */
	A,
	/**
	 * 息费回溯 Backdate
	 */
	B,
}
