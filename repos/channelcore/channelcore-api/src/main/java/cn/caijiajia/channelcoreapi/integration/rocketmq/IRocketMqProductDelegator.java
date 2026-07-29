package cn.caijiajia.channelcoreapi.integration.rocketmq;

import cn.caijiajia.channelcoreapi.constants.trackaction.UploadTdActionType;
import cn.caijiajia.channelcoreapi.integration.IDelegator;

public interface IRocketMqProductDelegator extends IDelegator {
	
	/**
	 * <strong> API上报用户行为归因消息 </strong>
	 * @param channel
	 * @param uid
	 * @param mobile
	 * @param type
	 */
	void uploadAction(String channel, String uid, String mobile, UploadTdActionType type);
	
	
	void uploadApplyComplete(String uid, String lawId, String name);
}
