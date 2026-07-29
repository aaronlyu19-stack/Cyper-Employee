package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 代偿合作方类型
 * @author mengfs
 */
@EnumInfo({
	"G|保障服务方",
	"A|渠道协作方",
	"R|兜底"
})
public enum PartnerType {
	/**
	 * 保障服务方 GuaranteePartner
	 */
	G,
	/**
	 * 渠道协作方 AgentPartner
	 */
	A,
	/**
	 * 兜底 Redeem
	 */
	R
}
