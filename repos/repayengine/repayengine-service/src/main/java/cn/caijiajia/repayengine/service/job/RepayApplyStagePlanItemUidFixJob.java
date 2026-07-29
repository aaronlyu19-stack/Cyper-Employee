package cn.caijiajia.repayengine.service.job;

import cn.caijiajia.repayengine.repository.dto.TRepayApply;
import cn.caijiajia.repayengine.repository.dto.TRepayApplyExample;
import cn.caijiajia.repayengine.repository.dto.TRepayApplyStagePlanItem;
import cn.caijiajia.repayengine.repository.mapper.TRepayApplyMapper;
import cn.caijiajia.repayengine.repository.mapper.TRepayApplyStagePlanItemMapper;
import cn.caijiajia.repayengine.service.redis.RedisService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.caijiajia.schedulerplus.client.ShardingContext;
import com.alibaba.fastjson.JSON;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 修复 repay_apply_stage_plan_item 历史数据 uid
 * 通过 repay_apply_no 关联 repay_apply 表获取 uid 并回填
 */
@Slf4j
@JobInfo(jobName = "repayApplyStagePlanItemUidFixJob")
public class RepayApplyStagePlanItemUidFixJob extends JobExecutor {

    private static final int DEFAULT_BATCH_SIZE = 500;
    private static final long DEFAULT_CHUNK_SIZE = 100000L;
    private static final int INIT_LOCK_SECONDS = 300;
    private static final int INIT_WAIT_TIMES = 5;
    private static final long INIT_WAIT_MILLIS = 1000L;
    private static final String TODO_KEY = "uidfix:repayApply:todo";
    private static final String STOP_KEY = "uidfix:repayApply:stop";
    private static final String INIT_LOCK_KEY = "uidfix:repayApply:initLock";
    private static final String ACTION_STOP = "STOP";
    private static final String ACTION_RESUME = "RESUME";

    @Autowired
    private TRepayApplyStagePlanItemMapper stagePlanItemMapper;

    @Autowired
    private TRepayApplyMapper repayApplyMapper;

    @Autowired
    private RedisService redisService;

