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
import cn.caijiajia.repayengine.service.impl.event.handler.RepayRebateHandler;
import cn.caijiajia.repayengine.service.loan.LoanCoreQueryService;
import cn.caijiajia.repayengine.util.DateUtil;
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

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * 优惠券返现Job
 */
@Slf4j
@JobInfo(jobName = "rebateHandleJob")
public class RebateHandleJob extends JobExecutor {

    /**
     * 并行执行的线程数量
     */
    private static final Integer DEFAULT_THREAD_COUNT = 1;
    /**
     * 单次获取到的event的最大数量
     */
    private static final Integer DEFAULT_EVENT_LIMIT = 100;
    /**
     * Job执行器内最大等待任务量
     */
    private static final int MAX_WAIT_TASK_COUNT = 100;
    /**
     * event执行最大失败次数
     */
    private static final Integer DEFAULT_FAILURE_TIMES = 1;

    /**
     * 默认处理退款事件类型
     */
    private static final List<String> DEFAULT_EVENT_TYPES = Arrays.asList(EventType.EVENTTYPE_REPAY_REBATE);
    /**
     * 默认处理事件状态
     */
    private static final List<String> DEFAULT_HANDLE_STATUS = Arrays.asList("INIT", "RETRY");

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
        RebateHandleJob.EventJobParams eventJobParams = json2ParamsBean(externalData);

        Integer shardingItem = shardingContext.getShardingItem();
        Integer shardingTotal = shardingContext.getShardingTotal();
        eventJobParams.setShardingTotal(shardingTotal == null ? 1 : shardingTotal);
        eventJobParams.setShardingItem(shardingItem == null ? 0 : shardingItem);
        try {
            if (!CollectionUtils.isEmpty(eventJobParams.getEventNos())) {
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
    private RebateHandleJob.EventJobParams json2ParamsBean(String externalData) {
        try {
            return StringUtils.isNotBlank(externalData) ?
                    JSON.parseObject(externalData, RebateHandleJob.EventJobParams.class) : new RebateHandleJob.EventJobParams();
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
    private void handleEvents(RebateHandleJob.EventJobParams eventJobParams, int nThread) throws InterruptedException {

        Integer shardingTotal = eventJobParams.getShardingTotal();
        Integer shardingItem = eventJobParams.getShardingItem();

        LocalDateTime deadlineHandleDate = LocalDateTime.now().minusHours(configs.getRebateBillConfig().getRebateDelayHourDuration());
        Long lastEventId = 0L;
        AtomicInteger eventCounter = new AtomicInteger(0);
        SchedulerExt scheduler = null;
        if (nThread > 1) {
            // 创建线程池
            scheduler = new SchedulerExt(nThread, eventJobParams.getMaxWaitCountOrDefault());
        }

        try {
            List<Event> eventList = eventService.queryNeedHandleEvents(shardingTotal, shardingItem, deadlineHandleDate, lastEventId,
                    eventJobParams.getEventLimitOrDefault(), eventJobParams.getMaxFailureTimesOrDefault(),
                    eventJobParams.getHandleStatusOrDefault(), eventJobParams.getEventTypeOrDefault());

            if (!CollectionUtils.isEmpty(eventList)) {
                eventList = filterRefundEventByTriggerTime(eventList);
            }

            while (!eventList.isEmpty()) {
                for (Event event : eventList) {
                    lastEventId = event.getId();
                    if (scheduler != null) {
                        // 多线程
                        addTaskToScheduler(scheduler, event);
                    } else {
                        // 单线程
                        handleEvent(event);
                    }
                }

                Integer maxSubmitEvents = (eventJobParams.getMaxEventsPerExecute() != null && eventJobParams.getMaxEventsPerExecute() > 0) ?
                        eventJobParams.getMaxEventsPerExecute() : configs.getMaxEventHandleCounterPerExecute();
                if (eventCounter.addAndGet(eventList.size()) < maxSubmitEvents) {
                    eventList = eventService.queryNeedHandleEvents(shardingTotal, shardingItem, deadlineHandleDate, lastEventId,
                            eventJobParams.getEventLimitOrDefault(), eventJobParams.getMaxFailureTimesOrDefault(),
                            eventJobParams.getHandleStatusOrDefault(), eventJobParams.getEventTypeOrDefault());
                    if (!CollectionUtils.isEmpty(eventList)) {
                        eventList = filterRefundEventByTriggerTime(eventList);
                    }
                } else {
                    eventList = Lists.newArrayList();
                    log.warn(String.format("待处理数量%s超过当前系统最大处理容量%s，等待下次调度,当前处理容量:%s", maxSubmitEvents, eventList.size(), eventCounter.get()));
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
     * 通过 Event 记录的最早触发时间选择本次可以被执行的 Event 事件
     *
     * @param eventList
     * @return 满足条件的 Event 事件列表
     */
    private List<Event> filterRefundEventByTriggerTime(List<Event> eventList) {
        return eventList.stream()
                .filter(event -> {
                    // 窗口内最大的打款触发时间
                    String minTriggerTime = event.getEventData().get(RepayRebateHandler.REBATE_EVENT_DATA_KEY_MIN_TRIGGER_TIME);
                    if(StringUtils.isBlank(minTriggerTime)){
                        return true;
                    }
                    // 当前时间 > 窗口内最大的打款触发时间
                    return LocalDateTime.now().isAfter(DateUtil.parseDateString(minTriggerTime));
                })
                .collect(Collectors.toList());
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

    private void handleEvent(Event event) throws CjjServerException {
        String key = "repayengine:rebateHandleJob:" + event.getEventNo();
        try {
            distributedLock.lock(key);
            // 重新生成 requestId
            initRebateRequestId();
            IEventHandler handler = eventHandlerFactory.getEventHandler(event.getEventType());
            HandleResult hr = handler.handle(event);
            eventService.handledEvent(event.getEventNo(), hr.getHandleStatus(), hr.getHandleMsg(), CommonConst.REPAY_ENGINE);
        } catch (Exception e) {
            log.warn("「EVENT」处理发生错误:" + JSON.toJSONString(event), e);
            eventService.handledEvent(event.getEventNo(), HandleStatus.FAILED, "处理失败：" + StringUtils.left(e.getMessage(), 200), CommonConst.REPAY_ENGINE);
        } finally {
            distributedLock.unlock(key);
        }
    }

    private void initRebateRequestId() {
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
