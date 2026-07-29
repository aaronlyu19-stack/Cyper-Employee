package cn.caijiajia.repayengine.service.producer;


import cn.caijiajia.bizevent.service.EventProducer;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.constant.EventCode;
import cn.caijiajia.repayengine.common.constant.MessageTopic;
import cn.caijiajia.repayengine.common.msg.RepayApplyResultMsg;
import cn.caijiajia.repayengine.repository.dto.TEvent;
import cn.caijiajia.repayengine.repository.mapper.TEventMapper;
import cn.caijiajia.repayengine.service.configuration.Configs;
import cn.caijiajia.repayengine.service.constants.Constant;
import cn.caijiajia.repayengine.service.event.Event;
import cn.caijiajia.repayengine.service.event.IEventService;
import cn.caijiajia.repayengine.service.impl.event.handler.RepayResultMsgHandler;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.util.DateUtil;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.REUtils;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import com.alibaba.fastjson.JSON;
import com.google.common.util.concurrent.RateLimiter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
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
@Component("repayengineRabbitTemplate")
public class RabbitTemplate {

    private static final RELog RE_LOG = RELog.of(log);

    //RateLimiter 限速本地缓存，不同的消息采用不同的限速
    private final static ConcurrentHashMap<String, RateLimiter> rateLimiterCache = new ConcurrentHashMap();
    //RateLimiter 限速器超时时间本地缓存，不同的消息采用不同的限速
    private final static ConcurrentHashMap<String, LocalDateTime> rateLimiterTimeOutCache = new ConcurrentHashMap();
    //RateCounter 消息积压本地缓存，不同的消息采用不同的限速
    private final static ConcurrentHashMap<String, AtomicLong> msgCounterCache = new ConcurrentHashMap();

    @Autowired
    private TEventMapper eventMapper;

    @Autowired
    private IEventService eventService;

    @Autowired
    private RepayResultMsgHandler repayResultMsgHandler;

    @Autowired
    private Configs configs;

    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;

    @Autowired
    private EventProducer eventProducer;

