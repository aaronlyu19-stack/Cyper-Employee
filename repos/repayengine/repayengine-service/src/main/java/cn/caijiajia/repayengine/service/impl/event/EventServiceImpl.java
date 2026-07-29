package cn.caijiajia.repayengine.service.impl.event;


import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.HandleStatus;
import cn.caijiajia.repayengine.repository.dto.TEvent;
import cn.caijiajia.repayengine.repository.dto.TEventExample;
import cn.caijiajia.repayengine.repository.mapper.TEventMapper;
import cn.caijiajia.repayengine.service.configuration.Configs;
import cn.caijiajia.repayengine.service.event.Event;
import cn.caijiajia.repayengine.service.event.EventType;
import cn.caijiajia.repayengine.service.event.IEventService;
import cn.caijiajia.repayengine.service.producer.RepayEngineProducer;
import cn.caijiajia.repayengine.util.Args;
import cn.caijiajia.repayengine.util.ConvertUtils;
import cn.caijiajia.repayengine.util.DateUtil;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * @author houjun
 * @date 2016-4-20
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
    private RepayEngineProducer repayEngineProducer;

    @Override
    public String saveEvent(Event event, String operator) throws CjjServerException {
        Args.notNull(event, "event");
        Args.notNull(operator, "operator");
        if (StringUtils.isNotBlank(event.getEventNo())) {
            throw REExceptionUtils.newServerExceptionWithDevMsg(ErrorCode.COMMON_SERVER_ERROR, "传入的事件须是新增的。");
        }
        TEvent tEvent = new TEvent();
        modelMapper.map(event, tEvent);
        tEvent.setEventNo(UUID.randomUUID().toString());
        tEvent.setEventDataJsonStr(JSON.toJSONString(event.getEventData()));
        tEvent.setCreateBy(operator);
        tEventMapper.insertSelective(tEvent);
        return tEvent.getEventNo();
    }

    @Override
    public int saveEvent(Event event) throws CjjServerException {
        Args.notNull(event, "event");

        TEvent tEvent = new TEvent();
        modelMapper.map(event, tEvent);
        tEvent.setEventDataJsonStr(JSON.toJSONString(event.getEventData()));
        if (StringUtils.isBlank(tEvent.getCreateBy())) {
            tEvent.setCreateBy(CommonConst.REPAY_ENGINE);
        }
        if (StringUtils.isBlank(tEvent.getUpdateBy())) {
            tEvent.setUpdateBy(CommonConst.REPAY_ENGINE);
        }

        return tEventMapper.insertSelective(tEvent);
    }

    @Override
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
    public void handledEvent(String eventNo, HandleStatus handleStatus, String handleMsg, String operNo) throws CjjServerException {
        Args.notNull(eventNo, "eventNo");
        Args.notNull(operNo, "operNo");
        TEventExample tEventExample = new TEventExample();
        tEventExample.createCriteria().andEventNoEqualTo(eventNo);
        List<TEvent> tEvents = tEventMapper.selectByExampleWithBLOBs(tEventExample);
        if (CollectionUtils.isEmpty(tEvents)) {
            log.info("event事件不存在，忽略，eventNo：" + eventNo);
            return;
        }
        TEvent tEvent = tEvents.get(0);

        if (HandleStatus.isSuccess(tEvent.getHandleStatus())) {
            log.info("event事件已处理，忽略，eventNo：" + eventNo);
            return;
        }

        int handleFailedTimes = 0;
        TEvent updateEven = new TEvent();

        updateEven.setHandleStatus(handleStatus.toString());
        updateEven.setLastHandleMsg(StringUtils.left(handleMsg, 512));
        updateEven.setLastHandleTime(DateUtil.toDate(LocalDateTime.now()));
        if (HandleStatus.isSuccess(handleStatus)) {
            updateEven.setFinishTime(DateUtil.toDate(LocalDateTime.now()));
        } else if (HandleStatus.isRetry(handleStatus)) {
            updateEven.setNextHandleTime(DateUtils.addSeconds(DateUtil.toDate(LocalDateTime.now()), configs.getNextEventHandleTimeInterval()));
        } else {
            handleFailedTimes = tEvent.getHandledTimes() + 1;
            updateEven.setHandledTimes(handleFailedTimes);
            updateEven.setNextHandleTime(calcNextHandleTime(handleFailedTimes));
        }

        updateEven.setUpdateBy(operNo);

        TEventExample selectExample = new TEventExample();
        selectExample.createCriteria().andIdEqualTo(tEvent.getId()).andEdtionEqualTo(tEvent.getEdtion());
        if (tEventMapper.updateByExampleSelective(updateEven, selectExample) == 0) {
            throw REExceptionUtils.newClientException(ErrorCode.ILLEGAL_VERSION_UPDATE, tEvent.getEventNo());
        }

        if (HandleStatus.isSuccess(updateEven.getHandleStatus())) {
            tEventMapper.deleteByPrimaryKey(tEvent.getId());
        }
    }

    private Date calcNextHandleTime(int handleTimes) {
        int addMinutes = (int) Math.pow(2, handleTimes - 1);
        //如果衰减次数过多，会导致下次处理事件间隔特别长，控制衰减时间为10h
        return DateUtils.addMinutes(DateUtil.toDate(LocalDateTime.now()), Math.min(addMinutes, 600));
    }

    @Override
    public List<Event> queryNeedHandleEvents(Integer shardingTotal, Integer shardingItem, Date deadlineHandleDate, Long lastEventId, int count) {
        Args.notNull(deadlineHandleDate, "deadlineHandleDate");
        Args.notNull(lastEventId, "lastEventId");
        shardingTotal = (shardingTotal == null || shardingTotal == 0) ? 10 : shardingTotal;
        Integer idMantissa = shardingItem != null ? new Integer(shardingItem % shardingTotal) : shardingItem;
        List<TEvent> events = tEventMapper.queryNeedHandleEvents(idMantissa, deadlineHandleDate, lastEventId, count, configs.getMaxEventHandleTimesOnFailed());
        return ConvertUtils.convert(events, source -> {
            Event target = modelMapper.map(source, Event.class);
            target.setEventData(JSON.parseObject(source.getEventDataJsonStr(), Map.class));
            return target;
        });
    }

    @Override
    public void updateEventData(String eventNo, Map<String, String> eventData, String operator) {
        Args.notNull(eventNo, "eventNo");
        Args.notNull(eventData, "eventData");
        TEventExample tEventExample = new TEventExample();
        tEventExample.createCriteria().andEventNoEqualTo(eventNo);
        TEvent tEvent = new TEvent();
        tEvent.setEventDataJsonStr(JSONObject.toJSONString(eventData));
        tEvent.setUpdateBy(operator);
        tEventMapper.updateByExampleSelective(tEvent, tEventExample);
    }

    @Override
    public int updateEventData(String eventNo, String eventType, Map<String, String> eventData, String operator) {
        Args.notBlack(eventNo, "eventNo");
        Args.notBlack(eventType, "eventType");
        Args.notNull(eventData, "eventData");

        TEventExample example = new TEventExample();
        example.createCriteria()
                .andEventNoEqualTo(eventNo)
                .andEventTypeEqualTo(eventType);

        TEvent record = new TEvent();
        record.setEventDataJsonStr(JSONObject.toJSONString(eventData));
        if (!StringUtils.isBlank(operator)) {
            record.setUpdateBy(operator);
        }

        return tEventMapper.updateByExampleSelective(record, example);
    }

    @Override
    public void handledEventFailureManual(String eventNo) throws CjjServerException {
        Args.notNull(eventNo, "eventNo");
        TEventExample tEventExample = new TEventExample();
        tEventExample.createCriteria().andEventNoEqualTo(eventNo);
        List<TEvent> tEvents = tEventMapper.selectByExampleWithBLOBs(tEventExample);
        if (CollectionUtils.isEmpty(tEvents)) {
            log.warn("event手动cancel事件不存在，忽略，eventNo：" + eventNo);
            return;
        }
        TEvent tEvent = tEvents.get(0);
        if (HandleStatus.isSuccess(tEvent.getHandleStatus())) {
            log.warn("event手动cancel事件已处理，忽略，eventNo：" + eventNo);
            return;
        }

        TEvent updateEven = new TEvent();
        updateEven.setHandleStatus(HandleStatus.FAILED.name());
        updateEven.setLastHandleMsg("手动置失败");
        updateEven.setLastHandleTime(DateUtil.toDate(LocalDateTime.now()));
        updateEven.setHandledTimes(500);
        updateEven.setNextHandleTime(calcNextHandleTime(updateEven.getHandledTimes()));
        updateEven.setUpdateBy("repayengine_manual");

        TEventExample selectExample = new TEventExample();
        selectExample.createCriteria().andIdEqualTo(tEvent.getId()).andEdtionEqualTo(tEvent.getEdtion());
        if (tEventMapper.updateByExampleSelective(updateEven, selectExample) == 0) {
            throw REExceptionUtils.newClientException(ErrorCode.ILLEGAL_VERSION_UPDATE, tEvent.getEventNo());
        }
    }

    @Override
    public List<Event> queryNeedHandleEvents(Integer shardingTotal, Integer shardingItem, LocalDateTime deadlineHandleDate, Long lastEventId, int count,
                                             int maxEventHandleTimesOnFailed, List handleStatus, List eventTypes) {
        // 参数校验
        Args.notNull(deadlineHandleDate, "deadlineHandleDate");
        Args.notNull(lastEventId, "lastEventId");
        Args.notNull(count, "count");
        Args.notNull(maxEventHandleTimesOnFailed, "maxFailureTimes");
        Args.notEmpty(handleStatus, "handleStatus");
        Args.notEmpty(eventTypes, "eventTypes");
        Args.notNull(shardingTotal, "shardingTotal");
        Args.notNull(shardingItem, "shardingItem");

        List<TEvent> events = tEventMapper.queryEvents(deadlineHandleDate, lastEventId,
                count, maxEventHandleTimesOnFailed,
                handleStatus, eventTypes, shardingTotal, shardingItem);

        return ConvertUtils.convert(events, source -> {
            Event target = modelMapper.map(source, Event.class);
            target.setEventData(JSON.parseObject(source.getEventDataJsonStr(), Map.class));
            return target;
        });
    }

    @Override
    public List<Event> queryNeedHandleEventsV2(Integer shardingTotal, Integer shardingItem, LocalDateTime deadlineHandleDate, Long lastEventId, int count,
                                               int maxEventHandleTimesOnFailed, List handleStatus, List eventTypes) {
        // 参数校验
        Args.notNull(deadlineHandleDate, "deadlineHandleDate");
        Args.notNull(lastEventId, "lastEventId");
        Args.notNull(count, "count");
        Args.notNull(maxEventHandleTimesOnFailed, "maxFailureTimes");
        Args.notEmpty(handleStatus, "handleStatus");
        Args.notEmpty(eventTypes, "eventTypes");
        Args.notNull(shardingTotal, "shardingTotal");
        Args.notNull(shardingItem, "shardingItem");

        List<TEvent> events = tEventMapper.queryEventsV2(deadlineHandleDate, lastEventId,
                count, maxEventHandleTimesOnFailed,
                handleStatus, eventTypes, shardingTotal, shardingItem);

        return ConvertUtils.convert(events, source -> {
            Event target = modelMapper.map(source, Event.class);
            target.setEventData(JSON.parseObject(source.getEventDataJsonStr(), Map.class));
            return target;
        });
    }

    @Override
    public Event getEventByEventNo(String eventNo) {
        TEvent source = tEventMapper.getEventByEventNo(eventNo);
        if (source != null) {
            Event target = modelMapper.map(source, Event.class);
            target.setEventData(JSON.parseObject(source.getEventDataJsonStr(), Map.class));
            return target;
        }
        return null;
    }

    @Override
    public List<Event> queryEventsWithJoinRepayApply(Integer shardingTotal, Integer shardingItem, Date deadlineHandleDate,
                                                     Long lastEventId, int maxEventHandleTimesOnFailed, int count,
                                                     String repayType, String repayWay, List<String> eventTypes,
                                                     List<String> handleStatus) {
        Args.notNull(deadlineHandleDate, "deadlineHandleDate");
        Args.notNull(lastEventId, "lastEventId");
        Args.notNull(repayType, "repayType");
        Args.notNull(repayWay, "repayWay");
        Args.notNull(shardingTotal, "shardingTotal");
        Args.notNull(shardingItem, "shardingItem");
        Args.notNull(maxEventHandleTimesOnFailed, "maxEventHandleTimesOnFailed");
        Args.notEmpty(handleStatus, "handleStatus");

        List<TEvent> events = tEventMapper.queryEventsWithJoinRepayApply(shardingTotal, shardingItem, deadlineHandleDate,
                lastEventId, count, maxEventHandleTimesOnFailed, repayType, repayWay, eventTypes, handleStatus);
        return ConvertUtils.convert(events, source -> {
            Event target = modelMapper.map(source, Event.class);
            target.setEventData(JSON.parseObject(source.getEventDataJsonStr(), Map.class));
            return target;
        });
    }

    @Override
    public List<Event> selectByUniqueKey1(String eventNo, String eventType) {
        Args.notNull(eventNo, "eventNo");
        Args.notNull(eventType, "eventType");
        TEventExample tEventExample = new TEventExample();
        tEventExample.createCriteria()
                .andEventNoEqualTo(eventNo)
                .andEventTypeEqualTo(eventType);
        List<TEvent> events = tEventMapper.selectByExampleWithBLOBs(tEventExample);
        return ConvertUtils.convert(events, source -> {
            Event target = modelMapper.map(source, Event.class);
            target.setEventData(JSON.parseObject(source.getEventDataJsonStr(), Map.class));
            return target;
        });
    }

    @Override
    public List<Event> selectByUniqueKey2(String bizSerial, String eventType) {
        Args.notNull(bizSerial, "bizSerial");
        Args.notNull(eventType, "eventType");
        TEventExample tEventExample = new TEventExample();
        tEventExample.createCriteria()
                .andBizSerialEqualTo(bizSerial)
                .andEventTypeEqualTo(eventType);
        List<TEvent> events = tEventMapper.selectByExampleWithBLOBs(tEventExample);
        return ConvertUtils.convert(events, source -> {
            Event target = modelMapper.map(source, Event.class);
            target.setEventData(JSON.parseObject(source.getEventDataJsonStr(), Map.class));
            return target;
        });
    }

    @Override
    public List<Event> getEventByRelationBizNoEventType(String relationBizNo, String eventType) {
        Args.notBlack(relationBizNo, "relationBizNo");
        Args.notBlack(eventType, "eventType");

        TEventExample example = new TEventExample();
        example.setOrderByClause("create_at DESC");
        TEventExample.Criteria criteria = example.createCriteria();
        criteria.andRelationBizNoEqualTo(relationBizNo)
                .andEventTypeEqualTo(eventType);
        List<TEvent> tEvents = tEventMapper.selectByExampleWithBLOBs(example);

        return ConvertUtils.convert(tEvents, source -> {
            Event target = modelMapper.map(source, Event.class);
            target.setEventData(JSON.parseObject(source.getEventDataJsonStr(), Map.class));
            return target;
        });
    }
}
