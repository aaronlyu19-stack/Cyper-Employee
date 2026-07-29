package cn.caijiajia.loancore.job;

import cn.caijiajia.loancore.common.type.TaskStatus;
import cn.caijiajia.loancore.component.service.LoanSyncService;
import cn.caijiajia.loancore.dal.dao.ILoanLogSyncTaskDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanLogSyncTaskDO;
import cn.caijiajia.loancore.loancorebatch.context.LoanLogIncomeContext;
import cn.caijiajia.loancore.loancorebatch.datamigrate.bo.ClsDataMigrateExternalData;
import cn.caijiajia.schedulerplus.client.*;
import com.google.gson.Gson;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

/**
 * 账务log入账任务
 * 多线程处理，保证同一 uid+billNo 组合在同一线程中处理，组内按 eventId 顺序入账
 *
 * @author wangzhicheng
 **/
@Slf4j
@JobInfo(jobName = "loanLogIncomeJob")
public class LoanLogIncomeJob extends JobExecutor {

    @Autowired
    private ILoanLogSyncTaskDao loanLogSyncTaskDao;

    @Autowired
    private LoanSyncService loanSyncService;

    @Autowired
    @Qualifier("loanSyncTaskExecutor")
    private ThreadPoolTaskExecutor loanSyncTaskExecutor;

    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        LoanLogIncomeContext incomeContext = Optional.ofNullable(externalData)
                .filter(StringUtils::isNotBlank)
                .map(data -> new Gson().fromJson(data, LoanLogIncomeContext.class))
                .orElse(new LoanLogIncomeContext());
        Integer shardingKey = shardingContext.getShardingItem();
        // 1. 批量查询待处理任务（支持分片）
        List<LoanLogSyncTaskDO> tasks = loanLogSyncTaskDao.findByShardKeyAndStatusWithLimit(
                shardingKey,
                incomeContext.getStatusList(),
                incomeContext.getBatchSize()
        );
        if (CollectionUtils.isEmpty(tasks)) {
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        }

        // 2. 按 uid+billNo 分组
        Map<String, List<LoanLogSyncTaskDO>> taskGroups = groupByUidAndBillNo(tasks);

        // 3. 并发执行（使用 Stream API 优化）
        executeGroupsConcurrently(taskGroups, incomeContext);

        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    /**
     * 查询待处理任务(INIT/RETRY 状态,限制数量,支持分片)
     *
     * @param batchSize 批次大小
     * @param shardingKey  分片键（null 表示不分片）
     */
    private List<LoanLogSyncTaskDO> queryPendingTasks(Integer batchSize, Integer shardingKey) {
        List<String> statusList = Arrays.asList(
            TaskStatus.INIT.name(),
            TaskStatus.RETRY.name()
        );

        return loanLogSyncTaskDao.findByShardKeyAndStatusWithLimit(shardingKey, statusList, batchSize);
    }

    /**
     * 按 uid+billNo 分组
     */
    private Map<String, List<LoanLogSyncTaskDO>> groupByUidAndBillNo(List<LoanLogSyncTaskDO> tasks) {
        Map<String, List<LoanLogSyncTaskDO>> groups = new LinkedHashMap<>();
        for (LoanLogSyncTaskDO task : tasks) {
            String groupKey = task.getUid() + "-" + task.getBillNo();
            groups.computeIfAbsent(groupKey, k -> new ArrayList<>()).add(task);
        }
        return groups;
    }

    /**
     * 并发执行所有分组任务（使用 Stream API 优化）
     *
     * @param taskGroups 任务分组
     * @param incomeContext 上下文，包含超时时间配置
     */
    private void executeGroupsConcurrently(Map<String, List<LoanLogSyncTaskDO>> taskGroups, LoanLogIncomeContext incomeContext) {
        int threadCount = loanSyncTaskExecutor.getCorePoolSize();

        // 使用 Stream API 按 uid+billNo hash 分配到线程
        Map<Integer, List<LoanLogSyncTaskDO>> threadTaskMap = taskGroups.values().stream()
            .flatMap(Collection::stream)  // 展平所有任务
            .collect(Collectors.groupingBy(task -> {
                String groupKey = task.getUid() + "-" + task.getBillNo();
                return Math.abs(groupKey.hashCode()) % threadCount;
            }));

        // 提交到线程池并等待完成
        CountDownLatch latch = new CountDownLatch(threadTaskMap.size());
        threadTaskMap.forEach((threadIndex, tasks) -> {
            loanSyncTaskExecutor.execute(() -> {
                try {
                    tasks.forEach(task -> loanSyncService.handleLoanSyncTask(task));
                } finally {
                    latch.countDown();
                }
            });
        });

        try {
            // 使用上下文中的超时时间（单位：分钟）
            Integer waitTime = incomeContext.getWaitTime();
            boolean completed = latch.await(waitTime, TimeUnit.MINUTES);
            if (!completed) {
                log.warn("任务执行超时，等待时间: {} 分钟", waitTime);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("等待任务完成被中断", e);
        }
    }

}
