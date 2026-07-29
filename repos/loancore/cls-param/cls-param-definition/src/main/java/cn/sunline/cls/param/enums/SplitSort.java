package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 拆分后金额排序
 * 
 * @author yuyang
 */
@EnumInfo({
	"A|金额由小到大",
	"D|金额由大到小"
})
public enum SplitSort {
	/**
	 * 金额由小到大 Asc
	 */
	A,
	/**
	 * 金额由大到小 Desc
	 */
	D
}
