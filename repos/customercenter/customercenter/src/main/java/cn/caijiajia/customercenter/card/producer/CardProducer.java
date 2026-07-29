package cn.caijiajia.customercenter.card.producer;

import cn.caijiajia.customercenter.base.msg.AddCardBindChannelMsg;
import cn.caijiajia.customercenter.base.msg.BindAndPreBindCardMsg;
import cn.caijiajia.customercenter.base.msg.RemoveCardBindChannelMsg;
import cn.caijiajia.customercenter.base.resp.CardEventDto;
import cn.caijiajia.customercenter.base.util.ThreadPoolUtil;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import com.alibaba.fastjson.JSON;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.concurrent.ExecutorService;

/**
 * card发出消息生产者
 *
 * @author 黄昊
 * @date 2024/5/2 2:16 PM
 */
@Component
public class CardProducer {

    private static final Logger logger = LoggerFactory.getLogger(CardProducer.class);
    private static final ExecutorService executorService = ThreadPoolUtil.newFixedThreadExecutor(50, 102400);
    @Resource
    private CjjRabbitTemplate rabbitTemplate;

    /**
     * 发送绑卡/预绑卡消息
     *
     * @param msg 绑定和预绑定卡消息内容，包含需要绑定或预绑定的信息。
     */
    public void sendBindAndPreBindMsg(BindAndPreBindCardMsg msg) {
        try {
            executorService.execute(() -> {
                logger.info("Send bind and pre bind msg content={}", msg);
                rabbitTemplate.convertAndSend(CardExchange.EXCHANGE_BIND_AND_PRE_BIND_CARD, null, msg);
            });
        } catch (Exception e) {
            logger.error("Failed to push sendBindAndPreBindMsg: {}", JSON.toJSONString(msg), e);
        }
    }

    /**
     * 发送卡添加渠道消息
     *
     * @param addCardBindChannelMsg 卡添加渠道消息体
     */
    public void sendAddChannelMsg(AddCardBindChannelMsg addCardBindChannelMsg) {
        try {
            executorService.execute(() -> {
                logger.info("Send add channel msg content={}", addCardBindChannelMsg);
                rabbitTemplate.convertAndSend(CardExchange.EXCHANGE_CARD_ADD_BIND_CHANNEL, null, addCardBindChannelMsg);
            });
        } catch (Exception e) {
            logger.error("Failed to push add channel  msg into queue: {}", JSON.toJSONString(addCardBindChannelMsg), e);
        }
    }

    /**
     * 发送卡移除渠道消息
     *
     * @param removeCardBindChannelMsg 卡移除渠道消息体
     */
    public void sendRemoveFunctionMsg(RemoveCardBindChannelMsg removeCardBindChannelMsg) {
        try {
            executorService.execute(() -> {
                logger.info("Send remove channel msg content={}", removeCardBindChannelMsg);
                rabbitTemplate.convertAndSend(CardExchange.EXCHANGE_CARD_REMOVE_BIND_CHANNEL, null, removeCardBindChannelMsg);
            });
        } catch (Exception e) {
            logger.error("Failed to push remove channel  msg into queue: {}", JSON.toJSONString(removeCardBindChannelMsg), e);
        }
    }

    /**
     * 发送卡事件消息
     *
     * @param cardEventDto 卡事件消息体
     */
    public void sendCardEvent(CardEventDto cardEventDto) {
        String msg = JSON.toJSONString(cardEventDto);
        try {
            rabbitTemplate.convertAndSend(CardExchange.EXCHANGE_CARD_EVENT_CHANNEL, null, cardEventDto);
            logger.info("发送卡信息事件消息成功: {}", msg);
        } catch (Exception e) {
            logger.warn("发送卡信息事件消息异常: {} ", msg, e);
        }
    }
}
