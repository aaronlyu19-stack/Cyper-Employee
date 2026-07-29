package cn.caijiajia.channelcore.difference.defaults.rpc.rabbitmq;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONPath;

import cn.caijiajia.channelcore.entity.RabbitMqProcessRequest;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.rpc.rabbitmq.RabbitMsgLegalityVerifier;
import cn.caijiajia.channelcore.service.config.Configs;
/**
 * <strong>退汇消息路由触发器</strong>
 * @author shaowei.duan
 */
@Service
public class RemittanceBackRouterRabbitTriggerWarp extends GetwayRouterRabbitTrigger{
	@Autowired
	private Configs configs;
	/**
     * 退汇消息解析实现
     */
    public class RemittanceBackVerifier implements RabbitMsgLegalityVerifier {
		@Override
		public void verifier(Request request) {
			RabbitMqProcessRequest rabbitMqReq = (RabbitMqProcessRequest) request;
			String bodyData = rabbitMqReq.getBodyData();
            @SuppressWarnings("unchecked")
            List<String> channels = (List<String>) JSONPath.read(bodyData, "$..channel");
            if (null == channels || channels.isEmpty()) return ;
            //////渠道 TCJR PPD
            String channel = channels.get(0);
            Map<String,JSONObject> channelParams = configs.getChannelParams() ;
            if (channelParams.get(channel) == null) {
            	log.info("退汇渠道不支持{},被忽略!",channel);
            	return ;
            }
            rabbitMqReq.setRouteName(channel);
		}

		@Override
		public String[] routeKeyName() {
			return new String[] {"channelcore.queue.remittanceBack"};
		}
    }
	
    @Override
    public void afterPropertiesSet() throws Exception {
    	super.afterPropertiesSet();
    	rabbitMsgLegalityVerifiers.add(new RemittanceBackVerifier());
    }
}
