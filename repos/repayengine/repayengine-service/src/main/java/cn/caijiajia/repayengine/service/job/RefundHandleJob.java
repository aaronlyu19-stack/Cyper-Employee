package cn.caijiajia.repayengine.service.job;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.HandleStatus;
import cn.caijiajia.repayengine.service.configuration.Configs;
import cn.caijiajia.repayengine.service.event.Event;
import cn.caijiajia.repayengine.service.event.EventType;
import cn.caijiajia.repayengine.service.event.IEventService;
import cn.caijiajia.repayengine.service.event.handler.HandleResult;
import cn.caijiajia.repayengine.service.event.handler.IEventHandler;
import cn.caijiajia.repayengine.service.impl.event.handler.EventHandlerFactory;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.SchedulerExt;
import cn.caijiajia.schedulerplus.client.*;
import cn.caijiajia.tradecommon.tradeutil.ExceptionUtils;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 退款Job
 *
 * @author gaozhaolu
 * 2019-12-08
 */
@Slf4j
@JobInfo(jobName = "refundHandleJob")
public class RefundHandleJob extends JobExecutor {

    /**
     * 并行执行的线程数量
     */
    private static final Integer DEFAULT_THREAD_COUNT = 1;
    /**
     * 单次获取到的event的最大数量
     */
    private static final Integer DEFAULT_EVENT_LIMIT = 500;
    /**
     * Job执行器内最大等待任务量
     */
    private static final int MAX_WAIT_TASK_COUNT = 500;
    /**
     * event执行最大失败次数
     */
    private static final Integer DEFAULT_FAILURE_TIMES = 5;

    // 默认处理退款事件类型
    private static final List<String> DEFAULT_EVENT_TYPES = Arrays.asList(EventType.EVENTTYPE_REPAY_REFUND);
    // 默认处理事件状态
    private static final List<String> DEFAULT_HANDLE_STATUS = Arrays.asList("INIT", "FAILED", "RETRY");

    @Autowired
    private IEventService eventService;
    @Autowired
    private Configs configs;
    @Autowired
    private EventHandlerFactory eventHandlerFactory;
    @Autowired
    private DistributedLock distributedLock;

    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        // 解析外部参数
        RefundHandleJob.EventJobParams eventJobParams = json2ParamsBean(externalData);

