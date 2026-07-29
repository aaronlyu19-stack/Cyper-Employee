package cn.caijiajia.channelcoreapi.api.job;

import cn.caijiajia.channelcoreapi.domain.ExternalData;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.caijiajia.schedulerplus.client.ShardingContext;
import cn.caijiajia.tradecommon.tradeutil.ExceptionUtils;
import cn.caijiajia.tradecommon.tradeutil.scheduler.SchedulerExt;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.gson.Gson;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Optional;

/**
 * <pre>
 * Job基类
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/4/23
 */
@Slf4j
public abstract class BaseJob<T> extends JobExecutor {

    public static final String KEY_NTHREAD = "nThread";
    public static final String KEY_LIMIT = "limit";
    public static final int MAX_WAIT_TASK_COUNT = 500;

    @Autowired
    private DistributedLock distributedLock;

    /**
     * 兼容手动启动场景
     *
     * @param externalData 外部参数
     * @return job执行结果
     */
    @Override
    public JobResult execute(String externalData) {
        ExternalData data = new ExternalData();
        if (StringUtils.isNotBlank(externalData)) {
            data = new Gson().fromJson(externalData, ExternalData.class);
        }
        Integer shardingTotal = Optional.ofNullable(data.getShardingTotal()).orElse(1);
        Integer shardingItem = Optional.ofNullable(data.getShardingItem()).orElse(0);
        ShardingContext shardingContext = ShardingContext.builder().shardingItem(shardingItem).shardingTotal(shardingTotal).build();
        return execute(shardingContext, externalData);
    }

    /**
     * 执行任务
     *
     * @param shardingContext 分片参数
     * @param externalData    外部参数
     * @return job执行结果
     */
    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        String className = this.getClass().getName();
        try {
            // 分片信息
            Integer shardingItem = shardingContext.getShardingItem();
            Integer shardingTotal = shardingContext.getShardingTotal();
            log.info("{} 分片总数 {}, 当前分片{}", className, shardingTotal, shardingItem);
            shardingTotal = shardingTotal == null ? 1 : shardingTotal;
            shardingItem = shardingItem == null ? 0 : shardingItem;

            handleProcessDatas(shardingTotal, shardingItem, externalData);
        } catch (Exception e) {
            log.error(String.format("%s 发生中断异常", className), e);
            throw ExceptionUtils.innerError("发生中断异常" + e.getMessage());
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    /**
     * 查询待处理数据
     *
     * @param shardingTotal 总分区
     * @param shardingItem  当前分区
     * @param limit         条数
     * @param externalData  外部参数
     * @return 待处理数据
     */
    protected abstract List<T> queryNeedHandleData(Integer shardingTotal, Integer shardingItem, int limit, String externalData);

    /**
     * 构建分布式锁key
     *
     * @param bo 业务对象
     * @return 分布式锁key
     */
    protected abstract String distributedLockKey(T bo);

    /**
     * 处理数据
     *
     * @param bo 业务对象
     */
    protected abstract void process(T bo);

    /**
     * 处理数据
     * 先查询查询待处理数据
     * 再多线程处理
     *
     * @param shardingTotal 总分区
     * @param shardingItem  当前分区
     * @param externalData  外部参数
     */
    protected void handleProcessDatas(Integer shardingTotal, Integer shardingItem, String externalData) throws InterruptedException {
        int nThread = this.parseProcessThreads(this.getThreadNum(externalData));
        int limit = this.getLimit(externalData);
        SchedulerExt scheduler = null;
        if (nThread > 1) {
            scheduler = new SchedulerExt(nThread, MAX_WAIT_TASK_COUNT);
        }
        try {
            List<T> needHandleDatas = this.queryNeedHandleData(shardingTotal, shardingItem, limit, externalData);
            if (CollectionUtils.isNotEmpty(needHandleDatas)) {
                for (T bo : needHandleDatas) {
                    if (scheduler != null) {
                        addTaskToScheduler(scheduler, bo);
                    } else {
                        handleProcessData(bo);
                    }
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
     * 多线程异步处理
     *
     * @param scheduler 调度器
     * @param bo        业务对象
     */
    private void addTaskToScheduler(final SchedulerExt scheduler, final T bo) throws InterruptedException {
        scheduler.sched(() -> {
            try {
                handleProcessData(bo);
            } catch (Exception e) {
                log.error("处理发生错误", e);
            }
        });
    }

    /**
     * 处理数据
     *
     * @param bo 业务对象
     */
    private void handleProcessData(T bo) {
        String key = this.distributedLockKey(bo);
        try {
            distributedLock.lock(key);
            log.info("######处理:" + key);
            this.process(bo);
        } catch (Exception e) {
            log.error("处理发生错误:" + JSON.toJSONString(bo), e);
        } finally {
            distributedLock.unlock(key);
        }
    }

    /**
     * 获取入参线程数
     *
     * @param json 入参
     * @return 线程数
     */
    private String getThreadNum(String json) {
        if (StringUtils.isNotBlank(json)) {
            JSONObject jsonObject = JSONObject.parseObject(json);
            if (jsonObject != null && jsonObject.containsKey(KEY_NTHREAD)) {
                return jsonObject.getString(KEY_NTHREAD);
            }
        }
        return "";
    }

    /**
     * 获取入参条数
     *
     * @param json 入参
     * @return 条数
     */
    private int getLimit(String json) {
        if (StringUtils.isNotBlank(json)) {
            JSONObject jsonObject = JSONObject.parseObject(json);
            if (jsonObject != null && jsonObject.containsKey(KEY_LIMIT)) {
                return jsonObject.getInteger(KEY_LIMIT);
            }
        }
        return 1000;
    }

    /**
     * 解析入参线程数,增加默认值
     *
     * @param nThreadStr 入参线程数
     * @return 线程数
     */
    private int parseProcessThreads(String nThreadStr) {
        if (StringUtils.isBlank(nThreadStr)) {
            return 1;
        }
        int nThread = Integer.parseInt(nThreadStr);
        return Math.min(Math.max(nThread, 1), 100);
    }
}
