package cn.caijiajia.repayengine.service.job;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.HandleStatus;
import cn.caijiajia.repayengine.service.event.Event;
import cn.caijiajia.repayengine.service.event.EventType;
import cn.caijiajia.repayengine.service.event.IEventService;
import cn.caijiajia.repayengine.service.event.handler.HandleResult;
import cn.caijiajia.repayengine.service.event.handler.IEventHandler;
import cn.caijiajia.repayengine.service.impl.event.handler.EventHandlerFactory;
import cn.caijiajia.repayengine.util.DateUtil;
import cn.caijiajia.repayengine.util.SchedulerExt;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.caijiajia.schedulerplus.client.ShardingContext;
import cn.caijiajia.tradecommon.tradeutil.ExceptionUtils;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import com.alibaba.fastjson.JSON;
import com.google.common.util.concurrent.RateLimiter;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
public abstract class AbstractEventHandleShardingJob extends JobExecutor {

    /**
     * 并行执行的线程数量
     */
    private static final Integer DEFAULT_THREAD_COUNT = 1;
    /**
     * 单次获取到的event的最大数量
     */
    private static final Integer DEFAULT_EVENT_LIMIT = 1000;

    private static final Integer DEFAULT_EVENT_LIMIT_V2 = 100;
    /**
     * event执行最大失败次数
     */
    private static final Integer DEFAULT_FAILURE_TIMES = 5;
    /**
     * 线程池默认最大等待量
     */
    private static final int MAX_WAIT_TASK_COUNT = 500;

    private static final List<String> DEFAULT_HANDLE_TYPES = Arrays.asList(EventType.EVENTTYPE_REPAY_UPDATE);

    @Autowired
    private IEventService eventService;
    @Autowired
    private EventHandlerFactory eventHandlerFactory;

    @Autowired
    private DistributedLock distributedLock;

    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        // 解析外部参数
        AbstractEventHandleShardingJob.EventJobParams eventJobParams = Json2ParamsBean(externalData);

        // 分片信息
        Integer shardingItem = shardingContext.getShardingItem();
        Integer shardingTotal = shardingContext.getShardingTotal();
        eventJobParams.setShardingTotal(shardingTotal == null ? 1 : shardingTotal);
        eventJobParams.setShardingItem(shardingItem == null ? 0 : shardingItem);
        String jobName = getJobName();
        log.info("[" + jobName + "]分片总数=" + shardingTotal + ", 当前分片=" + shardingItem
                + ", 处理任务状态:" + getHandleStatus(eventJobParams).toString()
                + ", 处理任务类型:" + eventJobParams.getEventTypeOrDefault().toString());

