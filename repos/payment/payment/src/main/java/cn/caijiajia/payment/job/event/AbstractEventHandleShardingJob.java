package cn.caijiajia.payment.job.event;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.common.constant.CommonConst;
import cn.caijiajia.payment.common.enums.EventHandleStatusEnum;
import cn.caijiajia.payment.common.enums.EventHandlerTypeEnum;
import cn.caijiajia.payment.domain.bo.common.event.Event;
import cn.caijiajia.payment.domain.bo.common.event.EventHandleResult;
import cn.caijiajia.payment.service.common.event.IEventHandler;
import cn.caijiajia.payment.service.common.event.IEventService;
import cn.caijiajia.payment.service.common.factory.EventHandlerFactory;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.caijiajia.schedulerplus.client.ShardingContext;
import cn.caijiajia.tradecommon.tradeutil.ExceptionUtils;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import cn.caijiajia.tradecommon.tradeutil.scheduler.SchedulerExt;
import com.alibaba.fastjson.JSON;
import com.google.common.util.concurrent.RateLimiter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * event分片执行
 *
 * @date 2021-09-16 11:26
 */
@Slf4j
public abstract class AbstractEventHandleShardingJob extends JobExecutor {

    /**
     * 支付宝同步 APP支付 交易结果
     */
    protected static final String EVENT_JOB_NAME_ALIPAY_APP_SYNC_RESULT_JOB = "aliPayAppSyncResultJob";

    /**
     * sdk交易同步交易结果
     */
    protected static final String EVENT_JOB_NAME_USERPAY_SDK_SYNC_RESULT_JOB = "userPaySDKSyncResultJob";
    /**
     * 批量导卡签约job
     */
    protected static final String EVENT_JOB_NAME_BATCH_SILENT_SIGN_JOB = "batchSilentSignEventJob";
    /**
     * 支付宝协议签约结果同步
     */
    protected static final String SIGN_CONTRACT_SYNC_RESULT_JOB = "signContractSyncResultJob";

    protected static final String SYNC_ACCOUNT_TRANS_INFO_EVENT_JOB = "syncAccountTransInfoEventJob";

    protected static final String ADD_RE_SIGN_CONTRACT_FLAG_JOB = "addReSignContractFlagJob";

    protected static final String HIS_SUCCESS_SIGN_CONTRACT_INVALID_JOB = "hisSuccessSignContractInvalidJob";

    @Autowired
    private IEventService eventService;

    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private EventHandlerFactory eventHandlerFactory;

    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        // job 入参解析
        EventJobParams eventJobParams = Json2ParamsBean(externalData);

        // 总分片数
        Integer shardingTotal = shardingContext.getShardingTotal();
        eventJobParams.setShardingTotal(shardingTotal == null ? 1 : shardingTotal);
        // 当前分片编号
        Integer shardingItem = shardingContext.getShardingItem();
        eventJobParams.setShardingItem(shardingItem == null ? 0 : shardingItem);

        String jobName = getJobName();
        log.info("[" + jobName + "]分片总数=" + shardingTotal + ", 当前分片=" + shardingItem
                + ", 处理任务状态:" + listHandleStatus(eventJobParams).toString()
                + ", 处理任务类型:" + listEventType(eventJobParams).toString());

        if (CollectionUtils.isNotEmpty(eventJobParams.getEventNos())) {
            // event_no 列表执行
            handleEventsByEventNos(eventJobParams.getEventNos());
        } else {
            try {
                handleEvents(eventJobParams);
            } catch (InterruptedException e) {
                log.error("发生中断异常", e);
                throw ExceptionUtils.innerError("发生中断异常" + e.getMessage());
            }
        }

        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    /**
     * 根据 event job 入参批量执行
     *
     * @param eventJobParams
     */
    private void handleEvents(EventJobParams eventJobParams) throws InterruptedException {

        // 待执行 event
        Long lastEventId = 0L;
        Date now = new Date();
        List<Event> events = getEvents(lastEventId, now, eventJobParams);

        // 限流器
        RateLimiter rateLimiter = null;
        if (eventJobParams.getPermitsPerSecond() > 0) {
            // 设置流速
            rateLimiter = RateLimiter.create(eventJobParams.getPermitsPerSecond());
        }

        // 线程池
        SchedulerExt schedulerExt = null;
        try {
            // 线程池
            Integer nThread = eventJobParams.getThreadCountOrDefault();
            if (nThread > 1) {
                schedulerExt = new SchedulerExt(nThread, eventJobParams.getMaxWaitCountOrDefault());
            }

            AtomicInteger eventCounter = new AtomicInteger(0);

            while (CollectionUtils.isNotEmpty(events)) {
                for (Event event : events) {

                    if (Objects.nonNull(rateLimiter)) {
                        // 限流
                        rateLimiter.acquire();
                    }

                    lastEventId = event.getId();

                    if (schedulerExt != null) {
                        // 多线程
                        addTaskToScheduler(schedulerExt, event);
                    } else {
                        handleEvent(event);
                    }
                }

                if (eventCounter.addAndGet(events.size()) < eventJobParams.getMaxEventSizePerExecuteOrDefault()) {
                    // 当前 event 执行次数，小于 job 单次执行最大 event 数量
                    events = getEvents(lastEventId, now, eventJobParams);
                } else {
                    break;
                }
            }
        } finally {
            if (schedulerExt != null) {
                schedulerExt.shutdown();
                schedulerExt.awaitTermination();
            }
        }
    }

