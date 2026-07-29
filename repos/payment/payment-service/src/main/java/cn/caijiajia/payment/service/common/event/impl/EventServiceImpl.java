package cn.caijiajia.payment.service.common.event.impl;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.entity.EventConfig;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.enums.EventHandleStatusEnum;
import cn.caijiajia.payment.domain.bo.common.event.Event;
import cn.caijiajia.payment.repository.dto.TEvent;
import cn.caijiajia.payment.repository.manager.master.IEventRepository;
import cn.caijiajia.payment.service.common.event.IEventService;
import cn.caijiajia.payment.util.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.apache.http.util.Args;
import org.assertj.core.util.Lists;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @date 2021-09-16 10:58
 */
@Slf4j
@Service
public class EventServiceImpl implements IEventService {

    @Autowired
    private IEventRepository eventRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private PaymentConfigs paymentConfigs;

    /**
     * event 重试时间间隔
     */
    private static final Integer DEFAULT_NEXT_EVENT_HANDLE_TIME_INTERVAL = 6;

    @Override
    public Event getFirstEvent(String eventType, Date currentDay, String extendLikeValue) {
        TEvent firstEvent = eventRepository.getFirstEvent(eventType, currentDay, extendLikeValue);
        if (firstEvent == null) {
            return null;
        }
        Event event = modelMapper.map(firstEvent, Event.class);
        event.setEventData(JSON.parseObject(firstEvent.getEventDataJsonStr(), new TypeReference<Map<String, String>>() {
        }));
        return event;
    }

    @Override
    public Event getLatestEvent(Date startDate, Date endDate, List<String> handleStatus, String eventType,
                                String handleType,String extendLikeValue) {
        TEvent lastedEvent = eventRepository.getLatestEvent(startDate, endDate, handleStatus, eventType, handleType,extendLikeValue);
        if (lastedEvent == null) {
            return null;
        }
        Event event = modelMapper.map(lastedEvent, Event.class);
        event.setEventData(JSON.parseObject(lastedEvent.getEventDataJsonStr(), new TypeReference<Map<String, String>>() {
        }));
        return event;
    }

    @Override
    public Event getEventWithBlobsByUniqueKeyEventNo(String eventNo) {

        TEvent tEvent = eventRepository.getEventWithBlobsByUniqueKeyEventNo(eventNo);

        if (tEvent == null) {
            return null;
        }
        Event event = modelMapper.map(tEvent, Event.class);
        event.setEventData(JSON.parseObject(tEvent.getEventDataJsonStr(), Map.class));
        return event;
    }

    @Override
    public List<Event> listNeedHandleEvents(Date deadlineHandleDate, Long lastEventId, Integer count, Integer maxEventHandleTimesOnFailed, List<String> handleStatus, List<String> eventTypes, Integer shardingTotal, Integer shardingItem) {

        List<TEvent> handleEventList = eventRepository.listNeedHandleEvents(deadlineHandleDate, lastEventId, count, maxEventHandleTimesOnFailed, handleStatus, eventTypes, shardingTotal, shardingItem);

        if (CollectionUtil.isEmpty(handleEventList)) {
            return null;
        }

        List<Event> needHandleEventList = Lists.newArrayList();
        handleEventList.forEach(tEvent -> {
            Event event = modelMapper.map(tEvent, Event.class);
            event.setEventData(JSON.parseObject(tEvent.getEventDataJsonStr(), Map.class));
            needHandleEventList.add(event);
        });
        return needHandleEventList;
    }