        Integer shardingItem = shardingContext.getShardingItem();
        Integer shardingTotal = shardingContext.getShardingTotal();
        eventJobParams.setShardingTotal(shardingTotal == null ? 1 : shardingTotal);
        eventJobParams.setShardingItem(shardingItem == null ? 0 : shardingItem);
        //  log.info("[refundHandleJob]分片总数=" + shardingTotal + ", 当前分片=" + shardingItem +
        //          ",处理任务类型："+ eventJobParams.getEventTypeOrDefault() + ", 处理任务状态:" + eventJobParams.getHandleStatusOrDefault().toString());
        try {
            if (CollectionUtils.isNotEmpty(eventJobParams.getEventNos())) {
                for (String eventNo : eventJobParams.getEventNos()) {
                    Event event = eventService.getEventByEventNo(eventNo);
                    if (event != null && (event.getId() % shardingTotal == shardingItem)) {
                        handleEvent(event);
                    }
                }
            } else {
                handleEvents(eventJobParams, parseProcessThreads(eventJobParams.getThreadCountOrDefault()));
            }
        } catch (InterruptedException e) {
            log.error("发生中断异常", e);
            throw REExceptionUtils.innerError("发生中断异常" + e.getMessage());
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    /**
     * 解析外部配置参数到bean
     *
     * @param externalData
     * @return
     */
    private RefundHandleJob.EventJobParams json2ParamsBean(String externalData) {
        try {
            return StringUtils.isNotBlank(externalData) ?
                    JSON.parseObject(externalData, RefundHandleJob.EventJobParams.class) : new RefundHandleJob.EventJobParams();
        } catch (Exception e) {
            throw ExceptionUtils.innerError("解析外部参数中断异常,externalData:" + externalData + ", errorMsg:" + e.getMessage());
        }
    }

    private int parseProcessThreads(Integer nThread) {
        return Math.min(Math.max(nThread, 1), 100);
    }


    /**
     * @param eventJobParams 分片参数
     * @param nThread        线程数
     * @return
     */
    private void handleEvents(RefundHandleJob.EventJobParams eventJobParams, int nThread) throws InterruptedException {

        Integer shardingTotal = eventJobParams.getShardingTotal();
        Integer shardingItem = eventJobParams.getShardingItem();

        // D日返现范围为D-1日 21:00 以前生成的返现单，D-1日 21:00 以后生成的返现单需要等到 D+1日 15:00以后返现发出
        LocalDate limitLocalDate = LocalDate.now().minusDays(1);
        LocalTime limitLocalTime = LocalTime.of(Integer.parseInt(configs.getRefundTime().split(",")[1]), 0, 0);
        LocalDateTime deadlineHandleDate = LocalDateTime.of(limitLocalDate, limitLocalTime);
        Long lastEventId = 0L;
        AtomicInteger eventCounter = new AtomicInteger(0);
        SchedulerExt scheduler = null;
        if (nThread > 1) {
            scheduler = new SchedulerExt(nThread, eventJobParams.getMaxWaitCountOrDefault());
        }

        try {
            List<Event> events = eventService.queryNeedHandleEvents(shardingTotal, shardingItem, deadlineHandleDate, lastEventId,
                    eventJobParams.getEventLimitOrDefault(), eventJobParams.getMaxFailureTimesOrDefault(),
                    eventJobParams.getHandleStatusOrDefault(), eventJobParams.getEventTypeOrDefault());

            while (!events.isEmpty()) {
                for (Event te : events) {
                    lastEventId = te.getId();
                    // 消息限流
                    if (eventJobParams.getPermitsPerSecond() != null) {
                        if (te.getEventData() == null) {
                            te.setEventData(new HashMap<>());
                        }
                        te.getEventData().put("permitsPerSecond", eventJobParams.getPermitsPerSecond().toString());
                    }
                    if (scheduler != null) {
                        addTaskToScheduler(scheduler, te);
                    } else {
                        handleEvent(te);
                    }
                }
                Integer maxSubmitEvents = (eventJobParams.getMaxEventsPerExecute() != null && eventJobParams.getMaxEventsPerExecute() > 0) ?
                        eventJobParams.getMaxEventsPerExecute() : configs.getMaxEventHandleCounterPerExecute();
                if (eventCounter.addAndGet(events.size()) < maxSubmitEvents) {
                    events = eventService.queryNeedHandleEvents(shardingTotal, shardingItem, deadlineHandleDate, lastEventId,
                            eventJobParams.getEventLimitOrDefault(), eventJobParams.getMaxFailureTimesOrDefault(),
                            eventJobParams.getHandleStatusOrDefault(), eventJobParams.getEventTypeOrDefault());
                } else {
                    events = Lists.newArrayList();
                    log.warn(String.format("待处理数量%s超过当前系统最大处理容量%s，等待下次调度,当前处理容量:%s", maxSubmitEvents, events.size(), eventCounter.get()));
                }
            }
        } finally {
            if (scheduler != null) {
                scheduler.shutdown();
                scheduler.awaitTermination();
            }
        }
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
        String key = "repayengine:refundHandleJob:" + te.getEventNo();
        try {
            distributedLock.lock(key);
            // 重新生成 requestId
            initRequestId();
            // log.info("「EVENT」处理事件: " + te.getEventNo() + " : " + ParameterThreadLocal.getRequestId());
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

    @Data
    protected static class EventJobParams {
        // 每个Job启动核心线程数，默认1
        private Integer threadCount;
        // 每个Job启动最大线程数，默认1，目前无效
        private Integer threadMaxCount;
        // 每个Job最大等待任务数
        private Integer maxWaitCount;
        // 指定event编号，默认空
        private List<String> eventNos;
        // 指定event处理类型，默认为repayengine.repayRefund
        private List<String> eventTypes;
        // 指定event处理状态，默认INIT,FAILED,RETRY
        private List<String> handleStatus;
        // 每次Job查询event数量，默认500
        private Integer eventLimit;
        // 指定最大失败次数，默认5次 ---至少要3次
        private Integer maxFailureTimes;
        // 总分片数
        private Integer shardingTotal;
        // 当前分片
        private Integer shardingItem;
        // 每个执行器最大提交数量
        private Integer maxEventsPerExecute;
        // 每个分片异步消息限流
        private Integer msgLimit;

        /**
         * 消息限流，每秒发送次数
         */
        private Double permitsPerSecond;

        public Integer getThreadCountOrDefault() {
            return TradeUtils.nvl(threadCount, DEFAULT_THREAD_COUNT);
        }

        public Integer getThreadMaxCountOrDefault() {
            return TradeUtils.nvl(threadMaxCount, DEFAULT_THREAD_COUNT);
        }

        public Integer getMaxWaitCountOrDefault() {
            return TradeUtils.nvl(maxWaitCount, MAX_WAIT_TASK_COUNT);
        }

        public Integer getEventLimitOrDefault() {
            return TradeUtils.nvl(eventLimit, DEFAULT_EVENT_LIMIT);
        }

        public Integer getMaxFailureTimesOrDefault() {
            return TradeUtils.nvl(maxFailureTimes, DEFAULT_FAILURE_TIMES);
        }

        public List<String> getEventTypeOrDefault() {
            return CollectionUtils.isEmpty(eventTypes) ? DEFAULT_EVENT_TYPES : eventTypes;
        }

        public List<String> getHandleStatusOrDefault() {
            return CollectionUtils.isEmpty(handleStatus) ? DEFAULT_HANDLE_STATUS : handleStatus;
        }
    }
}