    @Override
    public JobResult execute(String externalData) {
        return execute((ShardingContext) null, externalData);
    }

    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        if (StringUtils.isBlank(externalData)) {
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "job执行参数不能为空");
        }
        JobParams jobParams = JSON.parseObject(externalData, JobParams.class);
        JobResult actionResult = handleAction(jobParams);
        if (actionResult != null) {
            return actionResult;
        }
        if (jobParams == null || jobParams.getStartId() == null || jobParams.getEndId() == null) {
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "job执行参数不能为空，需要 startId 和 endId");
        }
        if (jobParams.getStartId() > jobParams.getEndId()) {
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "job执行参数非法，startId 不能大于 endId");
        }

        try {
            int totalFixed = doFix(jobParams);
            log.info("repayApplyStagePlanItemUidFixJob 完成，共修复 {} 条，startId={}, endId={}, chunkSize={}, batchSize={}",
                    totalFixed, jobParams.getStartId(), jobParams.getEndId(), jobParams.getChunkSizeOrDefault(),
                    jobParams.getBatchSizeOrDefault());
        } catch (Exception e) {
            log.warn("repayApplyStagePlanItemUidFixJob 执行异常，startId={}, endId={}, chunkSize={}, batchSize={}",
                    jobParams.getStartId(), jobParams.getEndId(), jobParams.getChunkSizeOrDefault(),
                    jobParams.getBatchSizeOrDefault(), e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, e.getMessage());
        }

        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    private JobResult handleAction(JobParams jobParams) {
        if (jobParams == null || StringUtils.isBlank(jobParams.getAction())) {
            return null;
        }
        if (StringUtils.equalsIgnoreCase(ACTION_STOP, jobParams.getAction())) {
            redisService.setString(STOP_KEY, "1");
            log.info("repayApplyStagePlanItemUidFixJob 停止开关已打开，stopKey={}", STOP_KEY);
            return new JobResult(JobCodeMessages.SUCCESS_CODE, "停止开关已打开");
        }
        if (StringUtils.equalsIgnoreCase(ACTION_RESUME, jobParams.getAction())) {
            redisService.delete(STOP_KEY);
            log.info("repayApplyStagePlanItemUidFixJob 停止开关已关闭，stopKey={}", STOP_KEY);
            return new JobResult(JobCodeMessages.SUCCESS_CODE, "停止开关已关闭");
        }
        return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "action 仅支持 STOP 或 RESUME");
    }

    private int doFix(JobParams jobParams) {
        initTodoIfNeeded(jobParams);
        int fixedCount = 0;
        while (!isStopped()) {
            String taskJson = redisService.listRightPop(TODO_KEY);
            if (StringUtils.isBlank(taskJson)) {
                break;
            }
            ChunkTask task = JSON.parseObject(taskJson, ChunkTask.class);
            fixedCount += processChunk(task, jobParams.getBatchSizeOrDefault());
        }
        return fixedCount;
    }

    private void initTodoIfNeeded(JobParams jobParams) {
        for (int i = 0; i < INIT_WAIT_TIMES; i++) {
            if (getTodoSize() > 0 || isStopped()) {
                return;
            }
            Boolean locked = redisService.setIfAbsentSeconds(INIT_LOCK_KEY, "1", INIT_LOCK_SECONDS);
            if (Boolean.TRUE.equals(locked)) {
                try {
                    if (getTodoSize() == 0) {
                        initTodo(jobParams);
                    }
                } finally {
                    redisService.delete(INIT_LOCK_KEY);
                }
                return;
            }
            sleepQuietly();
        }
        log.info("repayApplyStagePlanItemUidFixJob 未获取初始化锁，跳过本次初始化，todoSize={}", getTodoSize());
    }

    private void initTodo(JobParams jobParams) {
        long chunkSize = jobParams.getChunkSizeOrDefault();
        int taskCount = 0;
        for (long chunkStartId = jobParams.getStartId(); chunkStartId <= jobParams.getEndId(); chunkStartId += chunkSize) {
            long chunkEndId = Math.min(chunkStartId + chunkSize - 1, jobParams.getEndId());
            redisService.listLeftPush(TODO_KEY, JSON.toJSONString(new ChunkTask(chunkStartId, chunkEndId)));
            taskCount++;
            if (Long.MAX_VALUE - chunkStartId < chunkSize) {
                break;
            }
        }
        log.info("repayApplyStagePlanItemUidFixJob 初始化 Redis 任务完成，taskCount={}, startId={}, endId={}, chunkSize={}",
                taskCount, jobParams.getStartId(), jobParams.getEndId(), chunkSize);
    }

    private int processChunk(ChunkTask task, int batchSize) {
        int fixedCount = 0;
        Long currentStartId = task.getStartId();
        while (currentStartId <= task.getEndId() && !isStopped()) {
            List<TRepayApplyStagePlanItem> items = stagePlanItemMapper.selectUidMissingByIdRangeForFixJob(
                    currentStartId, task.getEndId(), batchSize);
            if (CollectionUtils.isEmpty(items)) {
                break;
            }
            fixedCount += fixItems(items);
            currentStartId = items.get(items.size() - 1).getId() + 1;
        }
        return fixedCount;
    }

    private boolean isStopped() {
        return Boolean.TRUE.equals(redisService.hasKey(STOP_KEY));
    }

    private long getTodoSize() {
        Long size = redisService.listSize(TODO_KEY);
        return size == null ? 0L : size;
    }

    private void sleepQuietly() {
        try {
            Thread.sleep(INIT_WAIT_MILLIS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private int fixItems(List<TRepayApplyStagePlanItem> items) {
        List<String> repayApplyNos = items.stream()
                .map(TRepayApplyStagePlanItem::getRepayApplyNo)
                .distinct()
                .collect(Collectors.toList());

        TRepayApplyExample applyExample = new TRepayApplyExample();
        applyExample.createCriteria().andRepayApplyNoIn(repayApplyNos);
        List<TRepayApply> repayApplyList = repayApplyMapper.selectByExample(applyExample);

        Map<String, String> applyNoUidMap = repayApplyList.stream()
                .collect(Collectors.toMap(TRepayApply::getRepayApplyNo, TRepayApply::getUid, (a, b) -> a));

        int fixedCount = 0;
        for (TRepayApplyStagePlanItem item : items) {
            String uid = applyNoUidMap.get(item.getRepayApplyNo());
            if (StringUtils.isNotBlank(uid)) {
                TRepayApplyStagePlanItem update = new TRepayApplyStagePlanItem();
                update.setId(item.getId());
                update.setUid(uid);
                stagePlanItemMapper.updateByPrimaryKeySelective(update);
                fixedCount++;
            }
        }
        return fixedCount;
    }

    @Getter
    @Setter
    protected static class JobParams {
        /**
         * 控制动作：STOP 打开停止开关，RESUME 关闭停止开关。
         */
        private String action;

        /**
         * 修复数据 id 范围起始（含）
         */
        private Long startId;

        /**
         * 修复数据 id 范围结束（含）
         */
        private Long endId;

        /**
         * 每批查询条数，默认 500。
         */
        private Integer batchSize;

        /**
         * Redis 单个任务的 id 区间大小，默认 100000。
         */
        private Long chunkSize;

        private Integer getBatchSizeOrDefault() {
            return batchSize == null || batchSize <= 0 ? DEFAULT_BATCH_SIZE : batchSize;
        }

        private Long getChunkSizeOrDefault() {
            return chunkSize == null || chunkSize <= 0 ? DEFAULT_CHUNK_SIZE : chunkSize;
        }
    }

    @Getter
    @Setter
    protected static class ChunkTask {
        private Long startId;
        private Long endId;

        public ChunkTask() {
        }

        public ChunkTask(Long startId, Long endId) {
            this.startId = startId;
            this.endId = endId;
        }
    }
}