    @Override
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager")
    public void handledEvent(String eventNo, EventHandleStatusEnum handleStatusEnum, String handleMsg, String operNo) throws CjjServerException {
        Args.notNull(eventNo, "eventNo");
        Args.notNull(operNo, "operNo");

        TEvent tEvent = eventRepository.getEventWithBlobsByUniqueKeyEventNo(eventNo);
        if (tEvent == null) {
            log.info("event事件不存在，忽略，eventNo：" + eventNo);
            return;
        } else if (EventHandleStatusEnum.isSuccess(tEvent.getHandleStatus())) {
            log.info("event事件已处理，忽略，eventNo：" + eventNo);
            return;
        }

        TEvent updateEvent = new TEvent();
        updateEvent.setHandleStatus(handleStatusEnum.toString());
        updateEvent.setLastHandleMsg(StringUtils.left(handleMsg, 512));
        Date now = new Date();
        updateEvent.setLastHandleTime(now);
        if (EventHandleStatusEnum.isSuccess(handleStatusEnum)) {
            // 成功
            updateEvent.setFinishTime(now);
        } else if (EventHandleStatusEnum.isRetry(handleStatusEnum)) {
            // 重试
            updateEvent.setNextHandleTime(DateUtils.addSeconds(now, getNextEventHandleTimeInterval(tEvent.getEventType())));
        } else {
            // 其他状态：重新执行
            int handledTimes = tEvent.getHandledTimes() + 1;
            updateEvent.setHandledTimes(handledTimes);
            updateEvent.setNextHandleTime(calcNextHandleTime(handledTimes));
        }
        updateEvent.setUpdateBy(operNo);

        if (eventRepository.updateByPrimaryKeySelective(tEvent.getId(), updateEvent) == 0) {
            throw new CjjServerException(ErrorRspCodeEnum.ILLEGAL_VERSION_UPDATE.getCode(), String.format(ErrorRspCodeEnum.ILLEGAL_VERSION_UPDATE.getMsg(), tEvent.getId()));
        }

        if (EventHandleStatusEnum.isSuccess(updateEvent.getHandleStatus())) {
            eventRepository.deleteByPrimaryKeyAndHandleStatus(tEvent.getId(), EventHandleStatusEnum.valueOf(updateEvent.getHandleStatus()));
        }
    }

    @Override
    public int insertEvent(Event event, String operator) {
        Args.notNull(event, "event");
        Args.notBlank(operator, "operator");

        TEvent tEvent = new TEvent();
        modelMapper.map(event, tEvent);
        tEvent.setEventDataJsonStr(JSON.toJSONString(event.getEventData()));
        tEvent.setHandleStatus(event.getEventHandleStatus().name());
        tEvent.setCreateBy(operator);
        tEvent.setUpdateBy(operator);

        return eventRepository.insertSelective(tEvent);
    }

    @Override
    public void updateByPrimaryKeySelective(Long eventId, Event event) {
        Args.notNull(eventId, "eventId");
        Args.notNull(event, "event");
        TEvent tEvent = modelMapper.map(event, TEvent.class);
        tEvent.setEventDataJsonStr(JSON.toJSONString(event.getEventData()));
        Date now = new Date();
        tEvent.setLastHandleTime(now);
        eventRepository.updateByPrimaryKeySelective(eventId, tEvent);
    }

    /**
     * event 下次执行时间，在当前时间之后延迟多长时间(单位：秒)
     *
     * @param eventType
     * @return
     */
    private Integer getNextEventHandleTimeInterval(String eventType) {

        EventConfig eventConfig = paymentConfigs.getEventConfigMap().get(eventType);
        if (eventConfig == null
                || eventConfig.getNextEventHandleTimeInterval() <= 0) {
            return DEFAULT_NEXT_EVENT_HANDLE_TIME_INTERVAL;
        }

        return eventConfig.getNextEventHandleTimeInterval();
    }

    /**
     * 下次执行时间，依次衰减
     *
     * @param hadleTimes
     * @return
     */
    private Date calcNextHandleTime(int hadleTimes) {
        int addMinutes = (int) Math.pow(2, hadleTimes - 1);
        // 衰减执行，衰减时间控制在10小时之内
        return DateUtils.addMinutes(new Date(), Math.min(addMinutes, 600));
    }
}
