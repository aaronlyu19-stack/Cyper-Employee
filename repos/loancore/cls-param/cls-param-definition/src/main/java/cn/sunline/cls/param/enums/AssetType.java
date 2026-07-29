package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 资产类型
 * 
 * @author yuyang
 */
@EnumInfo({
	"L|轻资产",
	"H|重资产"
})
public enum AssetType {

	/**
	 * 轻资产
	 */
	L,
	/**
	 * 重资产
	 */
	H
}