    @Autowired
    private ConfigFunctions configFunctions;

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
     * 有限速的发送消息，消息支持按照配置生成Event内容并保存
     * 风险：如始终获取不到令牌将导致消息积压在内存，甚至撑爆内存导致消息迪欧事
     *
     * @param msgTopic 消息名称
     * @param routeKey 路由标示
     * @param msgBody  消息体
     * @param
     */
    public void sendMessage(String msgTopic, String routeKey, Object msgBody) {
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
                this.sendMessageWithAsyncSupported(rabbitTemplate, msgTopic, routeKey, msgBody);
                break;
            }
            // 线程休眠，让出CPU，默认300毫秒
            threadSleep();
        }
    }

    /**
     * 此处有坑，若抛出异常，则计数器不会减去，可能会导致日志打印增多
     * 后续需要优化解决
     */
    private void printLog(String msgTopic, RateLimiter rateLimiter, AtomicLong rateCounter) {
        long count = rateCounter.decrementAndGet();
        if (count > 2) {
            log.info(String.format("消息:%s 时间:%s 累计积压待发送消息数量:%s,当前限速：%s", msgTopic, LocalDateTime.now(), count, rateLimiter.getRate()));
        }
    }

    /**
     * 有限速的发送消息，消息直接发送，如果有限流积压，则循环等待
     * 风险：如始终获取不到令牌将导致消息积压在内存，甚至撑爆内存导致消息迪欧事
     *
     * @param event 包含消息内容的Event事件
     * @param
     */
    public void sendEventMessage(Event event) {
        RateLimiter rateLimiter = rateLimiterCache.get(event.getEventType());
        AtomicLong rateCounter = msgCounterCache.get(event.getEventType());

        if (rateLimiter == null || LocalDateTime.now().isAfter(rateLimiterTimeOutCache.get(event.getEventType()))) {
            rateLimiter = initLimiter(event.getEventType());
        }
        if (rateCounter == null) {
            rateCounter = initCounter(event.getEventType());
        }
        String msgTopic = event.getEventData().get(Constant.EVENT_MESSAGE_SENDER_KEY);
        String routeKey = event.getEventData().get(Constant.EVENT_MESSAGE_SENDER_ROUTE_KEY);
        String msgBody = event.getEventData().get(Constant.EVENT_MESSAGE_SENDER_BODY);
        rateCounter.addAndGet(1L);
        while (true) {
            if (rateLimiter.tryAcquire()) {
                this.sendMessageWithAsyncSupported(rabbitTemplate, msgTopic, routeKey, msgBody);
                break;
            }
            // 线程休眠，让出CPU，默认300毫秒
            threadSleep();
        }
        printLog(msgTopic, rateLimiter, rateCounter);
    }


    private void threadSleep() {
        Map<String, Object> sendMessageThreadSleepMap = configs.getSendMessageThreadSleepMap();
        if (sendMessageThreadSleepMap.isEmpty()) {
            return;
        }
        if (Constant.THREAD_SLEEP_OPEN_SWITCH_TRUE.equals(sendMessageThreadSleepMap.get(Constant.THREAD_SLEEP_OPEN_SWITCH_KEY))) {
            try {
                Thread.sleep(getThreadSleepTime((String) sendMessageThreadSleepMap.get(Constant.THREAD_SLEEP_TIME_KEY)));
            } catch (InterruptedException e) {
                log.warn("消息发送线程中断异常");
            } catch (Exception e) {
                log.warn("线程中断异常");
            }
        }
    }

    private long getThreadSleepTime(String timeStr) {
        if (StringUtils.isBlank(timeStr)) {
            return 300;
        }
        return Long.valueOf(timeStr);
    }

    /**
     * 统一发送消息出口，支持异步化
     */
    private void sendMessageWithAsyncSupported(CjjRabbitTemplate rabbitTemplate, String msgTopic, String routeKey, Object msgBody) {
        switch (msgTopic) {
            case MessageTopic.EXCHANGE_REPAY_RESULT:
                //如果是需要异步发送的情况，保存并退出，如果不是执行后续默认逻辑
                if (repayResultMsgHandler.ifAsyncMsgSupported(msgTopic, routeKey, msgBody)) {
                    //生成Event事件并保存到数据库
                    saveMessageEvent(repayResultMsgHandler.buildMessageEvent(msgTopic, routeKey, msgBody));
                    return;
                }
                RepayApplyResultMsg repayApplyResultMsg = repayResultMsgHandler.fetchRepayApplyResultMsg(msgBody);
                //不需要异步发送的场景
                if(configFunctions.checkMqGrayEventByUid(repayApplyResultMsg.getUid())){
                    grayPrintLog("EVENT",repayApplyResultMsg);
                    eventProducer.send(EventCode.EVENT_CODE_USR_RPY,repayApplyResultMsg.getFinishedTime() == null ? (new Date()).getTime() : repayApplyResultMsg.getFinishedTime().getTime(),
                            repayApplyResultMsg.getUid(), repayApplyResultMsg);
                } else {
                    grayPrintLog("MQ",repayApplyResultMsg);
                    rabbitTemplate.convertAndSend(msgTopic, routeKey,repayApplyResultMsg );
                }
                break;
            default:
                //不需要异步发送的场景
                rabbitTemplate.convertAndSend(msgTopic, routeKey, msgBody);
                break;
        }
    }

    private void grayPrintLog(String subject, RepayApplyResultMsg repayApplyResultMsg) {
        if(configs.getMqGrayEventPrintLogConf()){
            log.info("消息迁移事件灰度日志:"+subject+",消息:"+JSON.toJSONString(repayApplyResultMsg));
        }
    }


    /**
     * 保存Event事件到数据库，供异步任务调度
     **/
    private void saveMessageEvent(Event event) {
        if (!ObjectUtils.allNotNull(event)) {
            return;
        }
        List<Event> eventList = eventService.selectByUniqueKey2(event.getBizSerial(), event.getEventType());
        if (CollectionUtils.isNotEmpty(eventList)) {
            RE_LOG.info(LogPayLoad.of("消息发送事件已存在,本次预生成消息事件忽略", event));
            return;
        }
        TEvent tEvent = new TEvent();
        BeanUtils.copyProperties(event, tEvent);
        tEvent.setEventDataJsonStr(JSON.toJSONString(event.getEventData()));
        tEvent.setHandledTimes(0);
        tEvent.setNextHandleTime(DateUtil.toDate(LocalDateTime.now()));
        tEvent.setHandleStatus(event.getHandleStatus().name());
        tEvent.setRelationBizNo(event.getRelationBizNo());
        tEvent.setSystemNo(CommonConst.REPAY_ENGINE);
        tEvent.setCreateBy(CommonConst.REPAY_ENGINE);
        tEvent.setUpdateBy(CommonConst.REPAY_ENGINE);
        try {
            eventMapper.insertSelective(tEvent);
        } catch (RuntimeException e) {
            if (REUtils.isDuplicateKeyException(e)) {
                RE_LOG.warn(e, LogPayLoad.of("保存消息发送任务：repayengine.exchange.repayResult，主键冲突", tEvent));
                return;
            }
            throw e;
        }
    }
}
