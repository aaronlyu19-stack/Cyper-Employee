package cn.caijiajia.channelcoreapi.integration.rocketmq.impl;

import java.util.Date;
import java.util.Map;

import javax.annotation.Resource;

import org.springframework.stereotype.Component;

import com.alibaba.fastjson.JSON;

import cn.caijiajia.channelcoreapi.config.ChannelApiConfigs;
import cn.caijiajia.channelcoreapi.constants.CallError;
import cn.caijiajia.channelcoreapi.constants.trackaction.UploadTdActionType;
import cn.caijiajia.channelcoreapi.domain.trackaction.ApplyContractCompleteMsg;
import cn.caijiajia.channelcoreapi.domain.trackaction.UploadTdActionData;
import cn.caijiajia.channelcoreapi.integration.BaseHbDelegator;
import cn.caijiajia.channelcoreapi.integration.rocketmq.IRocketMqProductDelegator;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;

@Component
public class HbRocketMqProductDelegator extends BaseHbDelegator implements IRocketMqProductDelegator {
	// API渠道归因行为结果消息
	private static final String EXCHANGE_TRACK_ACTION_UPLOAD = "productbase.exchange.channelTrackActionUpload";
	
	private static final String CONTRACT_EXCHANGE_APPLYCOMPLETE = "contract.exchange.applyComplete";
	
	@Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;
	@Resource
    private ChannelApiConfigs channelApiConfigs;
	
	@Override
	public void uploadAction(String channel, String uid, String mobile, UploadTdActionType type) {
		//如果归因需要转换渠道，则替换渠道名称
        Map<String, String> channelTrackNameMapping = channelApiConfigs.getChannelTrackNameMapping();
        if (channelTrackNameMapping.get(channel) != null) {
            channel = channelTrackNameMapping.get(channel);
        }
        UploadTdActionData actionData = UploadTdActionData.builder()
                .uid(uid)
                .channel(channel)
                .mobile(mobile)
                .appName(channel)
                .actionTime(new Date())
                .action(type)
                .build();
        String jsonData = JSON.toJSONString(actionData);
        try {
            log.info("发送行为数据:{}", jsonData);
            rabbitTemplate.convertAndSend(EXCHANGE_TRACK_ACTION_UPLOAD, null, actionData);
        } catch (Exception e) {
            log.error("上报归因行为失败", e);
        }
	}
	
	@Override
	public void uploadApplyComplete(String uid, String lawId, String name) {
        ApplyContractCompleteMsg applyCompleteMsg = ApplyContractCompleteMsg.builder()
                .uid(uid)
                .lawId(lawId)
                .eventTime(System.currentTimeMillis())
                .name(name)
                .msgSource("channelcore")
                .build();
        String jsonData = JSON.toJSONString(applyCompleteMsg);
        try {
            log.info("发送授信协议通知:{}", jsonData);
            rabbitTemplate.convertAndSend(CONTRACT_EXCHANGE_APPLYCOMPLETE, null, applyCompleteMsg);
        } catch (Exception e) {
            log.error("发送授信协议通知失败", e);
        }
    }
	
	
	@Override
	protected String callError() {
		return CallError.CALL_ROCKETMQ_FIRST_LOGIN_ERROR.getMsg();
	}

}
