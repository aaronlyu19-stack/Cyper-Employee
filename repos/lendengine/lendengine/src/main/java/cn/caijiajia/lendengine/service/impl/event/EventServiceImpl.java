package cn.caijiajia.lendengine.service.impl.event;


import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.lendengine.base.Converter;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.mq.EventMaxFailedTimesMsg;
import cn.caijiajia.lendengine.common.mq.LendengineMsgTopic;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.constant.HandleStatus;
import cn.caijiajia.lendengine.domain.TEvent;
import cn.caijiajia.lendengine.domain.TEventExample;
import cn.caijiajia.lendengine.mapper.TEventMapper;
import cn.caijiajia.lendengine.producer.LendengineProducer;
import cn.caijiajia.lendengine.service.event.Event;
import cn.caijiajia.lendengine.service.event.IEventService;
import cn.caijiajia.lendengine.service.event.QueryEventParams;
import cn.caijiajia.lendengine.util.Args;
import cn.caijiajia.lendengine.util.ConvertUtils;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import cn.caijiajia.lendengine.util.IDUtils;
import com.alibaba.fastjson.JSON;
import com.github.pagehelper.PageHelper;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Created by houjun on 2016-4-20.
 */
@Slf4j
@Service
public class EventServiceImpl implements IEventService {

    @Autowired
    private TEventMapper tEventMapper;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private Configs configs;

    @Autowired
    private LendengineProducer lendengineProducer;

    private static Date calcNextHandleTime(int handleTimes) {
        int addMinutes = (int) Math.pow(2, handleTimes - 1);
        return DateUtils.addMinutes(new Date(), addMinutes);
    }

    private static EventMaxFailedTimesMsg buildMaxEventFailedTimesMsg(TEvent event) {
        return EventMaxFailedTimesMsg.builder()
                .eventNo(event.getEventNo())
                .eventType(event.getEventType())
                .sender("lendengine")
                .uid(LendengineMsgTopic.EXCHANGE_EVENT_MAX_FAILED_TIMES)
                .build();
    }

    @Override
    public String saveEvent(Event event, String operator) throws CjjServerException {
        Args.notNull(event, "event");
        Args.notNull(operator, "operator");
        if (StringUtils.isNotBlank(event.getEventNo())) {
            throw ExceptionUtils.innerError("传入的事件须是新增的。");
        }
        TEvent tEvent = new TEvent();
        modelMapper.map(event, tEvent);
        tEvent.setEventNo(IDUtils.genId());
        tEvent.setEventDataJsonStr(JSON.toJSONString(event.getEventData()));
        tEvent.setCreateBy(operator);
        tEventMapper.insertSelective(tEvent);
        return tEvent.getEventNo();
    }

    @Override
    @Transactional(rollbackFor = Exception.class, value = "lendengineTransactionManager")
    public void handledEvent(String eventNo, HandleStatus handleStatus, String handleMsg, String operNo) throws CjjServerException {
        Args.notNull(eventNo, "eventNo");
        Args.notNull(operNo, "operNo");

        TEventExample tEventExample = new TEventExample();
        tEventExample.createCriteria().andEventNoEqualTo(eventNo);
        List<TEvent> tEvents = tEventMapper.selectByExample(tEventExample);
        if (CollectionUtils.isEmpty(tEvents)) {
            return;
        }
        TEvent tEvent = tEvents.get(0);

        if (HandleStatus.isSuccess(tEvent.getHandled())) {
            log.warn("事件" + eventNo + "已处理，忽略。");
            return;
        }

        TEvent updateEven = new TEvent();

        updateEven.setHandled(handleStatus.toString());
        updateEven.setLastHandleMsg(handleMsg);
        updateEven.setLastHandleTime(new Date());
        if (HandleStatus.isSuccess(handleStatus)) {
            updateEven.setFinishTime(new Date());
        } else if (HandleStatus.isRetry(handleStatus)) {
            updateEven.setNextHandleTime(DateUtils.addMinutes(new Date(), 1));
        } else {
            Integer handledTimes = tEvent.getHandledTimes() + 1;
            updateEven.setHandledTimes(handledTimes);
            updateEven.setNextHandleTime(calcNextHandleTime(handledTimes));
            if (handledTimes != null
                    && handledTimes.intValue() == configs.getMaxEventHandleTimesOnFailed()) {
                //发送神策消息
                lendengineProducer.sendMaxEventFailedTimesMsg(buildMaxEventFailedTimesMsg(tEvent));
            }
        }

        updateEven.setModifyBy(operNo);

        TEventExample selectExample = new TEventExample();
        selectExample.createCriteria().andIdEqualTo(tEvent.getId()).andFversionEqualTo(tEvent.getFversion());
        if (tEventMapper.updateByExampleSelective(updateEven, selectExample) == 0) {
            throw ExceptionUtils.newServerException(ErrorRspCode.ILLEGAL_VERSION_UPDATE, tEvent.getEventNo());
        }

        if (HandleStatus.isSuccess(updateEven.getHandled())) {
            tEventMapper.backup(tEvent.getId());
            tEventMapper.deleteByPrimaryKey(tEvent.getId());
        }

    }

