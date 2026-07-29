package cn.caijiajia.lendengine.producer;

import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.service.impl.event.handler.RetryEventSendMsgHandler;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import com.google.common.util.concurrent.RateLimiter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 基于RateLimiter的简单消息发送限速(每秒)封装类
 *
 * @author lujie
 * @date 2019-10-11 15:21
 */
@Slf4j
@Component("lendEngineRabbitTemplate")
public class LendEngineRabbitTemplate {

    //RateLimiter 限速本地缓存，不同的消息采用不同的限速
    private final static ConcurrentHashMap<String, RateLimiter> rateLimiterCache = new ConcurrentHashMap();
    //RateLimiter 限速器超时时间本地缓存，不同的消息采用不同的限速
    private final static ConcurrentHashMap<String, LocalDateTime> rateLimiterTimeOutCache = new ConcurrentHashMap();
    //RateCounter 消息积压本地缓存，不同的消息采用不同的限速
    private final static ConcurrentHashMap<String, AtomicLong> msgCounterCache = new ConcurrentHashMap();

    @Autowired
    private Configs configs;

    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;

    @Autowired
    private RetryEventSendMsgHandler retryEventSendMsgHandler;

    /**
     * 获取当前消息的限速，如读取不到配置则取默认值
     * 默认值不同仅是为了判断哪一层级的配置读不到，没有具体特征
     *
     * @param rateLimiterName 消息限速器名称
     * @return 限速值
     */
    private Integer getRateLimiterThreshold(String rateLimiterName) {

        if (!ObjectUtils.allNotNull(configs.getMessageExchangeRateLimiterConfig())) {
            return 25;
        }
        if (!ObjectUtils.allNotNull(configs.getMessageExchangeRateLimiterConfig().get(rateLimiterName))) {
            return 20;
        }
        return configs.getMessageExchangeRateLimiterConfig().get(rateLimiterName);
    }

    /**
     * 初始花限速器并做本地缓存
     *
     * @param rateLimiterName 消息限速器名称
     * @return 对应消息限速器
     */
    private RateLimiter initLimiter(String rateLimiterName) {

        RateLimiter rateLimiter = RateLimiter.create(getRateLimiterThreshold(rateLimiterName));
        this.rateLimiterCache.put(rateLimiterName, rateLimiter);
        this.rateLimiterTimeOutCache.put(rateLimiterName, LocalDateTime.now().plusSeconds(300));
        return rateLimiter;
    }

    /**
     * 初始花限速器并做本地缓存
     *
     * @param msgCounterName 消息积压统计器名称
     * @return 对应消息统计器
     */
    private AtomicLong initCounter(String msgCounterName) {
        //初始化RateLimiter
        AtomicLong rateCounter = new AtomicLong(0L);
        this.msgCounterCache.put(msgCounterName, rateCounter);
        return rateCounter;
    }

    /**
     * 有限速的发送消息
     * 风险：如始终获取不到令牌将导致消息积压在内层，直到内层撑爆，应用重启，消息丢失
     *
     * @param
     * @param msgTopic 消息名称
     * @param routeKey 路由标示
     * @param msgBody  消息体
     * @param delay    延迟时间
     */
    public void sendMessage(String msgTopic, String routeKey, Object msgBody, Long delay) {
        RateLimiter rateLimiter = rateLimiterCache.get(msgTopic);
        AtomicLong rateCounter = msgCounterCache.get(msgTopic);

        if (rateLimiter == null || LocalDateTime.now().isAfter(rateLimiterTimeOutCache.get(msgTopic))) {
            rateLimiter = initLimiter(msgTopic);
        }
        if (rateCounter == null) {
            rateCounter = initCounter(msgTopic);
        }
        rateCounter.addAndGet(1L);
        while (true) {
            if (rateLimiter.tryAcquire()) {
                try {
                    if (delay != null) {
                        rabbitTemplate.convertAndSend(msgTopic, routeKey, msgBody, delay);
                    } else {
                        rabbitTemplate.convertAndSend(msgTopic, routeKey, msgBody);
                    }
                } catch (Exception e) {
                    LELog.warn(log, e, () -> LogPayLoad.of("发送消息异常", msgBody));
                    retryEventSendMsgHandler.saveEvent(msgInfoToMap(msgTopic, routeKey, msgBody, delay));
                }
                break;
            }
        }

//        log.info(String.format("消息:%s 时间:%s 累计积压待发送消息数量:%s,当前限速：%s", msgTopic, LocalDateTime.now(), rateCounter.decrementAndGet(), rateLimiter.getRate()));
    }

    /**
     * 有限速的发送消息
     * 风险：如始终获取不到令牌将导致消息积压在内层，直到内层撑爆，应用重启，消息丢失
     *
     * @param
     * @param msgTopic 消息名称
     * @param routeKey 路由标示
     * @param msgBody  消息体
     * @param delay    延迟时间
     */
    public void sendMessageWithoutLimiter(String msgTopic, String routeKey, Object msgBody, Long delay) {
        try {
            if (delay != null) {
                rabbitTemplate.convertAndSend(msgTopic, routeKey, msgBody, delay);
            } else {
                rabbitTemplate.convertAndSend(msgTopic, routeKey, msgBody);
            }
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of("发送消息异常", msgBody));
        }
    }

    /**
     * 获取消息信息
     *
     * @param msgTopic 队列名称
     * @param routeKey 路由标示
     * @param msgBody  消息体
     * @param delay    消息延时
     * @return  消息信息
     */
    private Map<String, Object> msgInfoToMap(String msgTopic, String routeKey, Object msgBody, Long delay) {
        Map<String, Object> map = new HashMap<>();
        map.put(RetryEventSendMsgHandler.MSG_TOPIC, msgTopic);
        map.put(RetryEventSendMsgHandler.ROUTE_KEY, routeKey);
        map.put(RetryEventSendMsgHandler.MSG_BODY, msgBody);
        if (delay != null) {
            map.put(RetryEventSendMsgHandler.MSG_DELAY, delay);
        }
        return map;
    }
}