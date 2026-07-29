package cn.caijiajia.channelcore.service.consts;

/**
 * <strong> 撞库类型枚举 </strong>
 * @author shaowei.duan
 */
public enum AccessType {
    CLOSE           ("关闭鉴权"),
    LOCAL_WHITELIST ("本地confplus白名单"),
    AUDIT_CORE         ("风控撞库"),
    LIGHT_ACCESS      ("轻资产撞库"),
    HEAVY_ACCESS      ("重资产撞库"),
    AUDIT_CORE_FAST         ("风控撞库快捷版")
    ;

    private final String desc;

	public String getDesc() {
		return desc;
	}

	private AccessType(String desc) {
		this.desc = desc;
	}
}