    protected List<Event> getEvents(Long lastEventId, Date deadlineHandleDate, EventJobParams eventJobParams) {
        return eventService.listNeedHandleEvents(
                deadlineHandleDate,
                lastEventId,
                eventJobParams.getEventLimitOrDefault(),
                eventJobParams.getMaxFailureTimesOrDefault(),
                listHandleStatus(eventJobParams),
                listEventType(eventJobParams),
                eventJobParams.getShardingTotal(),
                eventJobParams.getShardingItem());
    }

    private void addTaskToScheduler(final SchedulerExt schedulerExt, final Event event) throws InterruptedException {
        schedulerExt.sched(() -> {
            try {
                handleEvent(event);
            } catch (Exception e) {
                log.error("处理事件发生错误:" + event.getEventNo(), e);
            }
        });

    }

    /**
     * 多个 event 遍历执行
     *
     * @param eventNos 时间编号列表
     */
    public void handleEventsByEventNos(List<String> eventNos) {
        eventNos.forEach(this::handleEventByEventNo);
    }

    /**
     * 执行单个event，根据 event no
     *
     * @param eventNo
     */
    public void handleEventByEventNo(String eventNo) {
        Event event = eventService.getEventWithBlobsByUniqueKeyEventNo(eventNo);

        if (event == null) {
            log.info("Not found event, eventNo={}", eventNo);
            return;
        }
        handleEvent(event);
    }

    /**
     * 根据执行结果处理 event
     *
     * @param te
     * @throws CjjServerException
     */
    private void handleEvent(Event te) throws CjjServerException {
        String key = "payment:eventHandleShardingJob:" + te.getEventNo();
        try {
            distributedLock.lock(key);
            // 重新生成 requestId
            initRequestId();
            log.info("EVENT 处理事件: " + getJobName() + " : " + te.getEventNo() + " : " + ParameterThreadLocal.getRequestId());

            // 获取 handler 实现
            IEventHandler handler = eventHandlerFactory.getEventHandler(EventHandlerTypeEnum.valueOf(te.getEventType()));

            // handler 执行结果
            EventHandleResult handleResult = handler.handle(te);

            // 处理 event 结果
            eventService.handledEvent(te.getEventNo(), handleResult.getEventHandleStatus(), handleResult.getHandleMsg(), CommonConst.PAYMENT_SYSTEM_NAME);
        } catch (Exception e) {
            log.warn("EVENT 处理发生错误:" + JSON.toJSONString(te), e);

            // 处理失败场景 event 结果
            eventService.handledEvent(te.getEventNo(), EventHandleStatusEnum.FAILED, "处理失败：" + StringUtils.left(e.getMessage(), 200), CommonConst.PAYMENT_SYSTEM_NAME);
        } finally {
            distributedLock.unlock(key);
        }
    }

    /**
     * job名称
     *
     * @return
     */
    protected abstract String getJobName();

    /**
     * 待处理event状态
     *
     * @param eventJobParams
     * @return
     */
    protected abstract List<String> listHandleStatus(AbstractEventHandleShardingJob.EventJobParams eventJobParams);

    /**
     * 待处理 event 类型
     * @param eventJobParams
     * @return
     */
    protected abstract List<String> listEventType(AbstractEventHandleShardingJob.EventJobParams eventJobParams);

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

