package cn.caijiajia.lendengine.service.job;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.configuration.GrayLevelSwitchConfig;
import cn.caijiajia.lendengine.constant.FunSwitchCode;
import cn.caijiajia.lendengine.constant.HandleStatus;
import cn.caijiajia.lendengine.constant.LendEngineGraySwitchFuncName;
import cn.caijiajia.lendengine.producer.LendengineProducer;
import cn.caijiajia.lendengine.service.event.Event;
import cn.caijiajia.lendengine.service.event.EventType;
import cn.caijiajia.lendengine.service.event.IEventService;
import cn.caijiajia.lendengine.service.event.QueryEventParams;
import cn.caijiajia.lendengine.service.event.handler.HandleResult;
import cn.caijiajia.lendengine.service.event.handler.IEventHandler;
import cn.caijiajia.lendengine.service.impl.event.handler.EventHandlerFactory;
import cn.caijiajia.lendengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import cn.caijiajia.lendengine.util.scheduler.SchedulerExt;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Created by houjun on 2016-4-25.
 */
@Slf4j
@JobInfo(jobName = "eventHandleJob")
public class EventHandleJob extends JobExecutor {

    private static final Integer QUERY_EVENT_COUNTS = 50;
    private static final String EVENT_TRIGGER_TYPE = "triggerType";
    private static final String SYNC_LEND_STATUS = "syncLendStatus";
    @Autowired
    private IEventService eventService;
    @Autowired
    private EventHandlerFactory eventHandlerFactory;
    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    private SchedulerExt schedulerExt;
    @Autowired
    private Configs configs;
    @Autowired
    private LendengineProducer lendengineProducer;
    @Autowired
    private ConfigFunctions configFunctions;

    /**
     * {"type":"sync"}
     *
     * @param externalData
     * @return
     */
    @Override
    public JobResult execute(String externalData) {
        try {
            log.info("event job externalData is {}", externalData);
            // 判断是否是新的event处理逻辑
            boolean newHandlerFlag = configFunctions.isSwitchOn(FunSwitchCode.NEW_EVENT_HANDLER_SWITCH);
            if (newHandlerFlag) {
                handleEvents(externalData);
            } else {
                handleEvents();
            }
        } catch (InterruptedException e) {
            log.error("发生中断异常", e);
            throw ExceptionUtils.innerError("发生中断异常" + e.getMessage());
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    private void handleEvents() throws InterruptedException {//NOSONAR
        Date date = new Date();
        Long lastEventId = 0L;
        List<Event> events = eventService.queryNeedHandleEvents(date, lastEventId, QUERY_EVENT_COUNTS);
        while (true) {
            if (events.isEmpty()) {
                break;
            }
            if (GrayLevelSwitchConfig.isOn(LendEngineGraySwitchFuncName.EVENT_IDS_SWITCH, configs)) {
                List<Long> eventIds = events.stream().map(Event::getId).collect(Collectors.toList());
                lendengineProducer.sendEventIds(eventIds);
                // 取最后一个eventId
                lastEventId = eventIds.get(eventIds.size() - 1);
            } else {
                dealEvent(events);
                //取最后一个eventId
                lastEventId = events.get(events.size() - 1).getId();
            }
            events = eventService.queryNeedHandleEvents(date, lastEventId, QUERY_EVENT_COUNTS);
        }
    }


    private boolean syncLendStatusFlag(String externalData) {
        if (Strings.isNullOrEmpty(externalData)) {
            return false;
        }

        try {
            Map<String, Object> parseMap = JSON.parseObject(externalData, Map.class);
            return Optional.ofNullable(parseMap)
                    .filter(map -> map.containsKey(EVENT_TRIGGER_TYPE))
                    .map(map -> (map.get(EVENT_TRIGGER_TYPE).toString()).equals(SYNC_LEND_STATUS))
                    .orElse(false);
        } catch (Exception e) {
            log.warn("parse job externalData to map error externalData is {} .", externalData, e);
            return false;
        }
    }

    private void handleEvents(String externalData) throws InterruptedException {
        // 判断是同步状态 还是 放款其他action
        boolean syncStatusFlag = syncLendStatusFlag(externalData);

        QueryEventParams params = QueryEventParams.builder()
                .deadlineHandleDate(new Date())
                .maxEventHandleTimesOnFailed(configs.getMaxEventHandleTimesOnFailed())
                .count(QUERY_EVENT_COUNTS)
                .statuses(Lists.newArrayList("INIT", "FAILED", "RETRY"))
                .build();

        if (syncStatusFlag) {
            params.setEventType(EventType.getSyncType());
        } else {
            params.setEventType(EventType.getLendType());
        }

        Long lastEventId = 0L;
        params.setLastEventId(lastEventId);

        Long loopTotalCnt = 0L;
        List<Event> events = eventService.queryNeedHandleEvents(params);
        long startTime = System.currentTimeMillis();
        while (true) {
            if (events.isEmpty()) {
                break;
            }

            loopTotalCnt += events.size();
            dealEvent(events);
            lastEventId = events.get(events.size() - 1).getId();

            params.setLastEventId(lastEventId);
            events = eventService.queryNeedHandleEvents(params);
        }
        log.info("job external data is {}, run data count is {}, cost time is {}", externalData, loopTotalCnt, System.currentTimeMillis() - startTime);
    }

    public void dealEvent(List<Event> events) throws InterruptedException {//NOSONAR{
        for (Event te : events) {
            if (schedulerExt != null) {
                addTaskToScheduler(schedulerExt, te);
            } else {
                handleEvent(te);
            }
        }
    }

    private void addTaskToScheduler(final SchedulerExt scheduler, final Event te) throws InterruptedException {
        scheduler.sched(new Runnable() {
            @Override
            public void run() {
                try {
                    handleEvent(te);
                } catch (Exception e) {
                    log.error("处理事件发生错误:" + te.getEventNo(), e);
                }
            }
        });
    }

    public void handleEvent(Event te) throws CjjServerException {
        String key = "LENDENGINE:eventHandleJob:" + te.getEventNo();
        try {
            distributedLock.lock(key, 60 * 5);
            // 重新生成 requestId
            initRequestId();
            log.info("「LELog」 「EVENT」 处理事件: " + te.getEventNo() + " : " + ParameterThreadLocal.getRequestId());
            //加锁后重新查询event,并且放弃处理过的event
            Event safeEvent = eventService.queryEventByPrimaryKey(te.getId());
            if (safeEvent == null) {
                log.warn("「LELog」 「EVENT」 事件未找到记录: " + te.getEventNo());
                return;
            }
            IEventHandler handler = eventHandlerFactory.getEventHandler(safeEvent.getEventType());
            HandleResult hr = handler.handle(safeEvent);
            eventService.handledEvent(safeEvent.getEventNo(), hr.getHandleStatus(), hr.getHandleMsg(), "lendengine");
        } catch (Exception e) {
            log.warn("「LELog」 「EVENT」 处理发生错误: " + JSON.toJSONString(te), e);
            eventService.handledEvent(te.getEventNo(), HandleStatus.FAILED, "处理失败：" + StringUtils.left(e.getMessage(), 200), "lendengine");
        } finally {
            distributedLock.unlock(key);
        }
    }

    private void initRequestId() {
        String requestId = UUID.randomUUID().toString() + ".E";
        ParameterThreadLocal.setRequestId(requestId);
    }
}
