package cn.caijiajia.channelcoreapi.integration.rocketmq.impl;

import org.springframework.stereotype.Component;
import cn.caijiajia.channelcoreapi.constants.CallError;
import cn.caijiajia.channelcoreapi.constants.trackaction.UploadTdActionType;
import cn.caijiajia.channelcoreapi.integration.BaseZhxDelegator;
import cn.caijiajia.channelcoreapi.integration.rocketmq.IRocketMqProductDelegator;

@Component
public class ZhxRocketMqProductDelegator extends BaseZhxDelegator implements IRocketMqProductDelegator{

	
	@Override
	public void uploadAction(String channel, String uid, String mobile, UploadTdActionType type) {
	}
	
	@Override
	public void uploadApplyComplete(String uid, String lawId, String name) {
	}
	
	@Override
	protected String callError() {
		return CallError.CALL_ROCKETMQ_FIRST_LOGIN_ERROR.getMsg();
	}

}