        try {
            if (ObjectUtils.allNotNull(eventJobParams.eventNo, eventJobParams.eventTypes)) {
                handleEventByUniqueKey1(eventJobParams.eventNo, eventJobParams.eventTypes.get(0));
            } else {
                handleEvents(parseProcessThreads(eventJobParams.getThreadCountOrDefault()), eventJobParams);
            }
        } catch (InterruptedException e) {
            log.error("发生中断异常", e);
            throw ExceptionUtils.innerError("发生中断异常" + e.getMessage());
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    /**
     * 解析外部配置参数到bean
     *
     * @param externalData
     * @return
     */
    private AbstractEventHandleShardingJob.EventJobParams Json2ParamsBean(String externalData) {
        try {
            return StringUtils.isNotBlank(externalData) ?
                    JSON.parseObject(externalData, AbstractEventHandleShardingJob.EventJobParams.class) : new AbstractEventHandleShardingJob.EventJobParams();
        } catch (Exception e) {
            throw ExceptionUtils.innerError("解析外部参数中断异常,externalData:" + externalData + ", errorMsg:" + e.getMessage());
        }
    }

    private void handleEventByUniqueKey1(String eventNo, String eventType) {
        List<Event> event = eventService.selectByUniqueKey1(eventNo, eventType);
        if (CollectionUtils.isNotEmpty(event)) {
            handleEvent(event.get(0));
        }
    }

    private void handleEvents(int nThread, AbstractEventHandleShardingJob.EventJobParams eventJobParams) throws InterruptedException {
        RateLimiter rateLimiter = null;
        if (eventJobParams.getPermitsPerSecond() > 0) {
            rateLimiter = RateLimiter.create(eventJobParams.getPermitsPerSecond());
        }
        Date date = DateUtil.toDate(LocalDateTime.now());
        Long lastEventId = 0L;
        AtomicInteger eventCounter = new AtomicInteger(0);
        SchedulerExt scheduler = null;
        if (nThread > 1) {
            scheduler = new SchedulerExt(nThread, eventJobParams.getMaxWaitCountOrDefault());
        }

        try {
            List<Event> events = getEvents(lastEventId, date, eventJobParams);

            while (CollectionUtils.isNotEmpty(events)) {
                for (Event te : events) {
                    //判断是否加限流
                    if (Objects.nonNull(rateLimiter)) {
                        rateLimiter.acquire();
                    }
                    lastEventId = te.getId();
//                    log.info("当前分片：" + eventJobParams.getShardingItem() + ", 对应 event Id: " + lastEventId);
                    if (scheduler != null) {
                        addTaskToScheduler(scheduler, te);
                    } else {
                        handleEvent(te);
                    }
                }

                if (eventCounter.addAndGet(events.size()) < eventJobParams.getMaxEventSizePerExecuteOrDefault()) {
                    events = getEvents(lastEventId, date, eventJobParams);
                } else {
                    break;
                }
            }
        } finally {
            if (scheduler != null) {
                scheduler.shutdown();
                scheduler.awaitTermination();
            }
        }
    }

    /**
     * 多条件查询本分片要处理的event
     */
    protected List<Event> getEvents(Long lastEventId, Date date, AbstractEventHandleShardingJob.EventJobParams eventJobParams) {
        return eventService.queryEventsWithJoinRepayApply(eventJobParams.getShardingTotal(), eventJobParams.getShardingItem(),
                date, lastEventId, eventJobParams.getMaxFailureTimesOrDefault(), eventJobParams.getEventLimitOrDefault(),
                getRepayType(), getRepayWay(), eventJobParams.getEventTypeOrDefault(), getHandleStatus(eventJobParams));
    }

    private void addTaskToScheduler(final SchedulerExt scheduler, final Event te) throws InterruptedException {
        scheduler.sched(() -> {
            try {
                handleEvent(te);
            } catch (Exception e) {
                log.error("处理事件发生错误:" + te.getEventNo(), e);
            }
        });
    }

    private void handleEvent(Event te) throws CjjServerException {
        String key = "repayengine:eventHandleShardingJob:" + te.getEventNo();
        try {
            distributedLock.lock(key);
            // 重新生成 requestId
            initRequestId();
            log.info("「EVENT」处理事件: " + getJobName() + " : " + te.getEventNo() + " : " + ParameterThreadLocal.getRequestId());
            IEventHandler handler = eventHandlerFactory.getEventHandler(te.getEventType());
            HandleResult hr = handler.handle(te);
            eventService.handledEvent(te.getEventNo(), hr.getHandleStatus(), hr.getHandleMsg(), CommonConst.REPAY_ENGINE);
        } catch (Exception e) {
            log.warn("「EVENT」处理发生错误:" + JSON.toJSONString(te), e);
            eventService.handledEvent(te.getEventNo(), HandleStatus.FAILED, "处理失败：" + StringUtils.left(e.getMessage(), 200), CommonConst.REPAY_ENGINE);
        } finally {
            distributedLock.unlock(key);
        }
    }

    private void initRequestId() {
        String requestId = UUID.randomUUID().toString() + ".E";
        ParameterThreadLocal.setRequestId(requestId);
    }

    private int parseProcessThreads(Integer nThread) {
        return Math.min(Math.max(nThread, 1), 100);
    }

    protected String getJobName() {
        return "BaseEventHandleShardingJob";
    }

    public abstract String getRepayType();

    public abstract String getRepayWay();

    public abstract List<String> getHandleStatus(AbstractEventHandleShardingJob.EventJobParams eventJobParams);

    @Data
    protected static class EventJobParams {
        // 每个Job启动核心线程数，默认1
        private Integer threadCount;
        // 每个Job最大等待任务数
        private Integer maxWaitCount;
        // 指定event编号，默认空
        private String eventNo;
        // 指定event处理类型，默认为null，全部类型都处理
        private List<String> eventTypes;
        // 指定event处理状态，默认INIT,FAILED,RETRY
        private List<String> handleStatus;
        // 每次Job查询event数量，默认1000
        private Integer eventLimit;
        // 指定最大失败次数，默认5次
        private Integer maxFailureTimes;
        // 总分片数
        private Integer shardingTotal;
        // 当前分片
        private Integer shardingItem;
        // 限流，每秒处理event数量
        private double permitsPerSecond;
        // 单次Job拉起最大执行任务数，如果Job执行超时可调节此参数
        private Integer maxEventSizePerExecute;

        public Integer getThreadCountOrDefault() {
            return TradeUtils.nvl(threadCount, DEFAULT_THREAD_COUNT);
        }

        public Integer getMaxWaitCountOrDefault() {
            return TradeUtils.nvl(maxWaitCount, MAX_WAIT_TASK_COUNT);
        }

        public Integer getEventLimitOrDefault() {
            return TradeUtils.nvl(eventLimit, DEFAULT_EVENT_LIMIT);
        }

        public Integer getEventLimitOrDefaultV2() {
            return TradeUtils.nvl(eventLimit, DEFAULT_EVENT_LIMIT_V2);
        }

        public Integer getMaxFailureTimesOrDefault() {
            return TradeUtils.nvl(maxFailureTimes, DEFAULT_FAILURE_TIMES);
        }

        public List<String> getEventTypeOrDefault() {
            return CollectionUtils.isEmpty(eventTypes) ? DEFAULT_HANDLE_TYPES : eventTypes;
        }

        public Integer getMaxEventSizePerExecuteOrDefault() {
            return TradeUtils.nvl(maxEventSizePerExecute, 500);
        }

    }
}
