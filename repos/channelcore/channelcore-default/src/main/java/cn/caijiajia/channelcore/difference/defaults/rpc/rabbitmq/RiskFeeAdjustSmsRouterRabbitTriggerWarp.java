package cn.caijiajia.channelcore.difference.defaults.rpc.rabbitmq;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONPath;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.RabbitTriggerWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.entity.RabbitMqProcessRequest;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.rpc.rabbitmq.RabbitMsgLegalityVerifier;
import cn.caijiajia.channelcore.service.config.Configs;
/**
 * <strong>调价消息路由触发器</strong>
 * @author shaowei.duan
 */
@Service
public class RiskFeeAdjustSmsRouterRabbitTriggerWarp extends GetwayRouterRabbitTrigger{
	 @Autowired
	 private RabbitTriggerWrapMapper rabbitTriggerWrapMapper;
	 @Autowired
	 private Configs configs;
	 
	 /**
     * 调价消息解析实现
     */
     public class RiskFeeAdjustSmsVerifier implements RabbitMsgLegalityVerifier {

		@Override
		public void verifier(Request request) throws ServiceException {
			RabbitMqProcessRequest rabbitMqReq = (RabbitMqProcessRequest) request;
			String bodyData = rabbitMqReq.getBodyData();
            @SuppressWarnings("unchecked")
            List<String> channels = (List<String>) JSONPath.read(bodyData, "$..channel");
            if (null == channels || channels.isEmpty()) return ;
            //
            String channel = channels.get(0);
            Map<String,JSONObject> channel_params = configs.getChannelParams() ;
            List<String> configBusiT = new ArrayList<>();
            channel_params.keySet().stream().forEach(channelKey -> {
            	configBusiT.add(channelKey);
            }); 
            /////// channel 字段
            if (!configBusiT.contains(channel)) {
            	log.info("消息 channel:{} 类型 ,被忽略 !",channel);
            	return ;
            }
            /////// 遍历 uid 对应 channel
            @SuppressWarnings("unchecked")
            List<String> uids = (List<String>) JSONPath.read(bodyData, "$..uid");
            for (int i = 0, maxFor = 5; (maxFor > i && i < uids.size()); i++) {
                String uid = uids.get(i);
                UserApply userApply = rabbitTriggerWrapMapper
                        .getUserApplyPass(uid);
                if (null == userApply) {
                    continue;
                } else {
                    rabbitMqReq.setRouteName(userApply.getChannel());
                    break;
                }
            }
		}

		@Override
		public String[] routeKeyName() {
			return new String[] {"channelcore.queue.riskFeeAdjustSms"};
		}
    }
    
     @Override
     public void afterPropertiesSet() throws Exception {
     	super.afterPropertiesSet();
     	rabbitMsgLegalityVerifiers.add(new RiskFeeAdjustSmsVerifier());
     }     
}
