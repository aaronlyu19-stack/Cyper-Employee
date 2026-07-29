package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 五级分类
 * 
 * @author yuyang
 */
@EnumInfo({
	"A|正常", 
	"B|关注", 
	"C|次级",
	"D|可疑",
	"E|损失"
})
public enum FiveTier{
	
	/**
	 * 正常
	 */
	A,
	/**
	 * 关注
	 */
	B,
	/**
	 * 次级
	 */
	C,
	/**
	 * 可疑
	 */
	D,
	/**
	 * 损失
	 */
	E;
	
}
