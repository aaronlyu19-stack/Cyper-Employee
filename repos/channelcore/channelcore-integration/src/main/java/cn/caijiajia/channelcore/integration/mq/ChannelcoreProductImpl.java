package cn.caijiajia.channelcore.integration.mq;

import java.util.Map;

import javax.annotation.Resource;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;

import cn.caijiajia.channelcore.constants.ChannelcoreExchangeConstants;
import cn.caijiajia.channelcore.entity.RabbitMqProcessRequest;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class ChannelcoreProductImpl implements ChannelcoreExchangeConstants {
    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;
	@Value("#{${system.groupling}}")
	private Map<String,String> systemGroup ;
	
    public void sendRouterEventExceedMsg(String grouping ,String routeName , String routeKey , Request request) {
    	RabbitMqProcessRequest req = null ;
    	if (request instanceof RabbitMqProcessRequest) {
    		RabbitMqProcessRequest requ = (RabbitMqProcessRequest)request;
    		requ.getMessageHeader().put(RabbitMqProcessRequest.MSG_HED_FROMEXCHANGE_KEY, 
    				ChannelcoreExchangeConstants.CHANNELCORE_EXCHANGE_ROUTER_EVENT);
    		requ.setRouteKey(routeKey);
    		requ.setRouteName(routeName);
    		req = requ ;
    	} else {
    		req = RabbitMqProcessRequest.builder()
        			.bodyData(JSON.toJSONString(request))
        			.routeKey(routeKey)
        			.routeName(routeName)
        			.build() ;
    		req.getMessageHeader().put(RabbitMqProcessRequest.MSG_HED_FROMEXCHANGE_KEY, 
    				ChannelcoreExchangeConstants.CHANNELCORE_EXCHANGE_ROUTER_EVENT);
    	}
    	req.setGrouping(StringUtils.defaultIfBlank(grouping, 
    			StringUtils.defaultIfBlank(systemGroup.get(routeName),systemGroup.get("default"))));
        rabbitTemplate.convertAndSend(CHANNELCORE_EXCHANGE_ROUTER_EVENT, req.getGrouping(), JSON.toJSONString(req));
    } ;
    
    /**
     * <strong>channelcore路由消息发送</strong>
     * @param routeName 请见‘表’ > ‘channel’ 字段
     * @param routeKey @RabbitMqHandler 注解 ‘routeKey’
     * @param request
     */
    public void sendRouterEventExceedMsg (String routeName , String routeKey , Request request) {
    	this.sendRouterEventExceedMsg(null, routeName, routeKey, request);
    } ;


	public void sendAuditMsg(String uid,String lawId,String channel,String bucketName) {
		try {
			JSONObject body=new JSONObject();
			body.put("uid",uid);
			body.put("lawId",lawId);
			body.put("channel",channel);
			body.put("bucketName",bucketName);
			rabbitTemplate.convertAndSend(APIAPPLY_EXCHANGE_APPLYCOMPLETE, null, body);
		} catch (Exception e) {
			log.error("Failed to push preAudit result", e);
		}
	}
}