    private void initRequestId() {
        String requestId = UUID.randomUUID().toString();
        ParameterThreadLocal.setRequestId(requestId);
    }

    /**
     * event 执行参数
     */
    static class EventJobParams {

        /**
         * 并行执行的线程数量
         */
        private static final Integer DEFAULT_THREAD_COUNT = 1;
        /**
         * 并行执行的线程数量 最大线程数
         */
        private static final Integer MAX_THREAD_COUNT = 100;
        /**
         * 单次获取到的event的最大数量
         */
        private static final Integer DEFAULT_EVENT_LIMIT = 100;

        /**
         * event执行最大失败次数
         */
        private static final Integer DEFAULT_FAILURE_TIMES = 5;
        /**
         * 线程池默认最大等待量
         */
        private static final int MAX_WAIT_TASK_COUNT = 500;

        private static final int MAX_EVENT_SIZE_PER_EXECUTE = 500;

        /**
         * 每个Job启动核心线程数，默认1
         */
        private Integer threadCount;
        /**
         * 每个Job最大等待任务数
         */
        private Integer maxWaitCount;
        /**
         * 指定event编号列表，默认空
         */
        private List<String> eventNos;
        /**
         * 指定event处理类型，默认为null，全部类型都处理
         */
        private List<String> eventTypes;
        /**
         * 指定event处理状态，默认INIT,FAILED,RETRY
         */
        private List<String> handleStatus;
        /**
         * 每次Job查询event数量，默认1000
         */
        private Integer eventLimit;
        /**
         * 指定最大失败次数，默认5次
         */
        private Integer maxFailureTimes;
        /**
         * 总分片数
         */
        private Integer shardingTotal;
        /**
         * 当前分片
         */
        private Integer shardingItem;
        /**
         * 限流，每秒处理event数量
         */
        private double permitsPerSecond;
        /**
         * 单次Job拉起最大执行任务数，如果Job执行超时可调节此参数
         */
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

        public Integer getMaxFailureTimesOrDefault() {
            return TradeUtils.nvl(maxFailureTimes, DEFAULT_FAILURE_TIMES);
        }

        public Integer getMaxEventSizePerExecuteOrDefault() {
            return TradeUtils.nvl(maxEventSizePerExecute, MAX_EVENT_SIZE_PER_EXECUTE);
        }

        public Integer getThreadCount() {
            return threadCount;
        }

        public void setThreadCount(Integer threadCount) {
            this.threadCount = Math.min(threadCount, MAX_THREAD_COUNT);
        }

        public Integer getMaxWaitCount() {
            return maxWaitCount;
        }

        public void setMaxWaitCount(Integer maxWaitCount) {
            this.maxWaitCount = maxWaitCount;
        }

        public List<String> getEventNos() {
            return eventNos;
        }

        public void setEventNos(List<String> eventNos) {
            this.eventNos = eventNos;
        }

        public List<String> getEventTypes() {
            return eventTypes;
        }

        public void setEventTypes(List<String> eventTypes) {
            this.eventTypes = eventTypes;
        }

        public List<String> getHandleStatus() {
            return handleStatus;
        }

        public void setHandleStatus(List<String> handleStatus) {
            this.handleStatus = handleStatus;
        }

        public Integer getEventLimit() {
            return eventLimit;
        }

        public void setEventLimit(Integer eventLimit) {
            this.eventLimit = eventLimit;
        }

        public Integer getMaxFailureTimes() {
            return maxFailureTimes;
        }

        public void setMaxFailureTimes(Integer maxFailureTimes) {
            this.maxFailureTimes = maxFailureTimes;
        }

        public Integer getShardingTotal() {
            return shardingTotal;
        }

        public void setShardingTotal(Integer shardingTotal) {
            this.shardingTotal = shardingTotal;
        }

        public Integer getShardingItem() {
            return shardingItem;
        }

        public void setShardingItem(Integer shardingItem) {
            this.shardingItem = shardingItem;
        }

        public double getPermitsPerSecond() {
            return permitsPerSecond;
        }

        public void setPermitsPerSecond(double permitsPerSecond) {
            this.permitsPerSecond = permitsPerSecond;
        }

        public Integer getMaxEventSizePerExecute() {
            return maxEventSizePerExecute;
        }

        public void setMaxEventSizePerExecute(Integer maxEventSizePerExecute) {
            this.maxEventSizePerExecute = maxEventSizePerExecute;
        }
    }
}