    @Override
    public List<Event> queryNeedHandleEvents(Date deadlineHandleDate, Long lastEventId, int count) {
        Args.notNull(deadlineHandleDate, "deadlineHandleDate");
        Args.notNull(lastEventId, "lastEventId");
        List<TEvent> events = tEventMapper.queryNeedHandleEvents(deadlineHandleDate, lastEventId, count, configs.getMaxEventHandleTimesOnFailed());
        return convert(events);
    }

    @Override
    public List<Event> queryNeedHandleEvents(QueryEventParams queryEventParams) {
        Args.notNull(queryEventParams.getDeadlineHandleDate(), "deadlineHandleDate");
        Args.notNull(queryEventParams.getLastEventId(), "lastEventId");

        PageHelper.startPage(1, queryEventParams.getCount());
        TEventExample example = new TEventExample();
        example.createCriteria()
                .andNextHandleTimeLessThan(queryEventParams.getDeadlineHandleDate())
                .andIdGreaterThan(queryEventParams.getLastEventId())
                .andHandledIn(queryEventParams.getStatuses())
                .andHandledTimesLessThan(queryEventParams.getMaxEventHandleTimesOnFailed())
                .andEventTypeIn(queryEventParams.getEventType());

        example.setOrderByClause("id asc");
        List<TEvent> events = tEventMapper.selectByExampleWithBLOBs(example);
        log.info("queryParams is {} events size is {}", JSON.toJSONString(queryEventParams), events.size());
        return convert(events);
    }

    private List<Event> convert(List<TEvent> events) {
        return ConvertUtils.convert(events, new Converter<TEvent, Event>() {
            @Override
            public Event convert(TEvent source) {
                Event target = modelMapper.map(source, Event.class);
                target.setEventData(JSON.parseObject(source.getEventDataJsonStr(), Map.class));
                return target;
            }
        });
    }

    @Override
    public Event queryEventByPrimaryKey(Long id) {
        Args.notNull(id, "id");
        TEvent tEvent = tEventMapper.selectByPrimaryKey(id);
        if (tEvent != null) {
            Event event = modelMapper.map(tEvent, Event.class);
            event.setEventData(JSON.parseObject(tEvent.getEventDataJsonStr(), Map.class));
            return event;
        }
        return null;
    }

    @Override
    public List<Event> queryEventsByEventIds(List<Long> eventIds) {
        TEventExample tEventExample = new TEventExample();
        tEventExample.createCriteria()
                .andIdIn(eventIds);
        List<TEvent> tEvents = tEventMapper.selectByExample(tEventExample);
        if (!CollectionUtils.isEmpty(tEvents)) {
            return tEvents.stream()
                    .map(tEvent -> {
                        Event event = new Event();
                        modelMapper.map(tEvent, event);
                        return event;
                    })
                    .collect(Collectors.toList());
        }
        return Lists.newArrayList();
    }

    @Override
    public Event queryEventByBizSerial(String bizSerial, String suffix) {
        TEventExample tEventExample = new TEventExample();
        tEventExample.createCriteria().andBizSerialEqualTo(bizSerial + "_" + suffix);
        List<TEvent> tEvents = tEventMapper.selectByExampleWithBLOBs(tEventExample);
        if (CollectionUtils.isEmpty(tEvents)) {
            return null;
        }
        Event event = new Event();
        modelMapper.map(tEvents.get(0), event);
        event.setEventData(JSON.parseObject(tEvents.get(0).getEventDataJsonStr(), Map.class));
        return event;
    }

}
