package cn.caijiajia.channelcore.service.common.credit;

import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.service.bo.credit.CreditRealNameMobileChanngeBO;

/**
 * <strong>授信提交前处理服务类</strong>
 * 
 */
public interface ICreditBeforeRealNameAuthenService {

	/**
	 * <strong>实名手机号修改</strong>
	 * 
	 * @param channel 渠道
	 * @param lawId 案件号
	 * @param uid 还呗UID
	 * @param creditApplyRequet 进件申请对象（传空会去表查询）
	 */
	CreditRealNameMobileChanngeBO realNameMobileChannge(String channel, String lawId, String uid, CreditApplyRequest creditApplyRequet);
}
