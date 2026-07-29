package cn.caijiajia.channelcoreapi.api.consumer;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import com.alibaba.fastjson.JSON;

import cn.caijiajia.channelcoreapi.domain.lend.LeLendResultMessage;
import cn.caijiajia.channelcoreapi.domain.lend.TeLendResultMessage;
import cn.caijiajia.channelcoreapi.service.lend.LendSubmitService;
import lombok.extern.slf4j.Slf4j;

/**
 * 借款结果消息消费
 *
 * @author liuchenglong
 * @date 2025-02-28 11:20
 */
@Slf4j
@Component
public class LendResultConsumer {

    @Autowired
    private LendSubmitService lendSubmitService;

    public void receiveLendResult(@Payload Object message) {
        log.info("收到借款结果消息:{}", message instanceof String ? message : JSON.toJSONString(message));
        LeLendResultMessage leLendResultMessage = convertToLeLendResultMessage(message);
        lendSubmitService.handleLeLendResultNotify(leLendResultMessage);
    }
    
    public void receiveLendAuditReult(@Payload Object message) {
    	log.info("收到借款贷中风险审核结果消息:{}", message instanceof String ? message : JSON.toJSONString(message));
    	TeLendResultMessage leLendResultMessage = null;
    	try {
    		leLendResultMessage = ( message instanceof String)?
    				JSON.parseObject((String)message, TeLendResultMessage.class):
    					JSON.parseObject(JSON.toJSONString(message), TeLendResultMessage.class);;
		} catch (Exception e) {
			log.warn("消息格式非法不处理", e);
			return ;
		}
    	lendSubmitService.handleTlLendResultNotify(leLendResultMessage);
    }

    private LeLendResultMessage convertToLeLendResultMessage(Object message) {
        if (message instanceof String) {
            return JSON.parseObject((String) message, LeLendResultMessage.class);
        }
        return JSON.parseObject(JSON.toJSONString(message), LeLendResultMessage.class);
    }
}
