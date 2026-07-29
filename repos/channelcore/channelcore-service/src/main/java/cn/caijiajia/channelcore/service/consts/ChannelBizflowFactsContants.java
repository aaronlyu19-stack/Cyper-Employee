package cn.caijiajia.channelcore.service.consts;

/**
 * <strong>渠道Bizflow流程常量类</strong>
 * 规范定义：bizflow上下文常量类按渠道个性化、标准化常量
 * ① 渠道个性化：api_appen_audit_{渠道} (进件审核)、api_appen_lend_audit_{渠道} (交易审核)
 *   例如：api_appen_audit_bryc_level_mark (百融云创_等级标签)
 * ② 标准化常量：r_channelecore_
 *   例如：r_channelecore_realname_mobile_change（）
 */
public final class ChannelBizflowFactsContants {

	/////Bizflow上下文-标准化常量
	//-----授信业务上下文
	public static final String FACTS_CREDIT_REALNAME_MOBILE_CHANNGE = "r_channelecore_audit_realname_mobile_change";//实名手机号修改标记
	//-----借款业务上下文
	
	/////Bizflow上下文-渠道个性化
	//------授信业务上下文
	public static final String FACTS_CREDIT_BRYC_BMARK = "api_appen_audit_bryc_bmark";//百融渠道_b卡分
	//------借款业务上下文
}
